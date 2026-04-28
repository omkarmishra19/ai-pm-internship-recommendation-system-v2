package com.omkar.internship.service;

import com.omkar.internship.dto.RecommendationResponse;
import com.omkar.internship.entity.Internship;
import com.omkar.internship.entity.Skill;
import com.omkar.internship.entity.StudentProfile;
import com.omkar.internship.repository.InternshipRepository;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    @Autowired
    private InternshipRepository internshipRepository;

    @Autowired
    private CareerSignalService careerSignalService;

    private List<Internship> cachedInternships = null;
    private long lastCacheTime = 0;
    private static final long CACHE_DURATION_MS = 600_000;

    @Transactional(readOnly = true)
    public List<RecommendationResponse> recommendInternships(StudentProfile student) {
        List<Internship> internships = getInternshipsWithCache();
        StudentRecommendationContext context = buildContext(student);

        return internships.parallelStream()
                .map(internship -> buildRecommendation(context, internship))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingDouble(RecommendationResponse::getScore).reversed())
                .collect(Collectors.toList());
    }

    private synchronized List<Internship> getInternshipsWithCache() {
        long now = System.currentTimeMillis();
        if (cachedInternships == null || (now - lastCacheTime) > CACHE_DURATION_MS) {
            List<Internship> all = internshipRepository.findAll();
            all.forEach(internship -> {
                Hibernate.initialize(internship.getEligibleBranches());
                Hibernate.initialize(internship.getRequiredSkills());
            });
            cachedInternships = all;
            lastCacheTime = now;
        }
        return cachedInternships;
    }

    private StudentRecommendationContext buildContext(StudentProfile student) {
        Set<String> explicitSkills = safeSkills(student.getSkills());
        Set<String> resumeSkills = careerSignalService.parseStoredSkills(student.getExtractedResumeSkills());
        Set<String> profileSignals = new LinkedHashSet<>(explicitSkills);
        profileSignals.addAll(resumeSkills);
        profileSignals = careerSignalService.buildProfileSignals(profileSignals, student.getInterests(), student.getExtractedResumeSkills());

        return new StudentRecommendationContext(
                explicitSkills,
                resumeSkills,
                profileSignals,
                parseReadinessBreakdown(student.getPmReadinessBreakdown()),
                student.getCgpa(),
                student.getPmReadinessScore(),
                normalize(student.getInterests())
        );
    }

    private RecommendationResponse buildRecommendation(StudentRecommendationContext context, Internship internship) {
        if (isExpired(internship.getDeadline())) {
            return null;
        }

        if (!meetsCgpaRequirement(context.cgpa(), internship.getMinCgpa())) {
            return null;
        }

        Set<String> requiredSkillNames = safeSkills(internship.getRequiredSkills());
        Set<String> internshipSignals = careerSignalService.buildInternshipSignals(internship);
        RoleFamily roleFamily = inferRoleFamily(internshipSignals, internship);

        List<String> matchedSkills = requiredSkillNames.stream()
                .filter(skill -> careerSignalService.matches(context.profileSignals(), skill))
                .sorted()
                .toList();
        List<String> missingSkills = requiredSkillNames.stream()
                .filter(skill -> matchedSkills.stream().noneMatch(match -> normalize(match).equals(normalize(skill))))
                .sorted()
                .limit(6)
                .toList();

        double score = 0.0;
        List<String> reasons = new ArrayList<>();
        List<String> scoreBreakdown = new ArrayList<>();

        int skillMatchPercent = requiredSkillNames.isEmpty()
                ? Math.min(100, careerSignalService.countOverlap(context.profileSignals(), internshipSignals) * 10)
                : (int) Math.round((matchedSkills.size() * 100.0) / requiredSkillNames.size());

        double skillScore = scoreSkillCoverage(requiredSkillNames, matchedSkills, context.profileSignals(), internshipSignals);
        score += skillScore;
        scoreBreakdown.add("Skill coverage: " + Math.round(skillScore) + "/30 from "
                + matchedSkills.size() + " matched skill(s)");
        if (!matchedSkills.isEmpty()) {
            reasons.add("Matches your profile skills in " + String.join(", ", matchedSkills));
        }

        int sharedSignalCount = careerSignalService.countOverlap(context.profileSignals(), internshipSignals);
        double signalScore = Math.min(15.0, sharedSignalCount * 2.5);
        score += signalScore;
        scoreBreakdown.add("Signal alignment: " + Math.round(signalScore) + "/15 from resume/profile evidence");

        double interestScore = scoreInterestAlignment(context.interestsText(), internship);
        score += interestScore;
        scoreBreakdown.add("Interest alignment: " + Math.round(interestScore) + "/10 from your stated interests");

        double readinessScore = scoreReadinessFit(context.readinessScores(), roleFamily);
        score += readinessScore;
        scoreBreakdown.add("Readiness fit: " + Math.round(readinessScore) + "/20 for " + roleFamily.label);
        if (readinessScore >= 12) {
            reasons.add("Your readiness profile is well aligned for this " + roleFamily.label.toLowerCase(Locale.ENGLISH) + " role");
        }

        double cgpaScore = scoreCgpaFit(context.cgpa(), internship.getMinCgpa());
        score += cgpaScore;
        scoreBreakdown.add("Academic fit: " + Math.round(cgpaScore) + "/10 against CGPA expectations");

        double trustScore = scoreTrustAndSource(internship);
        score += trustScore;
        scoreBreakdown.add("Trust and verification: " + Math.round(trustScore) + "/10 from verified dataset signals");
        if (internship.isGovernmentApproved()) {
            reasons.add("Verified internship source: " + fallbackText(internship.getApprovalAuthority(), "Government approved listing"));
        }

        double freshnessScore = scoreDeadlineFreshness(internship.getDeadline());
        score += freshnessScore;
        scoreBreakdown.add("Application freshness: " + Math.round(freshnessScore) + "/5 based on deadline window");

        double managementBonus = scoreManagementSupport(context, roleFamily);
        score += managementBonus;
        scoreBreakdown.add("Management support: " + Math.round(managementBonus) + "/10 from PM-style execution signals");

        score = Math.min(score, 100.0);
        if (score <= 12.0) {
            return null;
        }

        String matchLevel = score >= 90 ? "DIAMOND"
                : score >= 75 ? "GOLD"
                : score >= 60 ? "SILVER"
                : "BRONZE";
        reasons.add(0, "Match Fidelity: " + matchLevel);

        return new RecommendationResponse(
                internship.getId(),
                internship.getTitle(),
                internship.getDescription(),
                internship.getLocation(),
                internship.getStipend(),
                internship.getCompany() == null ? null : internship.getCompany().getCompanyName(),
                internship.getOrganizationName(),
                Math.round(score * 100.0) / 100.0,
                String.join(". ", reasons),
                matchedSkills,
                missingSkills,
                scoreBreakdown,
                buildSkillGapAdvice(missingSkills, roleFamily),
                skillMatchPercent,
                (int) Math.round(readinessScore),
                internship.isGovernmentApproved(),
                internship.getApprovalAuthority(),
                internship.getSourceName(),
                internship.getSourceUrl(),
                internship.getDeadline(),
                internship.getMode(),
                internship.getMinCgpa()
        );
    }

    private double scoreSkillCoverage(
            Set<String> requiredSkills,
            List<String> matchedSkills,
            Set<String> profileSignals,
            Set<String> internshipSignals
    ) {
        if (requiredSkills.isEmpty()) {
            int overlap = careerSignalService.countOverlap(profileSignals, internshipSignals);
            return Math.min(18.0, overlap * 3.0);
        }

        double coverage = matchedSkills.size() / (double) requiredSkills.size();
        return coverage * 30.0;
    }

    private double scoreInterestAlignment(String normalizedInterests, Internship internship) {
        String internshipText = String.join(" ",
                normalize(internship.getTitle()),
                normalize(internship.getDescription()),
                normalize(internship.getOrganizationName()),
                normalize(internship.getLocation()),
                normalize(internship.getSourceName())
        );

        int keywordMatches = countKeywordMatches(normalizedInterests, internshipText);
        return Math.min(10.0, keywordMatches * 2.0);
    }

    private double scoreReadinessFit(Map<String, Integer> readinessScores, RoleFamily family) {
        if (readinessScores.isEmpty()) {
            return 0.0;
        }

        double readinessPercent = switch (family) {
            case DIGITAL_PRODUCT -> weightedAverage(readinessScores,
                    "Project development and scaling", 0.40,
                    "Coding languages", 0.22,
                    "Testing", 0.12,
                    "Analytical skills", 0.14,
                    "Communication", 0.12
            );
            case ANALYTICS_FINANCE -> weightedAverage(readinessScores,
                    "Analytical skills", 0.42,
                    "Communication", 0.18,
                    "Management skills", 0.20,
                    "Project development and scaling", 0.12,
                    "Coding languages", 0.08
            );
            case GOVERNANCE_PROGRAM -> weightedAverage(readinessScores,
                    "Management skills", 0.36,
                    "Communication", 0.24,
                    "Analytical skills", 0.20,
                    "Project development and scaling", 0.12,
                    "Coding languages", 0.08
            );
            case RESEARCH_POLICY -> weightedAverage(readinessScores,
                    "Analytical skills", 0.35,
                    "Communication", 0.24,
                    "Management skills", 0.20,
                    "Project development and scaling", 0.12,
                    "Coding languages", 0.09
            );
            case DELIVERY_OPERATIONS -> weightedAverage(readinessScores,
                    "Project development and scaling", 0.30,
                    "Management skills", 0.25,
                    "Communication", 0.18,
                    "Testing", 0.12,
                    "Analytical skills", 0.10,
                    "Coding languages", 0.05
            );
            case GENERAL_PM -> weightedAverage(readinessScores,
                    "Management skills", 0.28,
                    "Analytical skills", 0.22,
                    "Communication", 0.22,
                    "Project development and scaling", 0.18,
                    "Coding languages", 0.10
            );
        };

        return (readinessPercent / 100.0) * 20.0;
    }

    private double scoreCgpaFit(Double studentCgpa, Double internshipMinCgpa) {
        if (studentCgpa == null) {
            return 0.0;
        }
        if (internshipMinCgpa == null) {
            return Math.min(10.0, Math.max(4.0, studentCgpa));
        }

        double diff = studentCgpa - internshipMinCgpa;
        if (diff >= 1.0) {
            return 10.0;
        }
        if (diff >= 0.5) {
            return 8.0;
        }
        return 6.0;
    }

    private double scoreTrustAndSource(Internship internship) {
        double score = 0.0;
        if (internship.isGovernmentApproved()) {
            score += 6.0;
        }
        String sourceName = normalize(internship.getSourceName());
        if (sourceName.contains("verified") || sourceName.contains("tulip")) {
            score += 4.0;
        }
        return Math.min(10.0, score);
    }

    private double scoreDeadlineFreshness(LocalDate deadline) {
        if (deadline == null) {
            return 2.5;
        }

        long days = ChronoUnit.DAYS.between(LocalDate.now(), deadline);
        if (days <= 30) {
            return 5.0;
        }
        if (days <= 60) {
            return 4.0;
        }
        if (days <= 120) {
            return 3.0;
        }
        return 2.0;
    }

    private double scoreManagementSupport(StudentRecommendationContext context, RoleFamily family) {
        int management = context.readinessScores().getOrDefault("Management skills", 0);
        int communication = context.readinessScores().getOrDefault("Communication", 0);
        int analytics = context.readinessScores().getOrDefault("Analytical skills", 0);
        int development = context.readinessScores().getOrDefault("Project development and scaling", 0);

        double supportPercent = switch (family) {
            case GOVERNANCE_PROGRAM -> management * 0.5 + communication * 0.3 + analytics * 0.2;
            case ANALYTICS_FINANCE, RESEARCH_POLICY -> analytics * 0.45 + communication * 0.25 + management * 0.30;
            case DIGITAL_PRODUCT -> development * 0.35 + management * 0.35 + communication * 0.15 + analytics * 0.15;
            case DELIVERY_OPERATIONS -> management * 0.40 + development * 0.30 + communication * 0.20 + analytics * 0.10;
            case GENERAL_PM -> management * 0.40 + analytics * 0.25 + communication * 0.20 + development * 0.15;
        };

        return (supportPercent / 100.0) * 10.0;
    }

    private RoleFamily inferRoleFamily(Set<String> internshipSignals, Internship internship) {
        Set<String> financeSignals = careerSignalService.canonicalizeSkills(List.of(
                "Municipal Finance", "Finance", "Financial Analysis", "Excel", "Budgeting", "SQL", "Data Analysis"
        ));
        Set<String> digitalSignals = careerSignalService.canonicalizeSkills(List.of(
                "Web Development", "Dashboard Development", "Mobile App Development", "React", "Spring Boot",
                "Flutter", "API Integration", "UI/UX", "Digital Transformation", "E-Governance"
        ));
        Set<String> researchSignals = careerSignalService.canonicalizeSkills(List.of(
                "Research", "Policy Analysis", "Urban Planning", "GIS", "Market Research", "Business Analysis"
        ));
        Set<String> governanceSignals = careerSignalService.canonicalizeSkills(List.of(
                "Program Management", "Stakeholder Coordination", "Capacity Building",
                "Community Development", "Livelihood Development", "Public Administration", "Communication"
        ));
        Set<String> operationsSignals = careerSignalService.canonicalizeSkills(List.of(
                "Project Management", "Monitoring", "Reporting", "Execution", "Delivery", "Testing"
        ));

        String internshipText = normalize(internship.getTitle()) + " " + normalize(internship.getDescription());
        if (careerSignalService.countOverlap(internshipSignals, financeSignals) >= 2 || internshipText.contains("finance")) {
            return RoleFamily.ANALYTICS_FINANCE;
        }
        if (careerSignalService.countOverlap(internshipSignals, digitalSignals) >= 2
                || internshipText.contains("software")
                || internshipText.contains("product")
                || internshipText.contains("dashboard")) {
            return RoleFamily.DIGITAL_PRODUCT;
        }
        if (careerSignalService.countOverlap(internshipSignals, researchSignals) >= 2
                || internshipText.contains("research")
                || internshipText.contains("planning")
                || internshipText.contains("policy")) {
            return RoleFamily.RESEARCH_POLICY;
        }
        if (careerSignalService.countOverlap(internshipSignals, governanceSignals) >= 2
                || internshipText.contains("governance")
                || internshipText.contains("community")
                || internshipText.contains("municipal")) {
            return RoleFamily.GOVERNANCE_PROGRAM;
        }
        if (careerSignalService.countOverlap(internshipSignals, operationsSignals) >= 2
                || internshipText.contains("operations")
                || internshipText.contains("coordination")) {
            return RoleFamily.DELIVERY_OPERATIONS;
        }
        return RoleFamily.GENERAL_PM;
    }

    private Map<String, Integer> parseReadinessBreakdown(String raw) {
        Map<String, Integer> scores = new LinkedHashMap<>();
        if (raw == null || raw.isBlank()) {
            return scores;
        }

        Arrays.stream(raw.split("\\|"))
                .map(String::trim)
                .filter(entry -> !entry.isBlank() && entry.contains(":"))
                .forEach(entry -> {
                    String[] parts = entry.split(":", 2);
                    try {
                        scores.put(parts[0], Integer.parseInt(parts[1]));
                    } catch (NumberFormatException ignored) {
                    }
                });
        return scores;
    }

    private double weightedAverage(Map<String, Integer> scores, Object... args) {
        double total = 0.0;
        for (int i = 0; i < args.length; i += 2) {
            String label = (String) args[i];
            double weight = (double) args[i + 1];
            total += scores.getOrDefault(label, 0) * weight;
        }
        return total;
    }

    private boolean isExpired(LocalDate deadline) {
        return deadline != null && deadline.isBefore(LocalDate.now());
    }

    private boolean meetsCgpaRequirement(Double studentCgpa, Double internshipMinCgpa) {
        if (internshipMinCgpa == null) {
            return true;
        }
        return studentCgpa != null && studentCgpa >= internshipMinCgpa;
    }

    private Set<String> safeSkills(List<Skill> skills) {
        if (skills == null) {
            return Collections.emptySet();
        }

        return skills.stream()
                .map(Skill::getName)
                .filter(Objects::nonNull)
                .map(careerSignalService::canonicalizeSkillName)
                .filter(value -> !value.isBlank())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private String normalize(String value) {
        return careerSignalService.normalizeForSearch(value);
    }

    private int countKeywordMatches(String studentText, String internshipText) {
        if (studentText.isBlank() || internshipText.isBlank()) {
            return 0;
        }

        Set<String> keywords = Arrays.stream(studentText.split("[^a-z0-9]+"))
                .filter(token -> token.length() > 2)
                .filter(token -> !Set.of("internship", "internships", "role", "roles", "work", "with").contains(token))
                .collect(Collectors.toSet());

        int matches = 0;
        for (String keyword : keywords) {
            if (internshipText.contains(keyword)) {
                matches++;
            }
        }
        return matches;
    }

    private String buildSkillGapAdvice(List<String> missingSkills, RoleFamily family) {
        if (missingSkills == null || missingSkills.isEmpty()) {
            return "You already cover most of the expected skills. Strengthen your application with a project, case study, or quantified impact note before applying.";
        }

        return "To improve your fit for " + family.label.toLowerCase(Locale.ENGLISH)
                + " roles, build evidence for: " + String.join(", ", missingSkills)
                + ". A small portfolio piece or case study on these areas will raise your score.";
    }

    private String fallbackText(String value, String fallback) {
        String normalized = normalize(value);
        return normalized.isBlank() ? fallback : value;
    }

    private record StudentRecommendationContext(
            Set<String> explicitSkills,
            Set<String> resumeSkills,
            Set<String> profileSignals,
            Map<String, Integer> readinessScores,
            Double cgpa,
            Integer overallReadiness,
            String interestsText
    ) {
    }

    private enum RoleFamily {
        DIGITAL_PRODUCT("digital product"),
        ANALYTICS_FINANCE("analytics and finance"),
        GOVERNANCE_PROGRAM("governance and program management"),
        RESEARCH_POLICY("research and policy"),
        DELIVERY_OPERATIONS("delivery and operations"),
        GENERAL_PM("general PM-support");

        private final String label;

        RoleFamily(String label) {
            this.label = label;
        }
    }
}

package com.omkar.internship.service;

import com.omkar.internship.dto.RecommendationResponse;
import com.omkar.internship.entity.*;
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

    private List<Internship> cachedInternships = null;
    private long lastCacheTime = 0;
    private static final long CACHE_DURATION_MS = 600_000; // 10 minutes

    @Transactional(readOnly = true)
    public List<RecommendationResponse> recommendInternships(StudentProfile student) {
        List<Internship> internships = getInternshipsWithCache();
        
        // Use parallelStream() for massive performance boost on 4,500 records
        return internships.parallelStream()
                .map(internship -> buildRecommendation(student, internship))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingDouble(RecommendationResponse::getScore).reversed())
                .collect(Collectors.toList());
    }

    private synchronized List<Internship> getInternshipsWithCache() {
        long now = System.currentTimeMillis();
        if (cachedInternships == null || (now - lastCacheTime) > CACHE_DURATION_MS) {
            List<Internship> all = internshipRepository.findAll();
            // Eagerly initialize required fields for all roles
            all.forEach(i -> {
                Hibernate.initialize(i.getEligibleBranches());
                Hibernate.initialize(i.getRequiredSkills());
            });
            cachedInternships = all;
            lastCacheTime = now;
        }
        return cachedInternships;
    }

    private RecommendationResponse buildRecommendation(StudentProfile student, Internship internship) {
        if (isExpired(internship.getDeadline())) {
            return null;
        }

        if (!meetsCgpaRequirement(student.getCgpa(), internship.getMinCgpa())) {
            return null;
        }

        // ── Optimized Semantic Skill Matching ──────────────────────────────
        Set<String> studentSkillNames = safeSkills(student.getSkills());
        Set<String> requiredSkillNames = safeSkills(internship.getRequiredSkills());
        
        // Define common skill aliases for fuzzy matching
        Map<String, String> skillAliases = new HashMap<>();
        skillAliases.put("react", "react.js");
        skillAliases.put("reactjs", "react.js");
        skillAliases.put("node", "node.js");
        skillAliases.put("nodejs", "node.js");
        skillAliases.put("js", "javascript");
        skillAliases.put("mongo", "mongodb");
        skillAliases.put("spring", "spring boot");
        skillAliases.put("springboot", "spring boot");
        skillAliases.put("py", "python");

        // Resolve student skills with aliases
        Set<String> resolvedStudentSkills = studentSkillNames.stream()
                .map(s -> skillAliases.getOrDefault(s, s))
                .collect(Collectors.toSet());

        List<String> matchedSkills = requiredSkillNames.stream()
                .filter(req -> {
                    String resolvedReq = skillAliases.getOrDefault(req, req);
                    return resolvedStudentSkills.contains(resolvedReq) || studentSkillNames.contains(req);
                })
                .sorted()
                .toList();
        List<String> missingSkills = requiredSkillNames.stream()
                .filter(req -> !matchedSkills.contains(req))
                .sorted()
                .limit(5)
                .toList();

        double score = 0.0;
        List<String> reasons = new ArrayList<>();
        List<String> scoreBreakdown = new ArrayList<>();
        int skillMatchPercent = requiredSkillNames.isEmpty()
                ? 100
                : (int) Math.round((matchedSkills.size() * 100.0) / requiredSkillNames.size());

        if (!requiredSkillNames.isEmpty()) {
            double skillRatio = (double) matchedSkills.size() / requiredSkillNames.size();
            double skillScore = skillRatio * 55.0; // Increased weight for skills
            score += skillScore;
            scoreBreakdown.add("Skills: " + Math.round(skillScore) + "/55 from " + matchedSkills.size()
                    + " of " + requiredSkillNames.size() + " required skills");

            if (!matchedSkills.isEmpty()) {
                reasons.add("Matches your expertise in " + String.join(", ", matchedSkills));
            }
        }

        // ── Interest & Domain Alignment (25% Weight) ───────────────────────
        String studentText = normalize(student.getInterests());
        String internshipText = normalize(internship.getTitle()) + " "
                + normalize(internship.getDescription()) + " "
                + normalize(internship.getOrganizationName());

        int keywordMatches = countKeywordMatches(studentText, internshipText);
        if (keywordMatches > 0) {
            double keywordScore = Math.min(keywordMatches * 8.0, 25.0);
            score += keywordScore;
            scoreBreakdown.add("Interests: " + Math.round(keywordScore) + "/25 from profile keywords");
            reasons.add("Interest keywords align with the domain architecture");
        }

        // ── Institutional Trust & Metadata (Bonus) ──────────────────────────
        if (internship.isGovernmentApproved()) {
            score += 15.0;
            scoreBreakdown.add("Trust: 15 bonus points for verified approval");
            reasons.add("Verified Government-Approved Role (" + fallbackText(internship.getApprovalAuthority(), "Verified") + ")");
        }

        // ── Academic Threshold (10% Weight) ────────────────────────────────
        double cgpaScore = scoreCgpa(student.getCgpa());
        if (cgpaScore > 0) {
            score += cgpaScore;
            scoreBreakdown.add("Academics: " + Math.round(cgpaScore) + "/15 from CGPA");
            reasons.add("Strong Academic Standing (CGPA: " + student.getCgpa() + ")");
        }

        int readinessBoost = calculatePmReadinessBoost(student, internship);
        if (readinessBoost > 0) {
            score += readinessBoost;
            scoreBreakdown.add("PM readiness: +" + readinessBoost + " from assessment/profile signals");
            reasons.add("PM readiness signals support this role");
        }

        // ── Final Match Level Optimization ────────────────────────────────
        score = Math.min(score, 100.0);
        String matchLevel = score >= 90 ? "💎 DIAMOND" : score >= 75 ? "🥇 GOLD" : score >= 50 ? "🥈 SILVER" : "🥉 BRONZE";
        
        if (score > 0) {
            reasons.add(0, "Match Fidelity: " + matchLevel);
        }

        if (score <= 5.0) return null; // Filter out irrelevant roles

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
                buildSkillGapAdvice(missingSkills),
                skillMatchPercent,
                readinessBoost,
                internship.isGovernmentApproved(),
                internship.getApprovalAuthority(),
                internship.getSourceName(),
                internship.getSourceUrl(),
                internship.getDeadline(),
                internship.getMode(),
                internship.getMinCgpa()
        );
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
                .map(this::normalize)
                .filter(value -> !value.isBlank())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ENGLISH);
    }

    private int countKeywordMatches(String studentText, String internshipText) {
        if (studentText.isBlank() || internshipText.isBlank()) {
            return 0;
        }

        Set<String> keywords = Arrays.stream(studentText.split("[^a-z0-9]+"))
                .filter(token -> token.length() > 2)
                .collect(Collectors.toSet());

        int matches = 0;
        for (String keyword : keywords) {
            if (internshipText.contains(keyword)) {
                matches++;
            }
        }

        return matches;
    }

    private boolean containsLocationPreference(String interests, String location) {
        String normalizedInterests = normalize(interests);
        String normalizedLocation = normalize(location);
        return !normalizedLocation.isBlank() && normalizedInterests.contains(normalizedLocation);
    }

    private double scoreModeAlignment(String interests, String mode, List<String> reasons) {
        String normalizedInterests = normalize(interests);
        String normalizedMode = normalize(mode);

        if (normalizedInterests.isBlank() || normalizedMode.isBlank()) {
            return 0.0;
        }

        if (normalizedMode.contains("remote") && normalizedInterests.contains("remote")) {
            reasons.add("Remote work preference aligns with the role format");
            return 6.0;
        }

        if (normalizedMode.contains("hybrid") && (normalizedInterests.contains("hybrid") || normalizedInterests.contains("flexible"))) {
            reasons.add("Hybrid work mode fits the preferences listed in the profile");
            return 4.0;
        }

        return 0.0;
    }

    private double scoreDeadline(LocalDate deadline, List<String> reasons) {
        long daysRemaining = ChronoUnit.DAYS.between(LocalDate.now(), deadline);

        if (daysRemaining <= 14) {
            reasons.add("Application deadline is approaching soon");
            return 8.0;
        }

        if (daysRemaining <= 30) {
            reasons.add("Application window is currently active");
            return 5.0;
        }

        return 2.0;
    }

    private double scoreCgpa(Double cgpa) {
        if (cgpa == null) {
            return 0.0;
        }

        if (cgpa >= 9.0) {
            return 15.0;
        }
        if (cgpa >= 8.0) {
            return 12.0;
        }
        if (cgpa >= 7.0) {
            return 8.0;
        }
        if (cgpa >= 6.0) {
            return 4.0;
        }
        return 0.0;
    }

    private int calculatePmReadinessBoost(StudentProfile student, Internship internship) {
        String text = normalize(internship.getTitle()) + " " + normalize(internship.getDescription());
        boolean pmRole = text.contains("product") || text.contains("business analyst") || text.contains("strategy");
        Integer readiness = student.getPmReadinessScore();
        if (!pmRole || readiness == null) {
            return 0;
        }
        if (readiness >= 85) {
            return 8;
        }
        if (readiness >= 70) {
            return 5;
        }
        if (readiness >= 55) {
            return 3;
        }
        return 0;
    }

    private String buildSkillGapAdvice(List<String> missingSkills) {
        if (missingSkills == null || missingSkills.isEmpty()) {
            return "You already cover the required skills. Strengthen your portfolio with a short case study before applying.";
        }
        return "Improve your fit by learning or proving: " + String.join(", ", missingSkills)
                + ". Add one small project or certification for these skills to raise your match score.";
    }

    private String fallbackText(String value, String fallback) {
        String normalized = normalize(value);
        return normalized.isBlank() ? fallback : value;
    }
}

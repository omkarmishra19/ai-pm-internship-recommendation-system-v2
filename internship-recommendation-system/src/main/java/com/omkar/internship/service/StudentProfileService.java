package com.omkar.internship.service;

import com.omkar.internship.dto.StudentProfileRequest;
import com.omkar.internship.dto.StudentProfileResponse;
import com.omkar.internship.entity.StudentProfile;
import com.omkar.internship.entity.User;
import com.omkar.internship.repository.StudentProfileRepository;
import com.omkar.internship.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class StudentProfileService {

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SkillResolverService skillResolverService;

    private static final String UPLOAD_DIR = "uploads/resumes/";
    private static final Map<String, String> SKILL_ALIASES = buildSkillAliases();
    private static final Set<String> ANALYTICS_SIGNALS = new LinkedHashSet<>(Arrays.asList(
            "SQL", "Excel", "Data Analysis", "Google Analytics", "Power BI", "Tableau",
            "Python", "R", "Metrics", "KPI", "OKR", "Statistics", "Dashboard"
    ));
    private static final Set<String> COMMUNICATION_SIGNALS = new LinkedHashSet<>(Arrays.asList(
            "Communication", "Presentation", "Documentation", "Storytelling", "Leadership",
            "Collaboration", "Cross Functional", "Teamwork", "English", "Writing", "Public Speaking"
    ));
    private static final Set<String> MANAGEMENT_SIGNALS = new LinkedHashSet<>(Arrays.asList(
            "Management", "Leadership", "Team Management", "Project Management", "Planning",
            "Decision Making", "Problem Solving", "Time Management", "Ownership", "Coordination"
    ));
    private static final Set<String> CODING_LANGUAGE_SIGNALS = new LinkedHashSet<>(Arrays.asList(
            "Java", "Python", "C", "C++", "C#", "JavaScript", "TypeScript", "Kotlin", "Swift",
            "Go", "Rust", "PHP", "Ruby", "Dart", "R", "Scala"
    ));
    private static final Set<String> DEVELOPMENT_SIGNALS = new LinkedHashSet<>(Arrays.asList(
            "Spring Boot", "React", "React.js", "Express.js", "Node.js", "MongoDB", "MySQL",
            "PostgreSQL", "Flutter", "Django", "REST API", "HTML", "CSS", "Tailwind CSS",
            "Next.js", "Angular", "Vue.js", "Firebase", "Redis", "MERN", "Full Stack",
            "Backend", "Frontend", "Microservices", "System Design", "Scalability"
    ));
    private static final Set<String> DEVOPS_SIGNALS = new LinkedHashSet<>(Arrays.asList(
            "DevOps", "Git", "GitHub", "Docker", "Kubernetes", "AWS", "Azure", "GCP", "Cloud",
            "CI/CD", "Jenkins", "Linux", "Nginx", "Terraform"
    ));
    private static final Set<String> TECHNICAL_SIGNALS = new LinkedHashSet<>(Arrays.asList(
            "AI", "Machine Learning"
    ));
    private static final Set<String> TESTING_SIGNALS = new LinkedHashSet<>(Arrays.asList(
            "Testing", "Unit Testing", "Integration Testing", "Manual Testing", "Automation Testing",
            "JUnit", "Mockito", "Selenium", "Postman", "QA", "Debugging", "Test Cases"
    ));

    @Transactional
    public StudentProfileResponse createProfile(StudentProfileRequest request, MultipartFile resume) {
        User user = userRepository.findByEmail(request.getUserEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        StudentProfile profile = new StudentProfile();
        profile.setCgpa(request.getCgpa());
        profile.setInterests(request.getInterests());
        profile.setName(request.getName());
        profile.setUniversityName(request.getUniversityName());
        profile.setUser(user);
        profile.setSkills(skillResolverService.resolveSkills(request.getSkillNames()));
        applyCareerInsights(profile, request, null);
        
        List<StudentProfile> existingProfiles = studentProfileRepository.findAllByUserEmail(request.getUserEmail());
        profile.setProfileIndex(existingProfiles.size() + 1);

        if (resume != null && !resume.isEmpty()) {
            String fileName = user.getId() + "_" + resume.getOriginalFilename();
            Path filePath = Paths.get(UPLOAD_DIR + fileName);
            try {
                Files.createDirectories(filePath.getParent());
                Files.copy(resume.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
                profile.setResumeFilePath(filePath.toString());
                applyCareerInsights(profile, request, resume);
            } catch (IOException e) {
                throw new RuntimeException("Failed to save resume file", e);
            }
        }

        StudentProfile savedProfile = studentProfileRepository.save(profile);
        return StudentProfileResponse.from(savedProfile);
    }

    @Transactional
    public StudentProfileResponse updateProfile(Long id, String email, StudentProfileRequest request, MultipartFile resume) {
        StudentProfile profile = studentProfileRepository.findByIdWithSkills(id)
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        if (!profile.getUser().getEmail().equals(email)) {
            throw new RuntimeException("Access denied: You can only edit your own profile");
        }

        profile.setCgpa(request.getCgpa());
        profile.setInterests(request.getInterests());
        profile.setName(request.getName());
        profile.setUniversityName(request.getUniversityName());
        profile.setSkills(skillResolverService.resolveSkills(request.getSkillNames()));
        applyCareerInsights(profile, request, null);

        if (resume != null && !resume.isEmpty()) {
            String fileName = profile.getUser().getId() + "_" + resume.getOriginalFilename();
            Path filePath = Paths.get(UPLOAD_DIR + fileName);
            try {
                Files.createDirectories(filePath.getParent());
                Files.copy(resume.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
                profile.setResumeFilePath(filePath.toString());
                applyCareerInsights(profile, request, resume);
            } catch (IOException e) {
                throw new RuntimeException("Failed to save resume file", e);
            }
        }

        StudentProfile savedProfile = studentProfileRepository.save(profile);
        return StudentProfileResponse.from(savedProfile);
    }

    @Transactional
    public void deleteProfile(Long id, String email) {
        StudentProfile profile = studentProfileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        if (!profile.getUser().getEmail().equals(email)) {
            throw new RuntimeException("Access denied: You can only delete your own profile");
        }

        studentProfileRepository.delete(profile);
        studentProfileRepository.flush();
        
        // Re-index remaining profiles
        getValidUserProfiles(email);
    }

    @Transactional(readOnly = true)
    public StudentProfileResponse getProfile(Long id) {
        StudentProfile profile = getProfileEntity(id);
        return StudentProfileResponse.from(profile);
    }

    @Transactional
    public StudentProfileResponse getCurrentProfile(String email) {
        List<StudentProfile> profiles = getValidUserProfiles(email);
        if (profiles.isEmpty()) {
            throw new RuntimeException("Profile not found");
        }
        return StudentProfileResponse.from(profiles.get(profiles.size() - 1));
    }

    @Transactional(readOnly = true)
    public StudentProfile getProfileEntity(Long id) {
        return studentProfileRepository.findByIdWithSkills(id)
                .orElseThrow(() -> new RuntimeException("Profile not found"));
    }

    @Transactional
    public StudentProfile getProfileEntityByEmail(String email) {
        List<StudentProfile> profiles = getValidUserProfiles(email);
        if (profiles.isEmpty()) {
            throw new RuntimeException("Profile not found");
        }
        return profiles.get(profiles.size() - 1);
    }

    @Transactional
    public StudentProfileResponse getProfileByIndex(String email, Integer index) {
        getValidUserProfiles(email); // Ensure indices are populated first
        StudentProfile profile = studentProfileRepository.findByUserEmailAndProfileIndex(email, index)
                .orElseThrow(() -> new RuntimeException("Profile index " + index + " not found for user"));
        return StudentProfileResponse.from(profile);
    }
    
    @Transactional
    public List<StudentProfileResponse> getMyProfiles(String email) {
        return getValidUserProfiles(email).stream().map(StudentProfileResponse::from).toList();
    }

    private List<StudentProfile> getValidUserProfiles(String email) {
        List<StudentProfile> profiles = studentProfileRepository.findAllByUserEmail(email);
        boolean changed = false;
        for (int i = 0; i < profiles.size(); i++) {
            if (profiles.get(i).getProfileIndex() == null) {
                profiles.get(i).setProfileIndex(i + 1);
                changed = true;
            }
        }
        if (changed) {
            studentProfileRepository.saveAll(profiles);
        }
        return profiles;
    }

    @Transactional(readOnly = true)
    public List<StudentProfileResponse> getAllProfiles() {
        return studentProfileRepository.findAll().stream().map(StudentProfileResponse::from).toList();
    }

    private void applyCareerInsights(StudentProfile profile, StudentProfileRequest request, MultipartFile resume) {
        Set<String> extractedSkills = new LinkedHashSet<>();
        if (request.getSkillNames() != null) {
            request.getSkillNames().stream()
                    .filter(Objects::nonNull)
                    .map(this::normalizeSkillName)
                    .filter(value -> !value.isBlank())
                    .forEach(extractedSkills::add);
        }

        if (resume != null && !resume.isEmpty()) {
            extractedSkills.addAll(extractSkillsFromResume(resume));
        }

        profile.setExtractedResumeSkills(String.join(", ", extractedSkills));
        ReadinessAssessment assessment = assessReadiness(request, extractedSkills);
        profile.setPmReadinessScore(assessment.overallScore());
        profile.setPmReadinessSummary(buildPmReadinessSummary(assessment.overallScore(), extractedSkills));
        profile.setPmReadinessBreakdown(assessment.breakdown());
    }

    private Set<String> extractSkillsFromResume(MultipartFile resume) {
        String fileName = resume.getOriginalFilename() == null ? "" : resume.getOriginalFilename();
        String content = fileName;
        try {
            byte[] bytes = resume.getBytes();
            int limit = Math.min(bytes.length, 80_000);
            content += " " + new String(bytes, 0, limit);
        } catch (IOException ignored) {
            content = fileName;
        }

        String normalized = normalizeForSearch(content);
        return allKnownSkills().stream()
                .filter(skill -> containsSkill(normalized, skill))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private ReadinessAssessment assessReadiness(StudentProfileRequest request, Set<String> skills) {
        Set<String> profileSignals = detectSignals(skills, request.getInterests());
        int coding = categoryScore(profileSignals, CODING_LANGUAGE_SIGNALS, 5);
        int communication = categoryScore(profileSignals, COMMUNICATION_SIGNALS, 5);
        int analytics = categoryScore(profileSignals, ANALYTICS_SIGNALS, 5);
        int development = categoryScore(profileSignals, mergeSets(DEVELOPMENT_SIGNALS, DEVOPS_SIGNALS, TECHNICAL_SIGNALS), 8);
        int testing = categoryScore(profileSignals, TESTING_SIGNALS, 4);
        int management = categoryScore(profileSignals, MANAGEMENT_SIGNALS, 5);
        int cgpa = scoreCgpaForReadiness(request.getCgpa());

        int overall = Math.min(100, Math.max(0, (int) Math.round(
                coding * 0.16
                        + communication * 0.15
                        + analytics * 0.16
                        + development * 0.20
                        + testing * 0.10
                        + management * 0.11
                        + cgpa * 0.12
        )));

        String breakdown = String.join("|",
                "Coding languages:" + coding,
                "Communication:" + communication,
                "Analytical skills:" + analytics,
                "Project development and scaling:" + development,
                "Testing:" + testing,
                "Management skills:" + management,
                "CGPA:" + cgpa
        );
        return new ReadinessAssessment(overall, breakdown);
    }

    private String buildPmReadinessSummary(int score, Set<String> skills) {
        Set<String> readinessSignals = skills.stream()
                .filter(skill -> containsAnySkill(CODING_LANGUAGE_SIGNALS, skill)
                        || containsAnySkill(DEVELOPMENT_SIGNALS, skill)
                        || containsAnySkill(DEVOPS_SIGNALS, skill)
                        || containsAnySkill(TECHNICAL_SIGNALS, skill)
                        || containsAnySkill(ANALYTICS_SIGNALS, skill)
                        || containsAnySkill(COMMUNICATION_SIGNALS, skill)
                        || containsAnySkill(TESTING_SIGNALS, skill)
                        || containsAnySkill(MANAGEMENT_SIGNALS, skill))
                .collect(Collectors.toCollection(LinkedHashSet::new));

        String level = score >= 85 ? "Industry-ready profile"
                : score >= 70 ? "Strong readiness profile"
                : score >= 55 ? "Developing readiness profile"
                : "Early readiness profile";
        String signalSummary = readinessSignals.isEmpty()
                ? "No category evidence detected yet"
                : "Detected evidence: " + readinessSignals.stream().limit(10).collect(Collectors.joining(", "));
        String nextStep = score < 70
                ? " Improve the lower sections: coding, communication, analytics, project development/scaling, testing, management skills, and CGPA."
                : " Keep strengthening real project outcomes, testing, deployment, communication, and analytics.";
        return level + ". " + signalSummary + ". " + nextStep;
    }

    private String safeText(String value) {
        return value == null ? "" : value;
    }

    private Set<String> allKnownSkills() {
        Set<String> skills = new LinkedHashSet<>();
        skills.addAll(ANALYTICS_SIGNALS);
        skills.addAll(COMMUNICATION_SIGNALS);
        skills.addAll(MANAGEMENT_SIGNALS);
        skills.addAll(CODING_LANGUAGE_SIGNALS);
        skills.addAll(DEVELOPMENT_SIGNALS);
        skills.addAll(DEVOPS_SIGNALS);
        skills.addAll(TECHNICAL_SIGNALS);
        skills.addAll(TESTING_SIGNALS);
        return skills;
    }

    private Set<String> detectSignals(Set<String> skills, String interests) {
        Set<String> detected = new LinkedHashSet<>(skills);
        String searchable = normalizeForSearch(String.join(" ", skills) + " " + safeText(interests));
        allKnownSkills().stream()
                .filter(skill -> containsSkill(searchable, skill))
                .forEach(detected::add);
        return detected;
    }

    private boolean containsSkill(String searchableText, String skill) {
        String normalizedSkill = normalizeForSearch(skill);
        return searchableText.matches(".*\\b" + java.util.regex.Pattern.quote(normalizedSkill) + "\\b.*");
    }

    private boolean containsAnySkill(Set<String> skillSet, String value) {
        String normalized = normalizeForSearch(value);
        return skillSet.stream().anyMatch(skill -> normalizeForSearch(skill).equals(normalized));
    }

    private int countOverlap(Set<String> detected, Set<String> target) {
        int count = 0;
        for (String value : detected) {
            if (containsAnySkill(target, value)) {
                count++;
            }
        }
        return count;
    }

    private int categoryScore(Set<String> detected, Set<String> target, int strongCount) {
        int matches = countOverlap(detected, target);
        if (matches == 0) {
            return 20;
        }
        return Math.min(100, 35 + (int) Math.round((matches * 65.0) / strongCount));
    }

    @SafeVarargs
    private Set<String> mergeSets(Set<String>... groups) {
        Set<String> merged = new LinkedHashSet<>();
        for (Set<String> group : groups) {
            merged.addAll(group);
        }
        return merged;
    }

    private int clampScore(Integer value, int fallback) {
        int score = value == null ? fallback : value;
        return Math.min(100, Math.max(0, score));
    }

    private Integer firstNonNull(Integer primary, Integer fallback) {
        return primary != null ? primary : fallback;
    }

    private int scoreCgpaForReadiness(Double cgpa) {
        if (cgpa == null) return 50;
        if (cgpa >= 9.0) return 95;
        if (cgpa >= 8.0) return 85;
        if (cgpa >= 7.0) return 72;
        if (cgpa >= 6.0) return 60;
        return 45;
    }

    private record ReadinessAssessment(int overallScore, String breakdown) {}

    private String normalizeSkillName(String value) {
        String compact = normalizeForSearch(value);
        String alias = SKILL_ALIASES.get(compact);
        if (alias != null) {
            return alias;
        }
        return Arrays.stream(compact.split("\\s+"))
                .filter(token -> !token.isBlank())
                .map(token -> token.length() <= 3 ? token.toUpperCase(Locale.ENGLISH)
                        : token.substring(0, 1).toUpperCase(Locale.ENGLISH) + token.substring(1))
                .collect(Collectors.joining(" "));
    }

    private String normalizeForSearch(String value) {
        return safeText(value)
                .toLowerCase(Locale.ENGLISH)
                .replace("+", " plus ")
                .replaceAll("[^a-z0-9#./]+", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private static Map<String, String> buildSkillAliases() {
        Map<String, String> aliases = new LinkedHashMap<>();
        aliases.put("springboot", "Spring Boot");
        aliases.put("spring", "Spring Boot");
        aliases.put("reactjs", "React");
        aliases.put("react.js", "React");
        aliases.put("expressjs", "Express.js");
        aliases.put("express.js", "Express.js");
        aliases.put("nodejs", "Node.js");
        aliases.put("node.js", "Node.js");
        aliases.put("js", "JavaScript");
        aliases.put("ts", "TypeScript");
        aliases.put("javascript", "JavaScript");
        aliases.put("typescript", "TypeScript");
        aliases.put("mysql", "MySQL");
        aliases.put("postgres", "PostgreSQL");
        aliases.put("postgresql", "PostgreSQL");
        aliases.put("mongodb", "MongoDB");
        aliases.put("mongo", "MongoDB");
        aliases.put("mern", "MERN");
        aliases.put("fullstack", "Full Stack");
        aliases.put("full stack", "Full Stack");
        aliases.put("backend", "Backend");
        aliases.put("frontend", "Frontend");
        aliases.put("system design", "System Design");
        aliases.put("scaling", "Scalability");
        aliases.put("scalability", "Scalability");
        aliases.put("sql", "SQL");
        aliases.put("c", "C");
        aliases.put("c plus plus", "C++");
        aliases.put("cpp", "C++");
        aliases.put("c++", "C++");
        aliases.put("c sharp", "C#");
        aliases.put("c#", "C#");
        aliases.put("ai", "AI");
        aliases.put("ml", "Machine Learning");
        aliases.put("django", "Django");
        aliases.put("djnago", "Django");
        aliases.put("flutter", "Flutter");
        aliases.put("devops", "DevOps");
        aliases.put("ci cd", "CI/CD");
        aliases.put("ci/cd", "CI/CD");
        aliases.put("cicd", "CI/CD");
        aliases.put("aws", "AWS");
        aliases.put("gcp", "GCP");
        aliases.put("qa", "QA");
        aliases.put("unit testing", "Unit Testing");
        aliases.put("integration testing", "Integration Testing");
        aliases.put("manual testing", "Manual Testing");
        aliases.put("automation testing", "Automation Testing");
        aliases.put("test cases", "Test Cases");
        aliases.put("debugging", "Debugging");
        aliases.put("pm", "Product Management");
        aliases.put("product thinking", "Product Management");
        aliases.put("roadmap", "Product Roadmap");
        aliases.put("roadmapping", "Roadmapping");
        aliases.put("ab testing", "A/B Testing");
        aliases.put("a/b testing", "A/B Testing");
        aliases.put("business analyst", "Business Analysis");
        aliases.put("business analysis", "Business Analysis");
        aliases.put("data analysis", "Data Analysis");
        aliases.put("stakeholder", "Stakeholder Management");
        aliases.put("stakeholder management", "Stakeholder Management");
        aliases.put("user research", "User Research");
        aliases.put("market research", "Market Research");
        aliases.put("figma", "Figma");
        aliases.put("jira", "Jira");
        aliases.put("agile", "Agile");
        aliases.put("scrum", "Scrum");
        return aliases;
    }
}

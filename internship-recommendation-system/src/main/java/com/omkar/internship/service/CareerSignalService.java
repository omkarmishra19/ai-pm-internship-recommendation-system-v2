package com.omkar.internship.service;

import com.omkar.internship.entity.Internship;
import com.omkar.internship.entity.Skill;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CareerSignalService {

    private static final Map<String, String> SKILL_ALIASES = buildSkillAliases();

    private static final Set<String> CODING_LANGUAGE_SIGNALS = orderedSet(
            "Java", "Python", "C", "C++", "C#", "JavaScript", "TypeScript", "Kotlin",
            "Swift", "Go", "Rust", "PHP", "Ruby", "Dart", "R", "Scala"
    );
    private static final Set<String> ANALYTICS_SIGNALS = orderedSet(
            "SQL", "Excel", "Data Analysis", "Google Analytics", "Power BI", "Tableau",
            "Python", "R", "Metrics", "KPI", "OKR", "Statistics", "Dashboard",
            "Research", "Business Analysis", "Market Research", "Financial Analysis",
            "Policy Analysis", "Data Visualization"
    );
    private static final Set<String> COMMUNICATION_SIGNALS = orderedSet(
            "Communication", "Presentation", "Documentation", "Storytelling", "Leadership",
            "Collaboration", "Cross Functional", "Teamwork", "English", "Writing",
            "Public Speaking", "Content Writing", "Community Outreach", "Stakeholder Coordination"
    );
    private static final Set<String> MANAGEMENT_SIGNALS = orderedSet(
            "Management", "Leadership", "Team Management", "Project Management", "Program Management",
            "Planning", "Decision Making", "Problem Solving", "Time Management", "Ownership",
            "Coordination", "Stakeholder Management", "Stakeholder Coordination",
            "Capacity Building", "Monitoring", "Reporting", "Execution", "Delivery"
    );
    private static final Set<String> DEVELOPMENT_SIGNALS = orderedSet(
            "Spring Boot", "React", "React.js", "Express.js", "Node.js", "MongoDB", "MySQL",
            "PostgreSQL", "Flutter", "Django", "REST API", "HTML", "CSS", "Tailwind CSS",
            "Next.js", "Angular", "Vue.js", "Firebase", "Redis", "MERN", "Full Stack",
            "Backend", "Frontend", "Microservices", "System Design", "Scalability",
            "Web Development", "Mobile App Development", "Dashboard Development",
            "API Integration", "UI/UX", "Digital Transformation", "Data Visualization"
    );
    private static final Set<String> DEVOPS_SIGNALS = orderedSet(
            "DevOps", "Git", "GitHub", "Docker", "Kubernetes", "AWS", "Azure", "GCP", "Cloud",
            "CI/CD", "Jenkins", "Linux", "Nginx", "Terraform"
    );
    private static final Set<String> TESTING_SIGNALS = orderedSet(
            "Testing", "Unit Testing", "Integration Testing", "Manual Testing", "Automation Testing",
            "JUnit", "Mockito", "Selenium", "Postman", "QA", "Debugging", "Test Cases"
    );
    private static final Set<String> PM_CORE_SIGNALS = orderedSet(
            "Product Management", "Product Roadmap", "Roadmapping", "Jira", "Agile", "Scrum",
            "User Research", "A/B Testing", "Figma", "Program Coordination", "Content Strategy"
    );
    private static final Set<String> GOVT_CIVIC_SIGNALS = orderedSet(
            "Urban Planning", "E-Governance", "Social Work", "Municipal Finance", "GIS",
            "Community Development", "Solid Waste Management", "Water Supply", "Sanitation",
            "AMRUT", "Swachh Bharat", "Policy Analysis", "Public Administration", "Digital India",
            "MIS", "Town Planning", "NULM", "Capacity Building", "E-Procurement",
            "Environmental Science", "Climate Change", "Sustainability", "AutoCAD", "Remote Sensing",
            "Livelihood Development", "Program Management", "Field Research"
    );
    private static final Set<String> TECHNICAL_SIGNALS = orderedSet(
            "AI", "Machine Learning"
    );

    private static final Set<String> ALL_SIGNALS = buildAllSignals();

    public String canonicalizeSkillName(String value) {
        String compact = normalizeForSearch(value);
        String alias = SKILL_ALIASES.get(compact);
        if (alias != null) {
            return alias;
        }

        return Arrays.stream(compact.split("\\s+"))
                .filter(token -> !token.isBlank())
                .map(token -> token.length() <= 3
                        ? token.toUpperCase(Locale.ENGLISH)
                        : token.substring(0, 1).toUpperCase(Locale.ENGLISH) + token.substring(1))
                .collect(Collectors.joining(" "));
    }

    public Set<String> canonicalizeSkills(Collection<String> values) {
        Set<String> normalized = new LinkedHashSet<>();
        if (values == null) {
            return normalized;
        }

        values.stream()
                .filter(Objects::nonNull)
                .map(this::canonicalizeSkillName)
                .filter(value -> !value.isBlank())
                .forEach(normalized::add);
        return normalized;
    }

    public Set<String> parseStoredSkills(String raw) {
        if (raw == null || raw.isBlank()) {
            return new LinkedHashSet<>();
        }
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(token -> !token.isBlank())
                .map(this::canonicalizeSkillName)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public Set<String> extractKnownSkillsFromText(String text) {
        String normalized = normalizeForSearch(text);
        return ALL_SIGNALS.stream()
                .filter(signal -> containsSignal(normalized, signal))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public Set<String> buildProfileSignals(Collection<String> explicitSkills, String interests, String extractedResumeSkills) {
        Set<String> signals = new LinkedHashSet<>();
        signals.addAll(canonicalizeSkills(explicitSkills));
        signals.addAll(parseStoredSkills(extractedResumeSkills));
        signals.addAll(extractKnownSkillsFromText(interests));
        return signals;
    }

    public Set<String> buildInternshipSignals(Internship internship) {
        Set<String> signals = new LinkedHashSet<>();

        if (internship.getRequiredSkills() != null) {
            internship.getRequiredSkills().stream()
                    .map(Skill::getName)
                    .filter(Objects::nonNull)
                    .map(this::canonicalizeSkillName)
                    .forEach(signals::add);
        }

        String text = String.join(" ",
                safeText(internship.getTitle()),
                safeText(internship.getDescription()),
                safeText(internship.getOrganizationName()),
                safeText(internship.getSourceName()),
                safeText(internship.getApprovalAuthority()),
                safeText(internship.getMode()),
                safeText(internship.getCity()),
                safeText(internship.getState()),
                safeText(internship.getLocation())
        );
        signals.addAll(extractKnownSkillsFromText(text));
        return signals;
    }

    public int countOverlap(Set<String> source, Set<String> target) {
        int count = 0;
        for (String value : source) {
            if (matches(target, value)) {
                count++;
            }
        }
        return count;
    }

    public boolean matches(Set<String> target, String value) {
        String normalized = normalizeForSearch(value);
        return target.stream().anyMatch(skill -> normalizeForSearch(skill).equals(normalized));
    }

    public int scoreCategory(Set<String> detected, Set<String> target, int targetCoverage) {
        int matches = countOverlap(detected, target);
        if (matches == 0) {
            return 10;
        }

        double normalizedCoverage = Math.min(1.0, matches / (double) Math.max(1, targetCoverage));
        return Math.min(100, 20 + (int) Math.round(normalizedCoverage * 80.0));
    }

    public String normalizeForSearch(String value) {
        return safeText(value)
                .toLowerCase(Locale.ENGLISH)
                .replace("c++", "cplusplus")
                .replace("c#", "csharp")
                .replace("ci/cd", "cicd")
                .replace("a/b", "ab")
                .replace("&", " and ")
                .replace("+", " plus ")
                .replaceAll("[^a-z0-9./]+", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    public Set<String> codingSignals() {
        return CODING_LANGUAGE_SIGNALS;
    }

    public Set<String> analyticsSignals() {
        return ANALYTICS_SIGNALS;
    }

    public Set<String> communicationSignals() {
        return COMMUNICATION_SIGNALS;
    }

    public Set<String> managementSignals() {
        return mergeSets(MANAGEMENT_SIGNALS, PM_CORE_SIGNALS, GOVT_CIVIC_SIGNALS);
    }

    public Set<String> developmentSignals() {
        return mergeSets(DEVELOPMENT_SIGNALS, DEVOPS_SIGNALS, TECHNICAL_SIGNALS);
    }

    public Set<String> testingSignals() {
        return TESTING_SIGNALS;
    }

    public Set<String> pmCoreSignals() {
        return PM_CORE_SIGNALS;
    }

    public Set<String> govtCivicSignals() {
        return GOVT_CIVIC_SIGNALS;
    }

    public Set<String> allSignals() {
        return ALL_SIGNALS;
    }

    private boolean containsSignal(String normalizedText, String signal) {
        String paddedText = " " + normalizedText + " ";
        String normalizedSignal = normalizeForSearch(signal);
        return paddedText.contains(" " + normalizedSignal + " ");
    }

    private String safeText(String value) {
        return value == null ? "" : value;
    }

    @SafeVarargs
    private final Set<String> mergeSets(Set<String>... groups) {
        Set<String> merged = new LinkedHashSet<>();
        for (Set<String> group : groups) {
            merged.addAll(group);
        }
        return Collections.unmodifiableSet(merged);
    }

    private static Set<String> orderedSet(String... values) {
        return Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(values)));
    }

    private static Set<String> buildAllSignals() {
        Set<String> all = new LinkedHashSet<>();
        all.addAll(CODING_LANGUAGE_SIGNALS);
        all.addAll(ANALYTICS_SIGNALS);
        all.addAll(COMMUNICATION_SIGNALS);
        all.addAll(MANAGEMENT_SIGNALS);
        all.addAll(DEVELOPMENT_SIGNALS);
        all.addAll(DEVOPS_SIGNALS);
        all.addAll(TESTING_SIGNALS);
        all.addAll(PM_CORE_SIGNALS);
        all.addAll(GOVT_CIVIC_SIGNALS);
        all.addAll(TECHNICAL_SIGNALS);
        return Collections.unmodifiableSet(all);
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
        aliases.put("cplusplus", "C++");
        aliases.put("cpp", "C++");
        aliases.put("csharp", "C#");
        aliases.put("ai", "AI");
        aliases.put("ml", "Machine Learning");
        aliases.put("django", "Django");
        aliases.put("djnago", "Django");
        aliases.put("flutter", "Flutter");
        aliases.put("devops", "DevOps");
        aliases.put("cicd", "CI/CD");
        aliases.put("aws", "AWS");
        aliases.put("gcp", "GCP");
        aliases.put("qa", "QA");
        aliases.put("pm", "Product Management");
        aliases.put("product thinking", "Product Management");
        aliases.put("roadmap", "Product Roadmap");
        aliases.put("roadmapping", "Roadmapping");
        aliases.put("ab testing", "A/B Testing");
        aliases.put("business analyst", "Business Analysis");
        aliases.put("business analysis", "Business Analysis");
        aliases.put("data analysis", "Data Analysis");
        aliases.put("stakeholder", "Stakeholder Management");
        aliases.put("stakeholder management", "Stakeholder Management");
        aliases.put("stakeholder coordination", "Stakeholder Coordination");
        aliases.put("user research", "User Research");
        aliases.put("market research", "Market Research");
        aliases.put("figma", "Figma");
        aliases.put("jira", "Jira");
        aliases.put("agile", "Agile");
        aliases.put("scrum", "Scrum");
        aliases.put("e governance", "E-Governance");
        aliases.put("egovernance", "E-Governance");
        aliases.put("e-governance", "E-Governance");
        aliases.put("urban planning", "Urban Planning");
        aliases.put("gis", "GIS");
        aliases.put("mis", "MIS");
        aliases.put("swm", "Solid Waste Management");
        aliases.put("solid waste", "Solid Waste Management");
        aliases.put("nulm", "NULM");
        aliases.put("amrut", "AMRUT");
        aliases.put("swachh bharat", "Swachh Bharat");
        aliases.put("social work", "Social Work");
        aliases.put("municipal finance", "Municipal Finance");
        aliases.put("community development", "Community Development");
        aliases.put("public administration", "Public Administration");
        aliases.put("digital india", "Digital India");
        aliases.put("policy analysis", "Policy Analysis");
        aliases.put("autocad", "AutoCAD");
        aliases.put("remote sensing", "Remote Sensing");
        aliases.put("town planning", "Town Planning");
        aliases.put("climate change", "Climate Change");
        aliases.put("sustainability", "Sustainability");
        aliases.put("water supply", "Water Supply");
        aliases.put("sanitation", "Sanitation");
        aliases.put("capacity building", "Capacity Building");
        aliases.put("livelihood development", "Livelihood Development");
        aliases.put("program management", "Program Management");
        aliases.put("program coordination", "Program Coordination");
        aliases.put("content strategy", "Content Strategy");
        aliases.put("financial analysis", "Financial Analysis");
        aliases.put("data visualization", "Data Visualization");
        aliases.put("dashboard development", "Dashboard Development");
        aliases.put("mobile app development", "Mobile App Development");
        aliases.put("web development", "Web Development");
        aliases.put("api integration", "API Integration");
        return aliases;
    }
}

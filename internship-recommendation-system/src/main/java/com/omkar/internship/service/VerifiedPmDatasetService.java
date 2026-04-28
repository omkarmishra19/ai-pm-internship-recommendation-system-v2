package com.omkar.internship.service;

import com.omkar.internship.entity.Internship;
import com.omkar.internship.repository.InternshipRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class VerifiedPmDatasetService {

    private static final String DATASET_RESOURCE = "verified_pm_internships.csv";
    private static final String SOURCE_NAME = "Verified TULIP Internship Dataset";
    private static final String SOURCE_URL_PREFIX = "https://tulip.urbanlearning.gov.in/verified-pm/";
    private static final String APPROVAL_AUTHORITY = "Verified against imported TULIP internship dataset PDF";
    private static final DateTimeFormatter DATASET_DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private static final Map<String, List<String>> TRACK_SKILLS = new LinkedHashMap<>();

    static {
        TRACK_SKILLS.put("governance", List.of("E-Governance", "MIS", "Digital Transformation", "Documentation", "Stakeholder Coordination"));
        TRACK_SKILLS.put("finance", List.of("Municipal Finance", "Excel", "Budgeting", "Financial Analysis", "Reporting"));
        TRACK_SKILLS.put("capacity", List.of("Capacity Building", "Training Coordination", "Communication", "Documentation", "Community Outreach"));
        TRACK_SKILLS.put("planning", List.of("Urban Planning", "Research", "Policy Analysis", "GIS", "Documentation"));
        TRACK_SKILLS.put("digital", List.of("Web Development", "Dashboard Development", "Mobile App Development", "UI/UX", "API Integration"));
        TRACK_SKILLS.put("social-media", List.of("Social Media", "Content Writing", "Digital Marketing", "Canva", "Communication"));
        TRACK_SKILLS.put("research", List.of("Research", "Data Analysis", "Report Writing", "Policy Review", "Problem Solving"));
        TRACK_SKILLS.put("livelihood", List.of("Program Management", "Livelihood Development", "Community Engagement", "Field Research", "Stakeholder Coordination"));
        TRACK_SKILLS.put("entrepreneurship", List.of("Entrepreneurship", "Business Development", "Market Research", "Communication", "Program Coordination"));
        TRACK_SKILLS.put("communication", List.of("Public Relations", "Communication", "Presentation", "Content Writing", "Stakeholder Management"));
        TRACK_SKILLS.put("marketing", List.of("Marketing", "Branding", "Outreach", "Market Research", "Communication"));
        TRACK_SKILLS.put("ecommerce", List.of("E-Commerce", "Catalog Management", "Digital Marketing", "Social Media", "Communication"));
        TRACK_SKILLS.put("project-management", List.of("Project Management", "Program Coordination", "Monitoring", "Reporting", "Stakeholder Management"));
    }

    @Autowired
    private InternshipRepository internshipRepository;

    @Autowired
    private SkillResolverService skillResolverService;

    @Transactional
    public int seedVerifiedPmInternships() {
        int savedCount = 0;

        try (Reader reader = new InputStreamReader(
                new ClassPathResource(DATASET_RESOURCE).getInputStream(),
                StandardCharsets.UTF_8
        );
             CSVParser csvParser = CSVFormat.DEFAULT
                     .builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setIgnoreEmptyLines(true)
                     .setTrim(true)
                     .build()
                     .parse(reader)) {

            for (CSVRecord record : csvParser) {
                String datasetId = value(record, "datasetId");
                if (datasetId == null) {
                    continue;
                }

                String sourceUrl = SOURCE_URL_PREFIX + datasetId;
                if (internshipRepository.findBySourceUrl(sourceUrl).isPresent()) {
                    continue;
                }

                Internship internship = new Internship();
                String title = value(record, "title");
                String organizationName = value(record, "organizationName");
                String city = value(record, "city");
                String state = value(record, "state");
                String jobType = value(record, "jobType");
                String duration = value(record, "duration");
                String originalDeadline = value(record, "originalDeadline");
                String track = normalizeTrack(value(record, "track"));
                int openings = parseInteger(value(record, "openings"), 1);
                int stipend = parseInteger(value(record, "stipend"), 0);

                internship.setTitle(title);
                internship.setDescription(truncate(buildDescription(title, organizationName, city, jobType, duration, openings, originalDeadline, track), 240));
                internship.setStipend(stipend);
                internship.setLocation(city + ", " + state);
                internship.setCity(city);
                internship.setState(state);
                internship.setOrganizationName(organizationName);
                internship.setSourceName(SOURCE_NAME);
                internship.setSourceUrl(sourceUrl);
                internship.setGovernmentApproved(true);
                internship.setApprovalAuthority(APPROVAL_AUTHORITY);
                internship.setDeadline(nextUpcomingDeadline(originalDeadline));
                internship.setMode(resolveMode(track, title, jobType));
                internship.setMinCgpa(resolveMinCgpa(track));
                internship.setEligibleBranches(resolveEligibleBranches(track));
                internship.setRequiredSkills(skillResolverService.resolveSkills(resolveSkillNames(track, title)));
                internship.setCompany(null);

                internshipRepository.save(internship);
                savedCount++;
            }
        } catch (IOException ex) {
            throw new RuntimeException("Failed to seed verified PM internships from dataset", ex);
        }

        return savedCount;
    }

    private String buildDescription(
            String title,
            String organizationName,
            String city,
            String jobType,
            String duration,
            int openings,
            String originalDeadline,
            String track
    ) {
        String trackSummary = switch (track) {
            case "governance" -> "digital governance workflows, civic operations, process digitization, and coordination with urban mission teams";
            case "finance" -> "municipal finance workflows, budgeting support, reporting, and decision-oriented analysis";
            case "capacity" -> "training delivery, reform enablement, coordination, and documentation for mission teams";
            case "planning" -> "urban planning, reform tracking, civic research, and structured policy support";
            case "digital" -> "citizen-facing digital product delivery, dashboards, applications, and implementation support";
            case "social-media" -> "public communication, campaign storytelling, and digital outreach for mission visibility";
            case "research" -> "problem analysis, best-practice review, structured insight generation, and reporting";
            case "livelihood" -> "urban livelihood programs, field coordination, community-facing execution, and program tracking";
            case "entrepreneurship" -> "enterprise support, ecosystem coordination, and structured program execution for entrepreneurship initiatives";
            case "communication" -> "public relations, messaging, communication planning, and stakeholder-facing execution";
            case "marketing" -> "brand building, outreach, campaign planning, and public engagement";
            case "ecommerce" -> "digital commerce enablement, onboarding, platform coordination, and growth support";
            case "project-management" -> "project coordination, execution tracking, reporting, and stakeholder management";
            default -> "structured operations, execution support, analysis, and communication in a civic-tech program environment";
        };

        return "Verified PM-support internship imported from the provided TULIP dataset PDF. "
                + "At " + organizationName + " in " + city + ", interns contribute to " + trackSummary + ". "
                + "Dataset record: " + title + " | " + jobType + " | " + duration + " | " + openings + " opening(s). "
                + "Original dataset apply-by date: " + originalDeadline + ".";
    }

    private LocalDate nextUpcomingDeadline(String originalDeadline) {
        LocalDate parsed = LocalDate.parse(originalDeadline, DATASET_DATE_FORMAT);
        LocalDate today = LocalDate.now();
        LocalDate adjusted = parsed.withYear(today.getYear());
        while (adjusted.isBefore(today.plusDays(14))) {
            adjusted = adjusted.plusYears(1);
        }
        return adjusted;
    }

    private String resolveMode(String track, String title, String jobType) {
        String normalizedTitle = title == null ? "" : title.toLowerCase(Locale.ENGLISH);
        if ("Part Time".equalsIgnoreCase(jobType)) {
            return "Hybrid";
        }
        if (track.equals("digital") || track.equals("social-media") || track.equals("ecommerce")
                || normalizedTitle.contains("dashboard") || normalizedTitle.contains("website")
                || normalizedTitle.contains("mobile") || normalizedTitle.contains("android")) {
            return "Hybrid";
        }
        return "Onsite";
    }

    private Double resolveMinCgpa(String track) {
        return switch (track) {
            case "planning", "research", "project-management", "finance" -> 6.8;
            case "digital", "governance", "marketing" -> 6.5;
            case "capacity", "livelihood", "communication", "entrepreneurship", "ecommerce", "social-media" -> 6.0;
            default -> 6.2;
        };
    }

    private List<String> resolveEligibleBranches(String track) {
        return switch (track) {
            case "digital" -> List.of("CSE", "IT", "BCA", "MCA", "ECE", "MBA");
            case "planning" -> List.of("Urban Planning", "Architecture", "Civil", "Geography", "MBA");
            case "finance" -> List.of("BBA", "BCom", "MBA", "Economics", "CSE");
            case "research" -> List.of("Economics", "Public Policy", "MBA", "Sociology", "CSE");
            case "communication", "marketing", "social-media" -> List.of("Mass Communication", "BA", "BBA", "MBA", "CSE");
            default -> List.of("CSE", "IT", "MBA", "BBA", "Economics", "Public Policy", "Social Work");
        };
    }

    private List<String> resolveSkillNames(String track, String title) {
        List<String> skills = new ArrayList<>(TRACK_SKILLS.getOrDefault(track, List.of("Communication", "Documentation", "Coordination")));
        String normalizedTitle = title == null ? "" : title.toLowerCase(Locale.ENGLISH);

        if (normalizedTitle.contains("dashboard")) {
            skills.add("Data Visualization");
        }
        if (normalizedTitle.contains("android") || normalizedTitle.contains("mobile")) {
            skills.add("Flutter");
        }
        if (normalizedTitle.contains("website")) {
            skills.add("React");
        }
        if (normalizedTitle.contains("project management")) {
            skills.add("Jira");
        }
        if (normalizedTitle.contains("finance")) {
            skills.add("Excel");
        }
        if (normalizedTitle.contains("social media")) {
            skills.add("Content Strategy");
        }

        return skills.stream().distinct().toList();
    }

    private String normalizeTrack(String track) {
        return track == null ? "governance" : track.trim().toLowerCase(Locale.ENGLISH);
    }

    private String value(CSVRecord record, String field) {
        if (!record.isMapped(field)) {
            return null;
        }
        String value = record.get(field);
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private int parseInteger(String raw, int fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, Math.max(0, maxLength - 3)) + "...";
    }
}

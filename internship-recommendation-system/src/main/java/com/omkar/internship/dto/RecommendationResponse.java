package com.omkar.internship.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;

@Getter
@AllArgsConstructor
public class RecommendationResponse {
    private Long internshipId;
    private String title;
    private String description;
    private String location;
    private int stipend;
    private String companyName;
    private String organizationName;
    private double score;
    private String reason;
    private List<String> matchedSkills;
    private List<String> missingSkills;
    private List<String> scoreBreakdown;
    private String skillGapAdvice;
    private int skillMatchPercent;
    private int pmReadinessBoost;
    private boolean governmentApproved;
    private String approvalAuthority;
    private String sourceName;
    private String sourceUrl;
    private LocalDate deadline;
    private String mode;
    private Double minCgpa;
}

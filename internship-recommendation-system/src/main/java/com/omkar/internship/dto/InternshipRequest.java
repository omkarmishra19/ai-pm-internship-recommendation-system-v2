package com.omkar.internship.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class InternshipRequest {
    private String title;
    private String description;
    private int stipend;
    private String location;
    private String state;
    private String city;
    private Long companyId;
    private String organizationName;
    private String sourceName;
    private String sourceUrl;
    private Boolean governmentApproved;
    private String approvalAuthority;
    private LocalDate deadline;
    private String mode;
    private Double minCgpa;
    private List<String> eligibleBranches;
    private List<String> requiredSkillNames;
}

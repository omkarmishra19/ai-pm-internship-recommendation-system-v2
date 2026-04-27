package com.omkar.internship.dto;

import com.omkar.internship.entity.Internship;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Getter
@AllArgsConstructor
public class InternshipResponse {
    private Long id;
    private String title;
    private String description;
    private int stipend;
    private String location;
    private String state;
    private String city;
    private String organizationName;
    private String sourceName;
    private String sourceUrl;
    private boolean governmentApproved;
    private String approvalAuthority;
    private LocalDate deadline;
    private String mode;
    private Double minCgpa;
    private List<String> eligibleBranches;
    private CompanySummaryResponse company;
    private List<SkillResponse> requiredSkills;

    public static InternshipResponse from(Internship internship) {
        List<SkillResponse> skillResponses = internship.getRequiredSkills() == null
                ? Collections.emptyList()
                : internship.getRequiredSkills().stream().map(SkillResponse::from).toList();

        List<String> branches = internship.getEligibleBranches() == null
                ? Collections.emptyList()
                : internship.getEligibleBranches();

        return new InternshipResponse(
                internship.getId(),
                internship.getTitle(),
                internship.getDescription(),
                internship.getStipend(),
                internship.getLocation(),
                internship.getState(),
                internship.getCity(),
                internship.getOrganizationName(),
                internship.getSourceName(),
                internship.getSourceUrl(),
                internship.isGovernmentApproved(),
                internship.getApprovalAuthority(),
                internship.getDeadline(),
                internship.getMode(),
                internship.getMinCgpa(),
                branches,
                CompanySummaryResponse.from(internship.getCompany()),
                skillResponses
        );
    }
}

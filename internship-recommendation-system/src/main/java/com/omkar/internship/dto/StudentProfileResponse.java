package com.omkar.internship.dto;

import com.omkar.internship.entity.StudentProfile;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Collections;
import java.util.List;

@Getter
@AllArgsConstructor
public class StudentProfileResponse {
    private Long id;
    private Integer profileIndex;
    private Double cgpa;
    private String interests;
    private String name;
    private String universityName;
    private String resumeFilePath;
    private String extractedResumeSkills;
    private Integer pmReadinessScore;
    private String pmReadinessSummary;
    private String pmReadinessBreakdown;
    private String userEmail;
    private List<SkillResponse> skills;

    public static StudentProfileResponse from(StudentProfile profile) {
        List<SkillResponse> skillResponses = profile.getSkills() == null
                ? Collections.emptyList()
                : profile.getSkills().stream().map(SkillResponse::from).toList();

        return new StudentProfileResponse(
                profile.getId(),
                profile.getProfileIndex(),
                profile.getCgpa(),
                profile.getInterests(),
                profile.getName(),
                profile.getUniversityName(),
                profile.getResumeFilePath(),
                profile.getExtractedResumeSkills(),
                profile.getPmReadinessScore(),
                profile.getPmReadinessSummary(),
                profile.getPmReadinessBreakdown(),
                profile.getUser() == null ? null : profile.getUser().getEmail(),
                skillResponses
        );
    }
}

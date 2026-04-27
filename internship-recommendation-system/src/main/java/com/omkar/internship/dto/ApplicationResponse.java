package com.omkar.internship.dto;

import com.omkar.internship.entity.Application;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class ApplicationResponse {
    private Long applicationId;
    private Long internshipId;
    private String internshipTitle;
    private String companyName;
    private String location;
    private String mode;
    private int stipend;
    private LocalDateTime appliedAt;
    private String status;
    private Long studentProfileId;
    private String studentProfileName;

    public static ApplicationResponse from(Application app) {
        return new ApplicationResponse(
            app.getId(),
            app.getInternship().getId(),
            app.getInternship().getTitle(),
            app.getInternship().getOrganizationName(),
            app.getInternship().getLocation(),
            app.getInternship().getMode(),
            app.getInternship().getStipend(),
            app.getAppliedAt(),
            app.getStatus().name(),
            app.getStudent().getId(),
            app.getStudent().getName()
        );
    }
}

package com.omkar.internship.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class AIInternshipResponse {
    private String title;
    private String description;
    private String company;
    private String location;
    private String mode;
    private Integer stipend;
    private String skills;
    private LocalDate deadline;
    private Double minCgpa;
    private Boolean approved;
    private Double score;

    // Convenience getter for deadline as string
    public String getDeadlineString() {
        if (deadline == null) return null;
        return deadline.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    public static AIInternshipResponse fromMap(java.util.Map<String, Object> map) {
        AIInternshipResponse response = new AIInternshipResponse();
        
        response.title = (String) map.get("title");
        response.description = (String) map.get("description");
        response.company = (String) map.get("company");
        response.location = (String) map.get("location");
        response.mode = (String) map.get("mode");
        response.skills = (String) map.get("skills");
        response.approved = (Boolean) map.get("approved");
        response.score = 85.0; // Default AI recommendation score
        
        // Parse stipend
        Object stipendObj = map.get("stipend");
        if (stipendObj instanceof Number) {
            response.stipend = ((Number) stipendObj).intValue();
        }
        
        // Parse minCgpa
        Object cgpaObj = map.get("minCgpa");
        if (cgpaObj instanceof Number) {
            response.minCgpa = ((Number) cgpaObj).doubleValue();
        }
        
        // Parse deadline
        Object deadlineObj = map.get("deadline");
        if (deadlineObj instanceof String) {
            try {
                response.deadline = LocalDate.parse((String) deadlineObj);
            } catch (Exception e) {
                // Use current date + 30 days as default
                response.deadline = LocalDate.now().plusDays(30);
            }
        }
        
        return response;
    }
}

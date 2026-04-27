package com.omkar.internship.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Getter
@Setter
public class StudentProfileRequest {
    private Double cgpa;
    private String interests;
    private String name;
    private String universityName;
    private String userEmail;
    private List<String> skillNames;
    private MultipartFile resume;
    private Integer productSense;
    private Integer analytics;
    private Integer communication;
    private Integer leadership;
    private Integer codingLanguages;
    private Integer developmentSkills;
    private Integer analyticalSkills;
    private Integer communicationProficiency;
    private Integer managementSkills;
    private Integer devopsCloud;
    private Integer projectDevelopmentScaling;
    private Integer testingSkills;
}

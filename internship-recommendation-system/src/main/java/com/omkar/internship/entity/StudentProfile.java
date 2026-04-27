package com.omkar.internship.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "student_profile")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double cgpa;

    private String interests;

    private String name;

    private String universityName;

    private String resumeFilePath;

    private Integer profileIndex;

    @Column(length = 1000)
    private String extractedResumeSkills;

    private Integer pmReadinessScore;

    @Column(length = 1000)
    private String pmReadinessSummary;

    @Column(length = 1000)
    private String pmReadinessBreakdown;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    // 🔥 Many-to-Many Skills
    @ManyToMany
    @JoinTable(
            name = "student_skills",
            joinColumns = @JoinColumn(name = "student_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    private List<Skill> skills;
}

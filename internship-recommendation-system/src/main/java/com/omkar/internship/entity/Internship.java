package com.omkar.internship.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "internships")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Internship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private int stipend;

    private String location;

    private String state;

    private String city;

    private String organizationName;

    private String sourceName;

    @Column(length = 1000)
    private String sourceUrl;

    private boolean governmentApproved;

    private String approvalAuthority;

    private LocalDate deadline;

    private String mode;

    private Double minCgpa;

    @ManyToOne
    @JoinColumn(name = "company_id")
    private Company company;

    @ElementCollection
    @CollectionTable(name = "internship_eligible_branches", joinColumns = @JoinColumn(name = "internship_id"))
    @Column(name = "branch_name")
    private List<String> eligibleBranches;

    @ManyToMany
    @JoinTable(
            name = "internship_skills",
            joinColumns = @JoinColumn(name = "internship_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    private List<Skill> requiredSkills;
}

package com.omkar.internship.service;

import com.omkar.internship.dto.RecommendationResponse;
import com.omkar.internship.entity.Company;
import com.omkar.internship.entity.Internship;
import com.omkar.internship.entity.Skill;
import com.omkar.internship.entity.StudentProfile;
import com.omkar.internship.repository.InternshipRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    @Mock
    private InternshipRepository internshipRepository;

    @InjectMocks
    private RecommendationService recommendationService;

    @Test
    void recommendInternshipsReturnsMatchesWhenSkillsOverlap() {
        Skill java = new Skill(1L, "Java");
        StudentProfile student = new StudentProfile();
        student.setSkills(List.of(java));
        student.setInterests("Backend systems in Bangalore");
        student.setCgpa(8.5);

        Internship internship = new Internship();
        internship.setId(10L);
        internship.setTitle("Java Backend Intern");
        internship.setDescription("Work on backend APIs and distributed systems");
        internship.setLocation("Bangalore");
        internship.setCompany(new Company(2L, "Tech Co", "desc", null));
        internship.setRequiredSkills(List.of(java));
        internship.setGovernmentApproved(true);
        internship.setApprovalAuthority("Government of India");
        internship.setDeadline(LocalDate.now().plusDays(10));

        when(internshipRepository.findAll()).thenReturn(List.of(internship));

        List<RecommendationResponse> results = recommendationService.recommendInternships(student);

        assertEquals(1, results.size());
        assertEquals(10L, results.get(0).getInternshipId());
        assertFalse(results.get(0).getReason().isBlank());
        assertTrue(results.get(0).isGovernmentApproved());
    }

    @Test
    void recommendInternshipsHandlesNullSkillLists() {
        StudentProfile student = new StudentProfile();
        student.setSkills(null);

        Internship internship = new Internship();
        internship.setId(11L);
        internship.setRequiredSkills(null);

        when(internshipRepository.findAll()).thenReturn(List.of(internship));

        assertDoesNotThrow(() -> recommendationService.recommendInternships(student));
        assertEquals(Collections.emptyList(), recommendationService.recommendInternships(student));
    }

    @Test
    void recommendInternshipsSortsHigherScoredMatchesFirst() {
        Skill java = new Skill(1L, "Java");
        Skill sql = new Skill(2L, "SQL");

        StudentProfile student = new StudentProfile();
        student.setSkills(List.of(java, sql));
        student.setInterests("Java backend Bangalore");
        student.setCgpa(9.1);

        Internship strongMatch = new Internship();
        strongMatch.setId(20L);
        strongMatch.setTitle("Java Backend Intern");
        strongMatch.setDescription("Java backend APIs with SQL and cloud");
        strongMatch.setLocation("Bangalore");
        strongMatch.setRequiredSkills(List.of(java, sql));

        Internship weakerMatch = new Internship();
        weakerMatch.setId(21L);
        weakerMatch.setTitle("General Intern");
        weakerMatch.setDescription("Support multiple teams");
        weakerMatch.setLocation("Remote");
        weakerMatch.setRequiredSkills(List.of(java));

        when(internshipRepository.findAll()).thenReturn(List.of(weakerMatch, strongMatch));

        List<RecommendationResponse> results = recommendationService.recommendInternships(student);

        assertEquals(2, results.size());
        assertEquals(20L, results.get(0).getInternshipId());
        assertFalse(results.get(0).getScore() < results.get(1).getScore());
    }

    @Test
    void recommendInternshipsSkipsExpiredAndCgpaIneligibleRoles() {
        Skill java = new Skill(1L, "Java");

        StudentProfile student = new StudentProfile();
        student.setSkills(List.of(java));
        student.setInterests("Remote Java opportunities");
        student.setCgpa(7.2);

        Internship expiredRole = new Internship();
        expiredRole.setId(30L);
        expiredRole.setTitle("Expired Role");
        expiredRole.setDeadline(LocalDate.now().minusDays(1));
        expiredRole.setRequiredSkills(List.of(java));

        Internship highCgpaRole = new Internship();
        highCgpaRole.setId(31L);
        highCgpaRole.setTitle("Elite Role");
        highCgpaRole.setMinCgpa(8.5);
        highCgpaRole.setRequiredSkills(List.of(java));

        when(internshipRepository.findAll()).thenReturn(List.of(expiredRole, highCgpaRole));

        List<RecommendationResponse> results = recommendationService.recommendInternships(student);

        assertEquals(Collections.emptyList(), results);
    }
}

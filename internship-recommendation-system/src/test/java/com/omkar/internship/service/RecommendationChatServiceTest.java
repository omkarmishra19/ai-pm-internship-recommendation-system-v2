package com.omkar.internship.service;

import com.omkar.internship.dto.RecommendationChatResponse;
import com.omkar.internship.dto.RecommendationResponse;
import com.omkar.internship.entity.Skill;
import com.omkar.internship.entity.StudentProfile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecommendationChatServiceTest {

    @Mock
    private RecommendationService recommendationService;

    @InjectMocks
    private RecommendationChatService recommendationChatService;

    @Test
    void answerFiltersForGovernmentApprovedPrompt() {
        StudentProfile studentProfile = new StudentProfile();
        studentProfile.setId(7L);
        studentProfile.setCgpa(8.1);
        studentProfile.setInterests("Remote backend internships");
        studentProfile.setSkills(List.of(new Skill(1L, "Java")));

        RecommendationResponse approved = new RecommendationResponse(
                10L,
                "Gov Backend Intern",
                "Work on public systems",
                "Remote",
                15000,
                "NIC",
                "National Informatics Centre",
                92.0,
                "Skill match",
                List.of("java"),
                List.of(),
                List.of(),
                "You already cover the required skills.",
                100,
                5,
                true,
                "Government of India",
                "PM Portal",
                "https://example.gov/1",
                LocalDate.now().plusDays(7),
                "Remote",
                7.0
        );

        RecommendationResponse privateRole = new RecommendationResponse(
                11L,
                "Private Intern",
                "Private sector work",
                "Bangalore",
                20000,
                "Private Co",
                "Private Co",
                81.0,
                "Skill match",
                List.of("java"),
                List.of(),
                List.of(),
                "You already cover the required skills.",
                100,
                0,
                false,
                null,
                "Jobs Portal",
                "https://example.com/2",
                LocalDate.now().plusDays(12),
                "Hybrid",
                null
        );

        when(recommendationService.recommendInternships(studentProfile)).thenReturn(List.of(approved, privateRole));

        RecommendationChatResponse response = recommendationChatService.answer(studentProfile, "show government approved internships");

        assertEquals(1, response.getTopMatches().size());
        assertEquals(10L, response.getTopMatches().get(0).getInternshipId());
        assertTrue(response.getAnswer().contains("government-approved"));
    }
}

package com.omkar.internship.controller;

import com.omkar.internship.dto.RecommendationChatRequest;
import com.omkar.internship.dto.RecommendationChatResponse;
import com.omkar.internship.dto.RecommendationResponse;
import com.omkar.internship.dto.AIInternshipResponse;
import com.omkar.internship.entity.StudentProfile;
import com.omkar.internship.service.AIRecommendationService;
import com.omkar.internship.service.RecommendationChatService;
import com.omkar.internship.service.RecommendationService;
import com.omkar.internship.service.StudentProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    @Autowired
    private RecommendationService recommendationService;

    @Autowired
    private StudentProfileService studentService;

    @Autowired
    private RecommendationChatService recommendationChatService;

    @Autowired
    private AIRecommendationService aiRecommendationService;

    @GetMapping("/ai-generated")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public List<AIInternshipResponse> getAIGeneratedRecommendations() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        StudentProfile student = studentService.getProfileEntityByEmail(email);
        return aiRecommendationService.generateAIRecommendations(student);
    }

    @GetMapping("/auto")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public List<RecommendationResponse> getAutoRecommendations() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        StudentProfile student = studentService.getProfileEntityByEmail(email);
        return recommendationService.recommendInternships(student);
    }

    @GetMapping("/{studentId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public List<RecommendationResponse> getRecommendations(@PathVariable Long studentId) {
        StudentProfile student = studentService.getProfileEntity(studentId);
        return recommendationService.recommendInternships(student);
    }

    @PostMapping("/chat/{studentId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public RecommendationChatResponse chatRecommendations(
            @PathVariable Long studentId,
            @RequestBody RecommendationChatRequest request
    ) {
        StudentProfile student = studentService.getProfileEntity(studentId);
        return recommendationChatService.answer(student, request.getMessage());
    }
}

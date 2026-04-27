package com.omkar.internship.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.omkar.internship.dto.AIInternshipResponse;
import com.omkar.internship.entity.StudentProfile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class AIRecommendationService {

    @Autowired
    private OpenAIService openAIService;

    @Value("${openai.api.key:}")
    private String apiKey;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional(readOnly = true)
    public List<AIInternshipResponse> generateAIRecommendations(StudentProfile student) {
        // Build prompt for OpenAI
        String prompt = buildRecommendationPrompt(student);

        try {
            // Call OpenAI API
            String response = openAIService.createChatAnswer(
                List.of(
                    Map.of("role", "system", "content", "You are an expert internship recommendation AI. Generate realistic internship opportunities as JSON."),
                    Map.of("role", "user", "content", prompt)
                )
            );

            // Parse JSON response from AI
            return parseAIRecommendations(response, student);
        } catch (Exception e) {
            // Fallback to empty list if AI fails
            System.err.println("AI recommendation failed: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private String buildRecommendationPrompt(StudentProfile student) {
        String skillsList = student.getSkills() != null 
            ? student.getSkills().stream().map(s -> s.getName()).reduce((a, b) -> a + ", " + b).orElse("General")
            : "General";

        return """
            Based on the following student profile, generate 5-7 realistic internship opportunities that would be a great fit.
            Include at least 2 PM (Product Manager) internships and other relevant roles.
            
            Student Profile:
            - Name: %s
            - CGPA: %.1f
            - Skills: %s
            - Interests: %s
            - University: %s
            
            Generate internships with realistic company names and details. Return ONLY valid JSON array (no markdown, no code blocks):
            [
              {
                "title": "Product Manager Internship",
                "description": "Work with product and design teams to build amazing consumer products",
                "company": "TechCorp",
                "location": "Bangalore",
                "mode": "Remote",
                "stipend": 20000,
                "skills": "Product Management, Analytics, Communication",
                "deadline": "2026-06-30",
                "minCgpa": 7.5,
                "approved": true
              }
            ]
            """.formatted(
                student.getName(),
                student.getCgpa(),
                skillsList,
                student.getInterests(),
                student.getUniversityName()
            );
    }

    private List<AIInternshipResponse> parseAIRecommendations(String jsonResponse, StudentProfile student) {
        List<AIInternshipResponse> recommendations = new ArrayList<>();

        try {
            // Clean response (remove markdown if present)
            String cleanJson = jsonResponse
                .replaceAll("```json\\n?", "")
                .replaceAll("```\\n?", "")
                .trim();

            // Parse JSON array
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> internships = objectMapper.readValue(
                cleanJson,
                List.class
            );

            // Convert to AIInternshipResponse objects
            for (Map<String, Object> internship : internships) {
                AIInternshipResponse response = AIInternshipResponse.fromMap(internship);
                recommendations.add(response);
            }
        } catch (Exception e) {
            System.err.println("Failed to parse AI recommendations: " + e.getMessage());
        }

        return recommendations;
    }
}


package com.omkar.internship.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class RecommendationChatResponse {
    private Long studentProfileId;
    private String message;
    private String answer;
    private int totalMatches;
    private List<RecommendationResponse> topMatches;
}

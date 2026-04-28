package com.omkar.internship.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class InternshipSearchResponse {
    private List<InternshipResponse> items;
    private long total;
    private int page;
    private int size;
    private int totalPages;
    private boolean hasNext;
}

package com.omkar.internship.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class InternshipImportResponse {
    private int importedCount;
    private int skippedCount;
    private String message;
}

package com.omkar.internship.dto;

import com.omkar.internship.entity.Company;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CompanySummaryResponse {
    private Long id;
    private String companyName;

    public static CompanySummaryResponse from(Company company) {
        if (company == null) {
            return null;
        }

        return new CompanySummaryResponse(company.getId(), company.getCompanyName());
    }
}

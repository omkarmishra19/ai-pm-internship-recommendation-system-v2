package com.omkar.internship.controller;

import com.omkar.internship.entity.Company;
import com.omkar.internship.service.CompanyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/company")
public class CompanyController {

    @Autowired
    private CompanyService companyService;

    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('COMPANY', 'ADMIN')")
    public Company createCompany(@RequestBody Company company) {
        return companyService.createCompany(company);
    }

    @GetMapping("/current")
    @PreAuthorize("hasAnyRole('COMPANY', 'ADMIN')")
    public Company getCurrentCompany(Authentication authentication) {
        return companyService.getCurrentCompany(authentication.getName());
    }
}

package com.omkar.internship.controller;

import com.omkar.internship.dto.InternshipImportResponse;
import com.omkar.internship.dto.InternshipRequest;
import com.omkar.internship.dto.InternshipResponse;
import com.omkar.internship.service.InternshipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/internships")
public class InternshipController {

    @Autowired
    private InternshipService internshipService;

    @PostMapping
    @PreAuthorize("hasAnyRole('COMPANY', 'ADMIN')")
    public InternshipResponse createInternship(@RequestBody InternshipRequest request) {
        return internshipService.createInternship(request);
    }

    @PostMapping("/import/csv")
    @PreAuthorize("hasRole('ADMIN')")
    public InternshipImportResponse importInternshipsFromCsv(@RequestParam("file") MultipartFile file) {
        return internshipService.importInternshipsFromCsv(file);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'COMPANY', 'ADMIN')")
    public List<InternshipResponse> getAllInternships() {
        return internshipService.getAllInternships();
    }
}

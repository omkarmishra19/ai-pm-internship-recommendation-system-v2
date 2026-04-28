package com.omkar.internship.controller;

import com.omkar.internship.dto.InternshipImportResponse;
import com.omkar.internship.dto.InternshipRequest;
import com.omkar.internship.dto.InternshipResponse;
import com.omkar.internship.dto.InternshipSearchResponse;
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

    @GetMapping("/count")
    @PreAuthorize("hasAnyRole('STUDENT', 'COMPANY', 'ADMIN')")
    public long countInternships() {
        return internshipService.countInternships();
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('STUDENT', 'COMPANY', 'ADMIN')")
    public InternshipSearchResponse searchInternships(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "location", required = false) String location,
            @RequestParam(value = "minStipend", required = false) Integer minStipend,
            @RequestParam(value = "company", required = false) String company,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "18") int size
    ) {
        return internshipService.searchInternships(search, location, minStipend, company, page, size);
    }
}

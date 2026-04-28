package com.omkar.internship.controller;

import com.omkar.internship.dto.StudentProfileResponse;
import com.omkar.internship.dto.InternshipResponse;
import com.omkar.internship.service.StudentProfileService;
import com.omkar.internship.service.InternshipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private StudentProfileService studentProfileService;

    @Autowired
    private InternshipService internshipService;

    @GetMapping("/student-profiles")
    @PreAuthorize("hasRole('ADMIN')")
    public List<StudentProfileResponse> getAllStudentProfiles() {
        return studentProfileService.getAllProfiles();
    }

    @GetMapping("/student-profiles/count")
    @PreAuthorize("hasRole('ADMIN')")
    public long countAllStudentProfiles() {
        return studentProfileService.countProfiles();
    }

    @GetMapping("/internships")
    @PreAuthorize("hasRole('ADMIN')")
    public List<InternshipResponse> getAllInternships() {
        return internshipService.getAllInternships();
    }
}

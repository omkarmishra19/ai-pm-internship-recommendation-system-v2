package com.omkar.internship.controller;

import com.omkar.internship.dto.ApplicationResponse;
import com.omkar.internship.dto.StudentProfileRequest;
import com.omkar.internship.dto.StudentProfileResponse;
import com.omkar.internship.service.ApplicationService;
import com.omkar.internship.service.StudentProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    @Autowired
    private StudentProfileService studentService;

    @Autowired
    private ApplicationService applicationService;

    @PostMapping(value = "/profile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public StudentProfileResponse createProfile(@ModelAttribute StudentProfileRequest request, @RequestParam(value = "resume", required = false) MultipartFile resume) {
        return studentService.createProfile(request, resume);
    }

    @PutMapping(value = "/profile/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public StudentProfileResponse updateProfile(
            @PathVariable Long id,
            @ModelAttribute StudentProfileRequest request,
            @RequestParam(value = "resume", required = false) MultipartFile resume,
            Authentication authentication) {
        return studentService.updateProfile(id, authentication.getName(), request, resume);
    }

    @DeleteMapping("/profile/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<?> deleteProfile(@PathVariable Long id, Authentication authentication) {
        studentService.deleteProfile(id, authentication.getName());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public StudentProfileResponse getProfile(@PathVariable Long id, Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(auth -> auth.equals("ROLE_ADMIN"));

        if (!isAdmin) {
            StudentProfileResponse profile = studentService.getProfile(id);
            if (!profile.getUserEmail().equals(authentication.getName())) {
                throw new RuntimeException("Access denied: You can only view your own profile");
            }
            return profile;
        }

        return studentService.getProfile(id);
    }

    @GetMapping("/profile/current")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public StudentProfileResponse getCurrentProfile(Authentication authentication) {
        return studentService.getCurrentProfile(authentication.getName());
    }

    @GetMapping("/profile/my-profiles")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public List<StudentProfileResponse> getMyProfiles(Authentication authentication) {
        return studentService.getMyProfiles(authentication.getName());
    }

    @GetMapping("/profile/index/{index}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public StudentProfileResponse getProfileByIndex(@PathVariable Integer index, Authentication authentication) {
        return studentService.getProfileByIndex(authentication.getName(), index);
    }

    @PostMapping("/apply/{internshipId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ApplicationResponse applyToInternship(@PathVariable Long internshipId, Authentication authentication) {
        var student = studentService.getProfileEntityByEmail(authentication.getName());
        return applicationService.apply(student, internshipId);
    }

    @GetMapping("/my-applications")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public List<ApplicationResponse> getMyApplications(Authentication authentication) {
        var student = studentService.getProfileEntityByEmail(authentication.getName());
        return applicationService.getMyApplications(student);
    }

    @DeleteMapping("/application/{applicationId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<?> withdrawApplication(@PathVariable Long applicationId, Authentication authentication) {
        var student = studentService.getProfileEntityByEmail(authentication.getName());
        applicationService.withdrawApplication(student, applicationId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public List<StudentProfileResponse> getAllProfiles() {
        return studentService.getAllProfiles();
    }

    @GetMapping("/resume/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<Resource> downloadResume(@PathVariable Long id, Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(auth -> auth.equals("ROLE_ADMIN"));

        StudentProfileResponse profile = studentService.getProfile(id);

        if (!isAdmin && !profile.getUserEmail().equals(authentication.getName())) {
            throw new RuntimeException("Access denied: You can only download your own resume");
        }

        if (profile.getResumeFilePath() == null) {
            return ResponseEntity.notFound().build();
        }

        try {
            Path filePath = Paths.get(profile.getResumeFilePath());
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() || resource.isReadable()) {
                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}

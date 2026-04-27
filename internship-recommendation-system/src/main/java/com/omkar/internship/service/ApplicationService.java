package com.omkar.internship.service;

import com.omkar.internship.dto.ApplicationResponse;
import com.omkar.internship.entity.Application;
import com.omkar.internship.entity.Application.ApplicationStatus;
import com.omkar.internship.entity.Internship;
import com.omkar.internship.entity.StudentProfile;
import com.omkar.internship.repository.ApplicationRepository;
import com.omkar.internship.repository.InternshipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApplicationService {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private InternshipRepository internshipRepository;

    @Transactional
    public ApplicationResponse apply(StudentProfile student, Long internshipId) {
        if (applicationRepository.existsByStudentIdAndInternshipId(student.getId(), internshipId)) {
            throw new RuntimeException("You have already applied to this internship.");
        }
        Internship internship = internshipRepository.findById(internshipId)
            .orElseThrow(() -> new RuntimeException("Internship not found"));

        Application app = new Application();
        app.setStudent(student);
        app.setInternship(internship);
        app.setAppliedAt(LocalDateTime.now());
        app.setStatus(ApplicationStatus.APPLIED);

        return ApplicationResponse.from(applicationRepository.save(app));
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getMyApplications(StudentProfile student) {
        return applicationRepository.findByStudentId(student.getId())
            .stream().map(ApplicationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<Long> getAppliedInternshipIds(StudentProfile student) {
        return applicationRepository.findByStudentId(student.getId())
            .stream().map(a -> a.getInternship().getId()).toList();
    }

    @Transactional
    public void withdrawApplication(StudentProfile student, Long applicationId) {
        Application app = applicationRepository.findById(applicationId)
            .orElseThrow(() -> new RuntimeException("Application not found"));

        if (!app.getStudent().getId().equals(student.getId())) {
            throw new RuntimeException("You can only withdraw your own applications.");
        }

        applicationRepository.delete(app);
    }
}

package com.omkar.internship.controller;

import com.omkar.internship.entity.Company;
import com.omkar.internship.entity.Role;
import com.omkar.internship.entity.StudentProfile;
import com.omkar.internship.entity.User;
import com.omkar.internship.repository.CompanyRepository;
import com.omkar.internship.repository.InternshipRepository;
import com.omkar.internship.repository.StudentProfileRepository;
import com.omkar.internship.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CurrentWorkspaceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private InternshipRepository internshipRepository;

    @BeforeEach
    void setUp() {
        internshipRepository.deleteAll();
        companyRepository.deleteAll();
        studentProfileRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @WithMockUser(username = "student@example.com", roles = "STUDENT")
    void currentStudentProfileReturnsProfileForAuthenticatedUser() throws Exception {
        User user = userRepository.save(new User(null, "Student User", "studentuser", "student@example.com", "encoded", Role.STUDENT));
        StudentProfile profile = new StudentProfile();
        profile.setCgpa(8.6);
        profile.setInterests("Backend");
        profile.setName("John Doe");
        profile.setUniversityName("University of Example");
        profile.setProfileIndex(1);
        profile.setUser(user);
        studentProfileRepository.save(profile);

        mockMvc.perform(get("/api/student/profile/current"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userEmail").value("student@example.com"))
                .andExpect(jsonPath("$.interests").value("Backend"));
    }

    @Test
    @WithMockUser(username = "company@example.com", roles = "COMPANY")
    void currentCompanyReturnsCompanyForAuthenticatedUser() throws Exception {
        User user = userRepository.save(new User(null, "Company User", "companyuser", "company@example.com", "encoded", Role.COMPANY));
        companyRepository.save(new Company(null, "Acme Labs", "Hiring interns", user));

        mockMvc.perform(get("/api/company/current"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyName").value("Acme Labs"))
                .andExpect(jsonPath("$.user.email").value("company@example.com"));
    }
}

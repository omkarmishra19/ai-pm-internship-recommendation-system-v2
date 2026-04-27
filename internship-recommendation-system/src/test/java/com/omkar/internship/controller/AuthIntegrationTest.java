package com.omkar.internship.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.omkar.internship.entity.Role;
import com.omkar.internship.entity.User;
import com.omkar.internship.repository.CompanyRepository;
import com.omkar.internship.repository.InternshipRepository;
import com.omkar.internship.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private InternshipRepository internshipRepository;

    @BeforeEach
    void setUp() {
        internshipRepository.deleteAll();
        companyRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void registerAndLoginReturnSanitizedPayloadAndToken() throws Exception {
        String registerPayload = """
                {
                  "name": "Student One",
                  "username": "studentone",
                  "email": "student@example.com",
                  "password": "secret123",
                  "role": "STUDENT"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Student One"))
                .andExpect(jsonPath("$.username").value("studentone"))
                .andExpect(jsonPath("$.email").value("student@example.com"))
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andExpect(jsonPath("$.password").doesNotExist());

        String loginResponse = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "student@example.com",
                                  "password": "secret123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Student One"))
                .andExpect(jsonPath("$.username").value("studentone"))
                .andExpect(jsonPath("$.email").value("student@example.com"))
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andExpect(jsonPath("$.token").isString())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode jsonNode = objectMapper.readTree(loginResponse);
        String token = jsonNode.get("token").asText();

        mockMvc.perform(get("/api/internships")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/company/create")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "companyName": "Forbidden Co",
                                  "description": "Should be forbidden"
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void companyRoleCanAccessCompanyEndpoint() throws Exception {
        userRepository.save(new User(null, "Company User", "companyuser", "company@example.com", passwordEncoder.encode("secret123"), Role.COMPANY));

        String loginResponse = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "company@example.com",
                                  "password": "secret123"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String token = objectMapper.readTree(loginResponse).get("token").asText();

        mockMvc.perform(post("/api/company/create")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "companyName": "Allowed Co",
                                  "description": "Company can create"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyName").value("Allowed Co"));
    }

    @Test
    void legacyPlaintextPasswordIsUpgradedOnSuccessfulLogin() throws Exception {
        User legacyUser = userRepository.save(new User(null, "Legacy Student", "legacystudent", "legacy@example.com", "legacy123", Role.STUDENT));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "legacy@example.com",
                                  "password": "legacy123"
                                }
                                """))
                .andExpect(status().isOk());

        User updatedUser = userRepository.findById(legacyUser.getId()).orElseThrow();
        assertNotEquals("legacy123", updatedUser.getPassword());
        assertTrue(updatedUser.getPassword().startsWith("$2"));
    }

    @Test
    void duplicateRegistrationReturnsBadRequestInsteadOfForbidden() throws Exception {
        userRepository.save(new User(null, "Existing User", "omkar123", "omkar123@gmail.com", passwordEncoder.encode("123456"), Role.STUDENT));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "omkar mishra",
                                  "username": "omkar123",
                                  "email": "omkar123@gmail.com",
                                  "password": "123456",
                                  "role": "STUDENT"
                                }
                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void forgotPasswordAndResetPasswordAllowNewLogin() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Reset User",
                                  "username": "resetuser",
                                  "email": "reset@example.com",
                                  "password": "oldpass123",
                                  "role": "STUDENT"
                                }
                                """))
                .andExpect(status().isCreated());

        String forgotResponse = mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "reset@example.com"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").isString())
                .andExpect(jsonPath("$.resetToken").isString())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String resetToken = objectMapper.readTree(forgotResponse).get("resetToken").asText();
        assertNotNull(resetToken);
        assertTrue(resetToken.length() > 10);

        mockMvc.perform(post("/api/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "token": "%s",
                                  "newPassword": "newpass123"
                                }
                                """.formatted(resetToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password updated successfully"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "reset@example.com",
                                  "password": "newpass123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isString());
    }
}

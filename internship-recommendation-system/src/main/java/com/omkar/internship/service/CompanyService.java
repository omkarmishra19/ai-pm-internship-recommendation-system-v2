package com.omkar.internship.service;

import com.omkar.internship.entity.Company;
import com.omkar.internship.entity.User;
import com.omkar.internship.repository.CompanyRepository;
import com.omkar.internship.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CompanyService {

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private UserRepository userRepository;

    public Company createCompany(Company company) {
        if (company.getUser() != null && company.getUser().getEmail() != null) {
            User user = userRepository.findByEmail(company.getUser().getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            company.setUser(user);
        }

        return companyRepository.save(company);
    }

    public Company getCurrentCompany(String email) {
        return companyRepository.findByUserEmail(email)
                .orElseThrow(() -> new RuntimeException("Company not found"));
    }
}

package com.omkar.internship.repository;

import com.omkar.internship.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    @Query("SELECT DISTINCT c FROM Company c WHERE c.user.email = ?1")
    Optional<Company> findByUserEmail(String email);
    
    Optional<Company> findByCompanyNameIgnoreCase(String companyName);
}

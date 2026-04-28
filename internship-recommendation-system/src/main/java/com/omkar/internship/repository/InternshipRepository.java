package com.omkar.internship.repository;

import com.omkar.internship.entity.Internship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface InternshipRepository extends JpaRepository<Internship, Long>, JpaSpecificationExecutor<Internship> {

    List<Internship> findByLocation(String location);

    Optional<Internship> findBySourceUrl(String sourceUrl);

    long countBySourceUrl(String sourceUrl);

    Optional<Internship> findFirstByTitleIgnoreCaseAndOrganizationNameIgnoreCaseAndLocationIgnoreCaseAndDeadlineAndSourceUrl(
            String title,
            String organizationName,
            String location,
            LocalDate deadline,
            String sourceUrl
    );
}

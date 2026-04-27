package com.omkar.internship.repository;

import com.omkar.internship.entity.Internship;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface InternshipRepository extends JpaRepository<Internship, Long> {

    List<Internship> findByLocation(String location);

    Optional<Internship> findBySourceUrl(String sourceUrl);

    Optional<Internship> findFirstByTitleIgnoreCaseAndOrganizationNameIgnoreCaseAndLocationIgnoreCaseAndDeadlineAndSourceUrl(
            String title,
            String organizationName,
            String location,
            LocalDate deadline,
            String sourceUrl
    );
}

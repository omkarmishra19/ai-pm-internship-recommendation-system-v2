package com.omkar.internship.repository;

import com.omkar.internship.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    @Query("SELECT a FROM Application a JOIN FETCH a.internship WHERE a.student.id = ?1 ORDER BY a.appliedAt DESC")
    List<Application> findByStudentId(Long studentId);

    boolean existsByStudentIdAndInternshipId(Long studentId, Long internshipId);
}

package com.omkar.internship.repository;

import com.omkar.internship.entity.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {
    @Query("SELECT DISTINCT s FROM StudentProfile s LEFT JOIN FETCH s.skills WHERE s.user.email = ?1 ORDER BY s.id ASC")
    java.util.List<StudentProfile> findAllByUserEmail(String email);

    @Query("SELECT DISTINCT s FROM StudentProfile s LEFT JOIN FETCH s.skills WHERE s.user.email = ?1 AND s.profileIndex = ?2")
    Optional<StudentProfile> findByUserEmailAndProfileIndex(String email, Integer profileIndex);
    
    @Query("SELECT DISTINCT s FROM StudentProfile s LEFT JOIN FETCH s.skills WHERE s.id = ?1")
    Optional<StudentProfile> findByIdWithSkills(Long id);
}

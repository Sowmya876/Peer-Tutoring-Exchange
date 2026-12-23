package com.example.peertutoring.repository;

import com.example.peertutoring.model.TutorProfile;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TutorProfileRepository extends JpaRepository<TutorProfile, Long> {
    Optional<TutorProfile> findByUserId(Long userId);
    List<TutorProfile> findBySubjectsContainingIgnoreCase(String subject);
}

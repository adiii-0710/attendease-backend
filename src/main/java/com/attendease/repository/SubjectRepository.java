package com.attendease.repository;

import com.attendease.entity.Subject;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubjectRepository extends JpaRepository<Subject, UUID> {
    Optional<Subject> findBySubjectCodeIgnoreCase(String subjectCode);
    boolean existsBySubjectCodeIgnoreCase(String subjectCode);
    long countByActiveTrue();
}

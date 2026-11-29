package com.attendease.repository;

import com.attendease.entity.Enrollment;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnrollmentRepository extends JpaRepository<Enrollment, UUID> {
    boolean existsByStudentIdAndSubjectId(UUID studentId, UUID subjectId);
    List<Enrollment> findAllByStudentId(UUID studentId);
    List<Enrollment> findAllBySubjectId(UUID subjectId);
    long countBySubjectId(UUID subjectId);
}

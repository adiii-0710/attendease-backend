package com.attendease.repository;

import com.attendease.entity.FacultyAssignment;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FacultyAssignmentRepository extends JpaRepository<FacultyAssignment, UUID> {
    boolean existsByFacultyIdAndSubjectId(UUID facultyId, UUID subjectId);
    List<FacultyAssignment> findAllByFacultyId(UUID facultyId);
}

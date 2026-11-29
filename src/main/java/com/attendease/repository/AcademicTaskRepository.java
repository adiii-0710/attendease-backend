package com.attendease.repository;

import com.attendease.entity.AcademicTask;
import com.attendease.entity.TaskStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AcademicTaskRepository extends JpaRepository<AcademicTask, UUID> {
    List<AcademicTask> findAllByStudentIdOrderByDueDateAsc(UUID studentId);
    List<AcademicTask> findAllByStudentIdAndStatusOrderByDueDateAsc(UUID studentId, TaskStatus status);
    Optional<AcademicTask> findByIdAndStudentId(UUID id, UUID studentId);
}

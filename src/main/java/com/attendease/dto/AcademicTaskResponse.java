package com.attendease.dto;

import com.attendease.entity.AcademicTask;
import com.attendease.entity.TaskStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record AcademicTaskResponse(UUID id, String title, String description, LocalDate dueDate,
                                   TaskStatus status, boolean overdue, Instant createdAt, Instant updatedAt) {
    public static AcademicTaskResponse from(AcademicTask task) {
        boolean overdue = task.getStatus() == TaskStatus.PENDING && task.getDueDate().isBefore(LocalDate.now());
        return new AcademicTaskResponse(task.getId(), task.getTitle(), task.getDescription(), task.getDueDate(),
                task.getStatus(), overdue, task.getCreatedAt(), task.getUpdatedAt());
    }
}

package com.attendease.dto;

import com.attendease.entity.Subject;
import java.util.UUID;

public record SubjectResponse(UUID id, String name, String subjectCode, String description, boolean active) {
    public static SubjectResponse from(Subject subject) {
        return new SubjectResponse(subject.getId(), subject.getName(), subject.getSubjectCode(), subject.getDescription(), subject.isActive());
    }
}

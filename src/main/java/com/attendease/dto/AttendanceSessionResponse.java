package com.attendease.dto;

import com.attendease.entity.AttendanceSession;
import java.time.LocalDate;
import java.util.UUID;

public record AttendanceSessionResponse(UUID id, UUID subjectId, String subjectCode, String subjectName,
                                        LocalDate sessionDate, String note) {
    public static AttendanceSessionResponse from(AttendanceSession session) {
        return new AttendanceSessionResponse(session.getId(), session.getSubject().getId(),
                session.getSubject().getSubjectCode(), session.getSubject().getName(),
                session.getSessionDate(), session.getNote());
    }
}

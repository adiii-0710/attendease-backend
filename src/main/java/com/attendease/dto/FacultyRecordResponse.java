package com.attendease.dto;

import com.attendease.entity.AttendanceRecord;
import com.attendease.entity.AttendanceStatus;
import java.time.LocalDate;
import java.util.UUID;

public record FacultyRecordResponse(UUID studentId, String studentName, String studentEmail,
                                     AttendanceStatus status, LocalDate sessionDate) {
    public static FacultyRecordResponse from(AttendanceRecord record) {
        var student = record.getStudent().getUser();
        return new FacultyRecordResponse(student.getId(), student.getName(), student.getEmail(),
                record.getStatus(), record.getSession().getSessionDate());
    }
}

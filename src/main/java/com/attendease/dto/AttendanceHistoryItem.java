package com.attendease.dto;

import com.attendease.entity.AttendanceStatus;
import java.time.LocalDate;
import java.util.UUID;

public record AttendanceHistoryItem(UUID sessionId, UUID subjectId, String subjectCode, String subjectName,
                                    LocalDate sessionDate, AttendanceStatus status) {}

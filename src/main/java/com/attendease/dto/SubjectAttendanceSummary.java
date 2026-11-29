package com.attendease.dto;

import java.util.UUID;

public record SubjectAttendanceSummary(UUID subjectId, String subjectCode, String subjectName,
                                       int attended, int total, int absent, int late, Double percentage) {}

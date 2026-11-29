package com.attendease.dto;

import java.util.List;

public record AttendanceSummaryResponse(int subjectCount, int attended, int total, Double percentage,
                                        List<SubjectAttendanceSummary> subjects) {}

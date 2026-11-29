package com.attendease.dto;

import java.util.List;

public record StudentDashboardResponse(int subjectCount, int attended, int total, Double percentage,
                                       List<SubjectAttendanceSummary> subjects,
                                       List<AcademicTaskResponse> upcomingTasks, int overdueTaskCount) {}

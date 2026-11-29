package com.attendease.dto;

public record AdminDashboardResponse(long userCount, long activeUserCount, long subjectCount,
                                     long activeSubjectCount, long facultyAssignmentCount, long enrollmentCount) {}

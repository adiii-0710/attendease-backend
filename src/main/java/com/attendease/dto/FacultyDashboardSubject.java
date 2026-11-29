package com.attendease.dto;

import java.util.UUID;

public record FacultyDashboardSubject(UUID id, String subjectCode, String name,
                                      long enrolledStudents, long sessions) {}

package com.attendease.dto;

import com.attendease.entity.AttendanceStatus;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record AttendanceMark(@NotNull UUID studentId, @NotNull AttendanceStatus status) {}

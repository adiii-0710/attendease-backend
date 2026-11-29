package com.attendease.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record MarkAttendanceRequest(@NotEmpty List<@Valid AttendanceMark> records) {}

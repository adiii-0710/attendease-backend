package com.attendease.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;

public record CreateSessionRequest(
        @NotNull UUID subjectId,
        @NotNull LocalDate sessionDate,
        @Size(max = 500) String note) {}

package com.attendease.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SubjectRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 24) String subjectCode,
        @Size(max = 1000) String description,
        Boolean active) {}

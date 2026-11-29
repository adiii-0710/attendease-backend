package com.attendease.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record RelationshipRequest(@NotNull UUID userId, @NotNull UUID subjectId) {}

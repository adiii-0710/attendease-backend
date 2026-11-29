package com.attendease.dto;

import java.util.UUID;

public record RelationshipResponse(UUID id, UUID userId, String userName, String userEmail,
                                   UUID subjectId, String subjectName, String subjectCode) {}

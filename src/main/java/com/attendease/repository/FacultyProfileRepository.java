package com.attendease.repository;

import com.attendease.entity.FacultyProfile;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FacultyProfileRepository extends JpaRepository<FacultyProfile, UUID> {
    Optional<FacultyProfile> findByUserId(UUID userId);
}

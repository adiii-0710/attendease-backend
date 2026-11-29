package com.attendease.repository;

import com.attendease.entity.AttendanceSession;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceSessionRepository extends JpaRepository<AttendanceSession, UUID> {
    boolean existsBySubjectIdAndSessionDate(UUID subjectId, LocalDate sessionDate);
    List<AttendanceSession> findAllBySubjectIdOrderBySessionDateDesc(UUID subjectId);
    long countBySubjectId(UUID subjectId);
}

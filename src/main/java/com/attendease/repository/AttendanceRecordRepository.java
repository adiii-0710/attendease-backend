package com.attendease.repository;

import com.attendease.entity.AttendanceRecord;
import java.util.List;
import java.util.UUID;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, UUID> {
    List<AttendanceRecord> findAllBySessionId(UUID sessionId);
    Optional<AttendanceRecord> findBySessionIdAndStudentId(UUID sessionId, UUID studentId);
    List<AttendanceRecord> findAllByStudentId(UUID studentId);
    boolean existsBySessionIdAndStudentId(UUID sessionId, UUID studentId);
    boolean existsByStudent_IdAndSession_Subject_Id(UUID studentId, UUID subjectId);
}

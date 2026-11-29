package com.attendease.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "attendance_records", uniqueConstraints = @UniqueConstraint(name = "uk_record_session_student", columnNames = {"session_id", "student_id"}),
        indexes = @Index(name = "ix_record_student", columnList = "student_id"))
public class AttendanceRecord extends AuditedEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private AttendanceSession session;

    @ManyToOne(optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private StudentProfile student;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private AttendanceStatus status;

    protected AttendanceRecord() {}
    public AttendanceRecord(AttendanceSession session, StudentProfile student, AttendanceStatus status) {
        this.session = session;
        this.student = student;
        this.status = status;
    }
    public AttendanceSession getSession() { return session; }
    public StudentProfile getStudent() { return student; }
    public AttendanceStatus getStatus() { return status; }
    public void setStatus(AttendanceStatus status) { this.status = status; }
}

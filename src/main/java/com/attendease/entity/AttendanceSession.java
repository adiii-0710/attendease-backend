package com.attendease.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;

@Entity
@Table(name = "attendance_sessions", uniqueConstraints = @UniqueConstraint(name = "uk_session_subject_date", columnNames = {"subject_id", "session_date"}),
        indexes = @Index(name = "ix_session_subject_date", columnList = "subject_id, session_date"))
public class AttendanceSession extends AuditedEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @Column(name = "session_date", nullable = false)
    private LocalDate sessionDate;

    @Column(length = 500)
    private String note;

    @ManyToOne(optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private AppUser createdBy;

    protected AttendanceSession() {}
    public AttendanceSession(Subject subject, LocalDate sessionDate, String note, AppUser createdBy) {
        this.subject = subject;
        this.sessionDate = sessionDate;
        this.note = note;
        this.createdBy = createdBy;
    }
    public Subject getSubject() { return subject; }
    public LocalDate getSessionDate() { return sessionDate; }
    public String getNote() { return note; }
    public AppUser getCreatedBy() { return createdBy; }
}

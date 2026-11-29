package com.attendease.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "enrollments", uniqueConstraints = @UniqueConstraint(name = "uk_enrollment_student_subject", columnNames = {"student_id", "subject_id"}),
        indexes = @Index(name = "ix_enrollment_subject", columnList = "subject_id"))
public class Enrollment extends AuditedEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private StudentProfile student;

    @ManyToOne(optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    protected Enrollment() {}
    public Enrollment(StudentProfile student, Subject subject) {
        this.student = student;
        this.subject = subject;
    }
    public StudentProfile getStudent() { return student; }
    public Subject getSubject() { return subject; }
}

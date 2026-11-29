package com.attendease.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "faculty_assignments", uniqueConstraints = @UniqueConstraint(name = "uk_assignment_faculty_subject", columnNames = {"faculty_id", "subject_id"}),
        indexes = @Index(name = "ix_assignment_subject", columnList = "subject_id"))
public class FacultyAssignment extends AuditedEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "faculty_id", nullable = false)
    private FacultyProfile faculty;

    @ManyToOne(optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    protected FacultyAssignment() {}
    public FacultyAssignment(FacultyProfile faculty, Subject subject) {
        this.faculty = faculty;
        this.subject = subject;
    }
    public FacultyProfile getFaculty() { return faculty; }
    public Subject getSubject() { return subject; }
}

package com.attendease.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "subjects", uniqueConstraints = @UniqueConstraint(name = "uk_subjects_code", columnNames = "subject_code"),
        indexes = @Index(name = "ix_subjects_code", columnList = "subject_code"))
public class Subject extends AuditedEntity {

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "subject_code", nullable = false, length = 24)
    private String subjectCode;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private boolean active = true;

    protected Subject() {}
    public Subject(String name, String subjectCode, String description) {
        this.name = name;
        this.subjectCode = subjectCode;
        this.description = description;
    }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSubjectCode() { return subjectCode; }
    public void setSubjectCode(String subjectCode) { this.subjectCode = subjectCode; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}

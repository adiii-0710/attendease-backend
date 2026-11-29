package com.attendease.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "student_profiles", uniqueConstraints = @UniqueConstraint(name = "uk_student_profiles_user", columnNames = "user_id"))
public class StudentProfile extends AuditedEntity {

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private AppUser user;

    protected StudentProfile() {}
    public StudentProfile(AppUser user) { this.user = user; }
    public AppUser getUser() { return user; }
}

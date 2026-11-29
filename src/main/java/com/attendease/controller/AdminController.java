package com.attendease.controller;

import com.attendease.dto.CreateUserRequest;
import com.attendease.dto.AdminDashboardResponse;
import com.attendease.dto.RelationshipRequest;
import com.attendease.dto.RelationshipResponse;
import com.attendease.dto.SubjectRequest;
import com.attendease.dto.SubjectResponse;
import com.attendease.dto.UpdateUserRequest;
import com.attendease.dto.UserResponse;
import com.attendease.service.AdminService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService admin;
    public AdminController(AdminService admin) { this.admin = admin; }

    @GetMapping("/dashboard")
    public AdminDashboardResponse dashboard() { return admin.dashboard(); }

    @GetMapping("/users")
    public List<UserResponse> users() { return admin.listUsers(); }

    @PostMapping("/users")
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        UserResponse created = admin.createUser(request);
        return ResponseEntity.created(URI.create("/api/admin/users/" + created.id())).body(created);
    }

    @PutMapping("/users/{id}")
    public UserResponse updateUser(@PathVariable UUID id, @Valid @RequestBody UpdateUserRequest request) {
        return admin.updateUser(id, request);
    }

    @GetMapping("/subjects")
    public List<SubjectResponse> subjects() { return admin.listSubjects(); }

    @PostMapping("/subjects")
    public ResponseEntity<SubjectResponse> createSubject(@Valid @RequestBody SubjectRequest request) {
        SubjectResponse created = admin.createSubject(request);
        return ResponseEntity.created(URI.create("/api/admin/subjects/" + created.id())).body(created);
    }

    @PutMapping("/subjects/{id}")
    public SubjectResponse updateSubject(@PathVariable UUID id, @Valid @RequestBody SubjectRequest request) {
        return admin.updateSubject(id, request);
    }

    @GetMapping("/assignments")
    public List<RelationshipResponse> assignments() { return admin.listAssignments(); }

    @PostMapping("/assignments")
    public ResponseEntity<RelationshipResponse> assignFaculty(@Valid @RequestBody RelationshipRequest request) {
        var created = admin.createAssignment(request);
        return ResponseEntity.created(URI.create("/api/admin/assignments/" + created.id())).body(created);
    }

    @DeleteMapping("/assignments/{id}")
    public ResponseEntity<Void> removeAssignment(@PathVariable UUID id) {
        admin.deleteAssignment(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/enrollments")
    public List<RelationshipResponse> enrollments() { return admin.listEnrollments(); }

    @PostMapping("/enrollments")
    public ResponseEntity<RelationshipResponse> enrollStudent(@Valid @RequestBody RelationshipRequest request) {
        var created = admin.createEnrollment(request);
        return ResponseEntity.created(URI.create("/api/admin/enrollments/" + created.id())).body(created);
    }

    @DeleteMapping("/enrollments/{id}")
    public ResponseEntity<Void> removeEnrollment(@PathVariable UUID id) {
        admin.deleteEnrollment(id);
        return ResponseEntity.noContent().build();
    }
}

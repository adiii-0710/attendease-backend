package com.attendease.controller;

import com.attendease.dto.AttendanceSessionResponse;
import com.attendease.dto.CreateSessionRequest;
import com.attendease.dto.FacultyRecordResponse;
import com.attendease.dto.FacultyDashboardSubject;
import com.attendease.dto.MarkAttendanceRequest;
import com.attendease.dto.SubjectResponse;
import com.attendease.dto.UserResponse;
import com.attendease.security.UserPrincipal;
import com.attendease.service.FacultyService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@PreAuthorize("hasRole('FACULTY')")
public class FacultyController {

    private final FacultyService faculty;
    public FacultyController(FacultyService faculty) { this.faculty = faculty; }

    @GetMapping("/api/faculty/dashboard")
    public List<FacultyDashboardSubject> dashboard(@AuthenticationPrincipal UserPrincipal actor) {
        return faculty.dashboard(actor);
    }

    @GetMapping("/api/faculty/subjects")
    public List<SubjectResponse> subjects(@AuthenticationPrincipal UserPrincipal actor) {
        return faculty.assignedSubjects(actor);
    }

    @GetMapping("/api/faculty/subjects/{subjectId}/students")
    public List<UserResponse> students(@AuthenticationPrincipal UserPrincipal actor, @PathVariable UUID subjectId) {
        return faculty.enrolledStudents(actor, subjectId);
    }

    @GetMapping("/api/faculty/subjects/{subjectId}/sessions")
    public List<AttendanceSessionResponse> sessions(@AuthenticationPrincipal UserPrincipal actor, @PathVariable UUID subjectId) {
        return faculty.sessionsForSubject(actor, subjectId);
    }

    @PostMapping("/api/attendance-sessions")
    public ResponseEntity<AttendanceSessionResponse> createSession(@AuthenticationPrincipal UserPrincipal actor,
                                                                    @Valid @RequestBody CreateSessionRequest request) {
        AttendanceSessionResponse created = faculty.createSession(actor, request);
        return ResponseEntity.created(URI.create("/api/attendance-sessions/" + created.id())).body(created);
    }

    @GetMapping("/api/attendance-sessions/{sessionId}/records")
    public List<FacultyRecordResponse> records(@AuthenticationPrincipal UserPrincipal actor, @PathVariable UUID sessionId) {
        return faculty.sessionRecords(actor, sessionId);
    }

    @PutMapping("/api/attendance-sessions/{sessionId}/records")
    public List<FacultyRecordResponse> markAttendance(@AuthenticationPrincipal UserPrincipal actor,
                                                       @PathVariable UUID sessionId,
                                                       @Valid @RequestBody MarkAttendanceRequest request) {
        return faculty.recordAttendance(actor, sessionId, request);
    }
}

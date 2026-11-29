package com.attendease.controller;

import com.attendease.dto.AcademicTaskResponse;
import com.attendease.dto.AttendanceHistoryItem;
import com.attendease.dto.AttendanceSummaryResponse;
import com.attendease.dto.StudentDashboardResponse;
import com.attendease.dto.TaskCreateRequest;
import com.attendease.dto.TaskRequest;
import com.attendease.entity.TaskStatus;
import com.attendease.security.UserPrincipal;
import com.attendease.service.StudentService;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/student")
@PreAuthorize("hasRole('STUDENT')")
public class StudentController {

    private final StudentService student;
    public StudentController(StudentService student) { this.student = student; }

    @GetMapping("/dashboard")
    public StudentDashboardResponse dashboard(@AuthenticationPrincipal UserPrincipal actor) {
        return student.dashboard(actor);
    }

    @GetMapping("/attendance")
    public AttendanceSummaryResponse attendance(@AuthenticationPrincipal UserPrincipal actor,
                                                @RequestParam(required = false) UUID subjectId) {
        return student.attendance(actor, subjectId);
    }

    @GetMapping("/attendance/history")
    public List<AttendanceHistoryItem> history(@AuthenticationPrincipal UserPrincipal actor,
                                                @RequestParam(required = false) UUID subjectId,
                                                @RequestParam(required = false) LocalDate from,
                                                @RequestParam(required = false) LocalDate to) {
        return student.history(actor, subjectId, from, to);
    }

    @GetMapping("/tasks")
    public List<AcademicTaskResponse> tasks(@AuthenticationPrincipal UserPrincipal actor,
                                            @RequestParam(required = false) TaskStatus status,
                                            @RequestParam(required = false) Boolean overdue) {
        return student.listTasks(actor, status, overdue);
    }

    @PostMapping("/tasks")
    public ResponseEntity<AcademicTaskResponse> createTask(@AuthenticationPrincipal UserPrincipal actor,
                                                            @Valid @RequestBody TaskCreateRequest request) {
        AcademicTaskResponse created = student.createTask(actor, request);
        return ResponseEntity.created(URI.create("/api/student/tasks/" + created.id())).body(created);
    }

    @PutMapping("/tasks/{taskId}")
    public AcademicTaskResponse updateTask(@AuthenticationPrincipal UserPrincipal actor,
                                           @PathVariable UUID taskId,
                                           @Valid @RequestBody TaskRequest request) {
        return student.updateTask(actor, taskId, request);
    }

    @DeleteMapping("/tasks/{taskId}")
    public ResponseEntity<Void> deleteTask(@AuthenticationPrincipal UserPrincipal actor, @PathVariable UUID taskId) {
        student.deleteTask(actor, taskId);
        return ResponseEntity.noContent().build();
    }
}

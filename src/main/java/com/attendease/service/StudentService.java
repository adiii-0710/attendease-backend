package com.attendease.service;

import com.attendease.dto.AcademicTaskResponse;
import com.attendease.dto.AttendanceHistoryItem;
import com.attendease.dto.AttendanceSummaryResponse;
import com.attendease.dto.StudentDashboardResponse;
import com.attendease.dto.SubjectAttendanceSummary;
import com.attendease.dto.TaskCreateRequest;
import com.attendease.dto.TaskRequest;
import com.attendease.entity.AcademicTask;
import com.attendease.entity.AttendanceRecord;
import com.attendease.entity.AttendanceStatus;
import com.attendease.entity.StudentProfile;
import com.attendease.entity.TaskStatus;
import com.attendease.exception.NotFoundException;
import com.attendease.repository.AcademicTaskRepository;
import com.attendease.repository.AttendanceRecordRepository;
import com.attendease.repository.EnrollmentRepository;
import com.attendease.repository.StudentProfileRepository;
import com.attendease.security.UserPrincipal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentService {

    private final StudentProfileRepository students;
    private final EnrollmentRepository enrollments;
    private final AttendanceRecordRepository records;
    private final AcademicTaskRepository tasks;

    public StudentService(StudentProfileRepository students, EnrollmentRepository enrollments,
                          AttendanceRecordRepository records, AcademicTaskRepository tasks) {
        this.students = students;
        this.enrollments = enrollments;
        this.records = records;
        this.tasks = tasks;
    }

    @Transactional(readOnly = true)
    public AttendanceSummaryResponse attendance(UserPrincipal actor, UUID subjectId) {
        StudentProfile student = requireStudent(actor);
        return attendanceFor(student, subjectId);
    }

    @Transactional(readOnly = true)
    public List<AttendanceHistoryItem> history(UserPrincipal actor, UUID subjectId, LocalDate from, LocalDate to) {
        StudentProfile student = requireStudent(actor);
        if (from != null && to != null && from.isAfter(to)) throw new IllegalArgumentException("The from date must not be after the to date.");
        return records.findAllByStudentId(student.getId()).stream()
                .filter(record -> subjectId == null || record.getSession().getSubject().getId().equals(subjectId))
                .filter(record -> from == null || !record.getSession().getSessionDate().isBefore(from))
                .filter(record -> to == null || !record.getSession().getSessionDate().isAfter(to))
                .map(StudentService::historyItem)
                .sorted(Comparator.comparing(AttendanceHistoryItem::sessionDate).reversed())
                .toList();
    }

    @Transactional(readOnly = true)
    public StudentDashboardResponse dashboard(UserPrincipal actor) {
        StudentProfile student = requireStudent(actor);
        AttendanceSummaryResponse summary = attendanceFor(student, null);
        List<AcademicTask> allTasks = tasks.findAllByStudentIdOrderByDueDateAsc(student.getId());
        LocalDate today = LocalDate.now();
        int overdueCount = (int) allTasks.stream().filter(task -> task.getStatus() == TaskStatus.PENDING && task.getDueDate().isBefore(today)).count();
        List<AcademicTaskResponse> upcoming = allTasks.stream()
                .filter(task -> task.getStatus() == TaskStatus.PENDING && !task.getDueDate().isBefore(today))
                .limit(5).map(AcademicTaskResponse::from).toList();
        return new StudentDashboardResponse(summary.subjectCount(), summary.attended(), summary.total(), summary.percentage(),
                summary.subjects(), upcoming, overdueCount);
    }

    @Transactional(readOnly = true)
    public List<AcademicTaskResponse> listTasks(UserPrincipal actor, TaskStatus status, Boolean overdue) {
        StudentProfile student = requireStudent(actor);
        LocalDate today = LocalDate.now();
        return tasks.findAllByStudentIdOrderByDueDateAsc(student.getId()).stream()
                .filter(task -> status == null || task.getStatus() == status)
                .filter(task -> overdue == null || overdue == (task.getStatus() == TaskStatus.PENDING && task.getDueDate().isBefore(today)))
                .map(AcademicTaskResponse::from).toList();
    }

    @Transactional
    public AcademicTaskResponse createTask(UserPrincipal actor, TaskCreateRequest request) {
        StudentProfile student = requireStudent(actor);
        AcademicTask created = tasks.save(new AcademicTask(student, request.title().trim(), clean(request.description()), request.dueDate()));
        return AcademicTaskResponse.from(created);
    }

    @Transactional
    public AcademicTaskResponse updateTask(UserPrincipal actor, UUID taskId, TaskRequest request) {
        StudentProfile student = requireStudent(actor);
        AcademicTask task = tasks.findByIdAndStudentId(taskId, student.getId())
                .orElseThrow(() -> new NotFoundException("Task was not found."));
        task.setTitle(request.title().trim());
        task.setDescription(clean(request.description()));
        task.setDueDate(request.dueDate());
        task.setStatus(request.status());
        return AcademicTaskResponse.from(tasks.save(task));
    }

    @Transactional
    public void deleteTask(UserPrincipal actor, UUID taskId) {
        StudentProfile student = requireStudent(actor);
        AcademicTask task = tasks.findByIdAndStudentId(taskId, student.getId())
                .orElseThrow(() -> new NotFoundException("Task was not found."));
        tasks.delete(task);
    }

    private AttendanceSummaryResponse attendanceFor(StudentProfile student, UUID subjectId) {
        var studentEnrollments = enrollments.findAllByStudentId(student.getId()).stream()
                .filter(enrollment -> subjectId == null || enrollment.getSubject().getId().equals(subjectId)).toList();
        if (subjectId != null && studentEnrollments.isEmpty()) throw new NotFoundException("Enrolled subject was not found.");
        List<AttendanceRecord> studentRecords = records.findAllByStudentId(student.getId());
        List<SubjectAttendanceSummary> bySubject = studentEnrollments.stream().map(enrollment -> {
            var subject = enrollment.getSubject();
            List<AttendanceRecord> rows = studentRecords.stream()
                    .filter(record -> record.getSession().getSubject().getId().equals(subject.getId())).toList();
            int total = rows.size();
            int absent = (int) rows.stream().filter(row -> row.getStatus() == AttendanceStatus.ABSENT).count();
            int late = (int) rows.stream().filter(row -> row.getStatus() == AttendanceStatus.LATE).count();
            int attended = total - absent;
            Double percent = total == 0 ? null : attended * 100.0 / total;
            return new SubjectAttendanceSummary(subject.getId(), subject.getSubjectCode(), subject.getName(),
                    attended, total, absent, late, percent);
        }).sorted(Comparator.comparing(SubjectAttendanceSummary::subjectCode)).toList();
        int total = bySubject.stream().mapToInt(SubjectAttendanceSummary::total).sum();
        int attended = bySubject.stream().mapToInt(SubjectAttendanceSummary::attended).sum();
        Double percent = total == 0 ? null : attended * 100.0 / total;
        return new AttendanceSummaryResponse(bySubject.size(), attended, total, percent, bySubject);
    }

    private StudentProfile requireStudent(UserPrincipal actor) {
        return students.findByUserId(actor.userId()).orElseThrow(() -> new NotFoundException("Student profile was not found."));
    }

    private static AttendanceHistoryItem historyItem(AttendanceRecord record) {
        var subject = record.getSession().getSubject();
        return new AttendanceHistoryItem(record.getSession().getId(), subject.getId(), subject.getSubjectCode(),
                subject.getName(), record.getSession().getSessionDate(), record.getStatus());
    }

    private String clean(String text) { return text == null || text.isBlank() ? null : text.trim(); }
}

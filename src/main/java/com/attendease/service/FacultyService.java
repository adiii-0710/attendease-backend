package com.attendease.service;

import com.attendease.dto.AttendanceMark;
import com.attendease.dto.AttendanceSessionResponse;
import com.attendease.dto.CreateSessionRequest;
import com.attendease.dto.FacultyRecordResponse;
import com.attendease.dto.FacultyDashboardSubject;
import com.attendease.dto.MarkAttendanceRequest;
import com.attendease.dto.SubjectResponse;
import com.attendease.dto.UserResponse;
import com.attendease.entity.AttendanceRecord;
import com.attendease.entity.AttendanceSession;
import com.attendease.entity.Enrollment;
import com.attendease.entity.FacultyProfile;
import com.attendease.entity.StudentProfile;
import com.attendease.entity.Subject;
import com.attendease.exception.ConflictException;
import com.attendease.exception.NotFoundException;
import com.attendease.repository.AttendanceRecordRepository;
import com.attendease.repository.AttendanceSessionRepository;
import com.attendease.repository.EnrollmentRepository;
import com.attendease.repository.FacultyAssignmentRepository;
import com.attendease.repository.FacultyProfileRepository;
import com.attendease.repository.StudentProfileRepository;
import com.attendease.repository.SubjectRepository;
import com.attendease.security.UserPrincipal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FacultyService {

    private final FacultyProfileRepository faculty;
    private final FacultyAssignmentRepository assignments;
    private final StudentProfileRepository students;
    private final SubjectRepository subjects;
    private final EnrollmentRepository enrollments;
    private final AttendanceSessionRepository sessions;
    private final AttendanceRecordRepository records;

    public FacultyService(FacultyProfileRepository faculty, FacultyAssignmentRepository assignments,
                          StudentProfileRepository students, SubjectRepository subjects, EnrollmentRepository enrollments,
                          AttendanceSessionRepository sessions, AttendanceRecordRepository records) {
        this.faculty = faculty;
        this.assignments = assignments;
        this.students = students;
        this.subjects = subjects;
        this.enrollments = enrollments;
        this.sessions = sessions;
        this.records = records;
    }

    @Transactional(readOnly = true)
    public List<SubjectResponse> assignedSubjects(UserPrincipal actor) {
        FacultyProfile profile = requireFaculty(actor);
        return assignments.findAllByFacultyId(profile.getId()).stream()
                .map(assignment -> SubjectResponse.from(assignment.getSubject())).toList();
    }

    @Transactional(readOnly = true)
    public List<FacultyDashboardSubject> dashboard(UserPrincipal actor) {
        FacultyProfile profile = requireFaculty(actor);
        return assignments.findAllByFacultyId(profile.getId()).stream().map(assignment -> {
            Subject subject = assignment.getSubject();
            return new FacultyDashboardSubject(subject.getId(), subject.getSubjectCode(), subject.getName(),
                    enrollments.countBySubjectId(subject.getId()), sessions.countBySubjectId(subject.getId()));
        }).toList();
    }

    @Transactional(readOnly = true)
    public List<UserResponse> enrolledStudents(UserPrincipal actor, UUID subjectId) {
        FacultyProfile profile = requireFaculty(actor);
        requireAssignment(profile, subjectId);
        return enrollments.findAllBySubjectId(subjectId).stream()
                .map(Enrollment::getStudent).map(StudentProfile::getUser).map(UserResponse::from)
                .sorted(Comparator.comparing(UserResponse::name)).toList();
    }

    @Transactional
    public AttendanceSessionResponse createSession(UserPrincipal actor, CreateSessionRequest request) {
        FacultyProfile profile = requireFaculty(actor);
        Subject subject = requireAssignment(profile, request.subjectId());
        if (!subject.isActive()) throw new ConflictException("An inactive subject cannot receive a new session.");
        if (request.sessionDate().isAfter(LocalDate.now())) throw new ConflictException("A session date cannot be in the future.");
        if (sessions.existsBySubjectIdAndSessionDate(subject.getId(), request.sessionDate())) {
            throw new ConflictException("A session already exists for this subject and date.");
        }
        var owner = profile.getUser();
        return AttendanceSessionResponse.from(sessions.save(new AttendanceSession(subject, request.sessionDate(), clean(request.note()), owner)));
    }

    @Transactional(readOnly = true)
    public List<AttendanceSessionResponse> sessionsForSubject(UserPrincipal actor, UUID subjectId) {
        FacultyProfile profile = requireFaculty(actor);
        requireAssignment(profile, subjectId);
        return sessions.findAllBySubjectIdOrderBySessionDateDesc(subjectId).stream().map(AttendanceSessionResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<FacultyRecordResponse> sessionRecords(UserPrincipal actor, UUID sessionId) {
        AttendanceSession session = requireSession(sessionId);
        requireAssignment(requireFaculty(actor), session.getSubject().getId());
        return records.findAllBySessionId(sessionId).stream().map(FacultyRecordResponse::from)
                .sorted(Comparator.comparing(FacultyRecordResponse::studentName)).toList();
    }

    @Transactional
    public List<FacultyRecordResponse> recordAttendance(UserPrincipal actor, UUID sessionId, MarkAttendanceRequest request) {
        AttendanceSession session = requireSession(sessionId);
        requireAssignment(requireFaculty(actor), session.getSubject().getId());
        List<Enrollment> roster = enrollments.findAllBySubjectId(session.getSubject().getId());
        Map<UUID, StudentProfile> enrolled = roster.stream().map(Enrollment::getStudent)
                .collect(Collectors.toMap(student -> student.getUser().getId(), Function.identity()));
        Map<UUID, AttendanceMark> submitted = request.records().stream()
                .collect(Collectors.toMap(AttendanceMark::studentId, Function.identity(), (first, second) -> {
                    throw new ConflictException("A student appears more than once in this attendance submission.");
                }));
        if (submitted.size() != enrolled.size() || !submitted.keySet().equals(enrolled.keySet())) {
            throw new ConflictException("Submit exactly one attendance status for every currently enrolled student.");
        }

        List<AttendanceRecord> saved = submitted.values().stream().map(mark -> {
            StudentProfile student = enrolled.get(mark.studentId());
            AttendanceRecord record = records.findBySessionIdAndStudentId(sessionId, student.getId())
                    .orElseGet(() -> new AttendanceRecord(session, student, mark.status()));
            record.setStatus(mark.status());
            return records.save(record);
        }).toList();
        return saved.stream().map(FacultyRecordResponse::from)
                .sorted(Comparator.comparing(FacultyRecordResponse::studentName)).toList();
    }

    private FacultyProfile requireFaculty(UserPrincipal actor) {
        return faculty.findByUserId(actor.userId()).orElseThrow(() -> new NotFoundException("Faculty profile was not found."));
    }

    private Subject requireAssignment(FacultyProfile profile, UUID subjectId) {
        if (!assignments.existsByFacultyIdAndSubjectId(profile.getId(), subjectId)) {
            throw new AccessDeniedException("You are not assigned to this subject.");
        }
        return subjects.findById(subjectId).orElseThrow(() -> new NotFoundException("Subject was not found."));
    }

    private AttendanceSession requireSession(UUID sessionId) {
        return sessions.findById(sessionId).orElseThrow(() -> new NotFoundException("Attendance session was not found."));
    }

    private String clean(String text) { return text == null || text.isBlank() ? null : text.trim(); }
}

package com.attendease.service;

import com.attendease.dto.CreateUserRequest;
import com.attendease.dto.AdminDashboardResponse;
import com.attendease.dto.RelationshipRequest;
import com.attendease.dto.RelationshipResponse;
import com.attendease.dto.SubjectRequest;
import com.attendease.dto.SubjectResponse;
import com.attendease.dto.UpdateUserRequest;
import com.attendease.dto.UserResponse;
import com.attendease.entity.AppUser;
import com.attendease.entity.Enrollment;
import com.attendease.entity.FacultyAssignment;
import com.attendease.entity.Subject;
import com.attendease.entity.UserRole;
import com.attendease.exception.ConflictException;
import com.attendease.exception.NotFoundException;
import com.attendease.repository.AcademicTaskRepository;
import com.attendease.repository.AppUserRepository;
import com.attendease.repository.AttendanceRecordRepository;
import com.attendease.repository.EnrollmentRepository;
import com.attendease.repository.FacultyAssignmentRepository;
import com.attendease.repository.FacultyProfileRepository;
import com.attendease.repository.StudentProfileRepository;
import com.attendease.repository.SubjectRepository;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    private final AppUserRepository users;
    private final SubjectRepository subjects;
    private final StudentProfileRepository students;
    private final FacultyProfileRepository faculty;
    private final EnrollmentRepository enrollments;
    private final FacultyAssignmentRepository assignments;
    private final AttendanceRecordRepository attendanceRecords;
    private final PasswordEncoder passwords;

    public AdminService(AppUserRepository users, SubjectRepository subjects, StudentProfileRepository students,
                        FacultyProfileRepository faculty, EnrollmentRepository enrollments,
                        FacultyAssignmentRepository assignments, AttendanceRecordRepository attendanceRecords,
                        PasswordEncoder passwords) {
        this.users = users;
        this.subjects = subjects;
        this.students = students;
        this.faculty = faculty;
        this.enrollments = enrollments;
        this.assignments = assignments;
        this.attendanceRecords = attendanceRecords;
        this.passwords = passwords;
    }

    @Transactional(readOnly = true)
    public AdminDashboardResponse dashboard() {
        return new AdminDashboardResponse(users.count(), users.countByActiveTrue(), subjects.count(),
                subjects.countByActiveTrue(), assignments.count(), enrollments.count());
    }

    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        return users.findAll(Sort.by("name")).stream().map(UserResponse::from).toList();
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        String email = normalizeEmail(request.email());
        if (users.existsByEmailIgnoreCase(email)) throw new ConflictException("An account already uses that email.");
        AppUser user = users.saveAndFlush(new AppUser(request.name().trim(), email,
                passwords.encode(request.initialPassword()), request.role(), request.active() == null || request.active()));
        if (user.getRole() == UserRole.STUDENT) students.save(new com.attendease.entity.StudentProfile(user));
        if (user.getRole() == UserRole.FACULTY) faculty.save(new com.attendease.entity.FacultyProfile(user));
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse updateUser(UUID id, UpdateUserRequest request) {
        AppUser user = users.findById(id).orElseThrow(() -> new NotFoundException("User was not found."));
        String email = normalizeEmail(request.email());
        users.findByEmailIgnoreCase(email).filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> { throw new ConflictException("An account already uses that email."); });
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setActive(request.active());
        return UserResponse.from(users.save(user));
    }

    @Transactional(readOnly = true)
    public List<SubjectResponse> listSubjects() {
        return subjects.findAll(Sort.by("subjectCode")).stream().map(SubjectResponse::from).toList();
    }

    @Transactional
    public SubjectResponse createSubject(SubjectRequest request) {
        String code = normalizeCode(request.subjectCode());
        if (subjects.existsBySubjectCodeIgnoreCase(code)) throw new ConflictException("A subject already uses that code.");
        Subject subject = new Subject(request.name().trim(), code, clean(request.description()));
        if (request.active() != null) subject.setActive(request.active());
        return SubjectResponse.from(subjects.save(subject));
    }

    @Transactional
    public SubjectResponse updateSubject(UUID id, SubjectRequest request) {
        Subject subject = subjects.findById(id).orElseThrow(() -> new NotFoundException("Subject was not found."));
        String code = normalizeCode(request.subjectCode());
        subjects.findBySubjectCodeIgnoreCase(code).filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> { throw new ConflictException("A subject already uses that code."); });
        subject.setName(request.name().trim());
        subject.setSubjectCode(code);
        subject.setDescription(clean(request.description()));
        if (request.active() != null) subject.setActive(request.active());
        return SubjectResponse.from(subjects.save(subject));
    }

    @Transactional(readOnly = true)
    public List<RelationshipResponse> listAssignments() {
        return assignments.findAll(Sort.by("createdAt")).stream().map(this::assignmentResponse).toList();
    }

    @Transactional
    public RelationshipResponse createAssignment(RelationshipRequest request) {
        var person = users.findById(request.userId()).orElseThrow(() -> new NotFoundException("Faculty user was not found."));
        if (person.getRole() != UserRole.FACULTY) throw new ConflictException("The selected user is not faculty.");
        var profile = faculty.findByUserId(person.getId()).orElseThrow(() -> new ConflictException("Faculty profile is missing."));
        Subject subject = subjects.findById(request.subjectId()).orElseThrow(() -> new NotFoundException("Subject was not found."));
        if (assignments.existsByFacultyIdAndSubjectId(profile.getId(), subject.getId())) throw new ConflictException("Faculty is already assigned to this subject.");
        return assignmentResponse(assignments.save(new FacultyAssignment(profile, subject)));
    }

    @Transactional
    public void deleteAssignment(UUID id) {
        FacultyAssignment assignment = assignments.findById(id).orElseThrow(() -> new NotFoundException("Faculty assignment was not found."));
        assignments.delete(assignment);
    }

    @Transactional(readOnly = true)
    public List<RelationshipResponse> listEnrollments() {
        return enrollments.findAll(Sort.by("createdAt")).stream().map(this::enrollmentResponse).toList();
    }

    @Transactional
    public RelationshipResponse createEnrollment(RelationshipRequest request) {
        AppUser person = users.findById(request.userId()).orElseThrow(() -> new NotFoundException("Student user was not found."));
        if (person.getRole() != UserRole.STUDENT) throw new ConflictException("The selected user is not a student.");
        var profile = students.findByUserId(person.getId()).orElseThrow(() -> new ConflictException("Student profile is missing."));
        Subject subject = subjects.findById(request.subjectId()).orElseThrow(() -> new NotFoundException("Subject was not found."));
        if (enrollments.existsByStudentIdAndSubjectId(profile.getId(), subject.getId())) throw new ConflictException("Student is already enrolled in this subject.");
        return enrollmentResponse(enrollments.save(new Enrollment(profile, subject)));
    }

    @Transactional
    public void deleteEnrollment(UUID id) {
        Enrollment enrollment = enrollments.findById(id).orElseThrow(() -> new NotFoundException("Enrollment was not found."));
        if (attendanceRecords.existsByStudent_IdAndSession_Subject_Id(enrollment.getStudent().getId(), enrollment.getSubject().getId())) {
            throw new ConflictException("This enrollment has attendance history and cannot be removed.");
        }
        enrollments.delete(enrollment);
    }

    private RelationshipResponse assignmentResponse(FacultyAssignment assignment) {
        var user = assignment.getFaculty().getUser();
        var subject = assignment.getSubject();
        return new RelationshipResponse(assignment.getId(), user.getId(), user.getName(), user.getEmail(),
                subject.getId(), subject.getName(), subject.getSubjectCode());
    }

    private RelationshipResponse enrollmentResponse(Enrollment enrollment) {
        var user = enrollment.getStudent().getUser();
        var subject = enrollment.getSubject();
        return new RelationshipResponse(enrollment.getId(), user.getId(), user.getName(), user.getEmail(),
                subject.getId(), subject.getName(), subject.getSubjectCode());
    }

    private String normalizeEmail(String email) { return email.trim().toLowerCase(Locale.ROOT); }
    private String normalizeCode(String code) { return code.trim().toUpperCase(Locale.ROOT); }
    private String clean(String text) { return text == null || text.isBlank() ? null : text.trim(); }
}

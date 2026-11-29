package com.attendease.config;

import com.attendease.entity.AcademicTask;
import com.attendease.entity.AppUser;
import com.attendease.entity.AttendanceRecord;
import com.attendease.entity.AttendanceSession;
import com.attendease.entity.AttendanceStatus;
import com.attendease.entity.Enrollment;
import com.attendease.entity.FacultyAssignment;
import com.attendease.entity.FacultyProfile;
import com.attendease.entity.StudentProfile;
import com.attendease.entity.Subject;
import com.attendease.entity.UserRole;
import com.attendease.repository.AcademicTaskRepository;
import com.attendease.repository.AppUserRepository;
import com.attendease.repository.AttendanceRecordRepository;
import com.attendease.repository.AttendanceSessionRepository;
import com.attendease.repository.EnrollmentRepository;
import com.attendease.repository.FacultyAssignmentRepository;
import com.attendease.repository.FacultyProfileRepository;
import com.attendease.repository.StudentProfileRepository;
import com.attendease.repository.SubjectRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("demo")
public class DemoDataSeeder implements ApplicationRunner {

    private final AppUserRepository users;
    private final StudentProfileRepository students;
    private final FacultyProfileRepository faculty;
    private final SubjectRepository subjects;
    private final EnrollmentRepository enrollments;
    private final FacultyAssignmentRepository assignments;
    private final AttendanceSessionRepository sessions;
    private final AttendanceRecordRepository records;
    private final AcademicTaskRepository tasks;
    private final PasswordEncoder passwords;
    private final String seedPassword;

    public DemoDataSeeder(AppUserRepository users, StudentProfileRepository students, FacultyProfileRepository faculty,
                          SubjectRepository subjects, EnrollmentRepository enrollments, FacultyAssignmentRepository assignments,
                          AttendanceSessionRepository sessions, AttendanceRecordRepository records, AcademicTaskRepository tasks,
                          PasswordEncoder passwords, @Value("${DEMO_SEED_PASSWORD:}") String seedPassword) {
        this.users = users;
        this.students = students;
        this.faculty = faculty;
        this.subjects = subjects;
        this.enrollments = enrollments;
        this.assignments = assignments;
        this.sessions = sessions;
        this.records = records;
        this.tasks = tasks;
        this.passwords = passwords;
        this.seedPassword = seedPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.existsByEmailIgnoreCase("admin@attendease.local")) return;
        if (seedPassword == null || seedPassword.length() < 12 || seedPassword.length() > 64) {
            throw new IllegalStateException("In the demo profile, set DEMO_SEED_PASSWORD to 12–64 characters.");
        }

        create("Demo Administrator", "admin@attendease.local", UserRole.ADMIN);
        AppUser teacher = create("Asha Faculty", "faculty@attendease.local", UserRole.FACULTY);
        AppUser first = create("Mira Student", "student@attendease.local", UserRole.STUDENT);
        AppUser second = create("Arun Student", "student2@attendease.local", UserRole.STUDENT);
        FacultyProfile facultyProfile = faculty.save(new FacultyProfile(teacher));
        StudentProfile studentOne = students.save(new StudentProfile(first));
        StudentProfile studentTwo = students.save(new StudentProfile(second));
        Subject subject = subjects.save(new Subject("Database Systems", "CS201", "Relational data and SQL"));
        assignments.save(new FacultyAssignment(facultyProfile, subject));
        enrollments.saveAll(List.of(new Enrollment(studentOne, subject), new Enrollment(studentTwo, subject)));

        List<AttendanceStatus[]> attendance = List.of(
                new AttendanceStatus[]{AttendanceStatus.PRESENT, AttendanceStatus.ABSENT},
                new AttendanceStatus[]{AttendanceStatus.PRESENT, AttendanceStatus.PRESENT},
                new AttendanceStatus[]{AttendanceStatus.LATE, AttendanceStatus.PRESENT},
                new AttendanceStatus[]{AttendanceStatus.ABSENT, AttendanceStatus.PRESENT});
        for (int i = 0; i < attendance.size(); i++) {
            AttendanceSession session = sessions.save(new AttendanceSession(subject, LocalDate.now().minusDays(10 - i * 2),
                    "Lecture " + (i + 1), teacher));
            records.saveAll(List.of(
                    new AttendanceRecord(session, studentOne, attendance.get(i)[0]),
                    new AttendanceRecord(session, studentTwo, attendance.get(i)[1])));
        }

        tasks.save(new AcademicTask(studentOne, "Review normalization", "Prepare notes for the lab", LocalDate.now().plusDays(5)));
        tasks.save(new AcademicTask(studentOne, "Submit ER diagram", "Upload the database exercise", LocalDate.now().minusDays(1)));
        tasks.save(new AcademicTask(studentTwo, "Read indexing notes", "Chapter 6", LocalDate.now().plusDays(3)));
    }

    private AppUser create(String name, String email, UserRole role) {
        return users.save(new AppUser(name, email, passwords.encode(seedPassword), role, true));
    }
}

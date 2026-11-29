package com.attendease;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.attendease.entity.AppUser;
import com.attendease.entity.Enrollment;
import com.attendease.entity.FacultyAssignment;
import com.attendease.entity.FacultyProfile;
import com.attendease.entity.StudentProfile;
import com.attendease.entity.Subject;
import com.attendease.entity.UserRole;
import com.attendease.repository.EnrollmentRepository;
import com.attendease.repository.FacultyAssignmentRepository;
import com.attendease.repository.FacultyProfileRepository;
import com.attendease.repository.StudentProfileRepository;
import com.attendease.repository.AppUserRepository;
import com.attendease.repository.SubjectRepository;
import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AttendEaseApplicationTests {

    @Autowired private MockMvc mvc;
    @Autowired private AppUserRepository users;
    @Autowired private StudentProfileRepository students;
    @Autowired private FacultyProfileRepository faculty;
    @Autowired private SubjectRepository subjects;
    @Autowired private EnrollmentRepository enrollments;
    @Autowired private FacultyAssignmentRepository assignments;
    @Autowired private PasswordEncoder passwords;

    @Test
    void loginIssuesJwtAndAdminRoleCanReachAdminApi() throws Exception {
        String email = "admin-" + UUID.randomUUID() + "@example.test";
        users.save(new AppUser("Test Admin", email, passwords.encode("correct-horse-battery"), UserRole.ADMIN, true));

        MvcResult login = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"correct-horse-battery\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.role").value("ADMIN"))
                .andReturn();

        String token = JsonPath.read(login.getResponse().getContentAsString(), "$.token");
        mvc.perform(get("/api/admin/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void unauthenticatedAndWrongRoleRequestsAreRejected() throws Exception {
        mvc.perform(get("/api/admin/users")).andExpect(status().isUnauthorized());

        String email = "student-" + UUID.randomUUID() + "@example.test";
        users.save(new AppUser("Test Student", email, passwords.encode("correct-horse-battery"), UserRole.STUDENT, true));
        MvcResult login = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"correct-horse-battery\"}"))
                .andExpect(status().isOk()).andReturn();
        String token = JsonPath.read(login.getResponse().getContentAsString(), "$.token");
        mvc.perform(get("/api/admin/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void invalidLoginDoesNotAuthenticate() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nobody@example.test\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
    }

    @Test
    void adminCanManageUsersSubjectsAssignmentsAndEnrollments() throws Exception {
        AppUser admin = createUser(UserRole.ADMIN, "Admin");
        String token = login(admin.getEmail());

        String userBody = "{\"name\":\"New Student\",\"email\":\"new-student-" + UUID.randomUUID()
                + "@example.test\",\"initialPassword\":\"correct-horse-battery\",\"role\":\"STUDENT\",\"active\":true}";
        MvcResult newStudent = mvc.perform(post("/api/admin/users").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(userBody))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.passwordHash").doesNotExist()).andReturn();
        String studentId = JsonPath.read(newStudent.getResponse().getContentAsString(), "$.id");
        mvc.perform(post("/api/admin/users").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(userBody))
                .andExpect(status().isConflict());

        AppUser teacher = createUser(UserRole.FACULTY, "Faculty");
        faculty.save(new FacultyProfile(teacher));
        String subjectBody = "{\"name\":\"Data Structures\",\"subjectCode\":\"CS301\",\"description\":\"Core course\"}";
        MvcResult newSubject = mvc.perform(post("/api/admin/subjects").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(subjectBody))
                .andExpect(status().isCreated()).andReturn();
        String subjectId = JsonPath.read(newSubject.getResponse().getContentAsString(), "$.id");
        mvc.perform(post("/api/admin/subjects").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(subjectBody))
                .andExpect(status().isConflict());

        String linkBody = "{\"userId\":\"" + teacher.getId() + "\",\"subjectId\":\"" + subjectId + "\"}";
        mvc.perform(post("/api/admin/assignments").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(linkBody))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/admin/assignments").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(linkBody))
                .andExpect(status().isConflict());

        String enrollmentBody = "{\"userId\":\"" + studentId + "\",\"subjectId\":\"" + subjectId + "\"}";
        mvc.perform(post("/api/admin/enrollments").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(enrollmentBody))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/admin/enrollments").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(enrollmentBody))
                .andExpect(status().isConflict());
    }

    @Test
    void facultyCanMarkAssignedClassAndStudentSeesOwnHistoryAndTasks() throws Exception {
        AppUser teacher = createUser(UserRole.FACULTY, "Faculty");
        AppUser studentUser = createUser(UserRole.STUDENT, "Student");
        AppUser otherTeacher = createUser(UserRole.FACULTY, "Other Faculty");
        StudentProfile student = students.save(new StudentProfile(studentUser));
        FacultyProfile teacherProfile = faculty.save(new FacultyProfile(teacher));
        FacultyProfile otherProfile = faculty.save(new FacultyProfile(otherTeacher));
        Subject subject = subjects.save(new Subject("Databases", "DB-" + UUID.randomUUID().toString().substring(0, 6), null));
        assignments.save(new FacultyAssignment(teacherProfile, subject));
        enrollments.save(new Enrollment(student, subject));

        String teacherToken = login(teacher.getEmail());
        String day = LocalDate.now().minusDays(1).toString();
        MvcResult sessionResult = mvc.perform(post("/api/attendance-sessions")
                        .header("Authorization", "Bearer " + teacherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"subjectId\":\"" + subject.getId() + "\",\"sessionDate\":\"" + day + "\",\"note\":\"Lab\"}"))
                .andExpect(status().isCreated()).andReturn();
        String sessionId = JsonPath.read(sessionResult.getResponse().getContentAsString(), "$.id");

        mvc.perform(post("/api/attendance-sessions")
                        .header("Authorization", "Bearer " + teacherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"subjectId\":\"" + subject.getId() + "\",\"sessionDate\":\"" + day + "\"}"))
                .andExpect(status().isConflict());

        String register = "{\"records\":[{\"studentId\":\"" + studentUser.getId() + "\",\"status\":\"LATE\"}]}";
        mvc.perform(put("/api/attendance-sessions/" + sessionId + "/records")
                        .header("Authorization", "Bearer " + teacherToken)
                        .contentType(MediaType.APPLICATION_JSON).content(register))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].status").value("LATE"));

        String updateToAbsent = "{\"records\":[{\"studentId\":\"" + studentUser.getId() + "\",\"status\":\"ABSENT\"}]}";
        mvc.perform(put("/api/attendance-sessions/" + sessionId + "/records")
                        .header("Authorization", "Bearer " + teacherToken)
                        .contentType(MediaType.APPLICATION_JSON).content(updateToAbsent))
                .andExpect(status().isOk());

        String otherToken = login(otherTeacher.getEmail());
        mvc.perform(get("/api/attendance-sessions/" + sessionId + "/records").header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isForbidden());

        String studentToken = login(studentUser.getEmail());
        mvc.perform(get("/api/student/attendance").header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.attended").value(0)).andExpect(jsonPath("$.subjects[0].absent").value(1));
        mvc.perform(get("/api/student/attendance/history").header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].status").value("ABSENT"));
        mvc.perform(get("/api/student/attendance/history")
                        .param("from", LocalDate.now().toString())
                        .param("to", LocalDate.now().minusDays(1).toString())
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_REQUEST"));

        MvcResult taskResult = mvc.perform(post("/api/student/tasks").header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Submit lab\",\"description\":\"Database worksheet\",\"dueDate\":\"" + day + "\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.overdue").value(true)).andReturn();
        String taskId = JsonPath.read(taskResult.getResponse().getContentAsString(), "$.id");
        String completed = "{\"title\":\"Submit lab\",\"description\":\"Done\",\"dueDate\":\"" + day + "\",\"status\":\"COMPLETED\"}";
        mvc.perform(put("/api/student/tasks/" + taskId).header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON).content(completed))
                .andExpect(status().isOk()).andExpect(jsonPath("$.overdue").value(false));
        mvc.perform(delete("/api/student/tasks/" + taskId).header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isNoContent());

        AppUser otherStudent = createUser(UserRole.STUDENT, "Other Student");
        students.save(new StudentProfile(otherStudent));
        String otherStudentToken = login(otherStudent.getEmail());
        mvc.perform(get("/api/student/attendance").header("Authorization", "Bearer " + otherStudentToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
    }

    private AppUser createUser(UserRole role, String label) {
        String email = label.toLowerCase().replace(' ', '-') + "-" + UUID.randomUUID() + "@example.test";
        return users.save(new AppUser(label, email, passwords.encode("correct-horse-battery"), role, true));
    }

    private String login(String email) throws Exception {
        MvcResult result = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"correct-horse-battery\"}"))
                .andExpect(status().isOk()).andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.token");
    }
}

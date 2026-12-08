
package com.studentportal.student;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository repository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    @SuppressWarnings("unused")
    void clearStudents() {
        repository.deleteAll();
    }

    // Register student
    @Test
    void registerStudent() throws Exception {
        StudentRequest request = createRequest("STU001", "student@example.com");

        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentId").value("STU001"))
                .andExpect(jsonPath("$.firstName").value("Taylor"))
                .andExpect(jsonPath("$.lastName").value("Student"));
    }

    // Get all students
    @Test
    void getAllStudents() throws Exception {
        repository.save(createStudent("STU001", "one@example.com"));

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentId").value("STU001"));
    }

    // Update student
    @Test
    void updateStudent() throws Exception {
        Student saved = repository.save(
                createStudent("STU003", "three@example.com")
        );

        StudentRequest updated = createRequest("STU003", "three@example.com");
        updated = new StudentRequest(
                updated.studentId(),
                "Morgan",
                updated.lastName(),
                updated.dob(),
                updated.gender(),
                updated.email(),
                updated.phone(),
                updated.course(),
                updated.department(),
                updated.year(),
                updated.address(),
                null
        );

        mockMvc.perform(put("/api/students/" + saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Morgan"));
    }

    // Delete student
    @Test
    void deleteStudent() throws Exception {
        Student saved = repository.save(
                createStudent("STU004", "four@example.com")
        );

        mockMvc.perform(delete("/api/students/" + saved.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    // Login student
    @Test
    void loginStudent() throws Exception {
        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                        createRequest("STU005", "five@example.com")
                )))
                .andExpect(status().isCreated());

        LoginRequest login = new LoginRequest("STU005", "secret123");
        mockMvc.perform(post("/api/students/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.student.studentId").value("STU005"));
    }

    // Student test data
    private StudentRequest createRequest(String studentId, String email) {
        return new StudentRequest(
                studentId,
                "Taylor",
                "Student",
                LocalDate.of(2005, 1, 15),
                "Other",
                email,
                "1234567890",
                "B.Tech",
                "Computer Science",
                2,
                "College Road",
                "secret123"
        );
    }

    private Student createStudent(String studentId, String email) {
        Student student = new Student();

        student.setStudentId(studentId);
        student.setFirstName("Taylor");
        student.setLastName("Student");
        student.setEmail(email);
        student.setPhone("1234567890");
        student.setDob(LocalDate.of(2005, 1, 15));
        student.setGender("Other");
        student.setCourse("B.Tech");
        student.setDepartment("Computer Science");
        student.setYear(2);
        student.setAddress("College Road");
        student.setPasswordHash("$2a$10$unused");

        return student;
    }
}

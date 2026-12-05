package com.example.controller;

import com.example.dtos.EnrollmentResponse;
import com.example.dtos.StudentRequest;
import com.example.entitites.Student;
import com.example.exceptionHandling.StudentNotFoundException;
import com.example.service.EnrollmentService;
import com.example.service.StudentService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    @MockitoBean
    private EnrollmentService enrollmentService;

    private static String studentJson(String name, String email) {
        return """
                {"name": %s, "email": %s}
                """.formatted(quote(name), quote(email));
    }

    private static String quote(String s) {
        return s == null ? "null" : "\"" + s + "\"";
    }

    // ---------- GET /api/students/{id} ----------

    @Test
    void getSingleStudent_returnsStudent_whenFound() throws Exception {
        when(studentService.one(1L)).thenReturn(new Student(1L, "Rahul", "rahul@example.com"));

        mockMvc.perform(get("/api/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Rahul"))
                .andExpect(jsonPath("$.email").value("rahul@example.com"));
    }

    @Test
    void getSingleStudent_returns404_whenNotFound() throws Exception {
        when(studentService.one(99L)).thenThrow(new StudentNotFoundException(99L));

        mockMvc.perform(get("/api/students/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("404 NOT_FOUND"))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Student not found : 99"))
                .andExpect(jsonPath("$.path").value("/api/students/99"));
    }

    @Test
    void getSingleStudent_returns400_whenIdIsNotNumeric() throws Exception {
        mockMvc.perform(get("/api/students/abc"))
                .andExpect(status().isBadRequest());
    }

    // ---------- POST /api/students ----------

    @Test
    void create_returns201WithLocationAndBody_whenValid() throws Exception {
        when(studentService.create(any(StudentRequest.class)))
                .thenReturn(new Student(10L, "Priya", "priya@example.com"));

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson("Priya", "priya@example.com")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/students/10"))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.name").value("Priya"))
                .andExpect(jsonPath("$.email").value("priya@example.com"));

        ArgumentCaptor<StudentRequest> captor = ArgumentCaptor.forClass(StudentRequest.class);
        verify(studentService).create(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Priya");
        assertThat(captor.getValue().getEmail()).isEqualTo("priya@example.com");
    }

    @Test
    void create_returns400_whenNameBlank() throws Exception {
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson("", "priya@example.com")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.path").value("/api/students"));

        verify(studentService, never()).create(any());
    }

    @Test
    void create_returns400_whenNameTooShort() throws Exception {
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson("A", "a@example.com")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.startsWith("name:")));

        verify(studentService, never()).create(any());
    }

    @Test
    void create_returns400_whenNameTooLong() throws Exception {
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson("x".repeat(51), "a@example.com")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"));

        verify(studentService, never()).create(any());
    }

    @Test
    void create_returns400_whenEmailInvalid() throws Exception {
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson("Priya", "not-an-email")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.message").value("email: Invalid email"));

        verify(studentService, never()).create(any());
    }

    @Test
    void create_returns400_whenEmailMissing() throws Exception {
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson("Priya", null)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.message").value("email: Email is required"));

        verify(studentService, never()).create(any());
    }

    @Test
    void create_returns400_whenBodyMalformed() throws Exception {
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ not json"))
                .andExpect(status().isBadRequest());

        verify(studentService, never()).create(any());
    }

    // ---------- PUT /api/students/{id} ----------

    @Test
    void update_returns200WithUpdatedStudent_whenValid() throws Exception {
        Student existing = new Student(1L, "Rahul", "rahul@example.com");
        when(studentService.one(1L)).thenReturn(existing);
        when(studentService.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(put("/api/students/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson("Rahul Sharma", "rahul.s@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Rahul Sharma"))
                .andExpect(jsonPath("$.email").value("rahul.s@example.com"));

        ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);
        verify(studentService).save(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(1L);
        assertThat(captor.getValue().getName()).isEqualTo("Rahul Sharma");
        assertThat(captor.getValue().getEmail()).isEqualTo("rahul.s@example.com");
    }

    @Test
    void update_returns404_whenStudentNotFound() throws Exception {
        when(studentService.one(42L)).thenThrow(new StudentNotFoundException(42L));

        mockMvc.perform(put("/api/students/42")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson("Rahul", "rahul@example.com")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Student not found : 42"))
                .andExpect(jsonPath("$.path").value("/api/students/42"));

        verify(studentService, never()).save(any());
    }

    @Test
    void update_returns400_whenInvalid() throws Exception {
        mockMvc.perform(put("/api/students/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson("", "bad")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"));

        verify(studentService, never()).one(any());
        verify(studentService, never()).save(any());
    }

    // ---------- DELETE /api/students/{id} ----------

    @Test
    void delete_returns204_andDelegatesToService() throws Exception {
        mockMvc.perform(delete("/api/students/5"))
                .andExpect(status().isNoContent());

        verify(studentService).delete(5L);
    }

    // ---------- GET /api/students (search + paging) ----------

    @Test
    void search_usesDefaultPaging_whenNoParams() throws Exception {
        List<Student> students = List.of(
                new Student(1L, "Amit", "amit@example.com"),
                new Student(2L, "Priya", "priya@example.com"));
        when(studentService.search(eq(""), any(Pageable.class)))
                .thenReturn(new PageImpl<>(students, PageRequest.of(0, 5, Sort.by("name")), 2));

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].name").value("Amit"))
                .andExpect(jsonPath("$.content[1].name").value("Priya"));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(studentService).search(eq(""), captor.capture());
        Pageable pageable = captor.getValue();
        assertThat(pageable.getPageNumber()).isZero();
        assertThat(pageable.getPageSize()).isEqualTo(5);
        assertThat(pageable.getSort().getOrderFor("name")).isNotNull();
    }

    @Test
    void search_passesNameAndPagingParams() throws Exception {
        when(studentService.search(eq("ra"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(new Student(1L, "Rahul", "rahul@example.com")),
                        PageRequest.of(1, 2), 3));

        mockMvc.perform(get("/api/students")
                        .param("name", "ra")
                        .param("page", "1")
                        .param("size", "2")
                        .param("sort", "email,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].name").value("Rahul"));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(studentService).search(eq("ra"), captor.capture());
        Pageable pageable = captor.getValue();
        assertThat(pageable.getPageNumber()).isEqualTo(1);
        assertThat(pageable.getPageSize()).isEqualTo(2);
        assertThat(pageable.getSort().getOrderFor("email").getDirection()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void search_returnsEmptyPage_whenNoMatches() throws Exception {
        when(studentService.search(eq("zzz"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 5), 0));

        mockMvc.perform(get("/api/students").param("name", "zzz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    // ---------- GET /api/students/{id}/enrollments ----------

    @Test
    void enrollmentsForStudent_returnsList() throws Exception {
        when(enrollmentService.byStudent(1L)).thenReturn(List.of(
                new EnrollmentResponse(100L, 1L, "Rahul", 7L, "Java", "A"),
                new EnrollmentResponse(101L, 1L, "Rahul", 8L, "Spring", "B")));

        mockMvc.perform(get("/api/students/1/enrollments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(100))
                .andExpect(jsonPath("$[0].studentId").value(1))
                .andExpect(jsonPath("$[0].studentName").value("Rahul"))
                .andExpect(jsonPath("$[0].courseId").value(7))
                .andExpect(jsonPath("$[0].courseName").value("Java"))
                .andExpect(jsonPath("$[0].grade").value("A"))
                .andExpect(jsonPath("$[1].courseName").value("Spring"));
    }

    @Test
    void enrollmentsForStudent_returnsEmptyList_whenNone() throws Exception {
        when(enrollmentService.byStudent(2L)).thenReturn(List.of());

        mockMvc.perform(get("/api/students/2/enrollments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}

package com.example.controller;

import com.example.dtos.EnrollmentRequest;
import com.example.dtos.EnrollmentResponse;
import com.example.exceptionHandling.StudentNotFoundException;
import com.example.service.EnrollmentService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EnrollmentController.class)
class EnrollmentControllerTest {

    private static final String VALID_BODY = """
            {"studentId": 1, "courseId": 7, "grade": "A"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EnrollmentService enrollmentService;

    @Test
    void enroll_returns201WithEnrollment() throws Exception {
        when(enrollmentService.enroll(any(EnrollmentRequest.class)))
                .thenReturn(new EnrollmentResponse(100L, 1L, "Rahul", 7L, "Java", "A"));

        mockMvc.perform(post("/api/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.studentId").value(1))
                .andExpect(jsonPath("$.studentName").value("Rahul"))
                .andExpect(jsonPath("$.courseId").value(7))
                .andExpect(jsonPath("$.courseName").value("Java"))
                .andExpect(jsonPath("$.grade").value("A"));

        ArgumentCaptor<EnrollmentRequest> captor = ArgumentCaptor.forClass(EnrollmentRequest.class);
        verify(enrollmentService).enroll(captor.capture());
        assertThat(captor.getValue()).isEqualTo(new EnrollmentRequest(1L, 7L, "A"));
    }

    @Test
    void enroll_returns404_whenStudentNotFound() throws Exception {
        when(enrollmentService.enroll(any(EnrollmentRequest.class)))
                .thenThrow(new StudentNotFoundException(1L));

        mockMvc.perform(post("/api/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Student not found : 1"))
                .andExpect(jsonPath("$.path").value("/api/enrollments"));
    }

    /**
     * Documents current behaviour: CourseService/EnrollmentService throw NoSuchElementException
     * for a missing course, and GlobalExceptionHandler has no handler for it, so the exception
     * escapes the MVC layer (a real server would answer 500, not 404).
     */
    @Test
    void enroll_propagatesNoSuchElementException_whenCourseNotFound() {
        when(enrollmentService.enroll(any(EnrollmentRequest.class)))
                .thenThrow(new NoSuchElementException());

        assertThatThrownBy(() -> mockMvc.perform(post("/api/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY)))
                .satisfies(ex -> assertThat(ex instanceof NoSuchElementException
                        || ex.getCause() instanceof NoSuchElementException).isTrue());
    }

    @Test
    void enroll_returns400_whenBodyMalformed() throws Exception {
        mockMvc.perform(post("/api/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ not json"))
                .andExpect(status().isBadRequest());

        verify(enrollmentService, never()).enroll(any());
    }

    @Test
    void enroll_returns400_whenBodyMissing() throws Exception {
        mockMvc.perform(post("/api/enrollments")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        verify(enrollmentService, never()).enroll(any());
    }
}

package com.example.controller;

import com.example.dtos.CourseRequest;
import com.example.dtos.EnrollmentResponse;
import com.example.entitites.Course;
import com.example.service.CourseService;
import com.example.service.EnrollmentService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CourseController.class)
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CourseService courseService;

    @MockitoBean
    private EnrollmentService enrollmentService;

    // ---------- GET /api/courses ----------

    @Test
    void all_returnsAllCourses() throws Exception {
        when(courseService.all()).thenReturn(List.of(
                new Course(1L, "Java"),
                new Course(2L, "Spring Boot")));

        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Java"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].title").value("Spring Boot"));
    }

    @Test
    void all_returnsEmptyList_whenNoCourses() throws Exception {
        when(courseService.all()).thenReturn(List.of());

        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ---------- POST /api/courses ----------

    @Test
    void create_returns201WithCreatedCourse() throws Exception {
        when(courseService.create(any(CourseRequest.class))).thenReturn(new Course(5L, "Microservices"));

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"Microservices\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.title").value("Microservices"));

        ArgumentCaptor<CourseRequest> captor = ArgumentCaptor.forClass(CourseRequest.class);
        verify(courseService).create(captor.capture());
        assertThat(captor.getValue().title()).isEqualTo("Microservices");
    }

    @Test
    void create_returns400_whenBodyMalformed() throws Exception {
        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ bad json"))
                .andExpect(status().isBadRequest());

        verify(courseService, never()).create(any());
    }

    @Test
    void create_returns415_whenContentTypeNotJson() throws Exception {
        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("Java"))
                .andExpect(status().isUnsupportedMediaType());

        verify(courseService, never()).create(any());
    }

    // ---------- GET /api/courses/{id}/students ----------

    @Test
    void studentInCourse_returnsEnrollments() throws Exception {
        when(enrollmentService.byCourse(7L)).thenReturn(List.of(
                new EnrollmentResponse(100L, 1L, "Rahul", 7L, "Java", "A"),
                new EnrollmentResponse(101L, 2L, "Priya", 7L, "Java", "A+")));

        mockMvc.perform(get("/api/courses/7/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].studentName").value("Rahul"))
                .andExpect(jsonPath("$[0].courseId").value(7))
                .andExpect(jsonPath("$[1].studentName").value("Priya"))
                .andExpect(jsonPath("$[1].grade").value("A+"));
    }

    @Test
    void studentInCourse_returnsEmptyList_whenNoEnrollments() throws Exception {
        when(enrollmentService.byCourse(8L)).thenReturn(List.of());

        mockMvc.perform(get("/api/courses/8/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}

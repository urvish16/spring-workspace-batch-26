package com.example.service;

import com.example.dtos.CourseRequest;
import com.example.entitites.Course;
import com.example.repositories.CourseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository repository;

    @InjectMocks
    private CourseService service;

    @Test
    void all_returnsAllCourses() {
        List<Course> courses = List.of(new Course(1L, "Java"), new Course(2L, "Spring Boot"));
        when(repository.findAll()).thenReturn(courses);

        assertThat(service.all()).isEqualTo(courses);
    }

    @Test
    void all_returnsEmptyList_whenNoCourses() {
        when(repository.findAll()).thenReturn(List.of());

        assertThat(service.all()).isEmpty();
    }

    @Test
    void one_returnsCourse_whenFound() {
        Course java = new Course(1L, "Java");
        when(repository.findById(1L)).thenReturn(Optional.of(java));

        assertThat(service.one(1L)).isSameAs(java);
    }

    @Test
    void one_throwsNoSuchElement_whenMissing() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.one(42L))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void create_mapsTitleAndSaves() {
        when(repository.save(any(Course.class))).thenAnswer(inv -> {
            Course c = inv.getArgument(0);
            c.setId(5L);
            return c;
        });

        Course created = service.create(new CourseRequest("Microservices"));

        ArgumentCaptor<Course> captor = ArgumentCaptor.forClass(Course.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getTitle()).isEqualTo("Microservices");
        assertThat(created.getId()).isEqualTo(5L);
    }

    @Test
    void create_propagatesRepositoryFailure() {
        when(repository.save(any(Course.class))).thenThrow(new RuntimeException("DB down"));

        assertThatThrownBy(() -> service.create(new CourseRequest("Java")))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("DB down");
    }
}

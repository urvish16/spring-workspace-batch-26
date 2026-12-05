package com.example.service;

import com.example.dtos.StudentRequest;
import com.example.entitites.Student;
import com.example.exceptionHandling.StudentNotFoundException;
import com.example.repositories.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class StudentServiceTest {

    @Mock
    private StudentRepository repository;

    @InjectMocks
    private StudentService service;

    // ---------- all() ----------

    @Test
    void shouldReturnAllStudents(){
        List<Student> students = List.of(
                new Student(1L, "Rahul", "rahul@example.com"),
                new Student(2L, "Priya", "priya@example.com")
        );
        when(repository.findAll()).thenReturn(students);
        assertEquals(students, service.all());

        verify(repository).findAll();
    }

    @Test
    void all_returnsEmptyList_whenNoStudents() {
        when(repository.findAll()).thenReturn(List.of());

        assertThat(service.all()).isEmpty();
    }

    // ---------- one() ----------

    @Test
    void one_returnsStudent_whenFound() {
        Student rahul = new Student(1L, "Rahul", "rahul@example.com");
        when(repository.findById(1L)).thenReturn(Optional.of(rahul));

        assertThat(service.one(1L)).isSameAs(rahul);
    }

    @Test
    void one_throwsStudentNotFound_whenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.one(99L))
                .isInstanceOf(StudentNotFoundException.class)
                .hasMessage("Student not found : 99");
    }

    // ---------- create() ----------

    @Test
    void create_mapsRequestToEntityAndSaves() {
        StudentRequest request = new StudentRequest();
        request.setName("Priya");
        request.setEmail("priya@example.com");
        when(repository.save(any(Student.class))).thenAnswer(inv -> {
            Student s = inv.getArgument(0);
            s.setId(10L);
            return s;
        });

        Student created = service.create(request);

        ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Priya");
        assertThat(captor.getValue().getEmail()).isEqualTo("priya@example.com");
        assertThat(created.getId()).isEqualTo(10L);
    }

    @Test
    void create_propagatesRepositoryFailure() {
        StudentRequest request = new StudentRequest();
        request.setName("Priya");
        request.setEmail("priya@example.com");
        when(repository.save(any(Student.class))).thenThrow(new RuntimeException("DB down"));

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("DB down");
    }

    // ---------- save() ----------

    @Test
    void save_delegatesToRepository() {
        Student student = new Student(1L, "Rahul", "rahul@example.com");
        when(repository.save(student)).thenReturn(student);

        assertThat(service.save(student)).isSameAs(student);
        verify(repository).save(student);
    }

    // ---------- delete() ----------

    @Test
    void delete_delegatesToRepository() {
        service.delete(5L);

        verify(repository).deleteById(5L);
    }

    @Test
    void delete_propagatesRepositoryException() {
        doThrow(new EmptyResultDataAccessException(1)).when(repository).deleteById(77L);

        assertThatThrownBy(() -> service.delete(77L))
                .isInstanceOf(EmptyResultDataAccessException.class);
    }

    // ---------- search() ----------

    @Test
    void search_returnsMatchingPage() {
        Pageable pageable = PageRequest.of(0, 5);
        Page<Student> page = new PageImpl<>(
                List.of(new Student(1L, "Rahul", "rahul@example.com")), pageable, 1);
        when(repository.findByNameContainingIgnoreCase("ra", pageable)).thenReturn(page);

        Page<Student> result = service.search("ra", pageable);

        assertThat(result.getContent()).extracting(Student::getName).containsExactly("Rahul");
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    void search_returnsEmptyPage_whenNoMatches() {
        Pageable pageable = PageRequest.of(0, 5);
        when(repository.findByNameContainingIgnoreCase("zzz", pageable)).thenReturn(Page.empty(pageable));

        assertThat(service.search("zzz", pageable).getContent()).isEmpty();
    }
}

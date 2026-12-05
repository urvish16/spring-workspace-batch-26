package com.example.service;

import com.example.dtos.EnrollmentRequest;
import com.example.dtos.EnrollmentResponse;
import com.example.entitites.Course;
import com.example.entitites.Enrollment;
import com.example.entitites.Student;
import com.example.exceptionHandling.StudentNotFoundException;
import com.example.repositories.CourseRepository;
import com.example.repositories.EnrollmentRepository;
import com.example.repositories.StudentRepository;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private EnrollmentService service;

    private final Student rahul = new Student(1L, "Rahul", "rahul@example.com");
    private final Course java = new Course(7L, "Java");

    // ---------- enroll() ----------

    @Test
    void enroll_savesEnrollmentAndReturnsResponse() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(rahul));
        when(courseRepository.findById(7L)).thenReturn(Optional.of(java));
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(inv -> {
            Enrollment e = inv.getArgument(0);
            e.setId(100L);
            return e;
        });

        EnrollmentResponse response = service.enroll(new EnrollmentRequest(1L, 7L, "A"));

        assertThat(response).isEqualTo(new EnrollmentResponse(100L, 1L, "Rahul", 7L, "Java", "A"));

        ArgumentCaptor<Enrollment> captor = ArgumentCaptor.forClass(Enrollment.class);
        verify(enrollmentRepository).save(captor.capture());
        Enrollment saved = captor.getValue();
        assertThat(saved.getStudent()).isSameAs(rahul);
        assertThat(saved.getCourse()).isSameAs(java);
        assertThat(saved.getGrade()).isEqualTo("A");
    }

    @Test
    void enroll_allowsNullGrade() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(rahul));
        when(courseRepository.findById(7L)).thenReturn(Optional.of(java));
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(inv -> inv.getArgument(0));

        EnrollmentResponse response = service.enroll(new EnrollmentRequest(1L, 7L, null));

        assertThat(response.grade()).isNull();
    }

    @Test
    void enroll_throwsStudentNotFound_whenStudentMissing() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.enroll(new EnrollmentRequest(99L, 7L, "A")))
                .isInstanceOf(StudentNotFoundException.class)
                .hasMessage("Student not found : 99");

        verifyNoInteractions(courseRepository);
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void enroll_throwsNoSuchElement_whenCourseMissing() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(rahul));
        when(courseRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.enroll(new EnrollmentRequest(1L, 42L, "A")))
                .isInstanceOf(NoSuchElementException.class);

        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void enroll_propagatesRepositoryFailure() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(rahul));
        when(courseRepository.findById(7L)).thenReturn(Optional.of(java));
        when(enrollmentRepository.save(any(Enrollment.class))).thenThrow(new RuntimeException("DB down"));

        assertThatThrownBy(() -> service.enroll(new EnrollmentRequest(1L, 7L, "A")))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("DB down");
    }

    // ---------- byStudent() ----------

    @Test
    void byStudent_mapsEnrollmentsToResponses() {
        Course spring = new Course(8L, "Spring");
        when(enrollmentRepository.findByStudentId(1L)).thenReturn(List.of(
                new Enrollment(100L, rahul, java, "A"),
                new Enrollment(101L, rahul, spring, "B")));

        List<EnrollmentResponse> result = service.byStudent(1L);

        assertThat(result).containsExactly(
                new EnrollmentResponse(100L, 1L, "Rahul", 7L, "Java", "A"),
                new EnrollmentResponse(101L, 1L, "Rahul", 8L, "Spring", "B"));
    }

    @Test
    void byStudent_returnsEmptyList_whenNoEnrollments() {
        when(enrollmentRepository.findByStudentId(2L)).thenReturn(List.of());

        assertThat(service.byStudent(2L)).isEmpty();
    }

    // ---------- byCourse() ----------

    @Test
    void byCourse_mapsEnrollmentsToResponses() {
        Student priya = new Student(2L, "Priya", "priya@example.com");
        when(enrollmentRepository.findByCourseId(7L)).thenReturn(List.of(
                new Enrollment(100L, rahul, java, "A"),
                new Enrollment(101L, priya, java, "A+")));

        List<EnrollmentResponse> result = service.byCourse(7L);

        assertThat(result).containsExactly(
                new EnrollmentResponse(100L, 1L, "Rahul", 7L, "Java", "A"),
                new EnrollmentResponse(101L, 2L, "Priya", 7L, "Java", "A+"));
    }

    @Test
    void byCourse_returnsEmptyList_whenNoEnrollments() {
        when(enrollmentRepository.findByCourseId(8L)).thenReturn(List.of());

        assertThat(service.byCourse(8L)).isEmpty();
    }
}

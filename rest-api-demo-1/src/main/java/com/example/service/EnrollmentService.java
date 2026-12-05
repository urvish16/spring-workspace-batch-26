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
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;


    public EnrollmentService(EnrollmentRepository enrollmentRepository, StudentRepository studentRepository, CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    public EnrollmentResponse enroll(EnrollmentRequest request){
        Student student = studentRepository.findById(request.studentId())
                .orElseThrow(() -> new StudentNotFoundException(request.studentId()));

        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(NoSuchElementException::new);

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setGrade(request.grade());

        return toResponse(enrollmentRepository.save(enrollment));
    }

    public List<EnrollmentResponse> byStudent(Long studentId){
        return enrollmentRepository.findByStudentId(studentId)
                .stream().map(this::toResponse).toList();
    }

    public List<EnrollmentResponse> byCourse(Long courseId){
        return enrollmentRepository.findByCourseId(courseId)
                .stream().map(this::toResponse).toList();
    }

    private EnrollmentResponse toResponse(Enrollment e){
        return new EnrollmentResponse(
                e.getId(),
                e.getStudent().getId(),
                e.getStudent().getName(),
                e.getCourse().getId(),
                e.getCourse().getTitle(),
                e.getGrade()
        );
    }
}

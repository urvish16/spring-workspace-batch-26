package com.example.dtos;

public record EnrollmentResponse(Long id,
                                 Long studentId, String studentName,
                                 Long courseId, String courseName,
                                 String grade) {
}

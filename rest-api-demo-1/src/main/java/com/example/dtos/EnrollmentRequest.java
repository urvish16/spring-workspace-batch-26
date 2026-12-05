package com.example.dtos;

public record EnrollmentRequest(Long studentId,
                                Long courseId, String grade) {
}

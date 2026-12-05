package com.example.controller;

import com.example.dtos.EnrollmentRequest;
import com.example.dtos.EnrollmentResponse;
import com.example.service.EnrollmentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService service;

    public EnrollmentController(EnrollmentService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentResponse enroll(@RequestBody EnrollmentRequest request){
        return service.enroll(request);
    }
}

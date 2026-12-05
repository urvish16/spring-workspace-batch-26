package com.example.controller;

import com.example.dtos.CourseRequest;
import com.example.dtos.CourseResponse;
import com.example.dtos.EnrollmentResponse;
import com.example.entitites.Course;
import com.example.service.CourseService;
import com.example.service.EnrollmentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    public CourseController(CourseService courseService, EnrollmentService enrollmentService) {
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
    }

    @GetMapping
    public List<CourseResponse> all(){
        return courseService.all().stream()
                .map(c -> new CourseResponse(c.getId(),c.getTitle()))
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponse create(@RequestBody CourseRequest request){
        Course saved = courseService.create(request);
        return new CourseResponse(saved.getId(), saved.getTitle());
    }

    @GetMapping("/{id}/students")
    public List<EnrollmentResponse> studentInCourse(@PathVariable Long id){
        return enrollmentService.byCourse(id);
    }
}

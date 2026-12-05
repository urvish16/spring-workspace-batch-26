package com.example.service;

import com.example.dtos.CourseRequest;
import com.example.entitites.Course;
import com.example.repositories.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public List<Course> all(){
        return courseRepository.findAll();
    }

    public Course one(Long id){
        return courseRepository.findById(id).orElseThrow(NoSuchElementException::new);
    }

    public Course create(CourseRequest request){
        Course course = new Course();
        course.setTitle(request.title());
        return courseRepository.save(course);
    }
}

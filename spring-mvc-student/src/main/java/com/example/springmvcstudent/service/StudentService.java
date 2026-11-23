package com.example.springmvcstudent.service;

import com.example.springmvcstudent.model.Student;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    public List<Student> getStudents(){
        return List.of(
                new Student(1, "Rahul"),
                new Student(2, "Priya"),
                new Student(3, "Amit")
        );
    }
}

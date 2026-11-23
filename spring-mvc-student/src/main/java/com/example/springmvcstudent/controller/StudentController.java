package com.example.springmvcstudent.controller;

import com.example.springmvcstudent.service.StudentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/students")
    public String students(Model model){
        model.addAttribute("students", studentService.getStudents());
        return "students"; // --> templates/students.html
    }

    
}

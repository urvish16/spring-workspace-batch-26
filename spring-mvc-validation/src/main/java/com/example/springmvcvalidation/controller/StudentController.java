package com.example.springmvcvalidation.controller;

import com.example.springmvcvalidation.model.Student;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/students")
public class StudentController {

    @GetMapping
    public String showForm(Model model){
        model.addAttribute("student", new Student());
        return "student-form";
    }

    @PostMapping
    public String submitForm(@Valid Student student, BindingResult bindingResult, Model model){
        if(bindingResult.hasErrors()){
            return "student-form";
        }
        model.addAttribute("message","Student registered successfully!");
        return "student-form";
    }
}

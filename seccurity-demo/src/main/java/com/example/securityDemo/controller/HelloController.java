package com.example.securityDemo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/public/hello")
    public String publicHello(){
        return "Hello everyone!";
    }

    @GetMapping("/user/hello")
    public String userHello(){
        return "Hello user";
    }

    @GetMapping("/admin/hello")
    public String adminHello(){
        return "Hello admin";
    }
}

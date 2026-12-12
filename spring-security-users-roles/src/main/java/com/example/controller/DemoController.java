package com.example.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class DemoController {

    @GetMapping("/public/hello")
    public String publicHello(){
        return "public - anyone can read this";
    }

//    @GetMapping("/user/profile")
//    public String userProfile(){
//        return "user area";
//    }

    @GetMapping("/user/profile")
    public Map<String, Object> profile(Authentication authentication){
        List<String> roles =
                authentication.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .toList();

        return Map.of("username", authentication.getName(), "roles", roles);
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(){
        return "admin area";
    }
}

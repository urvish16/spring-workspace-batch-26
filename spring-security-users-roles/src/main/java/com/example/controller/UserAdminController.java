package com.example.controller;

import com.example.dto.UserResponse;
import com.example.service.UserAdminService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class UserAdminController {

    private final UserAdminService userAdminService;

    public UserAdminController(UserAdminService userAdminService) {
        this.userAdminService = userAdminService;
    }

    @GetMapping("/admin/users")
    public List<UserResponse> allUsers(){
        return userAdminService.findAll();
    }

    @GetMapping("/users/{username}")
    public UserResponse byUsername(@PathVariable String username){
        return userAdminService.findByUsername(username);
    }

    @GetMapping("/users/id/{id}")
    public UserResponse byId(@PathVariable Long id){
        return userAdminService.loadForEdit(id);
    }

    // Before JWT: nobody is logged in, so authentication is null.
    // After JWT: shows the user (and roles) from the token.
    @GetMapping("/user/whoami")
    public Map<String, Object> whoami(Authentication authentication){
        if (authentication == null) {
            return Map.of("username", "anonymous", "authorities", List.of());
        }
        return Map.of(
                "username", authentication.getName(),
                "authorities", authentication.getAuthorities()
        );
    }
}

package com.example.dto;

import com.example.entities.Role;
import com.example.entities.User;

import java.util.Set;
import java.util.stream.Collectors;

public record UserResponse(Long id, String username, String email, Set<String> roles) {

    // never send the User entity as JSON - it contains the password hash
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(),
                user.getRoles().stream().map(Role::getName).collect(Collectors.toSet()));
    }
}

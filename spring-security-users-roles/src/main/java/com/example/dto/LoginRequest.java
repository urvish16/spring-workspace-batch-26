package com.example.dto;

import jakarta.validation.constraints.NotBlank;

// POST /api/auth/login
public record LoginRequest(@NotBlank(message = "Username is required") String username,
                           @NotBlank(message = "Password is required") String password) {
}

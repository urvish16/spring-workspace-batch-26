package com.example.exceptionHandling;

import org.springframework.http.HttpStatus;

public record ApiError(HttpStatus status, String error, String message, String path) {
}

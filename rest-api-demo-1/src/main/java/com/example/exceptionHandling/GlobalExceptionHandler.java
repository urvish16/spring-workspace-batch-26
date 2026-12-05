package com.example.exceptionHandling;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(StudentNotFoundException.class)
    public ResponseEntity<ApiError> notFound(StudentNotFoundException ex,
                                             HttpServletRequest request){
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError(HttpStatus.NOT_FOUND,
                        "NOT_FOUND", ex.getMessage()
                        , request.getRequestURI()));
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex,
                                               HttpServletRequest request){
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": "+e.getDefaultMessage())
                .findFirst().orElse("Validation Failed");

        return ResponseEntity.badRequest().body(new ApiError(HttpStatus.BAD_REQUEST,
                "VALIDATION_FAILED", msg, request.getRequestURI()));
    }
}

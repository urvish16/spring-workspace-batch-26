package com.example.exceptionHandling;

public class StudentNotFoundException extends RuntimeException{
    public StudentNotFoundException(Long id){
        super("Student not found : "+id);
    }
}

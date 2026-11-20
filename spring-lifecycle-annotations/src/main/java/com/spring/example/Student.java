package com.spring.example;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

public class Student {
    public Student() {
        System.out.println("1, Constructor called");
    }

    @PostConstruct
    public void init(){
        System.out.println("2 @PostConstruct called");
    }

    public void display(){
        System.out.println("3, Bean is ready to use");
    }

    @PreDestroy
    public void destroy(){
        System.out.println("4, @PreDestroy() called");
    }
}

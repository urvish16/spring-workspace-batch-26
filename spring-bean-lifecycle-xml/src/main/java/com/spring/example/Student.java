package com.spring.example;

public class Student {
    public Student() {
        System.out.println("1, Constructor called");
    }

    public void init(){
        System.out.println("2, Initialization method called");
    }

    public void display(){
        System.out.println("3, Bean is ready to use");
    }

    public void destroy(){
        System.out.println("4, Destroy method called");
    }
}

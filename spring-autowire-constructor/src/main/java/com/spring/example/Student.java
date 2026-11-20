package com.spring.example;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class Student {
    private final Address address;

    // @Autowired Optional spring 4.3+ -- single constructor
    public Student(Address address) {
        this.address = address;
    }

    public void display(){
        address.displayAddress();
    }
}

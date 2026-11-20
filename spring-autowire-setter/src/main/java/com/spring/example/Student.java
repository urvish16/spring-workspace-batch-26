package com.spring.example;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class Student {

    private Address address;

    @Autowired
    public void setAddress(Address address) {
        System.out.println("setAddress() called by spring");
        this.address = address;
    }

    public void display(){
        address.displayAddress();
    }
}

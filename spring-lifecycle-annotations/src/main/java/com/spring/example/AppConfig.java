package com.spring.example;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean // same as <bean id ="student" class="com.spring.example.Student"
    public Student student(){
        return new Student();
    }
}

package com.example.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class PasswordEncoderTest {
    @Test
    void printHash(){
        System.out.println(new BCryptPasswordEncoder().encode("admin123"));
    }
}

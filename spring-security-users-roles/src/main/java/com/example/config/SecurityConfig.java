package com.example.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * STARTING POINT - NO AUTHENTICATION YET.
 * Every endpoint is open so the REST API can be tested first.
 *
 * JWT will be added in class, step by step:
 *   1. @EnableMethodSecurity on this class
 *   2. URL rules per role (replace anyRequest().permitAll())
 *   3. SessionCreationPolicy.STATELESS
 *   4. JwtService + JwtAuthenticationFilter (OncePerRequestFilter)
 *   5. addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
 *   6. AuthenticationManager bean + POST /api/auth/login
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth ->
                        auth
                                .requestMatchers("/api/auth/**",
                                        "/api/public/**").permitAll()
                                .requestMatchers("/api/admin/**")
                                .hasRole("ADMIN")
                                .requestMatchers("/api/user/**")
                                .hasAnyRole("USER","ADMIN")
                                .anyRequest().authenticated()
                )
                .csrf(csrf -> csrf.disable())            // REST API, no browser forms
                .formLogin(Customizer.withDefaults()) // browser login page
                .httpBasic(Customizer.withDefaults());// Postman basic Auth

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception{
        return config.getAuthenticationManager();
    }
}

package com.example.service;

import com.example.dto.UserResponse;
import com.example.exception.ResourceNotFoundException;
import com.example.repository.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserAdminService {

    private final UserRepository userRepository;

    public UserAdminService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // TODO (JWT class): @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> findAll(){
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    // TODO (JWT class): admin, or the user asking about themselves
    @PreAuthorize("hasRole('ADMIN') or #usename == authentication.name")
    //@PreAuthorize("hasRole('ADMIN') or #username == authentication.name")
    public UserResponse findByUsername(String username){
        return userRepository.findByUsername(username)
                .map(UserResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("User not found : " + username));
    }

    // TODO (JWT class): checked AFTER the method runs, on the returned object
    // @PostAuthorize("returnObject.username == authentication.name or hasRole('ADMIN')")
    public UserResponse loadForEdit(Long id){
        return userRepository.findById(id)
                .map(UserResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("User not found : " + id));
    }
}

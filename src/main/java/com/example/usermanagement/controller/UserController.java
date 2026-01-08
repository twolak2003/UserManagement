package com.example.usermanagement.controller;

import com.example.usermanagement.dto.UserRegistrationRequest;
import com.example.usermanagement.model.User;
import com.example.usermanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody UserRegistrationRequest registrationRequest) {
        if (userRepository.existsByEmail(registrationRequest.getEmail())) {
            return new ResponseEntity<>("Error: Email is already in use!", HttpStatus.BAD_REQUEST);
        }

        // Create new user account
        User user = new User();
        user.setEmail(registrationRequest.getEmail());
        // Hash the password before saving
        user.setPassword(passwordEncoder.encode(registrationRequest.getPassword()));

        userRepository.save(user);

        return new ResponseEntity<>("User registered successfully!", HttpStatus.CREATED);
    }
    // NEW: Endpoint to get all users (excluding passwords)
    @GetMapping
    public List<User> getAllUsers() {
        List<User> users = userRepository.findAll();
        // Map the User entities to UserResponse DTOs using Java streams
        return users.stream()
                .map(user -> new User(user.getId(), user.getEmail()))
                .collect(Collectors.toList());
    }
}

package com.hospital.controller;

import com.hospital.dto.LoginRequest;
import com.hospital.model.User;
import com.hospital.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users") // <--- CHANGED THIS FROM /auth TO /users
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody User credentials) {
        User user = userRepository.findByEmail(credentials.getEmail());

        // 1. Check if email exists and password matches
        if (user != null && user.getPassword().equals(credentials.getPassword())) {

            // 2. Check if they selected the correct role on the login screen
            if (credentials.getRole() != null && !user.getRole().equalsIgnoreCase(credentials.getRole())) {
                return ResponseEntity.status(401).body("Error: You are actually registered as a " + user.getRole() + ". Please select the correct role above.");
            }

            // 3. Success!
            return ResponseEntity.ok(user);
        }

        // 4. If email or password is truly wrong
        return ResponseEntity.status(401).body("Error: Invalid Email or Password");
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            return ResponseEntity.status(400).body("Error: Email is already in use!");
        }

        User savedUser = userRepository.save(user);
        return ResponseEntity.ok(savedUser);
    }
}
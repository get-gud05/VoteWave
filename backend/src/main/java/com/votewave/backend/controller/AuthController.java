package com.votewave.backend.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import com.votewave.backend.model.User;
import com.votewave.backend.repository.UserRepository;
import com.votewave.backend.dto.RegisterRequest;
import com.votewave.backend.dto.LoginRequest;
import org.springframework.security.crypto.password.PasswordEncoder;

@RestController
@RequestMapping("/auth")
@CrossOrigin
public class AuthController {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public User register(@RequestBody RegisterRequest req) {

        if (userRepo.findByEmail(req.email).isPresent()) {
            throw new RuntimeException("User already exists");
        }

        User user = new User();
        user.setName(req.name);
        user.setEmail(req.email);
        user.setPassword(passwordEncoder.encode(req.password));
        user.setRole("voter");
        user.setHasVoted(false);

        return userRepo.save(user);
    }

    @PostMapping("/login")
    public org.springframework.http.ResponseEntity<?> login(@RequestBody LoginRequest req) {
        java.util.Optional<User> userOpt = userRepo.findByEmail(req.email);

        if (userOpt.isEmpty()) {
            System.err.println("Login Failed: User not registered with email: " + req.email);
            return org.springframework.http.ResponseEntity
                    .status(org.springframework.http.HttpStatus.NOT_FOUND)
                    .body(java.util.Map.of("message", "User not registered"));
        }

        User user = userOpt.get();

        if (!passwordEncoder.matches(req.password, user.getPassword())) {
            System.err.println("Login Failed: Incorrect password for: " + req.email);
            return org.springframework.http.ResponseEntity
                    .status(org.springframework.http.HttpStatus.UNAUTHORIZED)
                    .body(java.util.Map.of("message", "Invalid password"));
        }

        return org.springframework.http.ResponseEntity.ok(user);
    }
}
package com.tech.demo.controller;

import com.tech.demo.dto.UserRequest;
import com.tech.demo.dto.UserResponse;
import com.tech.demo.model.User;
import com.tech.demo.repository.UserRepository;
import com.tech.demo.security.JwtUtil;
import com.tech.demo.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final UserRepository userRepository; // Needed for login
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(UserService userService, UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // Registration delegates to UserService
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody UserRequest request) {
        UserResponse response = userService.registerUser(request);
        return ResponseEntity.ok(response);
    }

    // Login issues JWT
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody UserRequest request) {
        User dbUser = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (passwordEncoder.matches(request.getPassword(), dbUser.getPassword())) {
            // Extract roles from user and convert to string array
            String[] roles = dbUser.getRoles().stream()
                    .map(Enum::name)
                    .toArray(String[]::new);

            String token = jwtUtil.generateToken(dbUser.getUsername(), roles);
            Map<String, String> response = new HashMap<>();
            response.put("token", token);
            return ResponseEntity.ok(response);
        } else {
            throw new RuntimeException("Invalid credentials");
        }
    }
}


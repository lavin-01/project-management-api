package com.tech.demo.controller;

import com.tech.demo.dto.UserRequest;
import com.tech.demo.dto.UserResponse;
import com.tech.demo.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Create user (restricted to admins)
    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public UserResponse createUser(@RequestBody UserRequest request) {
        return userService.registerUser(request);
    }

    // Get user by username (self or admin)
    @GetMapping("/{username}")
    public UserResponse getUserByUsername(@PathVariable String username) {
        return userService.getUserByUsername(username);
    }

    // Get all users (restricted to admins)
    @GetMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers();
    }

    // Delete user (restricted to admins)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }
}

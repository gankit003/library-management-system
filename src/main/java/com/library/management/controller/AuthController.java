package com.library.management.controller;

import com.library.management.dto.ApiResponse;
import com.library.management.dto.RegisterRequest;
import com.library.management.model.Role;
import com.library.management.model.User;
import com.library.management.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final UserService userService;
    
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@Valid @RequestBody RegisterRequest registerRequest) {
        User user = new User(
                registerRequest.getUsername(),
                registerRequest.getPassword(),
                registerRequest.getEmail(),
                Role.USER  // Default role
        );
        
        User createdUser = userService.createUser(user);
        return new ResponseEntity<>(
                ApiResponse.success("User registered successfully", createdUser),
                HttpStatus.CREATED
        );
    }
    
    @GetMapping("/me")
    public ResponseEntity<ApiResponse> getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getUserByUsername(username);
        return ResponseEntity.ok(ApiResponse.success("User details retrieved", user));
    }
}


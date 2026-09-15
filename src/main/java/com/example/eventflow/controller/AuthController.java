package com.example.eventflow.controller;

import com.example.eventflow.dto.AuthResponse;
import com.example.eventflow.dto.LoginRequest;
import com.example.eventflow.dto.RegisterRequest;
import com.example.eventflow.dto.UserResponse;
import com.example.eventflow.model.User;
import com.example.eventflow.security.JwtService;
import com.example.eventflow.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;

    public AuthController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse userResponse = userService.register(request);
        String token = jwtService.generateToken(userResponse.getEmail(), userResponse.getRole().name());
        return ResponseEntity.ok(new AuthResponse(token, userResponse));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        User user = userService.authenticate(request.getEmail(), request.getPassword());
        String token = jwtService.generateToken(user.getEmail(), user.getRole().name());
        return ResponseEntity.ok(new AuthResponse(token, UserResponse.fromEntity(user)));
    }
}

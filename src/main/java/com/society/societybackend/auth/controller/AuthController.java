package com.society.societybackend.auth.controller;

import com.society.societybackend.user.dto.LoginRequest;
import com.society.societybackend.user.dto.LoginResponse;
import com.society.societybackend.user.dto.RegisterRequest;
import com.society.societybackend.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /*@PostMapping("/register")
    public ResponseEntity<String> register(
            @RequestBody RegisterRequest request) {

        userService.register(request);

        return ResponseEntity.ok("User Registered");
    }*/

    @PostMapping("/login")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest request) {

        return userService.login(request);
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(
            @RequestHeader("Authorization") String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Missing bearer token");
        }

        userService.logout(authHeader.substring(7));

        return ResponseEntity.ok("Logged out");
    }
}
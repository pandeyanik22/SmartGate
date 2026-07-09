package com.society.societybackend.auth.controller;

import com.society.societybackend.user.dto.LoginRequest;
import com.society.societybackend.user.dto.LoginResponse;
import com.society.societybackend.user.dto.RegisterRequest;
import com.society.societybackend.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
            @RequestBody LoginRequest request) {

        return userService.login(request);
    }
}
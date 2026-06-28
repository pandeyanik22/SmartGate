package com.society.societybackend.user.controller;

import com.society.societybackend.user.dto.UserResponse;
import com.society.societybackend.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/residents")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/{flatNo}")
    public List<UserResponse> getResident(
            @PathVariable String flatNo) {

        return userService.getByFlatNo(flatNo);
    }
}
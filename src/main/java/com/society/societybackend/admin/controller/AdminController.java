package com.society.societybackend.admin.controller;

import com.society.societybackend.admin.dto.*;
import com.society.societybackend.admin.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @PostMapping("/residents")
    public String createResident(
            @Valid @RequestBody
            CreateResidentRequestDto dto) {

        return adminService.createResident(dto);

    }

    @PostMapping("/guards")
    public String createGuard(
            @Valid @RequestBody
            CreateGuardRequestDto dto) {

        return adminService.createGuard(dto);

    }

    @GetMapping("/residents")
    public Page<UserResponseDto> getResidents(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size) {

        return adminService.getResidents(page, size);

    }

    @GetMapping("/guards")
    public Page<UserResponseDto> getGuards(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size) {

        return adminService.getGuards(page, size);

    }

    @PutMapping("/users/{id}")
    public String updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequestDto dto) {

        return adminService.updateUser(id, dto);

    }

    @PutMapping("/users/{id}/deactivate")
    public String deactivateUser(
            @PathVariable Long id) {

        return adminService.deactivateUser(id);

    }

    @PutMapping("/users/{id}/activate")
    public String activateUser(
            @PathVariable Long id) {

        return adminService.activateUser(id);

    }

    @GetMapping("/dashboard")
    public AdminDashboardResponseDto dashboard() {

        return adminService.getDashboard();

    }

}
package com.society.societybackend.visitor.controller;

import com.society.societybackend.visitor.dto.*;
import com.society.societybackend.visitor.service.VisitorService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/visitors")
@RequiredArgsConstructor
public class VisitorController {

    private final VisitorService visitorService;

    @PreAuthorize("hasRole('GUARD')")
    @PostMapping("/request")
    public Long createRequest(
            @RequestBody VisitorRequestDto request) {

        System.out.println("Visitor API Hit");

        return visitorService
                .createVisitorRequest(request);
    }
    @PreAuthorize("hasRole('RESIDENT')")
    @PostMapping("/{id}/approve")
    public String approve(
            @PathVariable Long id) {

        return visitorService.approve(id);
    }
    @PreAuthorize("hasRole('RESIDENT')")
    @PostMapping("/{id}/reject")
    public String reject(
            @PathVariable Long id) {

        return visitorService.reject(id);
    }

    @GetMapping("/{id}")
    public VisitorResponseDto getVisitor(
            @PathVariable Long id) {

        return visitorService.getVisitor(id);
    }

    @GetMapping("/resident/my-visitors")
    @PreAuthorize("hasRole('RESIDENT')")
    public List<VisitorSummaryDto> myVisitors() {

        return visitorService.getMyVisitors();
    }

    @GetMapping("/guard/today-visitors")
    @PreAuthorize("hasRole('GUARD')")
    public List<VisitorDashboardDto> todayVisitors() {

        return visitorService.getTodayVisitors();
    }

    @GetMapping("/guard/dashboard")
    @PreAuthorize("hasRole('GUARD')")
    public GuardDashboardDto dashboard() {

        return visitorService.getDashboard();
    }

    @PostMapping("/resident/pre-approved-visitor")
    @PreAuthorize("hasRole('RESIDENT')")
    public PreApprovedVisitorResponseDto
    createPreApprovedVisitor(
            @RequestBody
            PreApprovedVisitorRequestDto dto) {

        return visitorService
                .createPreApprovedVisitor(dto);
    }

    @PostMapping("/guard/verify-otp")
    @PreAuthorize("hasRole('GUARD')")
    public String verifyOtp(
            @RequestBody
            VerifyOtpRequestDto dto) {

        return visitorService
                .verifyOtp(dto);
    }

}
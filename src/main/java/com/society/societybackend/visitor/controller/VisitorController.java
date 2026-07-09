package com.society.societybackend.visitor.controller;

import com.society.societybackend.visitor.dto.*;
import com.society.societybackend.visitor.entity.VisitorStatus;
import com.society.societybackend.visitor.service.VisitorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/visitors")
@RequiredArgsConstructor
public class VisitorController {

    private final VisitorService visitorService;

    @PostMapping("/request")
    @PreAuthorize("hasRole('GUARD')")
    public VisitorCreatedResponseDto createRequest(
            @Valid @RequestBody VisitorRequestDto request) {

        Long id = visitorService.createVisitorRequest(request);

        return new VisitorCreatedResponseDto(
                id,
                "PENDING"
        );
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
    public Page<VisitorDashboardDto> todayVisitors(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(required = false)
            String flatNo,

            @RequestParam(required = false)
            String visitorName,

            @RequestParam(required = false)
            VisitorStatus status,

            @RequestParam(required = false)
            LocalDate date
    ) {

        return visitorService.getTodayVisitors(
                page,
                size,
                flatNo,
                visitorName,
                status,
                date
        );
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
            @Valid @RequestBody
            PreApprovedVisitorRequestDto dto) {

        return visitorService
                .createPreApprovedVisitor(dto);
    }



    @GetMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('GUARD','RESIDENT')")
    public String getVisitorStatus(@PathVariable Long id) {
        return visitorService.getVisitorStatus(id);
    }

    @PostMapping("/guard/verify-qr")
    @PreAuthorize("hasRole('GUARD')")
    public VerifyQrResponseDto verifyQr(
            @Valid @RequestBody VerifyQrRequestDto dto) {

        return visitorService.verifyQr(dto);

    }

}
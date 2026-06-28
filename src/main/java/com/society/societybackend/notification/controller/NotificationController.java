package com.society.societybackend.notification.controller;

import com.society.societybackend.notification.dto.NotificationResponseDto;
import com.society.societybackend.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService
            notificationService;

    @GetMapping
    public List<NotificationResponseDto>
    getMyNotifications() {

        return notificationService
                .getMyNotifications();
    }

    @PutMapping("/{id}/read")
    public String markAsRead(
            @PathVariable Long id) {

        return notificationService
                .markAsRead(id);
    }
}
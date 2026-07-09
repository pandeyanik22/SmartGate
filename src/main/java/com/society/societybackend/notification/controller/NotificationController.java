package com.society.societybackend.notification.controller;

import com.society.societybackend.notification.dto.NotificationResponseDto;
import com.society.societybackend.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService
            notificationService;

    @GetMapping
    public Page<NotificationResponseDto> getNotifications(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size) {

        return notificationService
                .getMyNotifications(page, size);

    }

    @PutMapping("/{id}/read")
    public String markAsRead(
            @PathVariable Long id) {

        return notificationService
                .markAsRead(id);
    }

    @GetMapping("/unread-count")
    public long getUnreadCount() {

        return notificationService
                .getUnreadCount();

    }

    @PutMapping("/read-all")
    public String markAllAsRead() {

        return notificationService
                .markAllAsRead();

    }
}
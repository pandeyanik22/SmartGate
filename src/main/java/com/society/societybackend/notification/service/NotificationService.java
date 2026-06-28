package com.society.societybackend.notification.service;

import com.society.societybackend.notification.dto.NotificationResponseDto;
import com.society.societybackend.notification.entity.Notification;
import com.society.societybackend.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository
            notificationRepository;

    public void createNotification(
            String phone,
            String message) {

        Notification notification =
                Notification.builder()
                        .phone(phone)
                        .message(message)
                        .isRead(false)
                        .createdAt(
                                LocalDateTime.now())
                        .build();

        notificationRepository
                .save(notification);
    }

    public List<NotificationResponseDto>
    getMyNotifications() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String phone =
                authentication.getName();

        return notificationRepository
                .findByPhoneOrderByCreatedAtDesc(
                        phone)
                .stream()
                .map(notification ->
                        NotificationResponseDto
                                .builder()
                                .id(notification.getId())
                                .message(
                                        notification.getMessage())
                                .isRead(
                                        notification.getIsRead())
                                .build())
                .toList();
    }

    public String markAsRead(Long id) {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String phone =
                authentication.getName();

        Notification notification =
                notificationRepository
                        .findById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Notification not found"));

        if (!notification.getPhone()
                .equals(phone)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied");
        }

        notification.setIsRead(true);

        notificationRepository.save(notification);

        return "Notification marked as read";
    }
}
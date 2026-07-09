package com.society.societybackend.notification.service;

import com.society.societybackend.notification.dto.NotificationResponseDto;
import com.society.societybackend.notification.entity.Notification;
import com.society.societybackend.notification.entity.NotificationType;
import com.society.societybackend.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
            String title,
            String message,
            NotificationType type) {

        Notification notification =
                Notification.builder()
                        .phone(phone)
                        .title(title)
                        .message(message)
                        .type(type)
                        .isRead(false)
                        .createdAt(LocalDateTime.now())
                        .build();

        notificationRepository.save(notification);
    }

    public Page<NotificationResponseDto> getMyNotifications(
            int page,
            int size) {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String phone = authentication.getName();

        Pageable pageable =
                PageRequest.of(
                        page,
                        size,
                        Sort.by(Sort.Direction.DESC, "createdAt")
                );

        return notificationRepository
                .findByPhoneOrderByCreatedAtDesc(
                        phone,
                        pageable
                )
                .map(notification ->
                        NotificationResponseDto
                                .builder()
                                .id(notification.getId())
                                .title(notification.getTitle())
                                .message(notification.getMessage())
                                .type(notification.getType())
                                .isRead(notification.getIsRead())
                                .createdAt(notification.getCreatedAt())
                                .build());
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

    public long getUnreadCount() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String phone =
                authentication.getName();

        return notificationRepository
                .countByPhoneAndIsReadFalse(phone);

    }

    public String markAllAsRead() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String phone =
                authentication.getName();

        List<Notification> notifications =
                notificationRepository
                        .findByPhoneAndIsReadFalse(phone);

        notifications.forEach(notification ->
                notification.setIsRead(true));

        notificationRepository.saveAll(notifications);

        return "All notifications marked as read";

    }
}
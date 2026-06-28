package com.society.societybackend.notification.repository;

import com.society.societybackend.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    List<Notification>
    findByPhoneOrderByCreatedAtDesc(
            String phone);
}
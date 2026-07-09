package com.society.societybackend.notification.repository;

import com.society.societybackend.notification.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    Page<Notification> findByPhoneOrderByCreatedAtDesc(
            String phone,
            Pageable pageable
    );

    List<Notification> findByPhoneAndIsReadFalse(
            String phone
    );

    long countByPhoneAndIsReadFalse(
            String phone
    );

}
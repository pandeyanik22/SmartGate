package com.society.societybackend.notification.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NotificationResponseDto {

    private Long id;

    private String message;

    private Boolean isRead;
}
package com.society.societybackend.visitor.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class VerifyQrResponseDto {

    private String message;

    private Long visitorId;

    private String visitorName;

    private String vehicleNumber;

    private String flatNo;

    private String status;

    private LocalDateTime enteredAt;

}
package com.society.societybackend.visitor.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VerifyOtpRequestDto {

    private Long visitorId;

    private String otp;

}
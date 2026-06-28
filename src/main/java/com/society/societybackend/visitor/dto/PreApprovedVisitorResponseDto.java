package com.society.societybackend.visitor.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PreApprovedVisitorResponseDto {

    private Long visitorId;

    private String otp;

    private String message;
}
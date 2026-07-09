package com.society.societybackend.visitor.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PreApprovedVisitorResponseDto {

    private Long visitorId;

    // Base64 encoded QR image
    private String qrImage;

    private String message;
}
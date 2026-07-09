package com.society.societybackend.visitor.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VerifyQrRequestDto {

    @NotBlank(message = "QR token is required")
    private String qrToken;

}

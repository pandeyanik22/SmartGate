package com.society.societybackend.visitor.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PreApprovedVisitorRequestDto {

    @NotBlank(message = "Visitor name is required")
    private String visitorName;

    private String vehicleNumber;
}

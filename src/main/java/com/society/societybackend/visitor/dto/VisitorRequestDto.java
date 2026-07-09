package com.society.societybackend.visitor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class VisitorRequestDto {

    @NotBlank(message = "Visitor name is required")
    private String visitorName;

    private String vehicleNumber;

    @NotBlank(message = "Flat number is required")
    private String flatNo;

    @Size(max = 200)
    private String purpose;


}

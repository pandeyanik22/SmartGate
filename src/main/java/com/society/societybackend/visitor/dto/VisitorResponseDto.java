package com.society.societybackend.visitor.dto;

import com.society.societybackend.visitor.entity.VisitorStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VisitorResponseDto {

    private Long id;
    private String visitorName;
    private String vehicleNumber;
    private String flatNo;
    private VisitorStatus status;
    private String purpose;
}
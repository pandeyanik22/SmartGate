package com.society.societybackend.visitor.dto;

import com.society.societybackend.visitor.entity.VisitorStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class VisitorDashboardDto {

    private Long id;
    private String visitorName;
    private String vehicleNumber;
    private String flatNo;
    private VisitorStatus status;

    private LocalDateTime createdAt;
}
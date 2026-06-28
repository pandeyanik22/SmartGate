package com.society.societybackend.visitor.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GuardDashboardDto {

    private Long totalVisitors;
    private Long pendingVisitors;
    private Long approvedVisitors;
    private Long rejectedVisitors;
    private Long expiredVisitors;
}
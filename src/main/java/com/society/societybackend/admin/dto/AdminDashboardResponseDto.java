package com.society.societybackend.admin.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AdminDashboardResponseDto {

    private long residents;

    private long guards;

    private long activeUsers;

    private long inactiveUsers;

}
package com.society.societybackend.visitor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VisitorStatusUpdate {

    private Long visitorId;

    private String visitorName;

    private String status;
}
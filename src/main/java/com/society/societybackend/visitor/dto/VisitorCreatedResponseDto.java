package com.society.societybackend.visitor.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VisitorCreatedResponseDto {

    private Long visitorId;
    private String status;

}
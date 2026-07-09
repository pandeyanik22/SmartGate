package com.society.societybackend.admin.dto;

import lombok.Data;

@Data
public class CreateGuardRequestDto {

    private String name;

    private String phone;

    private String password;

}
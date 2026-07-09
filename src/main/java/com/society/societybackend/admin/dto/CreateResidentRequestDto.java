package com.society.societybackend.admin.dto;

import lombok.Data;

@Data
public class CreateResidentRequestDto {

    private String name;

    private String phone;

    private String password;

    private String flatNo;

}
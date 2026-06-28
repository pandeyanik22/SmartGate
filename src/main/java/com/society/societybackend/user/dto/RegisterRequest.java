package com.society.societybackend.user.dto;

import com.society.societybackend.user.entity.Role;
import lombok.Data;

@Data
public class RegisterRequest {

    private String name;
    private String phone;
    private String password;
    private String flatNo;
    private Role role;
}
package com.society.societybackend.user.dto;

import com.society.societybackend.user.entity.Role;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponse {

    private String name;
    private String phone;
    private String flatNo;
    private Role role;
}
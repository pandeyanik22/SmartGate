package com.society.societybackend.admin.dto;

import com.society.societybackend.user.entity.Role;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponseDto {

    private Long id;

    private String name;

    private String phone;

    private String flatNo;

    private Role role;

    private Boolean active;

}
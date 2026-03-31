package com.gym.dto.user;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ProfileUpdateRequest {
    @NotBlank
    private String realName;
    @NotBlank
    private String phone;
    private String email;
    private String gender;
}

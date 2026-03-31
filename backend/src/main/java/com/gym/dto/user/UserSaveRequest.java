package com.gym.dto.user;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class UserSaveRequest {
    private Long id;
    @NotBlank
    private String username;
    private String password;
    @NotBlank
    private String realName;
    @NotBlank
    private String phone;
    private String email;
    private String gender;
    private String role;
    private Boolean enabled;
}

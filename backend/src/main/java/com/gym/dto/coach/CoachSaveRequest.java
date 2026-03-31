package com.gym.dto.coach;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class CoachSaveRequest {
    private Long id;
    private Long userId;
    @NotBlank
    private String name;
    private String phone;
    private String specialty;
    private String level;
    private String intro;
    private Boolean enabled;
    private String username;
    private String password;
    private String email;
    private String gender;
}

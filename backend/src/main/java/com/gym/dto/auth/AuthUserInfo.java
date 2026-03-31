package com.gym.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthUserInfo {
    private Long id;
    private String username;
    private String realName;
    private String role;
}

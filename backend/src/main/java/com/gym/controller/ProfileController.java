package com.gym.controller;

import com.gym.common.ApiResponse;
import com.gym.dto.user.PasswordUpdateRequest;
import com.gym.dto.user.ProfileUpdateRequest;
import com.gym.service.MembershipService;
import com.gym.service.UserService;
import com.gym.util.SecurityUtil;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user/profile")
public class ProfileController {

    private final UserService userService;
    private final MembershipService membershipService;

    public ProfileController(UserService userService, MembershipService membershipService) {
        this.userService = userService;
        this.membershipService = membershipService;
    }

    @GetMapping
    public ApiResponse<?> profile() {
        Map<String, Object> result = new HashMap<>();
        result.put("userInfo", userService.getCurrentProfile());
        result.put("membership", membershipService.getActiveCard(SecurityUtil.getCurrentUserId()));
        return ApiResponse.success(result);
    }

    @PutMapping
    public ApiResponse<Void> update(@Validated @RequestBody ProfileUpdateRequest request) {
        userService.updateProfile(request);
        return ApiResponse.success("更新成功", null);
    }

    @PutMapping("/password")
    public ApiResponse<Void> updatePassword(@Validated @RequestBody PasswordUpdateRequest request) {
        userService.updatePassword(request);
        return ApiResponse.success("密码修改成功", null);
    }
}

package com.gym.controller;

import com.gym.common.ApiResponse;
import com.gym.dto.user.UserSaveRequest;
import com.gym.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ApiResponse<?> page(@RequestParam(defaultValue = "1") long pageNum,
                               @RequestParam(defaultValue = "10") long pageSize,
                               @RequestParam(required = false) String keyword) {
        return ApiResponse.success(userService.pageUsers(pageNum, pageSize, keyword));
    }

    @PostMapping
    public ApiResponse<Void> save(@Validated @RequestBody UserSaveRequest request) {
        userService.saveUser(request);
        return ApiResponse.success("保存成功", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return ApiResponse.success("删除成功", null);
    }
}

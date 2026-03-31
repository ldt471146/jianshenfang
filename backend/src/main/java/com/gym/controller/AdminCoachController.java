package com.gym.controller;

import com.gym.common.ApiResponse;
import com.gym.dto.coach.CoachSaveRequest;
import com.gym.service.CoachService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/coaches")
@PreAuthorize("hasRole('ADMIN')")
public class AdminCoachController {

    private final CoachService coachService;

    public AdminCoachController(CoachService coachService) {
        this.coachService = coachService;
    }

    @GetMapping
    public ApiResponse<?> list() {
        return ApiResponse.success(coachService.list());
    }

    @PostMapping
    public ApiResponse<Void> save(@Validated @RequestBody CoachSaveRequest request) {
        coachService.save(request);
        return ApiResponse.success("保存成功", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        coachService.delete(id);
        return ApiResponse.success("删除成功", null);
    }
}

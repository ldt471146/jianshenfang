package com.gym.controller;

import com.gym.common.ApiResponse;
import com.gym.service.DashboardService;
import com.gym.util.SecurityUtil;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/coach/dashboard")
@PreAuthorize("hasRole('COACH')")
public class CoachDashboardController {

    private final DashboardService dashboardService;

    public CoachDashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public ApiResponse<?> dashboard() {
        return ApiResponse.success(dashboardService.getCoachDashboard(SecurityUtil.getCurrentUserId()));
    }
}

package com.gym.controller;

import com.gym.common.ApiResponse;
import com.gym.dto.membership.MembershipUpgradeRequestCreateRequest;
import com.gym.service.MembershipService;
import com.gym.util.SecurityUtil;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user/membership-requests")
@PreAuthorize("hasRole('USER')")
public class UserMembershipRequestController {

    private final MembershipService membershipService;

    public UserMembershipRequestController(MembershipService membershipService) {
        this.membershipService = membershipService;
    }

    @GetMapping("/plans")
    public ApiResponse<?> plans() {
        return ApiResponse.success(membershipService.listEnabledPlans());
    }

    @GetMapping("/my")
    public ApiResponse<?> myRequests() {
        return ApiResponse.success(membershipService.listMyUpgradeRequests(SecurityUtil.getCurrentUserId()));
    }

    @PostMapping
    public ApiResponse<Void> create(@Validated @RequestBody MembershipUpgradeRequestCreateRequest request) {
        membershipService.createUpgradeRequest(SecurityUtil.getCurrentUserId(), request);
        return ApiResponse.success("会员升级申请已提交", null);
    }
}

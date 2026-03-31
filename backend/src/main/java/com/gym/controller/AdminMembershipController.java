package com.gym.controller;

import com.gym.common.ApiResponse;
import com.gym.dto.membership.MembershipOpenRequest;
import com.gym.dto.membership.MembershipPlanSaveRequest;
import com.gym.dto.membership.MembershipRenewRequest;
import com.gym.dto.membership.MembershipUpgradeReviewRequest;
import com.gym.service.MembershipService;
import com.gym.util.SecurityUtil;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/memberships")
@PreAuthorize("hasRole('ADMIN')")
public class AdminMembershipController {

    private final MembershipService membershipService;

    public AdminMembershipController(MembershipService membershipService) {
        this.membershipService = membershipService;
    }

    @GetMapping
    public ApiResponse<?> list() {
        return ApiResponse.success(membershipService.listMemberships());
    }

    @GetMapping("/plans")
    public ApiResponse<?> listPlans() {
        return ApiResponse.success(membershipService.listPlans());
    }

    @PostMapping("/plans")
    public ApiResponse<Void> savePlan(@Validated @RequestBody MembershipPlanSaveRequest request) {
        membershipService.savePlan(request);
        return ApiResponse.success("会员套餐已保存", null);
    }

    @GetMapping("/requests")
    public ApiResponse<?> listRequests() {
        return ApiResponse.success(membershipService.listUpgradeRequests());
    }

    @PostMapping("/open")
    public ApiResponse<Void> open(@Validated @RequestBody MembershipOpenRequest request) {
        membershipService.openCard(request);
        return ApiResponse.success("办卡成功", null);
    }

    @PostMapping("/renew")
    public ApiResponse<Void> renew(@Validated @RequestBody MembershipRenewRequest request) {
        membershipService.renewCard(request);
        return ApiResponse.success("续费成功", null);
    }

    @PostMapping("/requests/{id}/approve")
    public ApiResponse<Void> approve(@PathVariable Long id, @RequestBody(required = false) MembershipUpgradeReviewRequest request) {
        membershipService.approveUpgradeRequest(id, SecurityUtil.getCurrentUserId(), request);
        return ApiResponse.success("会员申请已通过", null);
    }

    @PostMapping("/requests/{id}/reject")
    public ApiResponse<Void> reject(@PathVariable Long id, @RequestBody(required = false) MembershipUpgradeReviewRequest request) {
        membershipService.rejectUpgradeRequest(id, SecurityUtil.getCurrentUserId(), request);
        return ApiResponse.success("会员申请已驳回", null);
    }
}

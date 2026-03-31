package com.gym.controller;

import com.gym.common.ApiResponse;
import com.gym.dto.announcement.AnnouncementSaveRequest;
import com.gym.service.AnnouncementService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/announcements")
@PreAuthorize("hasRole('ADMIN')")
public class AdminAnnouncementController {

    private final AnnouncementService announcementService;

    public AdminAnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @GetMapping
    public ApiResponse<?> list(@RequestParam(required = false) String keyword) {
        return ApiResponse.success(announcementService.listAll(keyword));
    }

    @PostMapping
    public ApiResponse<Void> save(@Validated @RequestBody AnnouncementSaveRequest request) {
        announcementService.save(request);
        return ApiResponse.success("保存成功", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        announcementService.delete(id);
        return ApiResponse.success("删除成功", null);
    }
}

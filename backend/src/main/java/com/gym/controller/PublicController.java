package com.gym.controller;

import com.gym.common.ApiResponse;
import com.gym.service.AnnouncementService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public")
public class PublicController {

    private final AnnouncementService announcementService;

    public PublicController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @GetMapping("/health")
    public ApiResponse<String> health() {
        return ApiResponse.success("backend ok");
    }

    @GetMapping("/announcements")
    public ApiResponse<?> announcements() {
        return ApiResponse.success(announcementService.listLatest());
    }
}

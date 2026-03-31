package com.gym.controller;

import com.gym.common.ApiResponse;
import com.gym.service.AnnouncementService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user/announcements")
public class UserAnnouncementController {

    private final AnnouncementService announcementService;

    public UserAnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @GetMapping
    public ApiResponse<?> list() {
        return ApiResponse.success(announcementService.listAll());
    }
}

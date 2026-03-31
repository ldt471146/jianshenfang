package com.gym.dto.announcement;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class AnnouncementSaveRequest {
    private Long id;
    @NotBlank
    private String title;
    @NotBlank
    private String content;
    private Boolean pinned;
}

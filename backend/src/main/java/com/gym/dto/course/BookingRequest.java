package com.gym.dto.course;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class BookingRequest {
    @NotNull
    private Long courseId;
}

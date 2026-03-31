package com.gym.dto.course;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CourseSaveRequest {
    private Long id;
    @NotBlank
    private String name;
    private Long coachId;
    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
    @NotBlank
    private String location;
    @NotNull
    private Integer capacity;
    private String description;
    @NotBlank
    private String chargeType;
    @NotNull
    private BigDecimal price;
}

package com.gym.dto.membership;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class MembershipPlanSaveRequest {
    private Long id;
    @NotBlank
    private String name;
    @NotBlank
    private String membershipType;
    @NotNull
    @Min(1)
    private Integer durationDays;
    @NotNull
    private BigDecimal price;
    @NotNull
    private Boolean enabled;
    private String description;
}

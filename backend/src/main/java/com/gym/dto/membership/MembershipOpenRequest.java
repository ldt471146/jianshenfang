package com.gym.dto.membership;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class MembershipOpenRequest {
    @NotNull
    private Long userId;
    @NotNull
    private Long planId;
    private String remark;
}

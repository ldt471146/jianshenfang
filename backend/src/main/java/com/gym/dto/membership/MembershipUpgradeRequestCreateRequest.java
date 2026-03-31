package com.gym.dto.membership;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class MembershipUpgradeRequestCreateRequest {
    @NotNull
    private Long planId;
}

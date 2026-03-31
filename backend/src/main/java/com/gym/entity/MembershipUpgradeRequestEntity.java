package com.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("membership_upgrade_request")
public class MembershipUpgradeRequestEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long planId;
    private String membershipType;
    private Integer durationMonths;
    private BigDecimal amount;
    private String paymentChannelMock;
    private String paymentReference;
    private String status;
    private Long reviewBy;
    private LocalDateTime reviewTime;
    private String reviewRemark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

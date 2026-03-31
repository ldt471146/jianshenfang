package com.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("course")
public class CourseEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Long coachId;
    private Long creatorUserId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String location;
    private Integer capacity;
    private Integer bookedCount;
    private String description;
    private String chargeType;
    private BigDecimal price;
    private String approvalStatus;
    private Long reviewBy;
    private LocalDateTime reviewTime;
    private String reviewRemark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

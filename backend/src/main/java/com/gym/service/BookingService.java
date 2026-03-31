package com.gym.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gym.entity.CoachEntity;
import com.gym.entity.CourseBookingEntity;
import com.gym.entity.CourseEntity;
import com.gym.entity.MembershipCardEntity;
import com.gym.exception.BusinessException;
import com.gym.mapper.CoachMapper;
import com.gym.mapper.CourseBookingMapper;
import com.gym.mapper.CourseMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private final CourseBookingMapper courseBookingMapper;
    private final CourseMapper courseMapper;
    private final CoachMapper coachMapper;
    private final MembershipService membershipService;

    public BookingService(CourseBookingMapper courseBookingMapper,
                          CourseMapper courseMapper,
                          CoachMapper coachMapper,
                          MembershipService membershipService) {
        this.courseBookingMapper = courseBookingMapper;
        this.courseMapper = courseMapper;
        this.coachMapper = coachMapper;
        this.membershipService = membershipService;
    }

    @Transactional
    public void book(Long userId, Long courseId) {
        MembershipCardEntity card = membershipService.getActiveCard(userId);
        if (card == null) {
            throw new BusinessException(400, "只有有效会员才可预约课程");
        }
        CourseEntity course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new BusinessException(404, "课程不存在");
        }
        if (!"APPROVED".equals(course.getApprovalStatus())) {
            throw new BusinessException(400, "该课程暂未开放预约");
        }
        if (course.getEndTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException(400, "已结束课程不可预约");
        }
        CourseBookingEntity booking = courseBookingMapper.selectOne(new LambdaQueryWrapper<CourseBookingEntity>()
                .eq(CourseBookingEntity::getUserId, userId)
                .eq(CourseBookingEntity::getCourseId, courseId)
                .last("limit 1"));
        if (booking != null && "BOOKED".equals(booking.getStatus())) {
            throw new BusinessException(400, "不可重复预约同一课程");
        }
        if (course.getBookedCount() >= course.getCapacity()) {
            throw new BusinessException(400, "课程名额已满");
        }
        if (booking == null) {
            booking = new CourseBookingEntity();
            booking.setUserId(userId);
            booking.setCourseId(courseId);
            booking.setCreatedAt(LocalDateTime.now());
            booking.setStatus("BOOKED");
            courseBookingMapper.insert(booking);
        } else {
            booking.setStatus("BOOKED");
            booking.setCancelledAt(null);
            courseBookingMapper.updateById(booking);
        }
        course.setBookedCount(course.getBookedCount() + 1);
        course.setUpdatedAt(LocalDateTime.now());
        courseMapper.updateById(course);
    }

    @Transactional
    public void cancel(Long userId, Long courseId) {
        CourseBookingEntity booking = courseBookingMapper.selectOne(new LambdaQueryWrapper<CourseBookingEntity>()
                .eq(CourseBookingEntity::getUserId, userId)
                .eq(CourseBookingEntity::getCourseId, courseId)
                .eq(CourseBookingEntity::getStatus, "BOOKED")
                .last("limit 1"));
        if (booking == null) {
            throw new BusinessException(404, "预约记录不存在");
        }
        booking.setStatus("CANCELLED");
        booking.setCancelledAt(LocalDateTime.now());
        courseBookingMapper.updateById(booking);

        CourseEntity course = courseMapper.selectById(courseId);
        course.setBookedCount(Math.max(0, course.getBookedCount() - 1));
        course.setUpdatedAt(LocalDateTime.now());
        courseMapper.updateById(course);
    }

    public List<Map<String, Object>> listMyBookings(Long userId) {
        Map<Long, CourseEntity> courseMap = courseMapper.selectList(null).stream()
                .collect(Collectors.toMap(CourseEntity::getId, item -> item));
        Map<Long, CoachEntity> coachMap = coachMapper.selectList(null).stream()
                .collect(Collectors.toMap(CoachEntity::getId, item -> item));

        return courseBookingMapper.selectList(new LambdaQueryWrapper<CourseBookingEntity>()
                        .eq(CourseBookingEntity::getUserId, userId)
                        .orderByDesc(CourseBookingEntity::getCreatedAt))
                .stream().map(item -> {
                    CourseEntity course = courseMap.get(item.getCourseId());
                    CoachEntity coach = course == null ? null : coachMap.get(course.getCoachId());
                    Map<String, Object> result = new HashMap<>();
                    result.put("id", item.getId());
                    result.put("courseId", item.getCourseId());
                    result.put("courseName", course == null ? "" : course.getName());
                    result.put("coachName", coach == null ? "" : coach.getName());
                    result.put("startTime", course == null ? null : course.getStartTime());
                    result.put("endTime", course == null ? null : course.getEndTime());
                    result.put("location", course == null ? "" : course.getLocation());
                    result.put("status", item.getStatus());
                    result.put("createdAt", item.getCreatedAt());
                    return result;
                }).collect(Collectors.toList());
    }
}

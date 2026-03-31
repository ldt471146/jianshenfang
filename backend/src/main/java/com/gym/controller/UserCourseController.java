package com.gym.controller;

import com.gym.common.ApiResponse;
import com.gym.dto.course.BookingRequest;
import com.gym.service.BookingService;
import com.gym.service.CourseService;
import com.gym.util.SecurityUtil;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user/courses")
public class UserCourseController {

    private final CourseService courseService;
    private final BookingService bookingService;

    public UserCourseController(CourseService courseService, BookingService bookingService) {
        this.courseService = courseService;
        this.bookingService = bookingService;
    }

    @GetMapping
    public ApiResponse<?> list() {
        return ApiResponse.success(courseService.listApproved());
    }

    @PostMapping("/book")
    public ApiResponse<Void> book(@Validated @RequestBody BookingRequest request) {
        bookingService.book(SecurityUtil.getCurrentUserId(), request.getCourseId());
        return ApiResponse.success("预约成功", null);
    }

    @PostMapping("/cancel")
    public ApiResponse<Void> cancel(@Validated @RequestBody BookingRequest request) {
        bookingService.cancel(SecurityUtil.getCurrentUserId(), request.getCourseId());
        return ApiResponse.success("取消成功", null);
    }

    @GetMapping("/my")
    public ApiResponse<?> myBookings() {
        return ApiResponse.success(bookingService.listMyBookings(SecurityUtil.getCurrentUserId()));
    }
}

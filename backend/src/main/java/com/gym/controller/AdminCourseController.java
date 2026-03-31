package com.gym.controller;

import com.gym.common.ApiResponse;
import com.gym.dto.course.CourseReviewRequest;
import com.gym.dto.course.CourseSaveRequest;
import com.gym.service.CourseService;
import com.gym.util.SecurityUtil;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/courses")
@PreAuthorize("hasRole('ADMIN')")
public class AdminCourseController {

    private final CourseService courseService;

    public AdminCourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public ApiResponse<?> list() {
        return ApiResponse.success(courseService.listAll());
    }

    @GetMapping("/pending")
    public ApiResponse<?> pending() {
        return ApiResponse.success(courseService.listPendingApprovals());
    }

    @PostMapping
    public ApiResponse<Void> save(@Validated @RequestBody CourseSaveRequest request) {
        courseService.saveByAdmin(request);
        return ApiResponse.success("保存成功", null);
    }

    @PostMapping("/{id}/approve")
    public ApiResponse<Void> approve(@PathVariable Long id, @RequestBody(required = false) CourseReviewRequest request) {
        courseService.approveCourse(id, SecurityUtil.getCurrentUserId(), request);
        return ApiResponse.success("课程审批通过", null);
    }

    @PostMapping("/{id}/reject")
    public ApiResponse<Void> reject(@PathVariable Long id, @RequestBody(required = false) CourseReviewRequest request) {
        courseService.rejectCourse(id, SecurityUtil.getCurrentUserId(), request);
        return ApiResponse.success("课程已驳回", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        courseService.delete(id);
        return ApiResponse.success("删除成功", null);
    }
}

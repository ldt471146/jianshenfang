package com.gym.controller;

import com.gym.common.ApiResponse;
import com.gym.dto.course.CourseSaveRequest;
import com.gym.service.CourseService;
import com.gym.util.SecurityUtil;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/coach/courses")
@PreAuthorize("hasRole('COACH')")
public class CoachCourseController {

    private final CourseService courseService;

    public CoachCourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public ApiResponse<?> listMine() {
        return ApiResponse.success(courseService.listCoachCourses(SecurityUtil.getCurrentUserId()));
    }

    @PostMapping
    public ApiResponse<Void> submit(@Validated @RequestBody CourseSaveRequest request) {
        courseService.submitByCoach(SecurityUtil.getCurrentUserId(), request);
        return ApiResponse.success("课程申请已提交审批", null);
    }

    @GetMapping("/{courseId}/members")
    public ApiResponse<?> members(@PathVariable Long courseId) {
        return ApiResponse.success(courseService.listCourseMembers(SecurityUtil.getCurrentUserId(), courseId));
    }
}

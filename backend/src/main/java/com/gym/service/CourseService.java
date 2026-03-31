package com.gym.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gym.dto.course.CourseReviewRequest;
import com.gym.dto.course.CourseSaveRequest;
import com.gym.entity.CoachEntity;
import com.gym.entity.CourseBookingEntity;
import com.gym.entity.CourseEntity;
import com.gym.entity.MembershipCardEntity;
import com.gym.entity.UserEntity;
import com.gym.exception.BusinessException;
import com.gym.mapper.CoachMapper;
import com.gym.mapper.CourseBookingMapper;
import com.gym.mapper.CourseMapper;
import com.gym.mapper.MembershipCardMapper;
import com.gym.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CourseService {

    private final CourseMapper courseMapper;
    private final CoachMapper coachMapper;
    private final CourseBookingMapper courseBookingMapper;
    private final MembershipCardMapper membershipCardMapper;
    private final UserMapper userMapper;
    private final CoachService coachService;

    public CourseService(CourseMapper courseMapper,
                         CoachMapper coachMapper,
                         CourseBookingMapper courseBookingMapper,
                         MembershipCardMapper membershipCardMapper,
                         UserMapper userMapper,
                         CoachService coachService) {
        this.courseMapper = courseMapper;
        this.coachMapper = coachMapper;
        this.courseBookingMapper = courseBookingMapper;
        this.membershipCardMapper = membershipCardMapper;
        this.userMapper = userMapper;
        this.coachService = coachService;
    }

    public List<Map<String, Object>> listAll() {
        return listByWrapper(new LambdaQueryWrapper<CourseEntity>().orderByDesc(CourseEntity::getStartTime));
    }

    public List<Map<String, Object>> listApproved() {
        return listByWrapper(new LambdaQueryWrapper<CourseEntity>()
                .eq(CourseEntity::getApprovalStatus, "APPROVED")
                .orderByDesc(CourseEntity::getStartTime));
    }

    public List<Map<String, Object>> listPendingApprovals() {
        return listByWrapper(new LambdaQueryWrapper<CourseEntity>()
                .eq(CourseEntity::getApprovalStatus, "PENDING")
                .orderByDesc(CourseEntity::getCreatedAt));
    }

    public List<Map<String, Object>> listCoachCourses(Long userId) {
        CoachEntity coach = coachService.getByUserId(userId);
        if (coach == null) {
            throw new BusinessException(404, "当前账号未绑定教练资料");
        }
        return listByWrapper(new LambdaQueryWrapper<CourseEntity>()
                .eq(CourseEntity::getCoachId, coach.getId())
                .orderByDesc(CourseEntity::getStartTime));
    }

    public List<Map<String, Object>> listCourseMembers(Long userId, Long courseId) {
        CoachEntity coach = coachService.getByUserId(userId);
        if (coach == null) {
            throw new BusinessException(404, "当前账号未绑定教练资料");
        }
        CourseEntity course = courseMapper.selectById(courseId);
        if (course == null || !coach.getId().equals(course.getCoachId())) {
            throw new BusinessException(403, "无权查看该课程成员");
        }
        Map<Long, UserEntity> userMap = userMapper.selectList(null).stream().collect(Collectors.toMap(UserEntity::getId, item -> item));
        Map<Long, MembershipCardEntity> membershipMap = membershipCardMapper.selectList(null).stream()
                .collect(Collectors.toMap(MembershipCardEntity::getUserId, item -> item, (left, right) -> right));
        return courseBookingMapper.selectList(new LambdaQueryWrapper<CourseBookingEntity>()
                        .eq(CourseBookingEntity::getCourseId, courseId)
                        .orderByDesc(CourseBookingEntity::getCreatedAt))
                .stream().map(item -> {
                    UserEntity user = userMap.get(item.getUserId());
                    MembershipCardEntity membership = membershipMap.get(item.getUserId());
                    Map<String, Object> result = new HashMap<>();
                    result.put("bookingId", item.getId());
                    result.put("userId", item.getUserId());
                    result.put("username", user == null ? "" : user.getUsername());
                    result.put("realName", user == null ? "" : user.getRealName());
                    result.put("phone", user == null ? "" : user.getPhone());
                    result.put("email", user == null ? "" : user.getEmail());
                    result.put("gender", user == null ? "" : user.getGender());
                    result.put("membershipType", membership == null ? null : membership.getMembershipType());
                    result.put("membershipStatus", membership == null ? "NONE" : membership.getStatus());
                    result.put("membershipEndDate", membership == null ? null : membership.getEndDate());
                    result.put("status", item.getStatus());
                    result.put("createdAt", item.getCreatedAt());
                    return result;
                }).collect(Collectors.toList());
    }

    public void saveByAdmin(CourseSaveRequest request) {
        validateCourseRequest(request, false);
        CourseEntity course = request.getId() == null ? buildBaseCourse(request) : getExistingCourse(request.getId());
        if (request.getId() != null) {
            applyCourseUpdate(course, request);
        }
        course.setApprovalStatus("APPROVED");
        if (request.getId() == null) {
            courseMapper.insert(course);
        } else {
            courseMapper.updateById(course);
        }
    }

    public void submitByCoach(Long userId, CourseSaveRequest request) {
        validateCourseRequest(request, true);
        CoachEntity coach = coachService.getByUserId(userId);
        if (coach == null) {
            throw new BusinessException(404, "当前账号未绑定教练资料");
        }
        CourseEntity course;
        if (request.getId() == null) {
            course = buildBaseCourse(request);
        } else {
            course = getExistingCourse(request.getId());
            if (!coach.getId().equals(course.getCoachId())) {
                throw new BusinessException(403, "仅可维护自己的课程");
            }
            applyCourseUpdate(course, request);
        }
        course.setCoachId(coach.getId());
        course.setCreatorUserId(userId);
        course.setApprovalStatus("PENDING");
        course.setReviewRemark(null);
        course.setReviewBy(null);
        course.setReviewTime(null);
        if (request.getId() == null) {
            courseMapper.insert(course);
        } else {
            courseMapper.updateById(course);
        }
    }

    public void approveCourse(Long courseId, Long reviewerId, CourseReviewRequest request) {
        CourseEntity course = getExistingCourse(courseId);
        course.setApprovalStatus("APPROVED");
        course.setReviewBy(reviewerId);
        course.setReviewTime(LocalDateTime.now());
        course.setReviewRemark(request == null ? null : request.getReviewRemark());
        course.setUpdatedAt(LocalDateTime.now());
        courseMapper.updateById(course);
    }

    public void rejectCourse(Long courseId, Long reviewerId, CourseReviewRequest request) {
        CourseEntity course = getExistingCourse(courseId);
        course.setApprovalStatus("REJECTED");
        course.setReviewBy(reviewerId);
        course.setReviewTime(LocalDateTime.now());
        course.setReviewRemark(request == null ? null : request.getReviewRemark());
        course.setUpdatedAt(LocalDateTime.now());
        courseMapper.updateById(course);
    }

    public void delete(Long id) {
        courseMapper.deleteById(id);
    }

    private List<Map<String, Object>> listByWrapper(LambdaQueryWrapper<CourseEntity> wrapper) {
        Map<Long, CoachEntity> coachMap = coachMapper.selectList(null).stream()
                .collect(Collectors.toMap(CoachEntity::getId, item -> item));
        return courseMapper.selectList(wrapper).stream().map(item -> convert(item, coachMap.get(item.getCoachId()))).collect(Collectors.toList());
    }

    private void validateCourseRequest(CourseSaveRequest request, boolean requireFutureStart) {
        if (request.getCapacity() == null || request.getCapacity() < 1) {
            throw new BusinessException(400, "课程容量必须大于 0");
        }
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new BusinessException(400, "课程结束时间必须晚于开始时间");
        }
        if (requireFutureStart && !request.getStartTime().isAfter(LocalDateTime.now())) {
            throw new BusinessException(400, "教练发布课程时，开始时间必须晚于当前时间");
        }
        if (!java.util.Arrays.asList("FREE", "PAID").contains(request.getChargeType())) {
            throw new BusinessException(400, "课程收费类型仅支持免费或付费");
        }
        if ("FREE".equals(request.getChargeType())) {
            request.setPrice(BigDecimal.ZERO);
        } else if (request.getPrice() == null || request.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(400, "付费课程价格必须大于 0");
        }
    }

    private CourseEntity getExistingCourse(Long courseId) {
        CourseEntity course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new BusinessException(404, "课程不存在");
        }
        return course;
    }

    private CourseEntity buildBaseCourse(CourseSaveRequest request) {
        CourseEntity course = new CourseEntity();
        course.setName(request.getName());
        course.setCoachId(request.getCoachId());
        course.setStartTime(request.getStartTime());
        course.setEndTime(request.getEndTime());
        course.setLocation(request.getLocation());
        course.setCapacity(request.getCapacity());
        course.setBookedCount(0);
        course.setDescription(request.getDescription());
        course.setChargeType(request.getChargeType());
        course.setPrice(normalizePrice(request));
        course.setCreatedAt(LocalDateTime.now());
        course.setUpdatedAt(LocalDateTime.now());
        return course;
    }

    private void applyCourseUpdate(CourseEntity course, CourseSaveRequest request) {
        course.setName(request.getName());
        course.setCoachId(request.getCoachId());
        course.setStartTime(request.getStartTime());
        course.setEndTime(request.getEndTime());
        course.setLocation(request.getLocation());
        course.setCapacity(request.getCapacity());
        course.setDescription(request.getDescription());
        course.setChargeType(request.getChargeType());
        course.setPrice(normalizePrice(request));
        if (course.getBookedCount() > course.getCapacity()) {
            course.setBookedCount(course.getCapacity());
        }
        course.setUpdatedAt(LocalDateTime.now());
    }

    private BigDecimal normalizePrice(CourseSaveRequest request) {
        return "FREE".equals(request.getChargeType()) ? BigDecimal.ZERO : request.getPrice();
    }

    private Map<String, Object> convert(CourseEntity item, CoachEntity coach) {
        Map<String, Object> result = new HashMap<>();
        result.put("id", item.getId());
        result.put("name", item.getName());
        result.put("coachId", item.getCoachId());
        result.put("coachName", coach == null ? "" : coach.getName());
        result.put("startTime", item.getStartTime());
        result.put("endTime", item.getEndTime());
        result.put("location", item.getLocation());
        result.put("capacity", item.getCapacity());
        result.put("bookedCount", item.getBookedCount());
        result.put("description", item.getDescription());
        result.put("chargeType", item.getChargeType());
        result.put("price", item.getPrice());
        result.put("approvalStatus", item.getApprovalStatus());
        result.put("reviewRemark", item.getReviewRemark());
        result.put("status", resolveStatus(item));
        return result;
    }

    private String resolveStatus(CourseEntity course) {
        if (!"APPROVED".equals(course.getApprovalStatus())) {
            return course.getApprovalStatus();
        }
        LocalDateTime now = LocalDateTime.now();
        if (course.getEndTime().isBefore(now)) {
            return "FINISHED";
        }
        if (course.getBookedCount() >= course.getCapacity()) {
            return "FULL";
        }
        return "AVAILABLE";
    }
}

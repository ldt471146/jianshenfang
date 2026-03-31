package com.gym.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.PageResponse;
import com.gym.dto.user.PasswordUpdateRequest;
import com.gym.dto.user.ProfileUpdateRequest;
import com.gym.dto.user.UserSaveRequest;
import com.gym.entity.UserEntity;
import com.gym.exception.BusinessException;
import com.gym.entity.CoachEntity;
import com.gym.entity.CourseEntity;
import com.gym.mapper.CoachMapper;
import com.gym.mapper.CourseBookingMapper;
import com.gym.mapper.CourseMapper;
import com.gym.mapper.MembershipCardMapper;
import com.gym.mapper.MembershipPaymentMapper;
import com.gym.mapper.MembershipUpgradeRequestMapper;
import com.gym.mapper.UserMapper;
import com.gym.security.LoginUser;
import com.gym.util.SecurityUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final CourseBookingMapper courseBookingMapper;
    private final MembershipPaymentMapper membershipPaymentMapper;
    private final MembershipCardMapper membershipCardMapper;
    private final MembershipUpgradeRequestMapper membershipUpgradeRequestMapper;
    private final CoachMapper coachMapper;
    private final CourseMapper courseMapper;

    public UserService(UserMapper userMapper, PasswordEncoder passwordEncoder, CourseBookingMapper courseBookingMapper, MembershipPaymentMapper membershipPaymentMapper, MembershipCardMapper membershipCardMapper, MembershipUpgradeRequestMapper membershipUpgradeRequestMapper, CoachMapper coachMapper, CourseMapper courseMapper) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.courseBookingMapper = courseBookingMapper;
        this.membershipPaymentMapper = membershipPaymentMapper;
        this.membershipCardMapper = membershipCardMapper;
        this.membershipUpgradeRequestMapper = membershipUpgradeRequestMapper;
        this.coachMapper = coachMapper;
        this.courseMapper = courseMapper;
    }

    public PageResponse<UserEntity> pageUsers(long pageNum, long pageSize, String keyword) {
        LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(item -> item.like(UserEntity::getUsername, keyword).or().like(UserEntity::getRealName, keyword));
        }
        wrapper.orderByDesc(UserEntity::getCreatedAt);
        Page<UserEntity> page = userMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        page.getRecords().forEach(item -> item.setPassword(null));
        return new PageResponse<>(page.getTotal(), page.getRecords());
    }

    public void saveUser(UserSaveRequest request) {
        UserEntity existing = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getUsername, request.getUsername())
                .ne(request.getId() != null, UserEntity::getId, request.getId())
                .last("limit 1"));
        if (existing != null) {
            throw new BusinessException(400, "用户名已存在");
        }

        if (request.getId() == null) {
            if (!StringUtils.hasText(request.getPassword())) {
                throw new BusinessException(400, "新增用户必须填写密码");
            }
            UserEntity user = new UserEntity();
            user.setUsername(request.getUsername());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setRealName(request.getRealName());
            user.setPhone(request.getPhone());
            user.setEmail(request.getEmail());
            user.setGender(request.getGender());
            user.setRole(StringUtils.hasText(request.getRole()) ? request.getRole() : "USER");
            user.setEnabled(request.getEnabled() == null ? true : request.getEnabled());
            user.setCreatedAt(LocalDateTime.now());
            user.setUpdatedAt(LocalDateTime.now());
            userMapper.insert(user);
            return;
        }

        UserEntity user = userMapper.selectById(request.getId());
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        user.setUsername(request.getUsername());
        if (StringUtils.hasText(request.getPassword())) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setGender(request.getGender());
        if (StringUtils.hasText(request.getRole())) {
            user.setRole(request.getRole());
        }
        if (request.getEnabled() != null) {
            user.setEnabled(request.getEnabled());
        }
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
    }

    @Transactional
    public void deleteUser(Long id) {
        if (id == null) {
            throw new BusinessException(400, "缺少用户ID");
        }
        Long currentUserId = null;
        try {
            currentUserId = SecurityUtil.getCurrentUserId();
        } catch (Exception ignored) {
        }
        if (currentUserId != null && currentUserId.equals(id)) {
            throw new BusinessException(400, "不能删除当前登录账号");
        }
        UserEntity user = userMapper.selectById(id);
        if (user == null) {
            return;
        }
        CoachEntity coach = coachMapper.selectOne(new LambdaQueryWrapper<CoachEntity>().eq(CoachEntity::getUserId, id).last("limit 1"));
        if (coach != null) {
            java.util.List<CourseEntity> coachCourses = courseMapper.selectList(new LambdaQueryWrapper<CourseEntity>().eq(CourseEntity::getCoachId, coach.getId()));
            java.util.List<Long> courseIds = coachCourses.stream().map(CourseEntity::getId).collect(java.util.stream.Collectors.toList());
            if (!courseIds.isEmpty()) {
                courseBookingMapper.delete(new LambdaQueryWrapper<com.gym.entity.CourseBookingEntity>().in(com.gym.entity.CourseBookingEntity::getCourseId, courseIds));
                courseMapper.delete(new LambdaQueryWrapper<CourseEntity>().in(CourseEntity::getId, courseIds));
            }
            coachMapper.deleteById(coach.getId());
        }
        courseBookingMapper.delete(new LambdaQueryWrapper<com.gym.entity.CourseBookingEntity>().eq(com.gym.entity.CourseBookingEntity::getUserId, id));
        membershipPaymentMapper.delete(new LambdaQueryWrapper<com.gym.entity.MembershipPaymentEntity>().eq(com.gym.entity.MembershipPaymentEntity::getUserId, id));
        membershipCardMapper.delete(new LambdaQueryWrapper<com.gym.entity.MembershipCardEntity>().eq(com.gym.entity.MembershipCardEntity::getUserId, id));
        membershipUpgradeRequestMapper.delete(new LambdaQueryWrapper<com.gym.entity.MembershipUpgradeRequestEntity>().eq(com.gym.entity.MembershipUpgradeRequestEntity::getUserId, id));
        courseMapper.selectList(new LambdaQueryWrapper<CourseEntity>().eq(CourseEntity::getReviewBy, id)).forEach(item -> { item.setReviewBy(null); item.setUpdatedAt(LocalDateTime.now()); courseMapper.updateById(item); });
        courseMapper.selectList(new LambdaQueryWrapper<CourseEntity>().eq(CourseEntity::getCreatorUserId, id)).forEach(item -> { item.setCreatorUserId(null); item.setUpdatedAt(LocalDateTime.now()); courseMapper.updateById(item); });
        membershipUpgradeRequestMapper.selectList(new LambdaQueryWrapper<com.gym.entity.MembershipUpgradeRequestEntity>().eq(com.gym.entity.MembershipUpgradeRequestEntity::getReviewBy, id)).forEach(item -> { item.setReviewBy(null); item.setUpdatedAt(LocalDateTime.now()); membershipUpgradeRequestMapper.updateById(item); });
        userMapper.deleteById(id);
    }

    public UserEntity getCurrentProfile() {
        LoginUser loginUser = SecurityUtil.getLoginUser();
        UserEntity user = userMapper.selectById(loginUser.getUser().getId());
        user.setPassword(null);
        return user;
    }

    public void updateProfile(ProfileUpdateRequest request) {
        UserEntity user = userMapper.selectById(SecurityUtil.getCurrentUserId());
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setGender(request.getGender());
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
    }

    public void updatePassword(PasswordUpdateRequest request) {
        UserEntity user = userMapper.selectById(SecurityUtil.getCurrentUserId());
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException(400, "旧密码不正确");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
    }
}

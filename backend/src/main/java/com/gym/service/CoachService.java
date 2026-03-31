package com.gym.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gym.dto.coach.CoachSaveRequest;
import com.gym.entity.CoachEntity;
import com.gym.entity.UserEntity;
import com.gym.exception.BusinessException;
import com.gym.mapper.CoachMapper;
import com.gym.mapper.UserMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CoachService {

    private final CoachMapper coachMapper;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final UserService userService;

    public CoachService(CoachMapper coachMapper, UserMapper userMapper, PasswordEncoder passwordEncoder, UserService userService) {
        this.coachMapper = coachMapper;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.userService = userService;
    }

    public List<Map<String, Object>> list() {
        Map<Long, UserEntity> userMap = userMapper.selectList(null).stream()
                .collect(Collectors.toMap(UserEntity::getId, item -> item));
        return coachMapper.selectList(new LambdaQueryWrapper<CoachEntity>().orderByDesc(CoachEntity::getCreatedAt))
                .stream().map(item -> convert(item, userMap.get(item.getUserId()))).collect(Collectors.toList());
    }

    public void save(CoachSaveRequest request) {
        if (request.getId() == null) {
            UserEntity user = createCoachUser(request);
            CoachEntity coach = new CoachEntity();
            coach.setUserId(user.getId());
            coach.setName(request.getName());
            coach.setPhone(request.getPhone());
            coach.setSpecialty(request.getSpecialty());
            coach.setLevel(request.getLevel());
            coach.setIntro(request.getIntro());
            coach.setEnabled(request.getEnabled() == null ? true : request.getEnabled());
            coach.setCreatedAt(LocalDateTime.now());
            coach.setUpdatedAt(LocalDateTime.now());
            coachMapper.insert(coach);
            return;
        }
        CoachEntity coach = coachMapper.selectById(request.getId());
        if (coach == null) {
            throw new BusinessException(404, "教练不存在");
        }
        UserEntity user = coach.getUserId() == null ? createCoachUser(request) : userMapper.selectById(coach.getUserId());
        if (user != null) {
            if (StringUtils.hasText(request.getUsername())) {
                UserEntity existing = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>()
                        .eq(UserEntity::getUsername, request.getUsername())
                        .ne(UserEntity::getId, user.getId())
                        .last("limit 1"));
                if (existing != null) {
                    throw new BusinessException(400, "教练登录账号已存在");
                }
                user.setUsername(request.getUsername());
            }
            user.setRealName(request.getName());
            user.setPhone(request.getPhone());
            user.setEmail(request.getEmail());
            user.setGender(request.getGender());
            user.setRole("COACH");
            user.setEnabled(request.getEnabled() == null ? true : request.getEnabled());
            if (StringUtils.hasText(request.getPassword())) {
                user.setPassword(passwordEncoder.encode(request.getPassword()));
            }
            user.setUpdatedAt(LocalDateTime.now());
            userMapper.updateById(user);
            coach.setUserId(user.getId());
        }
        coach.setName(request.getName());
        coach.setPhone(request.getPhone());
        coach.setSpecialty(request.getSpecialty());
        coach.setLevel(request.getLevel());
        coach.setIntro(request.getIntro());
        coach.setEnabled(request.getEnabled() == null ? coach.getEnabled() : request.getEnabled());
        coach.setUpdatedAt(LocalDateTime.now());
        coachMapper.updateById(coach);
    }

    public void delete(Long id) {
        CoachEntity coach = coachMapper.selectById(id);
        if (coach == null) {
            return;
        }
        if (coach.getUserId() != null) {
            userService.deleteUser(coach.getUserId());
            return;
        }
        coachMapper.deleteById(id);
    }

    public CoachEntity getByUserId(Long userId) {
        return coachMapper.selectOne(new LambdaQueryWrapper<CoachEntity>()
                .eq(CoachEntity::getUserId, userId)
                .last("limit 1"));
    }

    private UserEntity createCoachUser(CoachSaveRequest request) {
        if (!StringUtils.hasText(request.getUsername())) {
            throw new BusinessException(400, "请填写教练登录账号");
        }
        if (!StringUtils.hasText(request.getPassword())) {
            throw new BusinessException(400, "请填写教练登录密码");
        }
        UserEntity existing = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getUsername, request.getUsername())
                .last("limit 1"));
        if (existing != null) {
            throw new BusinessException(400, "教练登录账号已存在");
        }
        UserEntity user = new UserEntity();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getName());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setGender(request.getGender());
        user.setRole("COACH");
        user.setEnabled(request.getEnabled() == null ? true : request.getEnabled());
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.insert(user);
        return user;
    }

    private Map<String, Object> convert(CoachEntity coach, UserEntity user) {
        Map<String, Object> item = new HashMap<>();
        item.put("id", coach.getId());
        item.put("userId", coach.getUserId());
        item.put("username", user == null ? "" : user.getUsername());
        item.put("email", user == null ? "" : user.getEmail());
        item.put("gender", user == null ? "男" : user.getGender());
        item.put("name", coach.getName());
        item.put("phone", coach.getPhone());
        item.put("specialty", coach.getSpecialty());
        item.put("level", coach.getLevel());
        item.put("intro", coach.getIntro());
        item.put("enabled", coach.getEnabled());
        return item;
    }
}

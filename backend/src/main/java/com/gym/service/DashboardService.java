package com.gym.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gym.entity.AnnouncementEntity;
import com.gym.entity.CoachEntity;
import com.gym.entity.CourseBookingEntity;
import com.gym.entity.CourseEntity;
import com.gym.entity.MembershipCardEntity;
import com.gym.entity.UserEntity;
import com.gym.mapper.AnnouncementMapper;
import com.gym.mapper.CoachMapper;
import com.gym.mapper.CourseBookingMapper;
import com.gym.mapper.CourseMapper;
import com.gym.mapper.MembershipCardMapper;
import com.gym.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class DashboardService {

    private final UserMapper userMapper;
    private final MembershipCardMapper membershipCardMapper;
    private final CourseMapper courseMapper;
    private final CourseBookingMapper courseBookingMapper;
    private final AnnouncementMapper announcementMapper;
    private final CoachMapper coachMapper;

    public DashboardService(UserMapper userMapper,
                            MembershipCardMapper membershipCardMapper,
                            CourseMapper courseMapper,
                            CourseBookingMapper courseBookingMapper,
                            AnnouncementMapper announcementMapper,
                            CoachMapper coachMapper) {
        this.userMapper = userMapper;
        this.membershipCardMapper = membershipCardMapper;
        this.courseMapper = courseMapper;
        this.courseBookingMapper = courseBookingMapper;
        this.announcementMapper = announcementMapper;
        this.coachMapper = coachMapper;
    }

    public Map<String, Object> getAdminDashboard() {
        Map<String, Object> result = new HashMap<>();
        result.put("totalUsers", userMapper.selectCount(new LambdaQueryWrapper<UserEntity>()));
        result.put("totalMembers", membershipCardMapper.selectCount(new LambdaQueryWrapper<MembershipCardEntity>()));
        result.put("totalCourses", courseMapper.selectCount(new LambdaQueryWrapper<CourseEntity>()));
        result.put("totalBookings", courseBookingMapper.selectCount(new LambdaQueryWrapper<CourseBookingEntity>().eq(CourseBookingEntity::getStatus, "BOOKED")));
        result.put("totalAnnouncements", announcementMapper.selectCount(new LambdaQueryWrapper<AnnouncementEntity>()));
        result.put("latestAnnouncements", announcementMapper.selectList(new LambdaQueryWrapper<AnnouncementEntity>().orderByDesc(AnnouncementEntity::getPublishedAt).last("limit 5")));
        return result;
    }

    public Map<String, Object> getCoachDashboard(Long userId) {
        Map<String, Object> result = new HashMap<>();
        CoachEntity coach = coachMapper.selectOne(new LambdaQueryWrapper<CoachEntity>().eq(CoachEntity::getUserId, userId).last("limit 1"));
        if (coach == null) {
            result.put("myCourses", 0);
            result.put("pendingCourses", 0);
            result.put("bookedMembers", 0);
            result.put("latestAnnouncements", announcementMapper.selectList(new LambdaQueryWrapper<AnnouncementEntity>().orderByDesc(AnnouncementEntity::getPublishedAt).last("limit 5")));
            return result;
        }
        result.put("myCourses", courseMapper.selectCount(new LambdaQueryWrapper<CourseEntity>().eq(CourseEntity::getCoachId, coach.getId())));
        result.put("pendingCourses", courseMapper.selectCount(new LambdaQueryWrapper<CourseEntity>().eq(CourseEntity::getCoachId, coach.getId()).eq(CourseEntity::getApprovalStatus, "PENDING")));
        result.put("bookedMembers", courseBookingMapper.selectCount(new LambdaQueryWrapper<CourseBookingEntity>().inSql(CourseBookingEntity::getCourseId,
                "select id from course where coach_id = " + coach.getId()).eq(CourseBookingEntity::getStatus, "BOOKED")));
        result.put("latestAnnouncements", announcementMapper.selectList(new LambdaQueryWrapper<AnnouncementEntity>().orderByDesc(AnnouncementEntity::getPublishedAt).last("limit 5")));
        return result;
    }
}

package com.gym.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gym.entity.AnnouncementEntity;
import com.gym.entity.CoachEntity;
import com.gym.entity.CourseEntity;
import com.gym.entity.MembershipCardEntity;
import com.gym.entity.MembershipPaymentEntity;
import com.gym.entity.MembershipPlanEntity;
import com.gym.entity.UserEntity;
import com.gym.mapper.AnnouncementMapper;
import com.gym.mapper.CoachMapper;
import com.gym.mapper.CourseMapper;
import com.gym.mapper.MembershipCardMapper;
import com.gym.mapper.MembershipPaymentMapper;
import com.gym.mapper.MembershipPlanMapper;
import com.gym.mapper.UserMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Component
@Order(2)
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final MembershipCardMapper membershipCardMapper;
    private final MembershipPaymentMapper membershipPaymentMapper;
    private final MembershipPlanMapper membershipPlanMapper;
    private final CoachMapper coachMapper;
    private final CourseMapper courseMapper;
    private final AnnouncementMapper announcementMapper;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserMapper userMapper,
                           MembershipCardMapper membershipCardMapper,
                           MembershipPaymentMapper membershipPaymentMapper,
                           MembershipPlanMapper membershipPlanMapper,
                           CoachMapper coachMapper,
                           CourseMapper courseMapper,
                           AnnouncementMapper announcementMapper,
                           PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.membershipCardMapper = membershipCardMapper;
        this.membershipPaymentMapper = membershipPaymentMapper;
        this.membershipPlanMapper = membershipPlanMapper;
        this.coachMapper = coachMapper;
        this.courseMapper = courseMapper;
        this.announcementMapper = announcementMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        UserEntity member = ensureUser("member", "会员用户", "USER", "13800000002");
        ensureUser("admin", "管理员", "ADMIN", "13800000000");
        ensureUser("user01", "普通用户", "USER", "13800000003");
        UserEntity coach1 = ensureUser("coach01", "李教练", "COACH", "13900001001");
        UserEntity coach2 = ensureUser("coach02", "王教练", "COACH", "13900001002");
        UserEntity coach3 = ensureUser("coach03", "周教练", "COACH", "13900001003");
        ensureMembershipPlans();
        ensureMembership(member.getId(), "YEAR", new BigDecimal("999.00"));
        ensureCoaches(coach1, coach2, coach3);
        ensureCourses();
        ensureAnnouncements();
    }

    private UserEntity ensureUser(String username, String realName, String role, String phone) {
        UserEntity existing = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, username).last("limit 1"));
        if (existing != null) {
            return existing;
        }
        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode("123456"));
        user.setRealName(realName);
        user.setPhone(phone);
        user.setRole(role);
        user.setEnabled(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.insert(user);
        return user;
    }

    private void ensureMembershipPlans() {
        if (membershipPlanMapper.selectCount(null) > 0) {
            return;
        }
        membershipPlanMapper.insert(plan("周卡", "WEEK", 7, new BigDecimal("59.00"), "适合短期体验与轻度训练"));
        membershipPlanMapper.insert(plan("月卡", "MONTH", 30, new BigDecimal("199.00"), "适合日常规律训练用户"));
        membershipPlanMapper.insert(plan("年卡", "YEAR", 365, new BigDecimal("999.00"), "适合长期健身会员"));
    }

    private MembershipPlanEntity plan(String name, String type, int durationDays, BigDecimal price, String description) {
        MembershipPlanEntity plan = new MembershipPlanEntity();
        plan.setName(name);
        plan.setMembershipType(type);
        plan.setDurationDays(durationDays);
        plan.setPrice(price);
        plan.setEnabled(true);
        plan.setDescription(description);
        plan.setCreatedAt(LocalDateTime.now());
        plan.setUpdatedAt(LocalDateTime.now());
        return plan;
    }

    private void ensureMembership(Long userId, String type, BigDecimal amount) {
        MembershipCardEntity existing = membershipCardMapper.selectOne(new LambdaQueryWrapper<MembershipCardEntity>().eq(MembershipCardEntity::getUserId, userId).last("limit 1"));
        if (existing != null) {
            return;
        }
        MembershipCardEntity card = new MembershipCardEntity();
        card.setUserId(userId);
        card.setMembershipType(type);
        card.setStartDate(LocalDate.now().minusDays(5));
        card.setEndDate(LocalDate.now().plusDays(365));
        card.setStatus("ACTIVE");
        card.setAmount(amount);
        card.setRemark("系统初始化会员");
        card.setCreatedAt(LocalDateTime.now());
        card.setUpdatedAt(LocalDateTime.now());
        membershipCardMapper.insert(card);

        MembershipPaymentEntity payment = new MembershipPaymentEntity();
        payment.setUserId(userId);
        payment.setCardId(card.getId());
        payment.setPaymentType("OPEN");
        payment.setMembershipType(type);
        payment.setAmount(amount);
        payment.setStartDate(card.getStartDate());
        payment.setEndDate(card.getEndDate());
        payment.setCreatedAt(LocalDateTime.now());
        membershipPaymentMapper.insert(payment);
    }

    private void ensureCoaches(UserEntity coach1, UserEntity coach2, UserEntity coach3) {
        if (coachMapper.selectCount(null) > 0) {
            bindCoachUserIfMissing("李教练", coach1.getId());
            bindCoachUserIfMissing("王教练", coach2.getId());
            bindCoachUserIfMissing("周教练", coach3.getId());
            return;
        }
        List<CoachEntity> coaches = Arrays.asList(
                coach(coach1.getId(), "李教练", "力量训练", "高级私教"),
                coach(coach2.getId(), "王教练", "有氧塑形", "团课明星"),
                coach(coach3.getId(), "周教练", "瑜伽拉伸", "康复教练")
        );
        coaches.forEach(coachMapper::insert);
    }

    private CoachEntity coach(Long userId, String name, String specialty, String level) {
        CoachEntity coach = new CoachEntity();
        coach.setUserId(userId);
        coach.setName(name);
        coach.setPhone("13900000000");
        coach.setSpecialty(specialty);
        coach.setLevel(level);
        coach.setIntro("专注会员训练体验与训练计划落地。");
        coach.setEnabled(true);
        coach.setCreatedAt(LocalDateTime.now());
        coach.setUpdatedAt(LocalDateTime.now());
        return coach;
    }

    private void ensureCourses() {
        if (courseMapper.selectCount(null) > 0) {
            courseMapper.selectList(null).forEach(item -> {
                boolean changed = false;
                if (item.getApprovalStatus() == null) {
                    item.setApprovalStatus("APPROVED");
                    changed = true;
                }
                if (item.getChargeType() == null) {
                    item.setChargeType("FREE");
                    changed = true;
                }
                if (item.getPrice() == null) {
                    item.setPrice(BigDecimal.ZERO);
                    changed = true;
                }
                if (changed) {
                    item.setUpdatedAt(LocalDateTime.now());
                    courseMapper.updateById(item);
                }
            });
            return;
        }
        List<CoachEntity> coaches = coachMapper.selectList(null);
        if (coaches.isEmpty()) {
            return;
        }
        courseMapper.insert(course("晨间燃脂训练营", coaches.get(0).getId(), 1, "A馆团课室", 20, "高效热身与燃脂循环", "FREE", BigDecimal.ZERO));
        courseMapper.insert(course("核心塑形课", coaches.get(1).getId(), 2, "B馆训练区", 18, "针对腰腹核心的系统训练", "PAID", new BigDecimal("69.00")));
        courseMapper.insert(course("晚间舒展瑜伽", coaches.get(2).getId(), 3, "静心教室", 25, "缓解久坐疲劳，提升柔韧性", "PAID", new BigDecimal("49.00")));
    }

    private CourseEntity course(String name, Long coachId, int plusDays, String location, int capacity, String description, String chargeType, BigDecimal price) {
        CourseEntity course = new CourseEntity();
        course.setName(name);
        course.setCoachId(coachId);
        course.setStartTime(LocalDateTime.now().plusDays(plusDays).withHour(19).withMinute(0).withSecond(0).withNano(0));
        course.setEndTime(LocalDateTime.now().plusDays(plusDays).withHour(20).withMinute(0).withSecond(0).withNano(0));
        course.setLocation(location);
        course.setCapacity(capacity);
        course.setBookedCount(0);
        course.setDescription(description);
        course.setChargeType(chargeType);
        course.setPrice(price);
        course.setApprovalStatus("APPROVED");
        course.setCreatedAt(LocalDateTime.now());
        course.setUpdatedAt(LocalDateTime.now());
        return course;
    }

    private void ensureAnnouncements() {
        if (announcementMapper.selectCount(null) > 0) {
            return;
        }
        AnnouncementEntity a1 = new AnnouncementEntity();
        a1.setTitle("清明节营业时间调整");
        a1.setContent("节日期间营业时间调整为 09:00 - 20:00，请提前预约课程。");
        a1.setPinned(true);
        a1.setPublishedAt(LocalDateTime.now());
        a1.setCreatedAt(LocalDateTime.now());
        a1.setUpdatedAt(LocalDateTime.now());
        announcementMapper.insert(a1);

        AnnouncementEntity a2 = new AnnouncementEntity();
        a2.setTitle("新会员春季活动");
        a2.setContent("本月办理年卡可获得一次免费体测与私教评估。");
        a2.setPinned(false);
        a2.setPublishedAt(LocalDateTime.now().minusDays(1));
        a2.setCreatedAt(LocalDateTime.now().minusDays(1));
        a2.setUpdatedAt(LocalDateTime.now().minusDays(1));
        announcementMapper.insert(a2);
    }

    private void bindCoachUserIfMissing(String coachName, Long userId) {
        CoachEntity coach = coachMapper.selectOne(new LambdaQueryWrapper<CoachEntity>().eq(CoachEntity::getName, coachName).last("limit 1"));
        if (coach != null && coach.getUserId() == null) {
            coach.setUserId(userId);
            coach.setUpdatedAt(LocalDateTime.now());
            coachMapper.updateById(coach);
        }
    }
}

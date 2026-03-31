package com.gym.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gym.dto.membership.MembershipOpenRequest;
import com.gym.dto.membership.MembershipPlanSaveRequest;
import com.gym.dto.membership.MembershipRenewRequest;
import com.gym.dto.membership.MembershipUpgradeRequestCreateRequest;
import com.gym.dto.membership.MembershipUpgradeReviewRequest;
import com.gym.entity.MembershipCardEntity;
import com.gym.entity.MembershipPaymentEntity;
import com.gym.entity.MembershipPlanEntity;
import com.gym.entity.MembershipUpgradeRequestEntity;
import com.gym.entity.UserEntity;
import com.gym.exception.BusinessException;
import com.gym.mapper.MembershipCardMapper;
import com.gym.mapper.MembershipPaymentMapper;
import com.gym.mapper.MembershipPlanMapper;
import com.gym.mapper.MembershipUpgradeRequestMapper;
import com.gym.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class MembershipService {

    private final MembershipCardMapper membershipCardMapper;
    private final MembershipPaymentMapper membershipPaymentMapper;
    private final MembershipUpgradeRequestMapper membershipUpgradeRequestMapper;
    private final MembershipPlanMapper membershipPlanMapper;
    private final UserMapper userMapper;

    public MembershipService(MembershipCardMapper membershipCardMapper,
                             MembershipPaymentMapper membershipPaymentMapper,
                             MembershipUpgradeRequestMapper membershipUpgradeRequestMapper,
                             MembershipPlanMapper membershipPlanMapper,
                             UserMapper userMapper) {
        this.membershipCardMapper = membershipCardMapper;
        this.membershipPaymentMapper = membershipPaymentMapper;
        this.membershipUpgradeRequestMapper = membershipUpgradeRequestMapper;
        this.membershipPlanMapper = membershipPlanMapper;
        this.userMapper = userMapper;
    }

    public List<Map<String, Object>> listPlans() {
        return membershipPlanMapper.selectList(new LambdaQueryWrapper<MembershipPlanEntity>()
                        .orderByAsc(MembershipPlanEntity::getDurationDays)
                        .orderByAsc(MembershipPlanEntity::getId))
                .stream().map(this::convertPlan).collect(Collectors.toList());
    }

    public List<Map<String, Object>> listEnabledPlans() {
        return membershipPlanMapper.selectList(new LambdaQueryWrapper<MembershipPlanEntity>()
                        .eq(MembershipPlanEntity::getEnabled, true)
                        .orderByAsc(MembershipPlanEntity::getDurationDays)
                        .orderByAsc(MembershipPlanEntity::getId))
                .stream().map(this::convertPlan).collect(Collectors.toList());
    }

    @Transactional
    public void savePlan(MembershipPlanSaveRequest request) {
        validatePlanRequest(request);
        MembershipPlanEntity duplicate = membershipPlanMapper.selectOne(new LambdaQueryWrapper<MembershipPlanEntity>()
                .eq(MembershipPlanEntity::getName, request.getName())
                .ne(request.getId() != null, MembershipPlanEntity::getId, request.getId())
                .last("limit 1"));
        if (duplicate != null) {
            throw new BusinessException(400, "套餐名称已存在");
        }
        MembershipPlanEntity entity = request.getId() == null ? new MembershipPlanEntity() : membershipPlanMapper.selectById(request.getId());
        if (entity == null) {
            throw new BusinessException(404, "会员套餐不存在");
        }
        entity.setName(request.getName());
        entity.setMembershipType(request.getMembershipType());
        entity.setDurationDays(request.getDurationDays());
        entity.setPrice(request.getPrice());
        entity.setEnabled(request.getEnabled());
        entity.setDescription(request.getDescription());
        entity.setUpdatedAt(LocalDateTime.now());
        if (request.getId() == null) {
            entity.setCreatedAt(LocalDateTime.now());
            membershipPlanMapper.insert(entity);
        } else {
            membershipPlanMapper.updateById(entity);
        }
    }

    public List<Map<String, Object>> listMemberships() {
        List<MembershipCardEntity> cards = membershipCardMapper.selectList(new LambdaQueryWrapper<MembershipCardEntity>()
                .orderByDesc(MembershipCardEntity::getCreatedAt));
        Map<Long, UserEntity> userMap = userMapper.selectList(null).stream().collect(Collectors.toMap(UserEntity::getId, item -> item));
        LocalDate today = LocalDate.now();
        for (MembershipCardEntity card : cards) {
            refreshCardStatus(card, today);
        }
        return cards.stream().map(card -> {
            UserEntity user = userMap.get(card.getUserId());
            Map<String, Object> item = new HashMap<>();
            item.put("id", card.getId());
            item.put("userId", card.getUserId());
            item.put("username", user == null ? "" : user.getUsername());
            item.put("realName", user == null ? "" : user.getRealName());
            item.put("membershipType", card.getMembershipType());
            item.put("startDate", card.getStartDate());
            item.put("endDate", card.getEndDate());
            item.put("status", card.getStatus());
            item.put("amount", card.getAmount());
            item.put("remark", card.getRemark());
            return item;
        }).collect(Collectors.toList());
    }

    public List<Map<String, Object>> listUpgradeRequests() {
        Map<Long, UserEntity> userMap = userMapper.selectList(null).stream().collect(Collectors.toMap(UserEntity::getId, item -> item));
        Map<Long, MembershipPlanEntity> planMap = membershipPlanMapper.selectList(null).stream().collect(Collectors.toMap(MembershipPlanEntity::getId, item -> item));
        return membershipUpgradeRequestMapper.selectList(new LambdaQueryWrapper<MembershipUpgradeRequestEntity>()
                        .orderByDesc(MembershipUpgradeRequestEntity::getCreatedAt))
                .stream().map(item -> convertRequest(item, userMap, planMap)).collect(Collectors.toList());
    }

    public List<Map<String, Object>> listMyUpgradeRequests(Long userId) {
        Map<Long, UserEntity> userMap = userMapper.selectList(null).stream().collect(Collectors.toMap(UserEntity::getId, item -> item));
        Map<Long, MembershipPlanEntity> planMap = membershipPlanMapper.selectList(null).stream().collect(Collectors.toMap(MembershipPlanEntity::getId, item -> item));
        return membershipUpgradeRequestMapper.selectList(new LambdaQueryWrapper<MembershipUpgradeRequestEntity>()
                        .eq(MembershipUpgradeRequestEntity::getUserId, userId)
                        .orderByDesc(MembershipUpgradeRequestEntity::getCreatedAt))
                .stream().map(item -> convertRequest(item, userMap, planMap)).collect(Collectors.toList());
    }

    @Transactional
    public void openCard(MembershipOpenRequest request) {
        MembershipCardEntity existing = membershipCardMapper.selectOne(new LambdaQueryWrapper<MembershipCardEntity>()
                .eq(MembershipCardEntity::getUserId, request.getUserId())
                .last("limit 1"));
        if (existing != null) {
            throw new BusinessException(400, "该用户已办理会员，请直接续费");
        }
        MembershipPlanEntity plan = getPlan(request.getPlanId(), false);
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(plan.getDurationDays());
        MembershipCardEntity card = new MembershipCardEntity();
        card.setUserId(request.getUserId());
        card.setMembershipType(plan.getMembershipType());
        card.setStartDate(startDate);
        card.setEndDate(endDate);
        card.setStatus("ACTIVE");
        card.setAmount(plan.getPrice());
        card.setRemark(StringUtils.hasText(request.getRemark()) ? request.getRemark() : plan.getName());
        card.setCreatedAt(LocalDateTime.now());
        card.setUpdatedAt(LocalDateTime.now());
        membershipCardMapper.insert(card);
        createPayment(request.getUserId(), card.getId(), "OPEN", plan, startDate, endDate);
    }

    @Transactional
    public void renewCard(MembershipRenewRequest request) {
        MembershipCardEntity card = membershipCardMapper.selectOne(new LambdaQueryWrapper<MembershipCardEntity>()
                .eq(MembershipCardEntity::getUserId, request.getUserId())
                .last("limit 1"));
        if (card == null) {
            throw new BusinessException(404, "会员卡不存在");
        }
        MembershipPlanEntity plan = getPlan(request.getPlanId(), false);
        LocalDate today = LocalDate.now();
        LocalDate startDate = card.getEndDate() != null && card.getEndDate().isAfter(today) ? card.getEndDate() : today;
        LocalDate newEndDate = startDate.plusDays(plan.getDurationDays());
        card.setMembershipType(plan.getMembershipType());
        card.setStatus("ACTIVE");
        card.setAmount(plan.getPrice());
        card.setEndDate(newEndDate);
        card.setRemark(plan.getName());
        card.setUpdatedAt(LocalDateTime.now());
        membershipCardMapper.updateById(card);
        createPayment(request.getUserId(), card.getId(), "RENEW", plan, startDate, newEndDate);
    }

    @Transactional
    public void createUpgradeRequest(Long userId, MembershipUpgradeRequestCreateRequest request) {
        MembershipUpgradeRequestEntity pending = membershipUpgradeRequestMapper.selectOne(new LambdaQueryWrapper<MembershipUpgradeRequestEntity>()
                .eq(MembershipUpgradeRequestEntity::getUserId, userId)
                .eq(MembershipUpgradeRequestEntity::getStatus, "PENDING")
                .last("limit 1"));
        if (pending != null) {
            throw new BusinessException(400, "当前已有待审批的会员申请");
        }
        MembershipPlanEntity plan = getPlan(request.getPlanId(), true);
        MembershipUpgradeRequestEntity entity = new MembershipUpgradeRequestEntity();
        entity.setUserId(userId);
        entity.setPlanId(plan.getId());
        entity.setMembershipType(plan.getMembershipType());
        entity.setDurationMonths(Math.max(1, (int) Math.ceil(plan.getDurationDays() / 30.0)));
        entity.setAmount(plan.getPrice());
        entity.setPaymentChannelMock("ADMIN_REVIEW");
        entity.setPaymentReference("PLAN-" + plan.getId() + "-" + System.currentTimeMillis());
        entity.setStatus("PENDING");
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());
        membershipUpgradeRequestMapper.insert(entity);
    }

    @Transactional
    public void approveUpgradeRequest(Long requestId, Long reviewerId, MembershipUpgradeReviewRequest request) {
        MembershipUpgradeRequestEntity entity = getPendingRequest(requestId);
        MembershipCardEntity card = membershipCardMapper.selectOne(new LambdaQueryWrapper<MembershipCardEntity>()
                .eq(MembershipCardEntity::getUserId, entity.getUserId())
                .last("limit 1"));
        if (card == null) {
            MembershipOpenRequest openRequest = new MembershipOpenRequest();
            openRequest.setUserId(entity.getUserId());
            openRequest.setPlanId(entity.getPlanId());
            openRequest.setRemark("管理员审批开通");
            openCard(openRequest);
        } else {
            MembershipRenewRequest renewRequest = new MembershipRenewRequest();
            renewRequest.setUserId(entity.getUserId());
            renewRequest.setPlanId(entity.getPlanId());
            renewCard(renewRequest);
        }
        entity.setStatus("APPROVED");
        entity.setReviewBy(reviewerId);
        entity.setReviewTime(LocalDateTime.now());
        entity.setReviewRemark(request == null ? null : request.getReviewRemark());
        entity.setUpdatedAt(LocalDateTime.now());
        membershipUpgradeRequestMapper.updateById(entity);
    }

    @Transactional
    public void rejectUpgradeRequest(Long requestId, Long reviewerId, MembershipUpgradeReviewRequest request) {
        MembershipUpgradeRequestEntity entity = getPendingRequest(requestId);
        entity.setStatus("REJECTED");
        entity.setReviewBy(reviewerId);
        entity.setReviewTime(LocalDateTime.now());
        entity.setReviewRemark(request == null ? null : request.getReviewRemark());
        entity.setUpdatedAt(LocalDateTime.now());
        membershipUpgradeRequestMapper.updateById(entity);
    }

    public MembershipCardEntity getActiveCard(Long userId) {
        MembershipCardEntity card = membershipCardMapper.selectOne(new LambdaQueryWrapper<MembershipCardEntity>()
                .eq(MembershipCardEntity::getUserId, userId)
                .last("limit 1"));
        if (card == null) {
            return null;
        }
        refreshCardStatus(card, LocalDate.now());
        return "ACTIVE".equals(card.getStatus()) ? card : null;
    }

    private void createPayment(Long userId, Long cardId, String paymentType, MembershipPlanEntity plan, LocalDate startDate, LocalDate endDate) {
        MembershipPaymentEntity payment = new MembershipPaymentEntity();
        payment.setUserId(userId);
        payment.setCardId(cardId);
        payment.setPaymentType(paymentType);
        payment.setMembershipType(plan.getMembershipType());
        payment.setAmount(plan.getPrice());
        payment.setStartDate(startDate);
        payment.setEndDate(endDate);
        payment.setCreatedAt(LocalDateTime.now());
        membershipPaymentMapper.insert(payment);
    }

    private void refreshCardStatus(MembershipCardEntity card, LocalDate today) {
        String targetStatus = card.getEndDate() != null && !card.getEndDate().isBefore(today) ? "ACTIVE" : "EXPIRED";
        if (!targetStatus.equals(card.getStatus())) {
            card.setStatus(targetStatus);
            card.setUpdatedAt(LocalDateTime.now());
            membershipCardMapper.updateById(card);
        }
    }

    private MembershipUpgradeRequestEntity getPendingRequest(Long requestId) {
        MembershipUpgradeRequestEntity entity = membershipUpgradeRequestMapper.selectById(requestId);
        if (entity == null) {
            throw new BusinessException(404, "会员申请不存在");
        }
        if (!"PENDING".equals(entity.getStatus())) {
            throw new BusinessException(400, "该会员申请已处理");
        }
        return entity;
    }

    private MembershipPlanEntity getPlan(Long planId, boolean requireEnabled) {
        MembershipPlanEntity plan = membershipPlanMapper.selectById(planId);
        if (plan == null) {
            throw new BusinessException(404, "会员套餐不存在");
        }
        if (requireEnabled && !Boolean.TRUE.equals(plan.getEnabled())) {
            throw new BusinessException(400, "该会员套餐暂不可申请");
        }
        return plan;
    }

    private Map<String, Object> convertRequest(MembershipUpgradeRequestEntity item, Map<Long, UserEntity> userMap, Map<Long, MembershipPlanEntity> planMap) {
        UserEntity user = userMap.get(item.getUserId());
        MembershipPlanEntity plan = item.getPlanId() == null ? null : planMap.get(item.getPlanId());
        Map<String, Object> result = new HashMap<>();
        result.put("id", item.getId());
        result.put("userId", item.getUserId());
        result.put("username", user == null ? "" : user.getUsername());
        result.put("realName", user == null ? "" : user.getRealName());
        result.put("planId", item.getPlanId());
        result.put("planName", plan == null ? null : plan.getName());
        result.put("membershipType", item.getMembershipType());
        result.put("durationMonths", item.getDurationMonths());
        result.put("amount", item.getAmount());
        result.put("paymentChannelMock", item.getPaymentChannelMock());
        result.put("paymentReference", item.getPaymentReference());
        result.put("status", item.getStatus());
        result.put("reviewRemark", item.getReviewRemark());
        result.put("createdAt", item.getCreatedAt());
        return result;
    }

    private Map<String, Object> convertPlan(MembershipPlanEntity plan) {
        Map<String, Object> item = new HashMap<>();
        item.put("id", plan.getId());
        item.put("name", plan.getName());
        item.put("membershipType", plan.getMembershipType());
        item.put("durationDays", plan.getDurationDays());
        item.put("price", plan.getPrice());
        item.put("enabled", plan.getEnabled());
        item.put("description", plan.getDescription());
        return item;
    }

    private void validatePlanRequest(MembershipPlanSaveRequest request) {
        if (request.getPrice().signum() < 0) {
            throw new BusinessException(400, "套餐价格不能为负数");
        }
        if (!java.util.Arrays.asList("WEEK", "MONTH", "YEAR").contains(request.getMembershipType())) {
            throw new BusinessException(400, "会员类型仅支持周卡、月卡、年卡");
        }
    }
}

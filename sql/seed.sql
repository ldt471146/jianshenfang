USE gym_management;

INSERT INTO sys_user (id, username, password, real_name, phone, role, enabled)
VALUES
    (1, 'admin', '$2a$10$gGnevydXn12FJ8HCrks7quiz40UHosGVHXXKkVkDyNn7mGhSGEucK', '管理员', '13800000000', 'ADMIN', 1),
    (2, 'member', '$2a$10$6Ey.WIBYCdVaLqpdjdJU1O1pTc2JpEiVP/sW3rvKKlqVtxaX7Iy8G', '会员用户', '13800000002', 'USER', 1),
    (3, 'user01', '$2a$10$Az7UqQXH9VCNv.1K2GNjpuETO2fHGIyOCxeaLFMkXuTOwLiV8Xhhq', '普通用户', '13800000003', 'USER', 1)
ON DUPLICATE KEY UPDATE
    password = VALUES(password),
    real_name = VALUES(real_name),
    phone = VALUES(phone),
    role = VALUES(role),
    enabled = VALUES(enabled);

INSERT INTO membership_card (id, user_id, membership_type, start_date, end_date, status, amount, remark)
VALUES
    (1, 2, 'YEAR', DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_ADD(CURDATE(), INTERVAL 12 MONTH), 'ACTIVE', 1299.00, '系统初始化会员')
ON DUPLICATE KEY UPDATE
    membership_type = VALUES(membership_type),
    start_date = VALUES(start_date),
    end_date = VALUES(end_date),
    status = VALUES(status),
    amount = VALUES(amount),
    remark = VALUES(remark);

INSERT INTO membership_payment (id, user_id, card_id, payment_type, membership_type, amount, start_date, end_date)
VALUES
    (1, 2, 1, 'OPEN', 'YEAR', 1299.00, DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_ADD(CURDATE(), INTERVAL 12 MONTH))
ON DUPLICATE KEY UPDATE
    user_id = VALUES(user_id),
    card_id = VALUES(card_id),
    payment_type = VALUES(payment_type),
    membership_type = VALUES(membership_type),
    amount = VALUES(amount),
    start_date = VALUES(start_date),
    end_date = VALUES(end_date);

INSERT INTO coach (id, name, phone, specialty, level, intro, enabled)
VALUES
    (1, '李教练', '13900000000', '力量训练', '高级私教', '专注会员训练体验与训练计划落地。', 1),
    (2, '王教练', '13900000000', '有氧塑形', '团课明星', '专注会员训练体验与训练计划落地。', 1),
    (3, '周教练', '13900000000', '瑜伽拉伸', '康复教练', '专注会员训练体验与训练计划落地。', 1)
ON DUPLICATE KEY UPDATE
    phone = VALUES(phone),
    specialty = VALUES(specialty),
    level = VALUES(level),
    intro = VALUES(intro),
    enabled = VALUES(enabled);

INSERT INTO course (id, name, coach_id, start_time, end_time, location, capacity, booked_count, description)
VALUES
    (1, '晨间燃脂训练营', 1, DATE_ADD(DATE_ADD(CURDATE(), INTERVAL 1 DAY), INTERVAL 19 HOUR), DATE_ADD(DATE_ADD(CURDATE(), INTERVAL 1 DAY), INTERVAL 20 HOUR), 'A馆团课室', 20, 0, '高效热身与燃脂循环'),
    (2, '核心塑形课', 2, DATE_ADD(DATE_ADD(CURDATE(), INTERVAL 2 DAY), INTERVAL 19 HOUR), DATE_ADD(DATE_ADD(CURDATE(), INTERVAL 2 DAY), INTERVAL 20 HOUR), 'B馆训练区', 18, 0, '针对腰腹核心的系统训练'),
    (3, '晚间舒展瑜伽', 3, DATE_ADD(DATE_ADD(CURDATE(), INTERVAL 3 DAY), INTERVAL 19 HOUR), DATE_ADD(DATE_ADD(CURDATE(), INTERVAL 3 DAY), INTERVAL 20 HOUR), '静心教室', 25, 0, '缓解久坐疲劳，提升柔韧性')
ON DUPLICATE KEY UPDATE
    coach_id = VALUES(coach_id),
    start_time = VALUES(start_time),
    end_time = VALUES(end_time),
    location = VALUES(location),
    capacity = VALUES(capacity),
    booked_count = VALUES(booked_count),
    description = VALUES(description);

INSERT INTO announcement (id, title, content, pinned, published_at)
VALUES
    (1, '清明节营业时间调整', '节日期间营业时间调整为 09:00 - 20:00，请提前预约课程。', 1, NOW()),
    (2, '新会员春季活动', '本月办理年卡可获得一次免费体测与私教评估。', 0, DATE_SUB(NOW(), INTERVAL 1 DAY))
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    content = VALUES(content),
    pinned = VALUES(pinned),
    published_at = VALUES(published_at);

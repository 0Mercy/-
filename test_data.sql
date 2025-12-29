-- 测试数据生成脚本
-- 创建5个测试用户和5个待审核活动

USE wanlong_community;

-- ============================================
-- 1. 插入5个测试用户
-- 密码都是123456
-- status: 0-禁用 1-启用
-- role_id: 3-普通用户
-- ============================================
INSERT INTO `user` (`username`, `password`, `real_name`, `email`, `phone`, `gender`, `role_id`, `status`, `create_time`, `update_time`) VALUES
('testuser1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKT6Z5EHsM', '张三', 'zhangsan@test.com', '13800001001', 1, 3, 1, NOW(), NOW()),
('testuser2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKT6Z5EHsM', '李四', 'lisi@test.com', '13800001002', 1, 3, 1, NOW(), NOW()),
('testuser3', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKT6Z5EHsM', '王五', 'wangwu@test.com', '13800001003', 0, 3, 1, NOW(), NOW()),
('testuser4', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKT6Z5EHsM', '赵六', 'zhaoliu@test.com', '13800001004', 1, 3, 1, NOW(), NOW()),
('testuser5', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKT6Z5EHsM', '钱七', 'qianqi@test.com', '13800001005', 0, 3, 1, NOW(), NOW());

-- 获取刚插入的用户ID
SET @user1_id = (SELECT id FROM user WHERE username = 'testuser1');
SET @user2_id = (SELECT id FROM user WHERE username = 'testuser2');
SET @user3_id = (SELECT id FROM user WHERE username = 'testuser3');

-- ============================================
-- 2. 插入5个待审核的活动
-- 根据Activity实体类的字段
-- ============================================
INSERT INTO `activity` (`title`, `category_id`, `location`, `content`, `cover_image`, `start_time`, `end_time`, `registration_start`, `registration_end`, `max_participants`, `fee`, `need_audit`, `status`, `audit_status`, `is_top`, `is_recommend`, `creator_id`, `create_time`, `update_time`) VALUES
(
    '社区篮球友谊赛',
    1,
    '万隆社区篮球场',
    '亲爱的社区居民们，为增进邻里感情，促进全民健身，我们将举办一场精彩的篮球友谊赛！活动内容包括3V3篮球对抗赛、投篮比赛和技巧挑战。奖品丰富，欢迎大家踊跃参加！',
    NULL,
    '2025-01-05 14:00:00',
    '2025-01-05 18:00:00',
    '2024-12-26 00:00:00',
    '2025-01-04 23:59:59',
    30,
    0,
    0,
    'DRAFT',
    'PENDING',
    0,
    0,
    @user1_id,
    NOW(),
    NOW()
),
(
    '亲子手工DIY活动',
    1,
    '社区活动中心二楼',
    '周末带上您的宝贝，一起来参加有趣的亲子手工DIY活动吧！本次活动内容包括制作新年贺卡、手工折纸和创意绘画。所有材料由社区提供，完全免费！',
    NULL,
    '2025-01-06 09:30:00',
    '2025-01-06 11:30:00',
    '2024-12-26 00:00:00',
    '2025-01-05 18:00:00',
    20,
    0,
    0,
    'DRAFT',
    'PENDING',
    0,
    0,
    @user1_id,
    NOW(),
    NOW()
),
(
    '社区读书分享会',
    1,
    '社区图书馆阅览室',
    '热爱阅读的朋友们，我们将举办第一期社区读书分享会！本期主题是余华的《活着》。欢迎携带您喜欢的书籍前来交流！茶水点心由社区提供。',
    NULL,
    '2025-01-08 14:00:00',
    '2025-01-08 17:00:00',
    '2024-12-26 00:00:00',
    '2025-01-07 20:00:00',
    25,
    0,
    0,
    'DRAFT',
    'PENDING',
    0,
    0,
    @user2_id,
    NOW(),
    NOW()
),
(
    '社区健康义诊活动',
    1,
    '社区服务中心一楼大厅',
    '关爱居民健康，社区特邀请市中心医院专家团队开展免费义诊活动！义诊科室包括内科、中医科、骨科、眼科、皮肤科。请携带身份证和医保卡，先到先得！',
    NULL,
    '2025-01-10 08:30:00',
    '2025-01-10 12:00:00',
    '2024-12-26 00:00:00',
    '2025-01-09 17:00:00',
    100,
    0,
    0,
    'DRAFT',
    'PENDING',
    0,
    0,
    @user2_id,
    NOW(),
    NOW()
),
(
    '新年文艺汇演',
    1,
    '社区文化广场',
    '辞旧迎新，万隆社区2025年新年文艺汇演即将精彩上演！节目丰富，现场还有精美礼品和新年福袋赠送！欢迎全体居民携家人朋友共度美好新年！',
    NULL,
    '2025-01-01 19:00:00',
    '2025-01-01 21:30:00',
    '2024-12-26 00:00:00',
    '2024-12-31 18:00:00',
    200,
    0,
    0,
    'DRAFT',
    'PENDING',
    0,
    0,
    @user3_id,
    NOW(),
    NOW()
);

-- ============================================
-- 3. 查看插入结果
-- ============================================
SELECT '===== 新增测试用户 =====' AS info;
SELECT id, username, real_name, email, phone, status FROM user WHERE username LIKE 'testuser%';

SELECT '===== 新增待审核活动 =====' AS info;
SELECT id, title, audit_status, status, creator_id FROM activity WHERE audit_status = 'PENDING' ORDER BY id DESC LIMIT 5;

SELECT '测试数据创建完成！现在可以用管理员账号登录进行审核了。' AS result;

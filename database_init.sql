-- =====================================================
-- 万隆社区文化活动管理系统 - 完整数据库脚本
-- 版本: 1.0
-- 创建时间: 2024-12
-- =====================================================

-- =====================================================
-- 第一部分：创建数据库
-- =====================================================

CREATE DATABASE IF NOT EXISTS wanlong_community DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE wanlong_community;

-- =====================================================
-- 第二部分：基础表结构
-- =====================================================

-- 1. 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码（加密）',
  `real_name` VARCHAR(50) COMMENT '真实姓名',
  `phone` VARCHAR(20) COMMENT '手机号',
  `email` VARCHAR(100) COMMENT '邮箱',
  `gender` TINYINT COMMENT '性别：0-女 1-男',
  `age` INT COMMENT '年龄',
  `avatar` VARCHAR(255) COMMENT '头像URL',
  `nickname` VARCHAR(50) COMMENT '昵称',
  `role_id` BIGINT COMMENT '角色ID',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_phone` (`phone`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 角色表
CREATE TABLE IF NOT EXISTS `role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `role_key` VARCHAR(50) NOT NULL COMMENT '角色标识',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_key` (`role_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 3. 权限表
CREATE TABLE IF NOT EXISTS `permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `permission_name` VARCHAR(50) NOT NULL COMMENT '权限名称',
  `permission_key` VARCHAR(100) NOT NULL COMMENT '权限标识',
  `type` VARCHAR(20) COMMENT '权限类型',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_permission_key` (`permission_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 4. 角色权限关联表
CREATE TABLE IF NOT EXISTS `role_permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `permission_id` BIGINT NOT NULL COMMENT '权限ID',
  PRIMARY KEY (`id`),
  KEY `idx_role_id` (`role_id`),
  KEY `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 5. 活动分类表
CREATE TABLE IF NOT EXISTS `category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `category_name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动分类表';

-- 6. 活动表
CREATE TABLE IF NOT EXISTS `activity` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '活动ID',
  `title` VARCHAR(200) NOT NULL COMMENT '活动标题',
  `category_id` BIGINT COMMENT '分类ID',
  `cover_image` VARCHAR(255) COMMENT '封面图片',
  `content` TEXT COMMENT '活动详情',
  `location` VARCHAR(200) COMMENT '活动地点',
  `start_time` DATETIME COMMENT '开始时间',
  `end_time` DATETIME COMMENT '结束时间',
  `registration_start` DATETIME COMMENT '报名开始时间',
  `registration_end` DATETIME COMMENT '报名结束时间',
  `max_participants` INT COMMENT '最大参与人数',
  `need_audit` TINYINT DEFAULT 0 COMMENT '是否需要审核：0-否 1-是',
  `fee` DECIMAL(10,2) DEFAULT 0.00 COMMENT '费用',
  `status` VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态：DRAFT-草稿 PUBLISHED-已发布 ONGOING-进行中 COMPLETED-已结束 CANCELLED-已取消',
  `audit_status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '审核状态：PENDING-待审核 APPROVED-已通过 REJECTED-已拒绝',
  `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶：0-否 1-是',
  `is_recommend` TINYINT DEFAULT 0 COMMENT '是否推荐：0-否 1-是',
  `tags` VARCHAR(200) COMMENT '标签（逗号分隔）',
  `creator_id` BIGINT COMMENT '创建者ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_creator_id` (`creator_id`),
  KEY `idx_status` (`status`),
  KEY `idx_audit_status` (`audit_status`),
  KEY `idx_start_time` (`start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动表';

-- 7. 报名表
CREATE TABLE IF NOT EXISTS `registration` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '报名ID',
  `activity_id` BIGINT NOT NULL COMMENT '活动ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `registration_info` VARCHAR(500) COMMENT '报名信息',
  `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING-待审核 APPROVED-已通过 REJECTED-已拒绝 CANCELLED-已取消',
  `audit_reason` VARCHAR(200) COMMENT '审核原因',
  `qr_code` VARCHAR(255) COMMENT '报名二维码',
  `registration_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  `audit_time` DATETIME COMMENT '审核时间',
  PRIMARY KEY (`id`),
  KEY `idx_activity_id` (`activity_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报名表';

-- 8. 签到表
CREATE TABLE IF NOT EXISTS `checkin` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '签到ID',
  `activity_id` BIGINT NOT NULL COMMENT '活动ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `checkin_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '签到时间',
  `checkin_type` VARCHAR(20) COMMENT '签到类型：QR_CODE-二维码 MANUAL-手动',
  `status` VARCHAR(20) COMMENT '状态：NORMAL-正常 LATE-迟到',
  PRIMARY KEY (`id`),
  KEY `idx_activity_id` (`activity_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='签到表';

-- 9. 评价表（review）
CREATE TABLE IF NOT EXISTS `review` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `activity_id` BIGINT NOT NULL COMMENT '活动ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `rating` INT COMMENT '评分（1-5星）',
  `content` TEXT COMMENT '评价内容',
  `images` VARCHAR(500) COMMENT '图片（逗号分隔）',
  `is_anonymous` TINYINT DEFAULT 0 COMMENT '是否匿名：0-否 1-是',
  `likes` INT DEFAULT 0 COMMENT '点赞数',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_activity_id` (`activity_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

-- 10. 消息通知表
CREATE TABLE IF NOT EXISTS `notification` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '通知ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `type` VARCHAR(50) COMMENT '通知类型',
  `title` VARCHAR(200) COMMENT '标题',
  `content` TEXT COMMENT '内容',
  `is_read` TINYINT DEFAULT 0 COMMENT '是否已读：0-未读 1-已读',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_is_read` (`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息通知表';

-- 11. 系统配置表
CREATE TABLE IF NOT EXISTS `system_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  `config_key` VARCHAR(100) NOT NULL COMMENT '配置键',
  `config_value` TEXT COMMENT '配置值',
  `description` VARCHAR(200) COMMENT '描述',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 12. 操作日志表
CREATE TABLE IF NOT EXISTS `operation_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` BIGINT COMMENT '用户ID',
  `module` VARCHAR(50) COMMENT '模块',
  `operation` VARCHAR(100) COMMENT '操作',
  `method` VARCHAR(200) COMMENT '方法',
  `params` TEXT COMMENT '参数',
  `ip` VARCHAR(50) COMMENT 'IP地址',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- =====================================================
-- 第三部分：公告通知模块
-- =====================================================

-- 13. 公告表
CREATE TABLE IF NOT EXISTS `announcement` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(200) NOT NULL COMMENT '公告标题',
  `content` TEXT NOT NULL COMMENT '公告内容',
  `type` VARCHAR(50) DEFAULT 'NOTICE' COMMENT '类型：NOTICE-通知公告 ACTIVITY-活动预告 NEWS-社区新闻 TIP-温馨提示',
  `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '封面图片',
  `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶：0-否 1-是',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-草稿 1-已发布',
  `view_count` INT DEFAULT 0 COMMENT '浏览次数',
  `creator_id` BIGINT NOT NULL COMMENT '发布者ID',
  `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_is_top` (`is_top`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- =====================================================
-- 第四部分：积分荣誉模块
-- =====================================================

-- 14. 用户积分表
CREATE TABLE IF NOT EXISTS `user_points` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `total_points` INT DEFAULT 0 COMMENT '总积分',
  `available_points` INT DEFAULT 0 COMMENT '可用积分',
  `level` INT DEFAULT 1 COMMENT '用户等级',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户积分表';

-- 15. 积分记录表
CREATE TABLE IF NOT EXISTS `points_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `points` INT NOT NULL COMMENT '积分变动（正数增加，负数减少）',
  `type` VARCHAR(50) NOT NULL COMMENT '类型',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '描述',
  `related_id` BIGINT DEFAULT NULL COMMENT '关联ID（活动ID等）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分记录表';

-- 16. 用户勋章表
CREATE TABLE IF NOT EXISTS `user_badge` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `badge_code` VARCHAR(50) NOT NULL COMMENT '勋章代码',
  `badge_name` VARCHAR(100) NOT NULL COMMENT '勋章名称',
  `badge_icon` VARCHAR(200) DEFAULT NULL COMMENT '勋章图标',
  `obtain_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '获得时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_badge` (`user_id`, `badge_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户勋章表';

-- 17. 积分规则表
CREATE TABLE IF NOT EXISTS `points_rule` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `rule_code` VARCHAR(50) NOT NULL COMMENT '规则代码',
  `rule_name` VARCHAR(100) NOT NULL COMMENT '规则名称',
  `points` INT NOT NULL COMMENT '积分数',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '描述',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_rule_code` (`rule_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分规则表';

-- =====================================================
-- 第五部分：初始化数据
-- =====================================================

-- 1. 角色数据
INSERT IGNORE INTO `role` (`id`, `role_name`, `role_key`) VALUES
(1, '系统管理员', 'ADMIN'),
(2, '活动组织者', 'ORGANIZER'),
(3, '普通用户', 'USER');

-- 2. 活动分类数据
INSERT IGNORE INTO `category` (`id`, `category_name`, `sort`) VALUES
(1, '文艺演出', 1),
(2, '体育运动', 2),
(3, '知识讲座', 3),
(4, '手工制作', 4),
(5, '志愿服务', 5);

-- 3. 积分规则数据
INSERT IGNORE INTO `points_rule` (`rule_code`, `rule_name`, `points`, `description`, `status`) VALUES
('REGISTER', '注册奖励', 50, '新用户注册奖励积分', 1),
('ACTIVITY_JOIN', '参加活动', 10, '成功参加一次活动', 1),
('ACTIVITY_CREATE', '创建活动', 20, '成功创建一次活动申请', 1),
('ACTIVITY_APPROVED', '活动审核通过', 30, '创建的活动审核通过', 1),
('REVIEW', '发表评价', 5, '对活动发表评价', 1),
('DAILY_CHECKIN', '每日签到', 5, '每日签到奖励', 1);

-- 4. 默认管理员账号（用户名：admin，密码：123456）
INSERT IGNORE INTO `user` (`id`, `username`, `password`, `real_name`, `phone`, `email`, `role_id`, `status`) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', '13800138000', 'admin@wanlong.com', 1, 1);

-- =====================================================
-- 完成提示
-- =====================================================
SELECT '数据库初始化完成！' AS result;
SELECT '默认管理员账号: admin / 123456' AS info;

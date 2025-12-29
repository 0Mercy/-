-- ============================================
-- 公告通知模块 + 积分荣誉模块 数据库脚本
-- ============================================

USE wanlong_community;

-- ============================================
-- 第一部分：公告通知模块
-- ============================================

-- 公告表
CREATE TABLE IF NOT EXISTS `announcement` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(200) NOT NULL COMMENT '公告标题',
  `content` text NOT NULL COMMENT '公告内容',
  `type` varchar(50) DEFAULT 'NORMAL' COMMENT '类型：NORMAL-普通,IMPORTANT-重要,URGENT-紧急',
  `cover_image` varchar(500) DEFAULT NULL COMMENT '封面图片',
  `is_top` tinyint DEFAULT 0 COMMENT '是否置顶：0-否 1-是',
  `status` tinyint DEFAULT 1 COMMENT '状态：0-草稿 1-已发布',
  `view_count` int DEFAULT 0 COMMENT '浏览次数',
  `creator_id` bigint NOT NULL COMMENT '发布者ID',
  `publish_time` datetime DEFAULT NULL COMMENT '发布时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_is_top` (`is_top`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- ============================================
-- 第二部分：积分荣誉模块
-- ============================================

-- 用户积分表
CREATE TABLE IF NOT EXISTS `user_points` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `total_points` int DEFAULT 0 COMMENT '总积分',
  `available_points` int DEFAULT 0 COMMENT '可用积分',
  `level` int DEFAULT 1 COMMENT '用户等级',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户积分表';

-- 积分记录表
CREATE TABLE IF NOT EXISTS `points_record` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `points` int NOT NULL COMMENT '积分变动（正数增加，负数减少）',
  `type` varchar(50) NOT NULL COMMENT '类型',
  `description` varchar(200) DEFAULT NULL COMMENT '描述',
  `related_id` bigint DEFAULT NULL COMMENT '关联ID（活动ID等）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分记录表';

-- 用户勋章表
CREATE TABLE IF NOT EXISTS `user_badge` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `badge_code` varchar(50) NOT NULL COMMENT '勋章代码',
  `badge_name` varchar(100) NOT NULL COMMENT '勋章名称',
  `badge_icon` varchar(200) DEFAULT NULL COMMENT '勋章图标',
  `obtain_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '获得时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_badge` (`user_id`, `badge_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户勋章表';

-- 积分规则表
CREATE TABLE IF NOT EXISTS `points_rule` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `rule_code` varchar(50) NOT NULL COMMENT '规则代码',
  `rule_name` varchar(100) NOT NULL COMMENT '规则名称',
  `points` int NOT NULL COMMENT '积分数',
  `description` varchar(200) DEFAULT NULL COMMENT '描述',
  `status` tinyint DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_rule_code` (`rule_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分规则表';

-- ============================================
-- 初始化积分规则数据
-- ============================================
INSERT INTO `points_rule` (`rule_code`, `rule_name`, `points`, `description`, `status`) VALUES
('REGISTER', '注册奖励', 50, '新用户注册奖励积分', 1),
('ACTIVITY_JOIN', '参加活动', 10, '成功参加一次活动', 1),
('ACTIVITY_CREATE', '创建活动', 20, '成功创建一次活动申请', 1),
('ACTIVITY_APPROVED', '活动审核通过', 30, '创建的活动审核通过', 1),
('REVIEW', '发表评价', 5, '对活动发表评价', 1),
('DAILY_CHECKIN', '每日签到', 5, '每日签到奖励', 1);

-- ============================================
-- 查看创建结果
-- ============================================
SELECT '新模块数据库表创建完成！' AS result;
SHOW TABLES LIKE 'announcement';
SHOW TABLES LIKE 'user_points';
SHOW TABLES LIKE 'points_record';
SHOW TABLES LIKE 'user_badge';
SHOW TABLES LIKE 'points_rule';
SELECT * FROM points_rule;

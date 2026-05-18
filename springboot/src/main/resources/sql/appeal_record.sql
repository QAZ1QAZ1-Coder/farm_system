-- =============================================
-- 统一申诉记录表（替代原来的 unlock_request 和 user_unlock_request 两张表）
-- 支持 USER（用户）和 SELLER（商家）两种角色共用
-- =============================================
DROP TABLE IF EXISTS `unlock_request`;
DROP TABLE IF EXISTS `user_unlock_request`;

CREATE TABLE `appeal_record` (
    `id`              INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `user_id`         INT NOT NULL COMMENT '申诉人ID（用户ID或商家ID）',
    `role_type`       VARCHAR(20) NOT NULL COMMENT '角色类型：USER-用户，SELLER-商家',
    `username`        VARCHAR(50) NOT NULL COMMENT '申诉人登录账号',
    `display_name`    VARCHAR(100) DEFAULT NULL COMMENT '显示名称（用户显示用户名，商家显示品牌名称）',
    `ban_reason`      VARCHAR(500) DEFAULT NULL COMMENT '封禁原因',
    `appeal_reason`   TEXT NOT NULL COMMENT '申诉原因',
    `contact_phone`   VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `contact_email`   VARCHAR(100) DEFAULT NULL COMMENT '联系邮箱',
    `status`          VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING-待处理，APPROVED-已通过，REJECTED-已拒绝',
    `reply_content`   TEXT DEFAULT NULL COMMENT '管理员回复内容',
    `create_time`     DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME DEFAULT NULL COMMENT '更新时间',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_role_type` (`role_type`),
    INDEX `idx_status` (`status`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='统一申诉记录表';

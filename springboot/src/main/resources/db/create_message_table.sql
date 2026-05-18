-- ============================================
-- 消息表 - 支持商品审核通知、发货通知、公告
-- ============================================

CREATE TABLE IF NOT EXISTS `message` (
    `id` INT NOT NULL AUTO_INCREMENT COMMENT '消息ID',
    `title` VARCHAR(200) NOT NULL COMMENT '消息标题',
    `content` TEXT COMMENT '消息内容',
    `type` VARCHAR(30) NOT NULL DEFAULT 'SYSTEM' COMMENT '消息类型: SYSTEM-系统通知, GOODS_REVIEW-商品审核, SHIP-发货通知, ANNOUNCEMENT-公告',
    `sender_id` INT DEFAULT NULL COMMENT '发送者ID(管理员ID或商家ID)',
    `sender_type` VARCHAR(20) DEFAULT 'ADMIN' COMMENT '发送者类型: ADMIN-管理员, MERCHANT-商家, SYSTEM-系统',
    `receiver_id` INT DEFAULT NULL COMMENT '接收者ID(商家ID或用户ID)',
    `receiver_type` VARCHAR(20) NOT NULL DEFAULT 'MERCHANT' COMMENT '接收者类型: MERCHANT-商家, USER-用户, ALL-所有人',
    `related_id` INT DEFAULT NULL COMMENT '关联业务ID(如商品ID、订单ID)',
    `is_read` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已读: 0-未读, 1-已读',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_receiver` (`receiver_id`, `receiver_type`),
    INDEX `idx_type` (`type`),
    INDEX `idx_read` (`is_read`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息通知表';

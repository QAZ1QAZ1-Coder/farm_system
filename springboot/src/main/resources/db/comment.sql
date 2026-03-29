-- 评论表
CREATE TABLE IF NOT EXISTS `comment` (
    `id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '评论ID',
    `user_id` INT NOT NULL COMMENT '用户ID',
    `goods_id` INT NOT NULL COMMENT '商品ID',
    `order_id` INT COMMENT '订单ID（购买评论时关联）',
    `parent_id` INT DEFAULT NULL COMMENT '父评论ID（用于回复评论）',
    `content` TEXT NOT NULL COMMENT '评论内容',
    `rating` INT DEFAULT 5 COMMENT '评分（1-5星）',
    `images` VARCHAR(1000) DEFAULT NULL COMMENT '评论图片（逗号分隔）',
    `is_anonymous` TINYINT(1) DEFAULT 0 COMMENT '是否匿名评论',
    `status` VARCHAR(20) DEFAULT 'normal' COMMENT '状态：normal-正常，deleted-已删除',
    `admin_reply` TEXT DEFAULT NULL COMMENT '管理员回复内容',
    `admin_reply_time` DATETIME DEFAULT NULL COMMENT '管理员回复时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_goods_id` (`goods_id`),
    INDEX `idx_order_id` (`order_id`),
    INDEX `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品评论表';

-- 追评表（用于用户追加评论）
CREATE TABLE IF NOT EXISTS `comment_append` (
    `id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '追评ID',
    `comment_id` INT NOT NULL COMMENT '原评论ID',
    `user_id` INT NOT NULL COMMENT '用户ID',
    `content` TEXT NOT NULL COMMENT '追评内容',
    `images` VARCHAR(1000) DEFAULT NULL COMMENT '追评图片',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_comment_id` (`comment_id`),
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论追评表';

-- 消息系统升级SQL
-- 新增字段：priority(优先级)、send_type(发送方式)、related_type(关联类型)
-- 新增表：goods_stock_warning(库存预警去重)

ALTER TABLE `message`
  ADD COLUMN `priority` INT DEFAULT 0 COMMENT '优先级：0普通 1重要 2紧急' AFTER `is_read`,
  ADD COLUMN `send_type` VARCHAR(20) DEFAULT 'SITE' COMMENT '发送方式：SITE站内 EMAIL邮箱 SMS短信' AFTER `priority`,
  ADD COLUMN `related_type` VARCHAR(50) DEFAULT NULL COMMENT '关联类型：ORDER/GOODS/MERCHANT/NOTICE等' AFTER `related_id`;

-- 库存预警去重表（避免重复发送库存预警）
CREATE TABLE IF NOT EXISTS `goods_stock_warning` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `goods_id` INT NOT NULL COMMENT '商品ID',
  `merchant_id` INT NOT NULL COMMENT '商家ID',
  `warning_sent` TINYINT DEFAULT 0 COMMENT '是否已发送预警：0否 1是',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY `uk_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存预警去重表';

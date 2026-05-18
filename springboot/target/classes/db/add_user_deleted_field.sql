-- 用户软删除：用户删除订单只是标记，数据仍保留在数据库中
-- 商家和管理员仍可查看这些订单

ALTER TABLE `orders` ADD COLUMN `user_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '用户是否删除：0-未删除，1-已删除';

-- 为已有数据初始化默认值
UPDATE `orders` SET `user_deleted` = 0 WHERE `user_deleted` IS NULL;

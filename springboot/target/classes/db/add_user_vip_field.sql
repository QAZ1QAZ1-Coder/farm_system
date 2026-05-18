-- 为用户表添加VIP字段
-- 执行此脚本前请备份数据库

-- 添加 is_vip 字段（如果不存在）
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `is_vip` INT DEFAULT 0 COMMENT '是否VIP会员 (0-否 1-是)';

-- 如果上面的语句不支持，请使用以下语句（MySQL 5.7及以下版本）
-- ALTER TABLE `user` ADD COLUMN `is_vip` INT DEFAULT 0 COMMENT '是否VIP会员 (0-否 1-是)';

-- 为现有用户设置默认值
UPDATE `user` SET `is_vip` = 0 WHERE `is_vip` IS NULL;

-- 添加索引（可选，如果需要频繁查询VIP用户）
-- ALTER TABLE `user` ADD INDEX `idx_is_vip` (`is_vip`);

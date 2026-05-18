-- ================================================
-- 消息中心模块 - 数据库修改SQL
-- 说明：为message表添加逻辑删除字段is_deleted
-- 执行方式：直接在MySQL中执行即可
-- ================================================

-- 添加逻辑删除字段（默认0表示未删除）
ALTER TABLE `message` ADD COLUMN `is_deleted` INT DEFAULT 0 COMMENT '是否删除：0-未删除，1-已删除';

-- 为已有数据设置默认值
UPDATE `message` SET `is_deleted` = 0 WHERE `is_deleted` IS NULL;

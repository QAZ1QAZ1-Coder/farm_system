-- 修改category表merchant_id字段允许NULL，以支持平台分类
ALTER TABLE `category` MODIFY COLUMN `merchant_id` INT NULL DEFAULT NULL COMMENT '商家ID，NULL表示平台分类';

-- 将原有默认值1的记录改为NULL（如果merchant_id=1的商家不存在）
-- 先检查merchant_id=1的商家是否存在，如果不存在则将这些分类改为平台分类
UPDATE `category` SET `merchant_id` = NULL 
WHERE `merchant_id` = 1 
AND NOT EXISTS (SELECT 1 FROM `merchant` WHERE `id` = 1);

-- 为所有分类设置默认状态为approved（已通过），移除审核概念
UPDATE `category` SET `status` = 'approved' WHERE `status` IS NULL OR `status` = 'pending';

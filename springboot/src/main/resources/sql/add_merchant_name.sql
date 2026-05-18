-- 添加merchant_name字段到goods表
ALTER TABLE goods ADD COLUMN merchant_name VARCHAR(255) COMMENT '商家名称';

-- 更新现有数据，设置merchant_name为默认值
UPDATE goods SET merchant_name = '未知商家' WHERE merchant_name IS NULL;
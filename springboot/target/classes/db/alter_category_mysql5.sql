-- ============================================
-- 分类表改造 SQL（兼容 MySQL 5.x 版本）
-- 在 farm_system 数据库中逐条执行
-- ============================================

USE farm_system;

-- 第1步：删除 merchant_id 字段
ALTER TABLE category DROP COLUMN merchant_id;

-- 第2步：增加 parent_id 字段（父级分类ID，0=顶级分类）
ALTER TABLE category ADD COLUMN parent_id INT DEFAULT 0 COMMENT '父级分类ID, 0=顶级';

-- 第3步：增加 sort_order 字段（排序权重）
ALTER TABLE category ADD COLUMN sort_order INT DEFAULT 0 COMMENT '排序权重, 值越大越靠前';

-- 第4步：增加 create_time 字段
ALTER TABLE category ADD COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';

-- 第5步：增加 update_time 字段
ALTER TABLE category ADD COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';

-- 第6步：统一状态值 normal -> active
UPDATE category SET status = 'active' WHERE status = 'normal' OR status IS NULL;

-- 第7步：初始化 parent_id 为 0
UPDATE category SET parent_id = 0 WHERE parent_id IS NULL;

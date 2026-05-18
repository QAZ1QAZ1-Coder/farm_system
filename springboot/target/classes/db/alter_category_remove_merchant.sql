-- ============================================
-- 分类表改造 SQL 脚本（管理员统一下发分类）
-- 请在 MySQL 中执行此脚本
-- ============================================

USE farm_system;

-- 1. 删除 merchant_id 字段（分类不再属于某个商家）
ALTER TABLE category DROP COLUMN IF EXISTS merchant_id;

-- 2. 增加 parent_id 字段（支持父子分类层级）
ALTER TABLE category ADD COLUMN IF NOT EXISTS parent_id INT DEFAULT 0 COMMENT '父级分类ID，0表示顶级分类';

-- 3. 增加 sort_order 字段（排序权重）
ALTER TABLE category ADD COLUMN IF NOT EXISTS sort_order INT DEFAULT 0 COMMENT '排序权重，值越大越靠前';

-- 4. 增加 create_time 字段
ALTER TABLE category ADD COLUMN IF NOT EXISTS create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';

-- 5. 增加 update_time 字段
ALTER TABLE category ADD COLUMN IF NOT EXISTS update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';

-- 6. 统一 status 字段值：normal -> active（将旧的 normal 状态改为 active）
UPDATE category SET status = 'active' WHERE status = 'normal' OR status IS NULL;

-- 7. 给已有字段添加/更新注释
ALTER TABLE category MODIFY COLUMN id INT NOT NULL AUTO_INCREMENT COMMENT '分类ID';
ALTER TABLE category MODIFY COLUMN name VARCHAR(100) NOT NULL DEFAULT '' COMMENT '分类名称';
ALTER TABLE category MODIFY COLUMN icon VARCHAR(500) DEFAULT NULL COMMENT '分类图标URL或文件路径';
ALTER TABLE category MODIFY COLUMN description VARCHAR(500) DEFAULT NULL COMMENT '分类描述';
ALTER TABLE category MODIFY COLUMN status VARCHAR(20) DEFAULT 'active' COMMENT '状态: active-启用, inactive-停用';
ALTER TABLE category MODIFY COLUMN parent_id INT DEFAULT 0 COMMENT '父级分类ID, 0=顶级';
ALTER TABLE category MODIFY COLUMN sort_order INT DEFAULT 0 COMMENT '排序权重, 值越大越靠前';

-- 8. 确保所有现有分类的 parent_id 为 0（顶级分类）
UPDATE category SET parent_id = 0 WHERE parent_id IS NULL;

-- 9. 验证结果
SELECT COUNT(*) AS total_categories,
       SUM(CASE WHEN status = 'active' THEN 1 ELSE 0 END) AS active_count,
       SUM(CASE WHEN status = 'inactive' THEN 1 ELSE 0 END) AS inactive_count
FROM category;

-- 添加 is_restock 字段到 goods_stock 表
-- 用于精确标记该进货记录是否为补货记录

ALTER TABLE goods_stock 
ADD COLUMN is_restock TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否为补货记录: 0-正常进货, 1-补货' 
AFTER comment;

-- 将现有 comment 包含"补货"的记录自动标记为补货
UPDATE goods_stock SET is_restock = 1 WHERE comment LIKE '%补货%';

-- 查看结果
SELECT id, goods_id, comment, is_restock FROM goods_stock WHERE is_restock = 1;

-- 为商品表添加已售字段
ALTER TABLE goods ADD COLUMN sold INT DEFAULT 0 COMMENT '已售数量';

-- 初始化已售数量为0
UPDATE goods SET sold = 0 WHERE sold IS NULL;

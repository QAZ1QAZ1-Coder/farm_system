-- 购物车表
CREATE TABLE IF NOT EXISTS cart (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '购物车ID',
    user_id INT NOT NULL COMMENT '用户ID',
    goods_id INT NOT NULL COMMENT '商品ID',
    address_id INT COMMENT '地址ID',
    num INT NOT NULL DEFAULT 1 COMMENT '商品数量',
    price DECIMAL(10,2) COMMENT '商品单价',
    total DECIMAL(10,2) COMMENT '小计金额',
    selected TINYINT(1) DEFAULT 1 COMMENT '是否选中 1-选中 0-未选中',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_user_goods (user_id, goods_id) COMMENT '同一用户同一商品唯一',
    INDEX idx_user_id (user_id) COMMENT '用户ID索引',
    INDEX idx_goods_id (goods_id) COMMENT '商品ID索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

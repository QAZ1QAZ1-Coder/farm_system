ALTER TABLE orders ADD COLUMN payment_method VARCHAR(50) COMMENT '支付方式';
ALTER TABLE orders ADD COLUMN pay_time DATETIME COMMENT '支付时间';
ALTER TABLE orders ADD COLUMN expire_time DATETIME COMMENT '支付过期时间';

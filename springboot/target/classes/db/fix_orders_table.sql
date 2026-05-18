-- 检查并修复订单表结构
-- 添加缺失的字段

-- 支付方式
ALTER TABLE orders ADD COLUMN IF NOT EXISTS payment_method VARCHAR(50) COMMENT '支付方式';

-- 支付时间
ALTER TABLE orders ADD COLUMN IF NOT EXISTS pay_time DATETIME COMMENT '支付时间';

-- 支付过期时间
ALTER TABLE orders ADD COLUMN IF NOT EXISTS expire_time DATETIME COMMENT '支付过期时间';

-- 退款相关字段
ALTER TABLE orders ADD COLUMN IF NOT EXISTS refund_reason VARCHAR(500) COMMENT '退款原因';
ALTER TABLE orders ADD COLUMN IF NOT EXISTS refund_type VARCHAR(50) COMMENT '退款方式(微信/支付宝/银行卡)';
ALTER TABLE orders ADD COLUMN IF NOT EXISTS refund_time DATETIME COMMENT '退款申请时间';
ALTER TABLE orders ADD COLUMN IF NOT EXISTS delivery_time DATETIME COMMENT '发货时间';
ALTER TABLE orders ADD COLUMN IF NOT EXISTS complete_time DATETIME COMMENT '完成时间';
ALTER TABLE orders ADD COLUMN IF NOT EXISTS refund_status VARCHAR(50) DEFAULT NULL COMMENT '退款状态(待审核/已同意/已拒绝)';
ALTER TABLE orders ADD COLUMN IF NOT EXISTS refund_reject_reason VARCHAR(500) COMMENT '退款拒绝原因';

-- 查看表结构
DESCRIBE orders;

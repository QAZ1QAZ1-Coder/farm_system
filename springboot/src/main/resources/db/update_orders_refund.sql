-- 订单表退款相关字段更新
-- 如果字段已存在，这些语句可能会报错，可以忽略

-- 添加退款原因字段
ALTER TABLE orders ADD COLUMN IF NOT EXISTS refund_reason VARCHAR(500) COMMENT '退款原因';

-- 添加退款方式字段
ALTER TABLE orders ADD COLUMN IF NOT EXISTS refund_type VARCHAR(50) COMMENT '退款方式(微信/支付宝/银行卡)';

-- 添加退款申请时间字段
ALTER TABLE orders ADD COLUMN IF NOT EXISTS refund_time DATETIME COMMENT '退款申请时间';

-- 添加发货时间字段
ALTER TABLE orders ADD COLUMN IF NOT EXISTS delivery_time DATETIME COMMENT '发货时间';

-- 添加完成时间字段
ALTER TABLE orders ADD COLUMN IF NOT EXISTS complete_time DATETIME COMMENT '完成时间';

-- 添加退款状态字段
ALTER TABLE orders ADD COLUMN IF NOT EXISTS refund_status VARCHAR(50) DEFAULT NULL COMMENT '退款状态(待审核/已同意/已拒绝)';

-- 添加退款拒绝原因字段
ALTER TABLE orders ADD COLUMN IF NOT EXISTS refund_reject_reason VARCHAR(500) COMMENT '退款拒绝原因';

-- 添加支付方式字段（如果不存在）
ALTER TABLE orders ADD COLUMN IF NOT EXISTS payment_method VARCHAR(50) COMMENT '支付方式';

-- 添加支付时间字段（如果不存在）
ALTER TABLE orders ADD COLUMN IF NOT EXISTS pay_time DATETIME COMMENT '支付时间';

-- 添加订单过期时间字段（如果不存在）
ALTER TABLE orders ADD COLUMN IF NOT EXISTS expire_time DATETIME COMMENT '订单过期时间';

-- 添加地址ID字段（如果不存在）
ALTER TABLE orders ADD COLUMN IF NOT EXISTS address_id INT COMMENT '收货地址ID';

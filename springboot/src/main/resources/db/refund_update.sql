-- 为订单表添加退款相关字段
ALTER TABLE orders ADD COLUMN refund_reason VARCHAR(500) COMMENT '退款原因';
ALTER TABLE orders ADD COLUMN refund_type VARCHAR(50) COMMENT '退款方式(微信/支付宝/银行卡)';
ALTER TABLE orders ADD COLUMN refund_time DATETIME COMMENT '退款申请时间';
ALTER TABLE orders ADD COLUMN delivery_time DATETIME COMMENT '发货时间';
ALTER TABLE orders ADD COLUMN complete_time DATETIME COMMENT '完成时间';
ALTER TABLE orders ADD COLUMN refund_status VARCHAR(50) DEFAULT NULL COMMENT '退款状态(待审核/已同意/已拒绝)';
ALTER TABLE orders ADD COLUMN refund_reject_reason VARCHAR(500) COMMENT '退款拒绝原因';

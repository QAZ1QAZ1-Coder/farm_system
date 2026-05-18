-- 数据库升级脚本
-- 1. 删除无用的 finance_records 表
DROP TABLE IF EXISTS finance_records;

-- 2. 为 merchant_withdraw 表添加新字段（支持微信、支付宝提现）
ALTER TABLE merchant_withdraw 
ADD COLUMN withdraw_type VARCHAR(20) DEFAULT 'bank' COMMENT '提现方式：bank-银行卡，wechat-微信，alipay-支付宝' AFTER amount,
ADD COLUMN wechat_account VARCHAR(100) COMMENT '微信账号' AFTER card_holder_name,
ADD COLUMN alipay_account VARCHAR(100) COMMENT '支付宝账号' AFTER wechat_account,
ADD COLUMN real_name VARCHAR(50) COMMENT '收款人真实姓名' AFTER alipay_account;

-- 3. 为 merchant_transaction 表添加新字段
ALTER TABLE merchant_transaction 
ADD COLUMN goods_img VARCHAR(255) COMMENT '商品图片' AFTER subtitle,
ADD COLUMN order_id INT COMMENT '关联订单ID' AFTER goods_img;

-- 4. 为 merchant_transaction 表添加索引
ALTER TABLE merchant_transaction 
ADD INDEX idx_merchant_type (merchant_id, type, status);

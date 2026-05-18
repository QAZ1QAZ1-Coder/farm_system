-- ============================================
-- 消息中心模块数据库更新脚本
-- 新增 action_url 字段，扩展消息类型
-- ============================================

-- 新增 action_url 字段（消息跳转地址）
ALTER TABLE `message` ADD COLUMN `action_url` VARCHAR(500) DEFAULT NULL COMMENT '点击跳转地址（如订单详情页路径）' AFTER `related_id`;

-- 更新 type 字段注释，扩展消息类型
ALTER TABLE `message` MODIFY COLUMN `type` VARCHAR(30) NOT NULL DEFAULT 'SYSTEM' COMMENT '消息类型: 
ORDER-订单物流, ACTIVITY-平台活动, SYSTEM-系统通知, NOTICE-助农公告,
AUDIT-审核通知, DELIVERY-发货通知, INVENTORY-库存预警, SHOP-店铺动态,
MERCHANT_AUDIT-商家审核, GOODS_AUDIT-商品审核, NOTICE_AUDIT-公告审核, APPEAL-申诉中心';

-- 新增 sender_name 字段（发送者名称，方便前端展示）
ALTER TABLE `message` ADD COLUMN `sender_name` VARCHAR(100) DEFAULT NULL COMMENT '发送者名称' AFTER `sender_type`;

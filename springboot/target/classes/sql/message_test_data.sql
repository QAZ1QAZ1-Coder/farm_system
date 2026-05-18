-- ============================================
-- 消息中心测试数据
-- 用于验证未读消息统计功能
-- 执行前请确保已执行 message_update_v2.sql
-- ============================================

-- 注意：请将下面的 ID 替换为实际的用户/商家ID
-- 可以通过以下查询获取真实ID：
-- SELECT id FROM user WHERE role = 'ADMIN' LIMIT 1;
-- SELECT id FROM merchant WHERE role = 'MERCHANT' LIMIT 1;
-- SELECT id FROM user WHERE role = 'USER' LIMIT 1;

-- ============================================
-- 1. 管理员测试消息（3条未读 + 2条已读）
-- ============================================
INSERT INTO message (title, content, type, receiver_id, receiver_type, is_read, sender_name, create_time) VALUES
('商家审核通知', '新商家"张三农场"提交入驻申请，请及时审核', 'MERCHANT_AUDIT', 1, 'ADMIN', 0, '系统', NOW()),
('商品审核通知', '商家"李四果园"提交了5个新商品，待审核', 'GOODS_AUDIT', 1, 'ADMIN', 0, '系统', NOW()),
('用户申诉处理', '用户王五对订单#202512120001提出申诉，请处理', 'APPEAL', 1, 'ADMIN', 0, '系统', NOW()),
('系统维护通知', '系统将于今晚22:00-23:00进行维护升级', 'SYSTEM', 1, 'ADMIN', 1, '系统', DATE_SUB(NOW(), INTERVAL 1 DAY)),
('公告审核完成', '您发布的"助农活动公告"已通过审核', 'NOTICE_AUDIT', 1, 'ADMIN', 1, '系统', DATE_SUB(NOW(), INTERVAL 2 DAY));

-- ============================================
-- 2. 商家测试消息（假设商家ID=1）
-- ============================================
INSERT INTO message (title, content, type, receiver_id, receiver_type, is_read, sender_name, create_time) VALUES
('新订单通知', '您有1个新订单#ORD202512120001，请及时处理', 'ORDER', 1, 'MERCHANT', 0, '系统', NOW()),
('库存预警提醒', '商品"有机苹果"库存不足，当前库存：5件', 'INVENTORY', 1, 'MERCHANT', 0, '系统', NOW()),
('店铺审核通过', '恭喜！您的店铺已通过平台审核', 'AUDIT', 1, 'MERCHANT', 0, '系统', DATE_SUB(NOW(), INTERVAL 1 HOUR)),
('订单发货提醒', '订单#ORD202512110002 已超过24小时未发货，请尽快处理', 'ORDER', 1, 'MERCHANT', 1, '系统', DATE_SUB(NOW(), INTERVAL 1 DAY)),
('平台活动通知', '双12农产品促销活动即将开始，请提前备货', 'SYSTEM', 1, 'MERCHANT', 1, '系统', DATE_SUB(NOW(), INTERVAL 2 DAY));

-- ============================================
-- 3. 用户测试消息（假设用户ID=2）
-- ============================================
INSERT INTO message (title, content, type, receiver_id, receiver_type, is_read, sender_name, action_url, create_time) VALUES
('订单发货通知', '您的订单#ORD202512120001已发货，预计3天内送达', 'DELIVERY', 2, 'USER', 0, '系统', '/orders', NOW()),
('助农公告', '冬季助农特惠活动开启，优质农产品限时折扣', 'NOTICE', 2, 'USER', 0, '平台', '/user-notice', NOW()),
('订单物流更新', '您的订单#ORD202512120001正在配送中，快递员：张师傅', 'ORDER', 2, 'USER', 0, '系统', '/orders', DATE_SUB(NOW(), INTERVAL 2 HOUR)),
('系统通知', '欢迎使用禾作计划农产品商城！', 'SYSTEM', 2, 'USER', 1, '系统', NULL, DATE_SUB(NOW(), INTERVAL 1 DAY)),
('活动推荐', '新用户专享：首单立减20元！', 'ACTIVITY', 2, 'USER', 1, '平台', '/buy', DATE_SUB(NOW(), INTERVAL 2 DAY));

-- ============================================
-- 验证查询（执行后查看结果）
-- ============================================

-- 查看管理员未读消息数量（应该显示3）
SELECT COUNT(*) as admin_unread_count 
FROM message 
WHERE receiver_id = 1 
AND receiver_type = 'ADMIN' 
AND is_read = 0 
AND is_deleted = 0;

-- 查看商家未读消息数量（应该显示3）
SELECT COUNT(*) as merchant_unread_count 
FROM message 
WHERE receiver_id = 1 
AND receiver_type = 'MERCHANT' 
AND is_read = 0 
AND is_deleted = 0;

-- 查看用户未读消息数量（应该显示3）
SELECT COUNT(*) as user_unread_count 
FROM message 
WHERE receiver_id = 2 
AND receiver_type = 'USER' 
AND is_read = 0 
AND is_deleted = 0;

-- 查看所有测试消息
SELECT id, title, type, receiver_id, receiver_type, is_read, sender_name, create_time 
FROM message 
WHERE is_deleted = 0 
ORDER BY create_time DESC;

-- ============================================
-- 清理测试数据（如需删除，取消注释执行）
-- ============================================
-- DELETE FROM message WHERE title IN (
--   '商家审核通知',
--   '商品审核通知',
--   '用户申诉处理',
--   '系统维护通知',
--   '公告审核完成',
--   '新订单通知',
--   '库存预警提醒',
--   '店铺审核通过',
--   '订单发货提醒',
--   '平台活动通知',
--   '订单发货通知',
--   '助农公告',
--   '订单物流更新',
--   '系统通知',
--   '活动推荐'
-- );

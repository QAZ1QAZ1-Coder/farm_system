-- 修复进货记录中 merchant_id 为 NULL 的数据
-- 将所有 merchant_id 为 NULL 的记录设置为当前商家的 ID（请根据实际情况修改）

-- 先查看哪些记录的 merchant_id 为空
SELECT id, goods_id, num, comment, merchant_id, create_time 
FROM goods_stock 
WHERE merchant_id IS NULL;

-- 修复：将 NULL 的 merchant_id 设置为指定商家ID
-- ⚠️ 请将下面的 1 替换为你的实际商家 ID！
UPDATE goods_stock 
SET merchant_id = 1  -- 替换为你的商家ID
WHERE merchant_id IS NULL;

-- 验证修复结果
SELECT COUNT(*) as fixed_count FROM goods_stock WHERE merchant_id IS NULL;
-- 应该返回 0

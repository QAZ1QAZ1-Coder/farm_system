-- 修复评论表中的 merchant_id 字段
-- 将 merchant_id 为 NULL 的评论，根据商品或订单信息自动填充

-- 1. 根据商品信息更新评论的 merchant_id
UPDATE comment c
INNER JOIN goods g ON c.goods_id = g.id
SET c.merchant_id = g.merchant_id
WHERE c.merchant_id IS NULL AND g.merchant_id IS NOT NULL;

-- 2. 根据订单信息更新评论的 merchant_id（对于第1步未更新的）
UPDATE comment c
INNER JOIN orders o ON c.order_id = o.id
SET c.merchant_id = o.merchant_id
WHERE c.merchant_id IS NULL AND o.merchant_id IS NOT NULL;

-- 3. 查看更新结果
SELECT 
    COUNT(*) AS total_comments,
    SUM(CASE WHEN merchant_id IS NOT NULL THEN 1 ELSE 0 END) AS with_merchant_id,
    SUM(CASE WHEN merchant_id IS NULL THEN 1 ELSE 0 END) AS without_merchant_id
FROM comment
WHERE status = 'normal' AND parent_id IS NULL;

-- 4. 查看各商家的评论数量
SELECT 
    m.shop_name,
    m.id AS merchant_id,
    COUNT(c.id) AS comment_count
FROM comment c
LEFT JOIN merchant m ON c.merchant_id = m.id
WHERE c.status = 'normal' AND c.parent_id IS NULL
GROUP BY c.merchant_id, m.shop_name, m.id
ORDER BY comment_count DESC;

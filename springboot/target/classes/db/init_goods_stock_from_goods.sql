-- ============================================
-- 根据商品数据为每个商家生成初始进货记录
-- 执行前请先确认数据！
-- ============================================

-- 第1步：查看当前各商家及其商品数量
SELECT 
    m.id as merchant_id,
    m.shop_name as 商家名称,
    COUNT(g.id) as 商品数量,
    SUM(CASE WHEN gs.id IS NULL THEN 1 ELSE 0 END) as 无进货记录数
FROM merchant m
LEFT JOIN goods g ON g.merchant_id = m.id AND g.status = 'ON_SALE'
LEFT JOIN goods_stock gs ON gs.goods_id = g.id AND gs.merchant_id = m.id
GROUP BY m.id, m.shop_name
ORDER BY m.id;

-- ============================================
-- 第2步：为没有进货记录的商品生成初始进货数据
-- 使用 INSERT INTO ... SELECT 从商品表读取数据
-- ============================================

INSERT INTO goods_stock (
    merchant_id, 
    goods_id, 
    num, 
    unit_price, 
    total_amount, 
    supplier_name, 
    supplier_phone, 
    channel, 
    date, 
    comment, 
    is_restock, 
    status,
    create_time,
    update_time
)
SELECT 
    g.merchant_id,
    g.id as goods_id,
    IFNULL(g.store, 50) as num,                    -- 进货数量=当前库存（或默认50）
    g.price as unit_price,                          -- 单价=商品售价
    ROUND(IFNULL(g.store, 50) * g.price, 2) as total_amount,  -- 总计=数量*单价
    CONCAT('初始供应商-', m.shop_name) as supplier_name,      -- 默认供应商名
    '13800000000' as supplier_phone,                -- 默认电话（需手动修改）
    '初始入库' as channel,                          -- 进货渠道
    DATE_FORMAT(NOW(), '%Y-%m-%d') as date,        -- 进货日期=今天
    '系统初始化进货记录' as comment,                 -- 备注
    0 as is_restock,                               -- 不是补货
    '已入库' as status,                             -- 状态
    NOW() as create_time,
    NOW() as update_time
FROM goods g
INNER JOIN merchant m ON g.merchant_id = m.id
WHERE g.status = 'ON_SALE'
  AND NOT EXISTS (
      SELECT 1 FROM goods_stock gs 
      WHERE gs.goods_id = g.id 
        AND gs.merchant_id = g.merchant_id
  );

-- 第3步：验证插入结果
SELECT COUNT(*) as 新增进货记录数 FROM goods_stock WHERE comment = '系统初始化进货记录';

-- 第4步：查看生成的数据样例（前10条）
SELECT 
    gs.id,
    m.shop_name as 商家,
    g.name as 商品名,
    gs.num as 数量,
    gs.unit_price as 单价,
    gs.total_amount as 总计,
    gs.supplier_name as 供应商,
    gs.channel as 渠道,
    gs.date as 日期,
    gs.comment as 备注
FROM goods_stock gs
JOIN merchant m ON gs.merchant_id = m.id
JOIN goods g ON gs.goods_id = g.id
WHERE gs.comment = '系统初始化进货记录'
LIMIT 10;

-- ============================================
-- ⚠️ 注意事项：
-- 1. 供应商电话默认为 13800000000，请后续在系统中修改
-- 2. 如果某商品已有进货记录，不会重复插入
-- 3. 进货数量使用的是当前库存量 store 字段
-- 4. 单价使用的是商品的售价 price 字段
-- ============================================

-- ============================================
-- 【可选】如果需要删除这些初始化数据重新生成：
-- DELETE FROM goods_stock WHERE comment = '系统初始化进货记录';
-- ============================================

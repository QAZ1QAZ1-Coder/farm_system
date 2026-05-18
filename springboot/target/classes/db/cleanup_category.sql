-- ============================================
-- 第1步：删除重复的多余分类数据（保留id 1-9）
-- ============================================

DELETE FROM category WHERE id >= 16;

-- ============================================
-- 第2步：给 parent_id 和 sort_order 添加详细中文注释
-- parent_id 作用：用于实现分类的父子层级关系。
--   例如："水果"是顶级分类(parent_id=0)，
--   "苹果"、"香蕉"可以设为"水果"的子分类(parent_id=水果的id)
-- ============================================

ALTER TABLE category MODIFY COLUMN parent_id INT DEFAULT 0 
  COMMENT '父级分类ID，用于构建分类树形结构。0表示顶级分类(如蔬菜/水果)，非0值表示该分类属于某个父级分类下的子分类(如苹果属于水果)';

ALTER TABLE category MODIFY COLUMN sort_order INT DEFAULT 0 
  COMMENT '排序权重，数值越大在列表中越靠前显示。例如设置蔬菜sort_order=10、水果sort_order=5，则蔬菜显示在水果前面';

-- ============================================
-- 第3步：验证结果，确认只保留了正确的数据
-- ============================================

SELECT id, name, status, parent_id, sort_order FROM category ORDER BY id;

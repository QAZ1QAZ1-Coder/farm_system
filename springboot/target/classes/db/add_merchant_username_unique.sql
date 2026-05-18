-- 为 merchant 表的 username 字段添加唯一约束
ALTER TABLE merchant ADD CONSTRAINT uk_merchant_username UNIQUE (username);

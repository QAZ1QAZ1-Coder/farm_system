-- 提现申请表
CREATE TABLE IF NOT EXISTS `withdrawal_request` (
    `id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `merchant_id` INT NOT NULL COMMENT '商家ID',
    `amount` DECIMAL(10, 2) NOT NULL COMMENT '提现金额',
    `bank_name` VARCHAR(100) NOT NULL COMMENT '银行名称',
    `bank_account` VARCHAR(50) NOT NULL COMMENT '银行账号',
    `account_name` VARCHAR(50) NOT NULL COMMENT '账户名',
    `status` VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT '状态：pending-待审核，success-已批准，rejected-已拒绝',
    `reject_reason` VARCHAR(255) DEFAULT NULL COMMENT '拒绝原因',
    `apply_time` DATETIME NOT NULL COMMENT '申请时间',
    `process_time` DATETIME DEFAULT NULL COMMENT '处理时间',
    `processed_by` INT DEFAULT NULL COMMENT '处理人ID',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_merchant_id` (`merchant_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_apply_time` (`apply_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商家提现申请表';

-- 确保merchant_transaction表存在
CREATE TABLE IF NOT EXISTS `merchant_transaction` (
    `id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `merchant_id` INT NOT NULL COMMENT '商家ID',
    `type` VARCHAR(20) NOT NULL COMMENT '交易类型：income-收入，withdraw-提现',
    `amount` DECIMAL(10, 2) NOT NULL COMMENT '交易金额',
    `status` VARCHAR(20) NOT NULL COMMENT '状态：pending-处理中，success-已完成，failed-失败',
    `title` VARCHAR(100) DEFAULT NULL COMMENT '交易标题',
    `subtitle` VARCHAR(255) DEFAULT NULL COMMENT '交易详情',
    `goods_img` VARCHAR(255) DEFAULT NULL COMMENT '商品图片',
    `order_id` INT DEFAULT NULL COMMENT '关联订单ID',
    `transaction_time` DATETIME DEFAULT NULL COMMENT '交易时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_merchant_id` (`merchant_id`),
    INDEX `idx_type` (`type`),
    INDEX `idx_status` (`status`),
    INDEX `idx_transaction_time` (`transaction_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商家交易记录表';

-- 创建商家资金账户表
CREATE TABLE IF NOT EXISTS merchant_account (
    id INT PRIMARY KEY AUTO_INCREMENT,
    merchant_id INT NOT NULL,
    available_balance DECIMAL(12, 2) DEFAULT 0.00,
    pending_settlement DECIMAL(12, 2) DEFAULT 0.00,
    monthly_income DECIMAL(12, 2) DEFAULT 0.00,
    last_month_income DECIMAL(12, 2) DEFAULT 0.00,
    income_growth INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (merchant_id) REFERENCES merchant(id) ON DELETE CASCADE
);

-- 创建商家交易记录表
CREATE TABLE IF NOT EXISTS merchant_transaction (
    id INT PRIMARY KEY AUTO_INCREMENT,
    merchant_id INT NOT NULL,
    type VARCHAR(20) NOT NULL COMMENT 'income-收入，withdraw-提现',
    amount DECIMAL(12, 2) NOT NULL,
    status VARCHAR(20) NOT NULL COMMENT 'pending-处理中，success-已完成，failed-失败',
    title VARCHAR(100) NOT NULL,
    subtitle VARCHAR(255),
    transaction_time DATETIME NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (merchant_id) REFERENCES merchant(id) ON DELETE CASCADE
);

-- 创建商家提现申请表
CREATE TABLE IF NOT EXISTS merchant_withdraw (
    id INT PRIMARY KEY AUTO_INCREMENT,
    merchant_id INT NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    bank_name VARCHAR(100) NOT NULL,
    bank_card_number VARCHAR(50) NOT NULL,
    card_holder_name VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT 'pending-处理中，success-已完成，failed-失败',
    fail_reason VARCHAR(255),
    apply_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    process_time DATETIME,
    FOREIGN KEY (merchant_id) REFERENCES merchant(id) ON DELETE CASCADE
);

-- 为现有商家创建默认账户
INSERT INTO merchant_account (merchant_id, available_balance, pending_settlement, monthly_income, last_month_income, income_growth)
SELECT id, 10000.00, 5000.00, 15000.00, 12000.00, 25
FROM merchant
WHERE id NOT IN (SELECT merchant_id FROM merchant_account);

-- 为现有商家创建一些交易记录
INSERT INTO merchant_transaction (merchant_id, type, amount, status, title, subtitle, transaction_time)
SELECT id, 'income', 1280.00, 'success', '商品销售收入', '订单编号: ORD-20231024-001', NOW() - INTERVAL 1 DAY
FROM merchant;

INSERT INTO merchant_transaction (merchant_id, type, amount, status, title, subtitle, transaction_time)
SELECT id, 'withdraw', 5000.00, 'pending', '提现到银行', '建设银行 (****1234)', NOW() - INTERVAL 2 DAY
FROM merchant;

INSERT INTO merchant_transaction (merchant_id, type, amount, status, title, subtitle, transaction_time)
SELECT id, 'income', 450.00, 'success', '商品销售收入', '订单编号: ORD-20231023-089', NOW() - INTERVAL 2 DAY
FROM merchant;

INSERT INTO merchant_transaction (merchant_id, type, amount, status, title, subtitle, transaction_time)
SELECT id, 'income', 100.00, 'success', '营销活动返现', '周年庆补贴活动', NOW() - INTERVAL 3 DAY
FROM merchant;

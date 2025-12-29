-- 个人财务收支管理系统数据库建表脚本
-- 数据库名: finance_management

CREATE DATABASE IF NOT EXISTS finance_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE finance_management;

-- 1. 用户表
CREATE TABLE IF NOT EXISTS users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码（加密存储）',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像URL',
    gender TINYINT(1) COMMENT '性别：0-未知，1-男，2-女',
    birthday DATE COMMENT '生日',
    status TINYINT(1) DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    last_login_time TIMESTAMP NULL COMMENT '最后登录时间',
    last_login_ip VARCHAR(50) COMMENT '最后登录IP',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 账户表
CREATE TABLE IF NOT EXISTS accounts (
    account_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL COMMENT '用户ID',
    account_name VARCHAR(50) NOT NULL COMMENT '账户名称',
    account_type VARCHAR(20) NOT NULL COMMENT '账户类型：现金/银行卡/支付宝/微信/信用卡',
    account_number VARCHAR(50) COMMENT '账户编号/卡号（后4位）',
    bank_name VARCHAR(50) COMMENT '银行名称（银行卡类型时使用）',
    balance DECIMAL(15,2) DEFAULT 0.00 COMMENT '余额',
    initial_balance DECIMAL(15,2) DEFAULT 0.00 COMMENT '初始余额',
    credit_limit DECIMAL(15,2) DEFAULT 0.00 COMMENT '信用额度（信用卡）',
    currency VARCHAR(10) DEFAULT 'CNY' COMMENT '货币类型',
    icon VARCHAR(50) COMMENT '账户图标',
    color VARCHAR(20) COMMENT '账户颜色',
    is_active TINYINT(1) DEFAULT 1 COMMENT '是否激活',
    sort_order INT DEFAULT 0 COMMENT '排序顺序',
    notes TEXT COMMENT '备注说明',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_user_active (user_id, is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账户表';

-- 3. 分类表
CREATE TABLE IF NOT EXISTS categories (
    category_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL COMMENT '用户ID',
    parent_id INT DEFAULT 0 COMMENT '父分类ID，0表示顶级分类',
    category_name VARCHAR(50) NOT NULL COMMENT '分类名称',
    category_type VARCHAR(10) NOT NULL COMMENT '分类类型：income/expense',
    icon VARCHAR(50) COMMENT '图标',
    color VARCHAR(20) COMMENT '颜色',
    is_default TINYINT(1) DEFAULT 0 COMMENT '是否默认分类',
    sort_order INT DEFAULT 0 COMMENT '排序顺序',
    description TEXT COMMENT '分类描述',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_type (category_type),
    INDEX idx_parent (parent_id),
    INDEX idx_user_type (user_id, category_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类表';

-- 4. 交易记录表
CREATE TABLE IF NOT EXISTS transactions (
    transaction_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL COMMENT '用户ID',
    account_id INT NOT NULL COMMENT '账户ID',
    category_id INT NOT NULL COMMENT '分类ID',
    transaction_type VARCHAR(10) NOT NULL COMMENT '交易类型：income/expense',
    amount DECIMAL(15,2) NOT NULL COMMENT '金额',
    transaction_date DATE NOT NULL COMMENT '交易日期',
    transaction_time TIME COMMENT '交易时间（可选）',
    description TEXT COMMENT '备注描述',
    location VARCHAR(200) COMMENT '交易地点',
    payee VARCHAR(100) COMMENT '收款人/付款人',
    payment_method VARCHAR(20) COMMENT '支付方式：现金/刷卡/扫码/转账等',
    is_recurring TINYINT(1) DEFAULT 0 COMMENT '是否周期性交易',
    recurring_rule VARCHAR(100) COMMENT '周期性规则（如：每月1号）',
    status VARCHAR(20) DEFAULT 'completed' COMMENT '状态：completed-已完成，pending-待处理，cancelled-已取消',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (account_id) REFERENCES accounts(account_id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE CASCADE,
    INDEX idx_user_date (user_id, transaction_date),
    INDEX idx_account (account_id),
    INDEX idx_category (category_id),
    INDEX idx_type (transaction_type),
    INDEX idx_status (status),
    INDEX idx_recurring (is_recurring),
    INDEX idx_date_type (transaction_date, transaction_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='交易记录表';

-- 5. 预算表
CREATE TABLE IF NOT EXISTS budgets (
    budget_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL COMMENT '用户ID',
    category_id INT NOT NULL COMMENT '分类ID',
    budget_amount DECIMAL(15,2) NOT NULL COMMENT '预算金额',
    spent_amount DECIMAL(15,2) DEFAULT 0.00 COMMENT '已花费金额',
    budget_period VARCHAR(20) NOT NULL COMMENT '预算周期：monthly/weekly/yearly',
    year INT NOT NULL COMMENT '年份',
    month INT COMMENT '月份（月度预算时使用）',
    week INT COMMENT '周数（周度预算时使用）',
    start_date DATE NOT NULL COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    is_active TINYINT(1) DEFAULT 1 COMMENT '是否激活',
    alert_threshold DECIMAL(5,2) DEFAULT 80.00 COMMENT '预警阈值（百分比）',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_user_period (user_id, budget_period, year, month),
    INDEX idx_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预算表';

-- 6. 标签表
CREATE TABLE IF NOT EXISTS tags (
    tag_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL COMMENT '用户ID',
    tag_name VARCHAR(50) NOT NULL COMMENT '标签名称',
    tag_color VARCHAR(20) COMMENT '标签颜色',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    UNIQUE KEY uk_user_tag (user_id, tag_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标签表';

-- 7. 交易标签关联表
CREATE TABLE IF NOT EXISTS transaction_tags (
    id INT PRIMARY KEY AUTO_INCREMENT,
    transaction_id INT NOT NULL COMMENT '交易记录ID',
    tag_id INT NOT NULL COMMENT '标签ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (transaction_id) REFERENCES transactions(transaction_id) ON DELETE CASCADE,
    FOREIGN KEY (tag_id) REFERENCES tags(tag_id) ON DELETE CASCADE,
    UNIQUE KEY uk_transaction_tag (transaction_id, tag_id),
    INDEX idx_transaction (transaction_id),
    INDEX idx_tag (tag_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='交易标签关联表';

-- 8. 转账记录表（账户间转账）
CREATE TABLE IF NOT EXISTS transfers (
    transfer_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL COMMENT '用户ID',
    from_account_id INT NOT NULL COMMENT '转出账户ID',
    to_account_id INT NOT NULL COMMENT '转入账户ID',
    amount DECIMAL(15,2) NOT NULL COMMENT '转账金额',
    transfer_date DATE NOT NULL COMMENT '转账日期',
    transfer_time TIME COMMENT '转账时间',
    fee DECIMAL(15,2) DEFAULT 0.00 COMMENT '手续费',
    description TEXT COMMENT '备注说明',
    status VARCHAR(20) DEFAULT 'completed' COMMENT '状态：completed-已完成，pending-待处理，cancelled-已取消',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (from_account_id) REFERENCES accounts(account_id) ON DELETE CASCADE,
    FOREIGN KEY (to_account_id) REFERENCES accounts(account_id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_from_account (from_account_id),
    INDEX idx_to_account (to_account_id),
    INDEX idx_date (transfer_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='转账记录表';

-- 9. 账单提醒表
CREATE TABLE IF NOT EXISTS reminders (
    reminder_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL COMMENT '用户ID',
    account_id INT COMMENT '关联账户ID',
    category_id INT COMMENT '关联分类ID',
    reminder_type VARCHAR(20) NOT NULL COMMENT '提醒类型：bill-账单，budget-预算，recurring-周期性交易',
    title VARCHAR(100) NOT NULL COMMENT '提醒标题',
    content TEXT COMMENT '提醒内容',
    reminder_date DATE NOT NULL COMMENT '提醒日期',
    reminder_time TIME COMMENT '提醒时间',
    amount DECIMAL(15,2) COMMENT '金额（账单提醒时使用）',
    is_repeated TINYINT(1) DEFAULT 0 COMMENT '是否重复提醒',
    repeat_rule VARCHAR(100) COMMENT '重复规则',
    is_completed TINYINT(1) DEFAULT 0 COMMENT '是否已完成',
    completed_at TIMESTAMP NULL COMMENT '完成时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (account_id) REFERENCES accounts(account_id) ON DELETE SET NULL,
    FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE SET NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_date (reminder_date),
    INDEX idx_completed (is_completed)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账单提醒表';

-- 10. 附件表（交易凭证等）
CREATE TABLE IF NOT EXISTS attachments (
    attachment_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL COMMENT '用户ID',
    transaction_id INT COMMENT '关联交易记录ID',
    file_name VARCHAR(255) NOT NULL COMMENT '文件名',
    file_path VARCHAR(500) NOT NULL COMMENT '文件路径',
    file_type VARCHAR(50) COMMENT '文件类型',
    file_size BIGINT COMMENT '文件大小（字节）',
    upload_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    description TEXT COMMENT '文件描述',
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (transaction_id) REFERENCES transactions(transaction_id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_transaction (transaction_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='附件表';

-- 11. 系统配置表
CREATE TABLE IF NOT EXISTS settings (
    setting_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT COMMENT '用户ID，NULL表示系统全局配置',
    setting_key VARCHAR(100) NOT NULL COMMENT '配置键',
    setting_value TEXT COMMENT '配置值',
    setting_type VARCHAR(20) DEFAULT 'string' COMMENT '配置类型：string/number/boolean/json',
    description VARCHAR(255) COMMENT '配置说明',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_key (setting_key),
    UNIQUE KEY uk_user_key (user_id, setting_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 12. 统计快照表（用于提高报表查询性能）
CREATE TABLE IF NOT EXISTS statistics_snapshot (
    snapshot_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL COMMENT '用户ID',
    snapshot_date DATE NOT NULL COMMENT '快照日期',
    snapshot_type VARCHAR(20) NOT NULL COMMENT '快照类型：daily/monthly/yearly',
    total_income DECIMAL(15,2) DEFAULT 0.00 COMMENT '总收入',
    total_expense DECIMAL(15,2) DEFAULT 0.00 COMMENT '总支出',
    total_balance DECIMAL(15,2) DEFAULT 0.00 COMMENT '总余额',
    category_stats JSON COMMENT '分类统计（JSON格式）',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_user_date (user_id, snapshot_date),
    INDEX idx_type (snapshot_type),
    UNIQUE KEY uk_user_date_type (user_id, snapshot_date, snapshot_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='统计快照表';

-- ============================================
-- 初始化数据
-- ============================================

-- 插入默认测试用户（密码：123456，实际应用中应使用加密密码）
INSERT INTO users (username, password, email, nickname, status) VALUES 
('admin', 'e10adc3949ba59abbe56e057f20f883e', 'admin@example.com', '管理员', 1);

-- 插入默认分类（为测试用户）
INSERT INTO categories (user_id, category_name, category_type, icon, color, is_default) VALUES
(1, '工资', 'income', '💰', '#4CAF50', 1),
(1, '奖金', 'income', '🎁', '#2196F3', 1),
(1, '投资收益', 'income', '📈', '#FF9800', 1),
(1, '其他收入', 'income', '💵', '#9C27B0', 1),
(1, '餐饮', 'expense', '🍔', '#F44336', 1),
(1, '交通', 'expense', '🚗', '#00BCD4', 1),
(1, '购物', 'expense', '🛒', '#E91E63', 1),
(1, '娱乐', 'expense', '🎬', '#9C27B0', 1),
(1, '医疗', 'expense', '🏥', '#607D8B', 1),
(1, '教育', 'expense', '📚', '#3F51B5', 1),
(1, '其他支出', 'expense', '💸', '#795548', 1);

-- 插入默认账户（为测试用户）
INSERT INTO accounts (user_id, account_name, account_type, balance, initial_balance, icon, color, sort_order) VALUES
(1, '现金', '现金', 1000.00, 1000.00, '💵', '#4CAF50', 1),
(1, '工商银行', '银行卡', 5000.00, 5000.00, '🏦', '#2196F3', 2),
(1, '支付宝', '支付宝', 2000.00, 2000.00, '💙', '#00A0E9', 3),
(1, '微信钱包', '微信', 1500.00, 1500.00, '💚', '#07C160', 4);

-- 插入默认分类（为测试用户）- 收入分类
INSERT INTO categories (user_id, category_name, category_type, icon, color, is_default, sort_order) VALUES
(1, '工资', 'income', '💰', '#4CAF50', 1, 1),
(1, '奖金', 'income', '🎁', '#2196F3', 1, 2),
(1, '投资收益', 'income', '📈', '#FF9800', 1, 3),
(1, '兼职收入', 'income', '💼', '#9C27B0', 0, 4),
(1, '其他收入', 'income', '💵', '#607D8B', 1, 5);

-- 插入默认分类（为测试用户）- 支出分类
INSERT INTO categories (user_id, category_name, category_type, icon, color, is_default, sort_order) VALUES
(1, '餐饮', 'expense', '🍔', '#F44336', 1, 1),
(1, '交通', 'expense', '🚗', '#00BCD4', 1, 2),
(1, '购物', 'expense', '🛒', '#E91E63', 1, 3),
(1, '娱乐', 'expense', '🎬', '#9C27B0', 1, 4),
(1, '医疗', 'expense', '🏥', '#607D8B', 1, 5),
(1, '教育', 'expense', '📚', '#3F51B5', 1, 6),
(1, '住房', 'expense', '🏠', '#795548', 0, 7),
(1, '水电费', 'expense', '💡', '#FFC107', 0, 8),
(1, '通讯', 'expense', '📱', '#009688', 0, 9),
(1, '其他支出', 'expense', '💸', '#9E9E9E', 1, 10);

-- 插入示例标签
INSERT INTO tags (user_id, tag_name, tag_color) VALUES
(1, '重要', '#F44336'),
(1, '报销', '#4CAF50'),
(1, '个人', '#2196F3'),
(1, '家庭', '#FF9800'),
(1, '工作', '#9C27B0');

-- 插入示例交易记录
INSERT INTO transactions (user_id, account_id, category_id, transaction_type, amount, transaction_date, description, payment_method) VALUES
(1, 1, 1, 'income', 8000.00, CURDATE(), '本月工资', '转账'),
(1, 2, 3, 'expense', 150.00, CURDATE(), '午餐', '扫码支付'),
(1, 3, 6, 'expense', 50.00, DATE_SUB(CURDATE(), INTERVAL 1 DAY), '地铁费', '扫码支付'),
(1, 4, 7, 'expense', 200.00, DATE_SUB(CURDATE(), INTERVAL 2 DAY), '超市购物', '扫码支付');

-- 插入系统配置
INSERT INTO settings (user_id, setting_key, setting_value, setting_type, description) VALUES
(NULL, 'system_name', '个人财务收支管理系统', 'string', '系统名称'),
(NULL, 'default_currency', 'CNY', 'string', '默认货币'),
(NULL, 'date_format', 'YYYY-MM-DD', 'string', '日期格式'),
(1, 'theme', 'light', 'string', '用户主题设置'),
(1, 'language', 'zh-CN', 'string', '用户语言设置'),
(1, 'budget_alert', 'true', 'boolean', '预算预警开关');


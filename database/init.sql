-- MyGnuCash 数据库初始化脚本
-- MySQL 8.0+

-- 设置字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 创建数据库
CREATE DATABASE IF NOT EXISTS myguncash DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE myguncash;

-- 设置数据库字符集
ALTER DATABASE myguncash CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 1. 企业表
CREATE TABLE IF NOT EXISTS companies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL COMMENT '企业名称',
    scale VARCHAR(100) COMMENT '企业规模',
    registered_capital DOUBLE COMMENT '注册资金',
    created_at DATETIME COMMENT '创建时间',
    updated_at DATETIME COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='企业表';

-- 2. 会计科目表
CREATE TABLE IF NOT EXISTS accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '科目代码',
    name VARCHAR(255) NOT NULL COMMENT '科目名称',
    type VARCHAR(20) NOT NULL COMMENT '科目类型: ASSET, LIABILITY, EQUITY, REVENUE, EXPENSE',
    parent_id BIGINT COMMENT '父科目ID',
    is_active BOOLEAN DEFAULT TRUE COMMENT '是否启用',
    created_at DATETIME COMMENT '创建时间',
    updated_at DATETIME COMMENT '更新时间',
    FOREIGN KEY (parent_id) REFERENCES accounts(id) ON DELETE SET NULL,
    INDEX idx_code (code),
    INDEX idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会计科目表';

-- 3. 项目表（提前创建，因为被其他表引用）
CREATE TABLE IF NOT EXISTS jobs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL COMMENT '项目名称',
    code VARCHAR(100) COMMENT '项目代码',
    description VARCHAR(500) COMMENT '描述',
    is_active BOOLEAN DEFAULT TRUE COMMENT '是否启用',
    created_at DATETIME COMMENT '创建时间',
    updated_at DATETIME COMMENT '更新时间',
    INDEX idx_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='项目表';

-- 4. 分录表
CREATE TABLE IF NOT EXISTS journal_entries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    entry_number VARCHAR(100) NOT NULL UNIQUE COMMENT '凭证号',
    entry_date DATE NOT NULL COMMENT '凭证日期',
    description VARCHAR(500) COMMENT '摘要',
    status VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态: DRAFT, POSTED',
    created_at DATETIME COMMENT '创建时间',
    updated_at DATETIME COMMENT '更新时间',
    INDEX idx_entry_date (entry_date),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='分录表';

-- 5. 分录行表
CREATE TABLE IF NOT EXISTS journal_entry_lines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    journal_entry_id BIGINT NOT NULL COMMENT '分录ID',
    account_id BIGINT NOT NULL COMMENT '科目ID',
    debit_amount DECIMAL(19,2) NOT NULL DEFAULT 0.00 COMMENT '借方金额',
    credit_amount DECIMAL(19,2) NOT NULL DEFAULT 0.00 COMMENT '贷方金额',
    description VARCHAR(500) COMMENT '摘要',
    FOREIGN KEY (journal_entry_id) REFERENCES journal_entries(id) ON DELETE CASCADE,
    FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE RESTRICT,
    INDEX idx_journal_entry (journal_entry_id),
    INDEX idx_account (account_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='分录行表';

-- 6. 供应商表
CREATE TABLE IF NOT EXISTS suppliers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL COMMENT '供应商名称',
    code VARCHAR(100) COMMENT '供应商代码',
    contact VARCHAR(200) COMMENT '联系人',
    phone VARCHAR(50) COMMENT '电话',
    email VARCHAR(100) COMMENT '邮箱',
    address VARCHAR(500) COMMENT '地址',
    account_id BIGINT COMMENT '应付账款科目ID',
    is_active BOOLEAN DEFAULT TRUE COMMENT '是否启用',
    created_at DATETIME COMMENT '创建时间',
    updated_at DATETIME COMMENT '更新时间',
    FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE SET NULL,
    INDEX idx_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='供应商表';

-- 7. 采购订单表
CREATE TABLE IF NOT EXISTS purchase_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(100) NOT NULL UNIQUE COMMENT '订单号',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    order_date DATE NOT NULL COMMENT '订单日期',
    total_amount DECIMAL(19,2) DEFAULT 0.00 COMMENT '总金额',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态: PENDING, RECEIVED, PAID, CANCELLED',
    job_id BIGINT COMMENT '项目ID',
    created_at DATETIME COMMENT '创建时间',
    updated_at DATETIME COMMENT '更新时间',
    FOREIGN KEY (supplier_id) REFERENCES suppliers(id) ON DELETE RESTRICT,
    FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE SET NULL,
    INDEX idx_order_number (order_number),
    INDEX idx_supplier (supplier_id),
    INDEX idx_order_date (order_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='采购订单表';

-- 8. 采购订单项表
CREATE TABLE IF NOT EXISTS purchase_order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    purchase_order_id BIGINT NOT NULL COMMENT '采购订单ID',
    description VARCHAR(500) COMMENT '商品描述',
    quantity DECIMAL(10,2) DEFAULT 1.00 COMMENT '数量',
    unit_price DECIMAL(19,2) DEFAULT 0.00 COMMENT '单价',
    amount DECIMAL(19,2) DEFAULT 0.00 COMMENT '金额',
    account_id BIGINT COMMENT '费用科目ID',
    FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(id) ON DELETE CASCADE,
    FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE SET NULL,
    INDEX idx_purchase_order (purchase_order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='采购订单项表';

-- 9. 客户表
CREATE TABLE IF NOT EXISTS customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL COMMENT '客户名称',
    code VARCHAR(100) COMMENT '客户代码',
    contact VARCHAR(200) COMMENT '联系人',
    phone VARCHAR(50) COMMENT '电话',
    email VARCHAR(100) COMMENT '邮箱',
    address VARCHAR(500) COMMENT '地址',
    account_id BIGINT COMMENT '应收账款科目ID',
    is_active BOOLEAN DEFAULT TRUE COMMENT '是否启用',
    created_at DATETIME COMMENT '创建时间',
    updated_at DATETIME COMMENT '更新时间',
    FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE SET NULL,
    INDEX idx_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='客户表';

-- 10. 销售发票表
CREATE TABLE IF NOT EXISTS sales_invoices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_number VARCHAR(100) NOT NULL UNIQUE COMMENT '发票号',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    invoice_date DATE NOT NULL COMMENT '发票日期',
    total_amount DECIMAL(19,2) DEFAULT 0.00 COMMENT '总金额',
    status VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态: DRAFT, ISSUED, PAID, CANCELLED',
    job_id BIGINT COMMENT '项目ID',
    created_at DATETIME COMMENT '创建时间',
    updated_at DATETIME COMMENT '更新时间',
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT,
    FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE SET NULL,
    INDEX idx_invoice_number (invoice_number),
    INDEX idx_customer (customer_id),
    INDEX idx_invoice_date (invoice_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='销售发票表';

-- 11. 销售发票项表
CREATE TABLE IF NOT EXISTS sales_invoice_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sales_invoice_id BIGINT NOT NULL COMMENT '销售发票ID',
    description VARCHAR(500) COMMENT '商品描述',
    quantity DECIMAL(10,2) DEFAULT 1.00 COMMENT '数量',
    unit_price DECIMAL(19,2) DEFAULT 0.00 COMMENT '单价',
    amount DECIMAL(19,2) DEFAULT 0.00 COMMENT '金额',
    account_id BIGINT COMMENT '收入科目ID',
    FOREIGN KEY (sales_invoice_id) REFERENCES sales_invoices(id) ON DELETE CASCADE,
    FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE SET NULL,
    INDEX idx_sales_invoice (sales_invoice_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='销售发票项表';

-- 12. 员工表
CREATE TABLE IF NOT EXISTS employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL COMMENT '员工姓名',
    code VARCHAR(100) COMMENT '员工编号',
    phone VARCHAR(50) COMMENT '电话',
    email VARCHAR(100) COMMENT '邮箱',
    department VARCHAR(200) COMMENT '部门',
    is_active BOOLEAN DEFAULT TRUE COMMENT '是否启用',
    created_at DATETIME COMMENT '创建时间',
    updated_at DATETIME COMMENT '更新时间',
    INDEX idx_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='员工表';

-- 13. 费用表
CREATE TABLE IF NOT EXISTS expenses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    expense_number VARCHAR(100) NOT NULL UNIQUE COMMENT '费用单号',
    employee_id BIGINT NOT NULL COMMENT '员工ID',
    account_id BIGINT NOT NULL COMMENT '费用科目ID',
    expense_date DATE NOT NULL COMMENT '费用日期',
    amount DECIMAL(19,2) NOT NULL COMMENT '金额',
    description VARCHAR(500) COMMENT '描述',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态: PENDING, APPROVED, PAID, REJECTED',
    created_at DATETIME COMMENT '创建时间',
    updated_at DATETIME COMMENT '更新时间',
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE RESTRICT,
    FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE RESTRICT,
    INDEX idx_expense_number (expense_number),
    INDEX idx_employee (employee_id),
    INDEX idx_expense_date (expense_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='费用表';

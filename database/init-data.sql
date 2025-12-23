-- MyGnuCash 初始测试数据
-- 注意：此文件包含测试数据，生产环境请根据需要修改或删除

-- 设置字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

USE myguncash;

-- 清空表（可选，仅用于重置测试数据）
-- SET FOREIGN_KEY_CHECKS = 0;
-- TRUNCATE TABLE expenses;
-- TRUNCATE TABLE sales_invoice_items;
-- TRUNCATE TABLE sales_invoices;
-- TRUNCATE TABLE purchase_order_items;
-- TRUNCATE TABLE purchase_orders;
-- TRUNCATE TABLE journal_entry_lines;
-- TRUNCATE TABLE journal_entries;
-- TRUNCATE TABLE jobs;
-- TRUNCATE TABLE employees;
-- TRUNCATE TABLE customers;
-- TRUNCATE TABLE suppliers;
-- TRUNCATE TABLE accounts;
-- TRUNCATE TABLE companies;
-- SET FOREIGN_KEY_CHECKS = 1;

-- 1. 插入企业数据
INSERT INTO companies (name, scale, registered_capital, created_at, updated_at) VALUES
('测试企业有限公司', '中型企业', 1000000.00, NOW(), NOW());

-- 2. 插入会计科目数据
INSERT INTO accounts (code, name, type, parent_id, is_active, created_at, updated_at) VALUES
-- 资产类
('1001', '库存现金', 'ASSET', NULL, TRUE, NOW(), NOW()),
('1002', '银行存款', 'ASSET', NULL, TRUE, NOW(), NOW()),
('1122', '应收账款', 'ASSET', NULL, TRUE, NOW(), NOW()),
('1405', '库存商品', 'ASSET', NULL, TRUE, NOW(), NOW()),
-- 负债类
('2202', '应付账款', 'LIABILITY', NULL, TRUE, NOW(), NOW()),
('2221', '应交税费', 'LIABILITY', NULL, TRUE, NOW(), NOW()),
-- 所有者权益类
('4001', '实收资本', 'EQUITY', NULL, TRUE, NOW(), NOW()),
('4103', '未分配利润', 'EQUITY', NULL, TRUE, NOW(), NOW()),
-- 收入类
('6001', '主营业务收入', 'REVENUE', NULL, TRUE, NOW(), NOW()),
('6051', '其他业务收入', 'REVENUE', NULL, TRUE, NOW(), NOW()),
-- 费用类
('6401', '主营业务成本', 'EXPENSE', NULL, TRUE, NOW(), NOW()),
('6601', '管理费用', 'EXPENSE', NULL, TRUE, NOW(), NOW()),
('6602', '职工薪酬', 'EXPENSE', NULL, TRUE, NOW(), NOW()),
('6603', '差旅费', 'EXPENSE', NULL, TRUE, NOW(), NOW());

-- 3. 插入供应商数据
INSERT INTO suppliers (name, code, contact, phone, email, address, account_id, is_active, created_at, updated_at) VALUES
('北京供应商A', 'SUP001', '张经理', '010-12345678', 'supplierA@example.com', '北京市朝阳区', 
 (SELECT id FROM accounts WHERE code = '2202'), TRUE, NOW(), NOW()),
('上海供应商B', 'SUP002', '李经理', '021-87654321', 'supplierB@example.com', '上海市浦东新区', 
 (SELECT id FROM accounts WHERE code = '2202'), TRUE, NOW(), NOW());

-- 4. 插入客户数据
INSERT INTO customers (name, code, contact, phone, email, address, account_id, is_active, created_at, updated_at) VALUES
('深圳客户A', 'CUS001', '王经理', '0755-11111111', 'customerA@example.com', '深圳市南山区', 
 (SELECT id FROM accounts WHERE code = '1122'), TRUE, NOW(), NOW()),
('广州客户B', 'CUS002', '赵经理', '020-22222222', 'customerB@example.com', '广州市天河区', 
 (SELECT id FROM accounts WHERE code = '1122'), TRUE, NOW(), NOW());

-- 5. 插入员工数据
INSERT INTO employees (name, code, phone, email, department, is_active, created_at, updated_at) VALUES
('张三', 'EMP001', '13800138001', 'zhangsan@example.com', '销售部', TRUE, NOW(), NOW()),
('李四', 'EMP002', '13800138002', 'lisi@example.com', '财务部', TRUE, NOW(), NOW()),
('王五', 'EMP003', '13800138003', 'wangwu@example.com', '行政部', TRUE, NOW(), NOW());

-- 6. 插入项目数据
INSERT INTO jobs (name, code, description, is_active, created_at, updated_at) VALUES
('项目A', 'JOB001', '重要客户项目', TRUE, NOW(), NOW()),
('项目B', 'JOB002', '新产品开发项目', TRUE, NOW(), NOW());

-- 7. 插入分录数据
INSERT INTO journal_entries (entry_number, entry_date, description, status, created_at, updated_at) VALUES
('JE001', DATE_SUB(CURDATE(), INTERVAL 10 DAY), '收到客户货款', 'POSTED', NOW(), NOW()),
('JE002', DATE_SUB(CURDATE(), INTERVAL 5 DAY), '支付供应商货款', 'POSTED', NOW(), NOW());

-- 插入分录行数据
INSERT INTO journal_entry_lines (journal_entry_id, account_id, debit_amount, credit_amount, description) VALUES
-- JE001的分录行
((SELECT id FROM journal_entries WHERE entry_number = 'JE001'), 
 (SELECT id FROM accounts WHERE code = '1002'), 50000.00, 0.00, '银行存款增加'),
((SELECT id FROM journal_entries WHERE entry_number = 'JE001'), 
 (SELECT id FROM accounts WHERE code = '1122'), 0.00, 50000.00, '应收账款减少'),
-- JE002的分录行
((SELECT id FROM journal_entries WHERE entry_number = 'JE002'), 
 (SELECT id FROM accounts WHERE code = '2202'), 30000.00, 0.00, '应付账款减少'),
((SELECT id FROM journal_entries WHERE entry_number = 'JE002'), 
 (SELECT id FROM accounts WHERE code = '1002'), 0.00, 30000.00, '银行存款减少');

-- 8. 插入采购订单数据
INSERT INTO purchase_orders (order_number, supplier_id, order_date, total_amount, status, job_id, created_at, updated_at) VALUES
('PO001', (SELECT id FROM suppliers WHERE code = 'SUP001'), DATE_SUB(CURDATE(), INTERVAL 7 DAY), 9000.00, 'RECEIVED', 
 (SELECT id FROM jobs WHERE code = 'JOB001'), NOW(), NOW()),
('PO002', (SELECT id FROM suppliers WHERE code = 'SUP002'), DATE_SUB(CURDATE(), INTERVAL 3 DAY), 600.00, 'PENDING', NULL, NOW(), NOW());

-- 插入采购订单项数据
INSERT INTO purchase_order_items (purchase_order_id, description, quantity, unit_price, amount, account_id) VALUES
((SELECT id FROM purchase_orders WHERE order_number = 'PO001'), '商品A', 100.00, 50.00, 5000.00, 
 (SELECT id FROM accounts WHERE code = '1405')),
((SELECT id FROM purchase_orders WHERE order_number = 'PO001'), '商品B', 50.00, 80.00, 4000.00, 
 (SELECT id FROM accounts WHERE code = '1405')),
((SELECT id FROM purchase_orders WHERE order_number = 'PO002'), '办公用品', 20.00, 30.00, 600.00, 
 (SELECT id FROM accounts WHERE code = '6601'));

-- 9. 插入销售发票数据
INSERT INTO sales_invoices (invoice_number, customer_id, invoice_date, total_amount, status, job_id, created_at, updated_at) VALUES
('INV001', (SELECT id FROM customers WHERE code = 'CUS001'), DATE_SUB(CURDATE(), INTERVAL 8 DAY), 7000.00, 'ISSUED', 
 (SELECT id FROM jobs WHERE code = 'JOB001'), NOW(), NOW()),
('INV002', (SELECT id FROM customers WHERE code = 'CUS002'), DATE_SUB(CURDATE(), INTERVAL 2 DAY), 5000.00, 'DRAFT', 
 (SELECT id FROM jobs WHERE code = 'JOB002'), NOW(), NOW());

-- 插入销售发票项数据
INSERT INTO sales_invoice_items (sales_invoice_id, description, quantity, unit_price, amount, account_id) VALUES
((SELECT id FROM sales_invoices WHERE invoice_number = 'INV001'), '商品A', 50.00, 80.00, 4000.00, 
 (SELECT id FROM accounts WHERE code = '6001')),
((SELECT id FROM sales_invoices WHERE invoice_number = 'INV001'), '商品B', 30.00, 100.00, 3000.00, 
 (SELECT id FROM accounts WHERE code = '6001')),
((SELECT id FROM sales_invoices WHERE invoice_number = 'INV002'), '咨询服务', 1.00, 5000.00, 5000.00, 
 (SELECT id FROM accounts WHERE code = '6051'));

-- 10. 插入费用数据
INSERT INTO expenses (expense_number, employee_id, account_id, expense_date, amount, description, status, created_at, updated_at) VALUES
('EXP001', (SELECT id FROM employees WHERE code = 'EMP001'), 
 (SELECT id FROM accounts WHERE code = '6603'), DATE_SUB(CURDATE(), INTERVAL 6 DAY), 1500.00, '出差差旅费', 'APPROVED', NOW(), NOW()),
('EXP002', (SELECT id FROM employees WHERE code = 'EMP002'), 
 (SELECT id FROM accounts WHERE code = '6601'), DATE_SUB(CURDATE(), INTERVAL 4 DAY), 800.00, '办公用品采购', 'PENDING', NOW(), NOW()),
('EXP003', (SELECT id FROM employees WHERE code = 'EMP003'), 
 (SELECT id FROM accounts WHERE code = '6602'), DATE_SUB(CURDATE(), INTERVAL 1 DAY), 5000.00, '员工工资', 'PAID', NOW(), NOW());


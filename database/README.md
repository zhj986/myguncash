# 数据库初始化说明

## 文件说明

- `init.sql` - 数据库表结构创建脚本
- `init-data.sql` - 初始测试数据脚本（可选）

## 使用方法

### 1. 仅创建表结构（生产环境推荐）

```bash
mysql -u root -p < init.sql
```

### 2. 创建表结构并插入测试数据（开发/测试环境）

```bash
mysql -u root -p < init.sql
mysql -u root -p < init-data.sql
```

### 3. 使用 MySQL 客户端

```sql
-- 连接到 MySQL
mysql -u root -p

-- 执行脚本
source /path/to/init.sql;
source /path/to/init-data.sql;
```

## 数据库配置

在生产环境的 `application.yml` 中配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/myguncash?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: your_username
    password: your_password
    driver-class-name: com.mysql.cj.jdbc.Driver
  
  jpa:
    hibernate:
      ddl-auto: validate  # 生产环境使用 validate，不自动创建表
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQL8Dialect
```

## 注意事项

1. **生产环境**：建议只执行 `init.sql`，不要执行 `init-data.sql`（包含测试数据）
2. **字符集**：数据库使用 `utf8mb4` 字符集，支持完整的 UTF-8 字符（包括 emoji）
3. **时区**：建议在连接字符串中设置 `serverTimezone=Asia/Shanghai`
4. **备份**：在生产环境部署前，请先备份现有数据
5. **权限**：确保数据库用户有创建数据库和表的权限

## 表结构说明

- `companies` - 企业信息
- `accounts` - 会计科目
- `journal_entries` - 分录
- `journal_entry_lines` - 分录行
- `suppliers` - 供应商
- `purchase_orders` - 采购订单
- `purchase_order_items` - 采购订单项
- `customers` - 客户
- `sales_invoices` - 销售发票
- `sales_invoice_items` - 销售发票项
- `employees` - 员工
- `expenses` - 费用
- `jobs` - 项目

## 重置数据库（开发环境）

如果需要重置数据库并重新初始化：

```sql
DROP DATABASE IF EXISTS myguncash;
-- 然后重新执行 init.sql 和 init-data.sql
```


# 部署指南

## 服务器部署步骤

### 1. 数据库准备

#### 1.1 安装 MySQL

```bash
# Ubuntu/Debian
sudo apt update
sudo apt install mysql-server

# CentOS/RHEL
sudo yum install mysql-server
```

#### 1.2 创建数据库和用户

```bash
# 登录 MySQL
sudo mysql -u root -p

# 创建数据库
CREATE DATABASE myguncash DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 创建用户（可选，建议使用独立用户）
CREATE USER 'myguncash'@'localhost' IDENTIFIED BY 'your_secure_password';
GRANT ALL PRIVILEGES ON myguncash.* TO 'myguncash'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

#### 1.3 初始化数据库

```bash
# 执行表结构脚本
mysql -u root -p myguncash < init.sql

# 如果需要测试数据（仅开发/测试环境）
mysql -u root -p myguncash < init-data.sql
```

### 2. 后端部署

#### 2.1 编译打包

```bash
cd backend
mvn clean package -DskipTests
```

打包后的文件位于：`backend/target/myguncash-backend-1.0.0.jar`

#### 2.2 配置环境变量

创建 `.env` 文件或设置系统环境变量：

```bash
export DB_USERNAME=myguncash
export DB_PASSWORD=your_secure_password
export SPRING_PROFILES_ACTIVE=prod
```

#### 2.3 运行应用

```bash
# 使用生产环境配置
java -jar -Dspring.profiles.active=prod myguncash-backend-1.0.0.jar

# 或使用 systemd 服务（推荐）
```

#### 2.4 创建 systemd 服务（可选）

创建 `/etc/systemd/system/myguncash.service`：

```ini
[Unit]
Description=MyGnuCash Backend Service
After=network.target mysql.service

[Service]
Type=simple
User=your_user
WorkingDirectory=/path/to/myguncash/backend
ExecStart=/usr/bin/java -jar -Dspring.profiles.active=prod /path/to/myguncash/backend/target/myguncash-backend-1.0.0.jar
Restart=always
RestartSec=10
StandardOutput=journal
StandardError=journal

Environment="DB_USERNAME=myguncash"
Environment="DB_PASSWORD=your_secure_password"
Environment="SPRING_PROFILES_ACTIVE=prod"

[Install]
WantedBy=multi-user.target
```

启动服务：

```bash
sudo systemctl daemon-reload
sudo systemctl enable myguncash
sudo systemctl start myguncash
sudo systemctl status myguncash
```

### 3. 前端部署

#### 3.1 构建前端

```bash
cd frontend
npm install
npm run build
```

构建后的文件位于：`frontend/dist/`

#### 3.2 部署到 Nginx

安装 Nginx：

```bash
sudo apt install nginx
```

配置 Nginx（`/etc/nginx/sites-available/myguncash`）：

```nginx
server {
    listen 80;
    server_name your_domain.com;

    root /path/to/myguncash/frontend/dist;
    index index.html;

    # 前端路由
    location / {
        try_files $uri $uri/ /index.html;
    }

    # API 代理
    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # 静态资源缓存
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg)$ {
        expires 1y;
        add_header Cache-Control "public, immutable";
    }
}
```

启用配置：

```bash
sudo ln -s /etc/nginx/sites-available/myguncash /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl reload nginx
```

#### 3.3 配置 HTTPS（推荐）

使用 Let's Encrypt：

```bash
sudo apt install certbot python3-certbot-nginx
sudo certbot --nginx -d your_domain.com
```

### 4. 防火墙配置

```bash
# 开放 HTTP 和 HTTPS 端口
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp

# 如果直接访问后端（不推荐）
sudo ufw allow 8080/tcp
```

### 5. 监控和日志

#### 5.1 查看应用日志

```bash
# systemd 服务日志
sudo journalctl -u myguncash -f

# 应用日志文件
tail -f /path/to/myguncash/backend/logs/myguncash.log
```

#### 5.2 数据库备份

创建备份脚本 `backup.sh`：

```bash
#!/bin/bash
BACKUP_DIR="/path/to/backups"
DATE=$(date +%Y%m%d_%H%M%S)
mysqldump -u myguncash -p your_secure_password myguncash > $BACKUP_DIR/myguncash_$DATE.sql
```

设置定时任务（每天凌晨2点备份）：

```bash
crontab -e
# 添加：
0 2 * * * /path/to/backup.sh
```

## 环境变量说明

| 变量名 | 说明 | 默认值 |
|--------|------|--------|
| DB_USERNAME | 数据库用户名 | root |
| DB_PASSWORD | 数据库密码 | - |
| SPRING_PROFILES_ACTIVE | Spring 环境配置 | prod |

## 故障排查

### 数据库连接失败

1. 检查 MySQL 服务是否运行：`sudo systemctl status mysql`
2. 检查用户权限：`SHOW GRANTS FOR 'myguncash'@'localhost';`
3. 检查防火墙设置

### 应用无法启动

1. 检查端口是否被占用：`netstat -tulpn | grep 8080`
2. 查看日志：`sudo journalctl -u myguncash -n 50`
3. 检查 Java 版本：`java -version`（需要 Java 17+）

### 前端无法访问 API

1. 检查 Nginx 配置是否正确
2. 检查后端服务是否运行
3. 查看浏览器控制台错误信息

## 性能优化建议

1. **数据库索引**：已为常用查询字段创建索引
2. **连接池**：已配置 HikariCP 连接池
3. **JPA 批处理**：已启用批量插入和更新
4. **前端缓存**：静态资源已配置缓存策略

## 安全建议

1. 使用强密码
2. 定期更新系统和依赖
3. 启用 HTTPS
4. 限制数据库访问权限
5. 定期备份数据
6. 监控异常访问


# Nginx 配置说明

## 文件说明

- `myguncash.conf` - 生产环境配置（包含 HTTPS）
- `myguncash-http-only.conf` - 开发/内网环境配置（仅 HTTP）

## 使用方法

### 1. 安装 Nginx

```bash
# Ubuntu/Debian
sudo apt update
sudo apt install nginx

# CentOS/RHEL
sudo yum install nginx
```

### 2. 配置 Nginx

#### 生产环境（HTTPS）

```bash
# 1. 复制配置文件
sudo cp nginx/myguncash.conf /etc/nginx/sites-available/myguncash

# 2. 编辑配置文件，修改以下内容：
#    - server_name: 改为你的域名
#    - root: 改为前端构建文件的路径
#    - ssl_certificate 和 ssl_certificate_key: SSL 证书路径

# 3. 创建软链接
sudo ln -s /etc/nginx/sites-available/myguncash /etc/nginx/sites-enabled/

# 4. 测试配置
sudo nginx -t

# 5. 重载 Nginx
sudo systemctl reload nginx
```

#### 开发/内网环境（HTTP）

```bash
# 1. 复制配置文件
sudo cp nginx/myguncash-http-only.conf /etc/nginx/sites-available/myguncash

# 2. 编辑配置文件，修改以下内容：
#    - server_name: 改为你的域名或 localhost
#    - root: 改为前端构建文件的路径

# 3. 创建软链接
sudo ln -s /etc/nginx/sites-available/myguncash /etc/nginx/sites-enabled/

# 4. 测试配置
sudo nginx -t

# 5. 重载 Nginx
sudo systemctl reload nginx
```

### 3. 配置 SSL 证书（生产环境）

使用 Let's Encrypt 免费 SSL 证书：

```bash
# 安装 Certbot
sudo apt install certbot python3-certbot-nginx

# 自动配置 SSL（需要域名已解析到服务器）
sudo certbot --nginx -d your_domain.com -d www.your_domain.com

# 证书会自动续期（Certbot 会创建定时任务）
```

### 4. 前端构建

```bash
cd frontend
npm install
npm run build
```

构建后的文件在 `frontend/dist/` 目录。

### 5. 配置路径说明

需要修改的配置项：

| 配置项 | 说明 | 示例 |
|--------|------|------|
| `server_name` | 域名 | `your_domain.com` |
| `root` | 前端文件路径 | `/var/www/myguncash/frontend/dist` |
| `proxy_pass` | 后端地址 | `http://127.0.0.1:8080` |
| `ssl_certificate` | SSL 证书路径 | `/etc/letsencrypt/live/your_domain.com/fullchain.pem` |
| `ssl_certificate_key` | SSL 私钥路径 | `/etc/letsencrypt/live/your_domain.com/privkey.pem` |

## 功能特性

### 1. 前端路由支持
- 支持 Vue Router 的 History 模式
- 所有路由请求都会返回 `index.html`

### 2. API 代理
- `/api` 路径的请求代理到后端 Spring Boot 应用
- 支持 WebSocket（如果需要）
- 配置了适当的超时和缓冲设置

### 3. 静态资源缓存
- JS、CSS、图片等静态资源缓存 1 年
- HTML 文件不缓存，确保更新及时

### 4. Gzip 压缩
- 启用 Gzip 压缩，减少传输大小
- 提高页面加载速度

### 5. 安全设置
- 安全头设置（X-Frame-Options, X-Content-Type-Options 等）
- 禁止访问隐藏文件
- HTTPS 配置（生产环境）

## 常见问题

### 1. 502 Bad Gateway

**原因**：后端服务未启动或端口不正确

**解决**：
```bash
# 检查后端服务是否运行
sudo systemctl status myguncash

# 检查端口是否被占用
netstat -tulpn | grep 8080
```

### 2. 404 Not Found（前端路由）

**原因**：Nginx 未正确配置前端路由

**解决**：确保 `location /` 中有 `try_files $uri $uri/ /index.html;`

### 3. CORS 错误

**原因**：跨域请求被阻止

**解决**：
- 检查后端 CORS 配置
- HTTP-only 配置中已包含 CORS 头设置

### 4. SSL 证书错误

**原因**：SSL 证书路径不正确或证书过期

**解决**：
```bash
# 检查证书
sudo certbot certificates

# 更新证书
sudo certbot renew
```

## 日志位置

- 访问日志：`/var/log/nginx/myguncash_access.log`
- 错误日志：`/var/log/nginx/myguncash_error.log`

查看日志：
```bash
# 实时查看访问日志
sudo tail -f /var/log/nginx/myguncash_access.log

# 实时查看错误日志
sudo tail -f /var/log/nginx/myguncash_error.log
```

## 性能优化建议

1. **启用 HTTP/2**：已在 HTTPS 配置中启用
2. **启用 Gzip**：已配置
3. **静态资源 CDN**：生产环境建议使用 CDN
4. **启用缓存**：静态资源已配置长期缓存
5. **连接池**：后端已配置 HikariCP 连接池

## 防火墙配置

```bash
# 开放 HTTP 和 HTTPS 端口
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp

# 检查防火墙状态
sudo ufw status
```


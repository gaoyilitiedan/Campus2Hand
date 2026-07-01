# Campus2Hand 生产环境部署指南

## 一、服务器要求

| 组件 | 最低版本 | 推荐 |
|------|----------|------|
| 操作系统 | Linux (CentOS 7+ / Ubuntu 20.04+) | Ubuntu 22.04 LTS |
| JDK | 17 | OpenJDK 17 |
| MySQL | 8.0 | MySQL 8.0+ |
| Redis | 6.0 | Redis 7.0+ |
| Nginx | 1.18 | Nginx 1.24+ |
| Node.js | 18 | Node.js 20 LTS |

## 二、部署架构

```
用户浏览器
    │
    ▼
 Nginx (:80/:443)
    │
    ├── /api/* ──────────► Spring Boot (:8080)
    │                              │
    │                         ┌────┴────┐
    │                         │  MySQL  │
    │                         │  Redis  │
    │                         └─────────┘
    │
    └── /* (静态文件) ──────► dist/ (Vue SPA)
```

---

## 三、环境准备

### 3.1 安装基础软件

```bash
# Ubuntu
sudo apt update
sudo apt install -y openjdk-17-jdk mysql-server redis-server nginx

# 安装 Node.js 20 (用于前端构建)
curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash -
sudo apt install -y nodejs
```

### 3.2 配置 MySQL

```sql
-- 登录 MySQL
mysql -u root -p

-- 创建数据库
CREATE DATABASE campus2hand DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 创建用户（替换密码）
CREATE USER 'campus2hand'@'localhost' IDENTIFIED BY '你的数据库密码';
GRANT ALL PRIVILEGES ON campus2hand.* TO 'campus2hand'@'localhost';
FLUSH PRIVILEGES;
```

> **注意**：Flyway 会在应用首次启动时自动创建所有表和种子数据，无需手动导入 SQL。

### 3.3 配置 Redis

```bash
# 设置 Redis 密码（可选但推荐）
sudo sed -i 's/# requirepass foobared/requirepass 你的Redis密码/' /etc/redis/redis.conf
sudo systemctl restart redis
```

如果设置了 Redis 密码，需要在环境变量中添加 `REDIS_PASSWORD`。

---

## 四、构建项目

### 4.1 克隆代码

```bash
git clone <你的仓库地址> /opt/campus2hand
cd /opt/campus2hand
git checkout v2-bid-admin   # 或 main
```

### 4.2 构建后端

```bash
cd /opt/campus2hand/backend
mvn clean package -DskipTests

# 构建产物在：campus2hand-server/target/campus2hand-server-app-1.0.0-SNAPSHOT.jar
```

### 4.3 构建前端

```bash
cd /opt/campus2hand/frontend
npm install
npm run build

# 构建产物在：dist/
```

---

## 五、配置环境变量

创建生产环境变量文件 `/opt/campus2hand/.env.production`：

```bash
# ─── 数据库 ───
DB_HOST=localhost
DB_PORT=3306
DB_NAME=campus2hand
DB_USERNAME=campus2hand
DB_PASSWORD=你的数据库密码

# ─── Redis ───
REDIS_HOST=localhost
REDIS_PORT=6379
# REDIS_PASSWORD=你的Redis密码  (如果设置了密码)

# ─── JWT 密钥 (务必修改为随机长字符串!!!) ───
# 生成方式: openssl rand -base64 64
JWT_ACCESS_SECRET=改成你的随机密钥-至少256位长度
JWT_REFRESH_SECRET=改成你的随机密钥-至少256位长度
JWT_ACCESS_EXPIRATION=7200000
JWT_REFRESH_EXPIRATION=604800000

# ─── 邮箱 (注册/验证码发送) ───
MAIL_HOST=smtp.qq.com
MAIL_PORT=587
MAIL_USERNAME=你的QQ邮箱@qq.com
MAIL_PASSWORD=你的SMTP授权码
MAIL_NICKNAME=Campus2Hand

# ─── 应用 ───
SERVER_PORT=8080
SPRING_PROFILES_ACTIVE=prod
APP_BASE_URL=https://你的域名.com
```

> ⚠️ **重要**：`JWT_ACCESS_SECRET` 和 `JWT_REFRESH_SECRET` 必须替换为强随机密钥！
> ```bash
> openssl rand -base64 64  # 生成随机密钥
> ```

---

## 六、部署

### 6.1 部署后端

```bash
# 创建应用目录
sudo mkdir -p /app/campus2hand/logs

# 复制 JAR 包
sudo cp /opt/campus2hand/backend/campus2hand-server/target/campus2hand-server-app-1.0.0-SNAPSHOT.jar /app/campus2hand/

# 创建 systemd 服务
sudo tee /etc/systemd/system/campus2hand.service << 'EOF'
[Unit]
Description=Campus2Hand Backend
After=network.target mysql.service redis.service

[Service]
Type=simple
User=www-data
WorkingDirectory=/app/campus2hand
EnvironmentFile=/opt/campus2hand/.env.production
ExecStart=/usr/bin/java -jar -Xms512m -Xmx1024m /app/campus2hand/campus2hand-server-app-1.0.0-SNAPSHOT.jar
Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
EOF

# 启动服务
sudo systemctl daemon-reload
sudo systemctl enable campus2hand
sudo systemctl start campus2hand
```

### 6.2 部署前端

```bash
# 复制静态文件到 Nginx 目录
sudo cp -r /opt/campus2hand/frontend/dist/* /var/www/html/

# 或者使用自定义目录
sudo mkdir -p /var/www/campus2hand
sudo cp -r /opt/campus2hand/frontend/dist/* /var/www/campus2hand/
sudo chown -R www-data:www-data /var/www/campus2hand
```

### 6.3 配置 Nginx

```bash
sudo tee /etc/nginx/sites-available/campus2hand << 'EOF'
server {
    listen 80;
    server_name 你的域名.com;

    # 前端静态文件
    root /var/www/campus2hand;
    index index.html;

    # gzip 压缩
    gzip on;
    gzip_types text/css application/javascript application/json image/svg+xml;
    gzip_min_length 256;

    # API 代理到后端
    location /api/ {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_read_timeout 30s;
    }

    # WebSocket (聊天功能)
    location /ws/ {
        proxy_pass http://localhost:8080;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }

    # SPA 路由回退 — 所有非 API 请求返回 index.html
    location / {
        try_files $uri $uri/ /index.html;
    }

    # 静态资源缓存
    location /assets/ {
        expires 30d;
        add_header Cache-Control "public, immutable";
    }
}
EOF

# 启用站点
sudo ln -sf /etc/nginx/sites-available/campus2hand /etc/nginx/sites-enabled/
sudo rm -f /etc/nginx/sites-enabled/default

# 测试并重载
sudo nginx -t
sudo systemctl reload nginx
```

### 6.4 配置 HTTPS (推荐)

```bash
# 使用 Certbot 自动获取 SSL 证书
sudo apt install -y certbot python3-certbot-nginx
sudo certbot --nginx -d 你的域名.com

# 证书会自动续期，手动测试：
sudo certbot renew --dry-run
```

---

## 七、防火墙配置

```bash
# 开放端口
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
sudo ufw enable

# 内网端口不要对外开放！
# 8080 (Spring Boot) 和 3306 (MySQL) 只需本地访问
```

---

## 八、验证部署

### 8.1 后端健康检查

```bash
# 检查服务状态
sudo systemctl status campus2hand

# 查看日志
sudo journalctl -u campus2hand -f

# API 测试
curl http://localhost:8080/api/v1/products/search?page=1&size=5

# 应该返回 JSON 格式的商品列表（包含种子数据）
```

### 8.2 前端验证

浏览器访问 `https://你的域名.com`，确认：
- [ ] 页面正常加载，能看到商品市场
- [ ] 可用演示账号登录：`2024010101` / `Pass1234`
- [ ] 管理员登录：`admin001` / `Pass1234`
- [ ] 注册新用户可收到验证邮件
- [ ] 商品详情页可以出价

---

## 九、演示账号

| 角色 | 账号 | 密码 |
|------|------|------|
| 管理员 | `admin001` | `Pass1234` |
| 普通用户 | `2024010101` | `Pass1234` |
| 普通用户 | `2024010102` | `Pass1234` |

---

## 十、常用运维命令

```bash
# 查看后端日志
sudo journalctl -u campus2hand -f -n 100

# 重启后端
sudo systemctl restart campus2hand

# 查看应用日志
tail -f /app/campus2hand/logs/campus2hand.log

# 重载 Nginx
sudo systemctl reload nginx

# 数据库备份
mysqldump -u campus2hand -p campus2hand > backup_$(date +%Y%m%d).sql

# 更新部署 (后端)
cd /opt/campus2hand && git pull
cd backend && mvn clean package -DskipTests
sudo systemctl restart campus2hand

# 更新部署 (前端)
cd /opt/campus2hand/frontend && git pull
npm install && npm run build
sudo cp -r dist/* /var/www/campus2hand/
```

---

## 十一、重要安全提醒

1. **JWT 密钥**：生产环境务必使用 `openssl rand -base64 64` 生成强随机密钥
2. **数据库密码**：不要使用默认密码，修改 `application.yml` 或环境变量中的 `DB_PASSWORD`
3. **邮箱 SMTP 密码**：QQ 邮箱使用**授权码**而非登录密码，在 QQ 邮箱设置中生成
4. **Redis 密码**：如果 Redis 对外开放，务必设置密码
5. **Spring Boot Actuator**：生产环境未启用，如需监控需额外配置安全访问
6. **`.env.production` 文件**：不要提交到 Git！已存在于 `.gitignore`
7. **Swagger UI**：生产环境默认关闭（`application-prod.yml` 中已禁用）

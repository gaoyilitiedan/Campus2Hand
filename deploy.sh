#!/bin/bash
# ==============================================
# Campus2Hand GitHub 一键部署脚本
# 本地 push → 服务器 pull → Docker 构建重启
# ==============================================
set -e

SERVER="root@47.94.92.124"
REPO_URL="https://github.com/gaoyilitiedan/Campus2Hand.git"
BRANCH="v2-bid-admin"
APP_DIR="/opt/campus2hand"

echo "📦 [1/4] 推送本地代码到 GitHub..."
git add -A
git commit -m "deploy: $(date '+%Y-%m-%d %H:%M')" || echo "   (无新变更，跳过 commit)"
git push origin "$BRANCH"
echo "   ✅ 已推送"

echo ""
echo "📥 [2/4] 服务器拉取代码..."
ssh "$SERVER" << REMOTE
set -e

if [ ! -d "$APP_DIR/.git" ]; then
    echo "   首次部署 — 克隆仓库..."
    # 备份旧 .env 和数据库
    if [ -f "$APP_DIR/.env" ]; then
        cp "$APP_DIR/.env" /tmp/c2h-env-backup
        echo "   ✅ 已备份旧 .env"
    fi
    rm -rf "$APP_DIR"
    git clone -b "$BRANCH" "$REPO_URL" "$APP_DIR"
    # 恢复 .env
    if [ -f /tmp/c2h-env-backup ]; then
        cp /tmp/c2h-env-backup "$APP_DIR/.env"
        rm /tmp/c2h-env-backup
        echo "   ✅ 已恢复 .env"
    else
        cp "$APP_DIR/.env.example" "$APP_DIR/.env"
        echo "   ⚠️  请编辑 $APP_DIR/.env 填入真实密码！"
    fi
else
    echo "   更新已有仓库..."
    cd "$APP_DIR"
    git checkout "$BRANCH"
    git pull origin "$BRANCH"
    echo "   ✅ 代码已更新"
fi
REMOTE

echo ""
echo "🔨 [3/4] 构建 Docker 镜像 (2-5 分钟)..."
ssh "$SERVER" "cd $APP_DIR && docker compose build backend frontend"

echo ""
echo "🚀 [4/4] 重启服务..."
ssh "$SERVER" << REMOTE
cd "$APP_DIR"
docker compose down backend frontend
docker compose up -d
echo "   等待 15 秒..."
sleep 15
echo ""
echo "======== 容器状态 ========"
docker compose ps
echo ""
echo "======== 后端日志 ========"
docker compose logs --tail 30 backend
REMOTE

echo ""
echo "==================================="
echo "✅ 部署完成!"
echo "🌐 访问: http://47.94.92.124"
echo "👤 演示账号: 2024010101 / Pass1234"
echo "🛡️ 管理员:   admin001  / Pass1234"
echo "==================================="

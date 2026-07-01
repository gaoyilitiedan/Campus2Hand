#!/bin/bash
set -e
cd /opt/campus2hand

# Save old DB password from backup
OLD_DB=$(grep '^DB_PASSWORD=' .env.v1.bak | cut -d= -f2)
echo "[1/5] Old DB password: ${OLD_DB:0:4}***"

# Copy new code
echo "[2/5] Copying new code..."
cp -r /tmp/c2h-new/backend/* ./backend/
cp -r /tmp/c2h-new/frontend/* ./frontend/

# Apply old password to new env
sed -i "s/^DB_PASSWORD=.*/DB_PASSWORD=$OLD_DB/" .env
echo "Password merged"

# Cleanup temp files
rm -rf /tmp/c2h-new /tmp/c2h-v2.tar.gz

# Build Docker images
echo "[3/5] Building Docker images (this may take 2-5 minutes)..."
docker compose build backend frontend

# Restart services
echo "[4/5] Restarting services..."
docker compose down backend frontend
docker compose up -d

# Wait and show status
echo "[5/5] Waiting for startup (15s)..."
sleep 15
echo ""
echo "=== Container Status ==="
docker compose ps
echo ""
echo "=== Backend Logs ==="
docker compose logs --tail 30 backend
echo ""
echo "========================================="
echo "DEPLOY COMPLETE!"
echo "Visit: http://47.94.92.124"
echo "Demo: 2024010101 / Pass1234"
echo "Admin: admin001 / Pass1234"
echo "========================================="

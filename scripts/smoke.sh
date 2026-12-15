#!/bin/bash
# scripts/smoke.sh - 快速验证所有服务健康
BASE_URL="\"
SERVICES=("gateway/auth/user/upload/catalog/ranking/video/payment/search/community/content/ops" | tr '/' ' ')
for svc in \; do
  echo "Testing \..."
  curl -s -o /dev/null -w "%{http_code}" "\/api/\/health"
  echo ""
done

#!/bin/bash

# 测试场景脚本
echo "开始执行系统测试..."

# 1. 测试服务是否正常启动
echo "1. 检查服务状态..."
docker compose ps

# 2. 测试创建用户
echo "2. 测试创建用户..."
USER_RESPONSE=$(curl -s -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -H "X-User-ID: 12345" \
  -d '{"username":"testuser","email":"test@example.com","fullName":"Test User"}')
echo "用户创建响应: $USER_RESPONSE"

# 3. 测试获取用户
echo "3. 测试获取用户..."
GET_USER_RESPONSE=$(curl -s http://localhost:8080/api/users/1)
echo "获取用户响应: $GET_USER_RESPONSE"

# 4. 测试创建订单
echo "4. 测试创建订单..."
ORDER_RESPONSE=$(curl -s -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "X-User-ID: 12345" \
  -d '{"userId":1,"productName":"Test Product","quantity":2,"price":99.99,"totalAmount":199.98}')
echo "订单创建响应: $ORDER_RESPONSE"

# 5. 测试处理支付
echo "5. 测试处理支付..."
PAYMENT_RESPONSE=$(curl -s -X POST http://localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -H "X-User-ID: 12345" \
  -d '{"orderId":1,"amount":199.98,"paymentMethod":"CREDIT_CARD","status":"PENDING"}')
echo "支付处理响应: $PAYMENT_RESPONSE"

# 6. 验证日志收集
echo "6. 验证日志收集..."
sleep 10  # 等待日志处理
LOG_CHECK=$(curl -s http://localhost:9200/_cat/indices | grep microservices-logs)
if [ ! -z "$LOG_CHECK" ]; then
  echo "日志收集验证成功"
else
  echo "日志收集验证失败"
fi

echo "系统测试完成。"
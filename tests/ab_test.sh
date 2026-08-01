# 场景1: 用户服务创建接口
ab -n 1000 -c 10 -p ./user_data.json -T "application/json" \
   -H "X-User-ID: 12345" \
   http://localhost:8080/api/users

# 场景2: 订单服务创建接口
ab -n 500 -c 50 -p ./order_data.json -T "application/json" \
   -H "X-User-ID: 12345" \
   http://localhost:8080/api/orders

# 场景3: 支付服务处理接口（高并发）
ab -n 10000 -c 200 -p ./payment_data.json -T "application/json" \
   -H "X-User-ID: 12345" \
   http://localhost:8080/api/payments

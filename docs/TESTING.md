# 测试方案文档

## 1. 测试策略

本系统采用分层测试策略，包括单元测试、集成测试和系统测试，确保系统功能正确性和稳定性。

## 2. 单元测试

### 2.1 测试范围
- 各微服务的业务逻辑
- 工具类和辅助函数
- 数据访问层(DAO)操作
- 控制器层的输入验证

### 2.2 测试框架
- JUnit 5
- Mockito 进行模拟对象测试

### 2.3 执行方式
```bash
# 在项目根目录执行
mvn test
```

## 3. 集成测试

### 3.1 测试范围
- 微服务间的API调用
- 与Nacos注册中心的交互
- 数据库操作的完整流程
- 日志系统的集成

### 3.2 测试环境
- 使用Docker Compose启动完整环境
- 各服务通过真实网络进行通信

### 3.3 执行方式
```bash
# 启动完整环境
docker-compose up -d

# 执行集成测试
mvn verify
```

## 4. 系统测试

### 4.1 测试范围
- 完整的业务流程测试
- API网关路由功能
- 日志收集和分析流程
- 系统监控和健康检查

### 4.2 测试用例

#### 4.2.1 正常业务流程测试
1. 创建用户
2. 创建订单
3. 处理支付
4. 验证日志收集

#### 4.2.2 边界条件测试
1. 输入参数为空或超出范围
2. 并发访问同一资源
3. 大数据量处理

#### 4.2.3 错误输入测试
1. 无效的JSON格式
2. 缺失必填字段
3. 类型不匹配的参数

#### 4.2.4 资源耗尽测试
1. 内存不足情况下的系统行为
2. 磁盘空间不足时的日志处理
3. 网络带宽饱和时的表现

#### 4.2.5 网络异常测试
1. 服务间网络延迟
2. 服务临时不可用后的恢复
3. 网络分区情况下的容错能力

#### 4.2.6 权限验证测试
1. 未授权访问API
2. 缺失必要请求头
3. 伪造身份信息

## 5. 自动化测试脚本

### 5.1 测试脚本(tests/test_scenarios.sh)
```bash
#!/bin/bash

# 测试场景脚本
echo "开始执行系统测试..."

# 1. 测试服务是否正常启动
echo "1. 检查服务状态..."
docker-compose ps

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
```

### 5.2 脚本使用方法
```bash
# 给脚本添加执行权限
chmod +x tests/test_scenarios.sh

# 执行测试
./tests/test_scenarios.sh
```

## 6. 并发压力测试

### 6.1 测试工具
使用 Apache Bench (ab) 进行压力测试

### 6.2 测试场景

#### 场景1：单服务低并发测试
```bash
# 测试创建用户接口
ab -n 1000 -c 10 -p user_data.json -T "application/json" http://localhost:8080/api/users
```

#### 场景2：多服务中并发测试
```bash
# 测试完整业务流程
ab -n 500 -c 50 -p full_workflow.json -T "application/json" http://localhost:8080/workflow
```

#### 场景3：高并发峰值测试
```bash
# 混合API调用测试
ab -n 10000 -c 200 -p mixed_requests.json -T "application/json" http://localhost:8080/mixed
```

### 6.3 测试数据准备

#### 用户数据(user_data.json)
```json
{
  "username": "load_test_user",
  "email": "loadtest@example.com",
  "fullName": "Load Test User"
}
```

#### 完整业务流程数据(full_workflow.json)
```json
{
  "workflow": "complete_business_process",
  "steps": [
    {"api": "/api/users", "method": "POST"},
    {"api": "/api/orders", "method": "POST"},
    {"api": "/api/payments", "method": "POST"}
  ]
}
```

#### 混合请求数据(mixed_requests.json)
```json
{
  "requests": [
    {"api": "/api/users", "method": "POST"},
    {"api": "/api/users/1", "method": "GET"},
    {"api": "/api/orders", "method": "POST"},
    {"api": "/api/orders/1", "method": "GET"},
    {"api": "/api/payments", "method": "POST"}
  ]
}
```

### 6.4 结果收集与分析

#### 收集指标
1. 平均响应时间
2. 95%响应时间
3. 吞吐量(req/sec)
4. 错误率

#### 分析方法
1. 比较不同并发数下的性能表现
2. 监控系统资源使用情况
3. 分析错误日志定位性能瓶颈
4. 评估系统扩展性
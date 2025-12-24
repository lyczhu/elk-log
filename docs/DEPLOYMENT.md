# 部署指南

## 环境要求

- JDK 25
- Maven 3.9.11+
- Docker & Docker Compose
- 至少 16GB RAM

## 构建项目

1. 进入项目根目录：
   ```bash
   cd elk-log
   ```

2. 构建所有微服务：
   ```bash
   mvn clean package -DskipTests
   ```

## 启动系统

使用 Docker Compose 启动整个系统：

```bash
docker-compose build --no-cache && docker-compose up -d
```

这将启动以下服务：
- Nacos (服务注册与配置中心): http://localhost:8090
- API Gateway: http://localhost:8080
- User Service: http://localhost:8081
- Order Service: http://localhost:8082
- Payment Service: http://localhost:8083
- Elasticsearch: http://localhost:9200
- Logstash: http://localhost:9600
- Kibana: http://localhost:5601

## 验证服务

### 1. 检查服务是否正常运行

```bash
# 检查容器状态
docker-compose ps

# 检查服务注册情况
curl http://localhost:8848/nacos/v1/ns/instance/list?serviceName=user-service
```

### 2. 测试 API 调用

```bash
# 创建用户
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -H "X-User-ID: 12345" \
  -d '{"username":"testuser","email":"test@example.com","fullName":"Test User"}'

# 获取用户
curl http://localhost:8080/api/users/1

# 创建订单
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "X-User-ID: 12345" \
  -d '{"userId":1,"productName":"Test Product","quantity":2,"price":99.99,"totalAmount":199.98}'

# 处理支付
curl -X POST http://localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -H "X-User-ID: 12345" \
  -d '{"orderId":1,"amount":199.98,"paymentMethod":"CREDIT_CARD","status":"PENDING"}'
```

## 访问 Kibana

1. 打开浏览器访问：http://localhost:5601

2. 创建索引模式：
   - 进入 "Stack Management" > "Index Patterns"
   - 点击 "Create index pattern"
   - 输入模式：`microservices-logs-*`
   - 选择时间字段：`@timestamp`
   - 点击 "Create index pattern"

3. 查看日志：
   - 进入 "Discover"
   - 选择刚刚创建的索引模式
   - 查看收集到的日志数据

## 停止系统

```bash
docker-compose down
```

如果要同时删除数据卷：

```bash
docker-compose down -v
```
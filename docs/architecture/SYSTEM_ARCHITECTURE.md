# 系统架构文档

## 1. 系统概述

本系统是一个基于微服务架构的分布式应用程序，集成了ELK（Elasticsearch, Logstash, Kibana）日志收集与分析平台。系统由多个独立的服务组成，每个服务负责特定的业务功能，并通过API网关进行统一入口管理。

## 2. 组件架构图

```mermaid
graph TD
    A[客户端] --> B(API网关 - Port 8080)
    B --> C(用户服务 - Port 8081)
    B --> D(订单服务 - Port 8082)
    B --> E(支付服务 - Port 8083)
    C --> F[Nacos注册中心 - Port 8848]
    D --> F
    E --> F
    C --> G[Elasticsearch - Port 9200]
    D --> G
    E --> G
    G --> H[Logstash - Port 5044/9600]
    H --> I[Kibana - Port 5601]
    J[Filebeat] --> H
```

## 3. 组件详细说明

### 3.1 微服务组件

#### API网关 (gateway-service)
- 端口: 8080
- 功能: 统一入口，路由请求到相应的微服务
- 技术栈: Spring Cloud Gateway

#### 用户服务 (user-service)
- 端口: 8081
- 功能: 管理用户信息，包括创建、查询用户等功能
- 技术栈: Spring Boot

#### 订单服务 (order-service)
- 端口: 8082
- 功能: 管理订单信息，包括创建、查询订单等功能
- 技术栈: Spring Boot

#### 支付服务 (payment-service)
- 端口: 8083
- 功能: 处理支付流程，包括创建支付、查询支付状态等功能
- 技术栈: Spring Boot

### 3.2 基础设施组件

#### Nacos注册中心
- 版本: v3.1.1
- 端口: 8848 (HTTP API), 9848 (gRPC), 9849 (集群通信), 8090 (Web控制台)
- 功能: 服务注册与发现，配置管理
- 数据存储: Derby嵌入式数据库

#### Elasticsearch
- 版本: 9.2.3
- 端口: 9200 (HTTP), 9300 (传输)
- 功能: 日志存储和搜索引擎
- 配置: 单节点模式，禁用安全特性

#### Logstash
- 版本: 9.2.3
- 端口: 5044 (Beats输入), 9600 (监控)
- 功能: 日志处理管道，接收来自Filebeat的日志并转发到Elasticsearch

#### Kibana
- 版本: 9.2.3
- 端口: 5601
- 功能: 日志可视化界面
- 配置: 禁用安全特性

#### Filebeat
- 版本: 9.2.3
- 功能: 日志收集器，收集Docker容器日志并发送到Logstash
- 配置: 使用filestream输入类型和container解析器

## 4. 组件间交互关系

1. **服务注册与发现**：
   - 所有微服务启动时向Nacos注册自身信息
   - API网关注销Nacos获取可用服务列表并进行路由

2. **日志收集流程**：
   - 各微服务将日志输出到标准输出（stdout）
   - Filebeat收集Docker容器日志
   - Filebeat将日志发送到Logstash
   - Logstash处理日志并存储到Elasticsearch
   - Kibana从Elasticsearch读取日志进行可视化展示

3. **API调用链**：
   - 客户端通过API网关访问各微服务
   - API网关根据路由规则转发请求到对应服务
   - 微服务间可通过Feign客户端进行相互调用

## 5. 技术栈版本信息

| 组件 | 版本 |
|------|------|
| Java | 25 |
| Spring Boot | 3.5.9 |
| Spring Cloud | 2025.0.0 |
| Spring Cloud Alibaba | 2025.0.0.0 |
| Docker | - |
| Docker Compose | v3.8 |
| Nacos | v3.1.1 |
| Elasticsearch | 9.2.3 |
| Logstash | 9.2.3 |
| Kibana | 9.2.3 |
| Filebeat | 9.2.3 |
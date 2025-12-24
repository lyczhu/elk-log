# ELK Log Project

This is a distributed system with multiple microservices integrated with ELK (Elasticsearch, Logstash, Kibana) logging and analysis system.

For detailed system architecture information, please refer to [System Architecture Document](docs/architecture/SYSTEM_ARCHITECTURE.md).

## Technology Stack

- Java 25
- Spring Boot 3.5.9
- Spring Cloud 2025.0.0
- Spring Cloud Alibaba 2025.0.0.0
- Docker & Docker Compose
- Nacos 3.1.1
- ELK Stack 9.2.3

## Prerequisites

- JDK 25
- Maven 3.9.11+
- Docker & Docker Compose
- At least 16GB RAM

## How to Run

```bash
docker-compose up -d
```
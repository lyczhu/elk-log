#!/bin/bash

echo "Building microservices..."
mvn clean package -DskipTests

if [ $? -ne 0 ]; then
    echo "Build failed!"
    exit 1
fi

echo "Starting Docker containers..."
docker-compose up -d

echo "Waiting for services to start..."
sleep 30

echo "Checking service status..."
docker-compose ps

echo "System started successfully!"
echo "Access the services at:"
echo "- Nacos: http://localhost:8090"
echo "- API Gateway: http://localhost:8080"
echo "- Kibana: http://localhost:5601"
echo "- Elasticsearch: http://localhost:9200"
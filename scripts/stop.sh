#!/bin/bash

echo "Stopping Docker containers..."
docker-compose down

echo "Cleaning up unused Docker resources..."
docker system prune -f

echo "System stopped and cleaned up!"
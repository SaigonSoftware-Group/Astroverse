#!/bin/bash

# Script to completely reset Kafka environment
# Use this when you need to start fresh

set -e

echo "🧹 Resetting Kafka Environment..."

# Stop all containers
echo "Stopping containers..."
docker-compose -f docker-compose.local.yaml down --remove-orphans --volumes 2>/dev/null || true
docker-compose down --remove-orphans --volumes 2>/dev/null || true

# Remove all related containers
echo "Removing containers..."
docker rm -f kafka zookeeper redis kafka-init 2>/dev/null || true

# Remove images
echo "Removing images..."
docker rmi -f $(docker images | grep -E "(kafka|zookeeper|redis)" | awk '{print $3}') 2>/dev/null || true

# Remove volumes
echo "Removing volumes..."
docker volume rm $(docker volume ls | grep -E "(kafka|zookeeper|redis)" | awk '{print $2}') 2>/dev/null || true

# Clean up system
echo "Cleaning up system..."
docker system prune -f

echo "✅ Kafka environment reset complete!"
echo ""
echo "You can now run: ./start-local-kafka.sh"






#!/bin/bash
# Unified Kafka startup for Linux/WSL/macOS
set -e

echo "🚀 Astroverse Kafka Startup"

# Environment setup
export PLATFORM=linux/amd64
export ENVIRONMENT=local
export PROJECT_NAME=astroverse
export DOCKERFILE=Dockerfile_i386

# Check prerequisites
if [ -f "scripts/check-docker.sh" ]; then
    bash scripts/check-docker.sh
fi

# Options
echo "Startup options:"
echo "1) Kafka + Redis only (fast)"
echo "2) Full Astroverse system"
echo "3) Development mode"
echo "4) Reset and restart"

read -p "Choose [1-4]: " choice

case $choice in
    1) docker-compose up -d kafka redis kafka-init ;;
    2) docker-compose up -d ;;
    3) docker-compose -f docker-compose.dev.yaml up -d ;;
    4) bash scripts/reset-environment.sh && docker-compose up -d kafka redis ;;
    *) echo "Invalid choice"; exit 1 ;;
esac

echo "✅ Startup completed!"
echo "📊 Status: docker-compose ps"
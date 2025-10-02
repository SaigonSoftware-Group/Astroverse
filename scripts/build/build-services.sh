#!/bin/bash

# Script to build all microservices in the Astroverse project
# This ensures all services can be built successfully

set -e

echo "🏗️  Building All Astroverse Microservices"
echo "========================================="

# Set environment variables
export PLATFORM=linux/amd64
export ENVIRONMENT=local
export PROJECT_NAME=astroverse
export DOCKERFILE=Dockerfile_i386

echo "📋 Environment Variables:"
echo "   PLATFORM: $PLATFORM"
echo "   ENVIRONMENT: $ENVIRONMENT"
echo "   PROJECT_NAME: $PROJECT_NAME"
echo "   DOCKERFILE: $DOCKERFILE"

# Check Docker availability
echo ""
echo "🔍 Checking Docker availability..."
if ! docker info >/dev/null 2>&1; then
    echo "❌ Docker is not available. Please start Docker first."
    exit 1
fi
echo "✅ Docker is ready"

# List all services in docker-compose.yaml
echo ""
echo "📋 Services to build:"
SERVICES=$(docker compose config --services | grep -v -E "(kafka-init|redis|kafka)" | sort)
for service in $SERVICES; do
    echo "   - $service"
done

echo ""
echo "🧹 Cleaning up old containers and images..."
docker compose down --remove-orphans 2>/dev/null || true

# Build services one by one
echo ""
echo "🏗️  Building services..."

SUCCESS_COUNT=0
FAIL_COUNT=0
FAILED_SERVICES=()

for service in $SERVICES; do
    echo ""
    echo "🔨 Building $service..."
    
    if docker compose build --no-cache "$service"; then
        echo "✅ $service built successfully"
        ((SUCCESS_COUNT++))
    else
        echo "❌ $service build failed"
        ((FAIL_COUNT++))
        FAILED_SERVICES+=("$service")
    fi
done

# Build infrastructure services (Kafka, Redis)
echo ""
echo "🔨 Building infrastructure services..."

echo "Building Kafka..."
if docker compose build kafka; then
    echo "✅ Kafka built successfully"
    ((SUCCESS_COUNT++))
else
    echo "❌ Kafka build failed"
    ((FAIL_COUNT++))
    FAILED_SERVICES+=("kafka")
fi

# Summary
echo ""
echo "📊 Build Summary:"
echo "   ✅ Successful: $SUCCESS_COUNT"
echo "   ❌ Failed: $FAIL_COUNT"

if [ $FAIL_COUNT -gt 0 ]; then
    echo ""
    echo "💥 Failed services:"
    for failed_service in "${FAILED_SERVICES[@]}"; do
        echo "   - $failed_service"
    done
    echo ""
    echo "🔍 To debug failures, run:"
    echo "   docker compose build --no-cache <service_name>"
    echo "   docker compose logs <service_name>"
else
    echo ""
    echo "🎉 All services built successfully!"
    echo ""
    echo "🚀 You can now run:"
    echo "   docker compose up -d                    # Start all services"
    echo "   docker compose up -d gw                 # Start gateway and dependencies"
    echo "   docker compose up -d --build            # Rebuild and start all"
fi

# Test basic docker compose commands
echo ""
echo "🧪 Testing Docker Compose configuration..."

echo -n "Config validation: "
if docker compose config >/dev/null 2>&1; then
    echo "✅ Valid"
else
    echo "❌ Invalid configuration"
    echo "Run 'docker compose config' to see errors"
fi

echo -n "Service dependencies: "
if docker compose config --services >/dev/null 2>&1; then
    echo "✅ Services defined correctly"
else
    echo "❌ Service definition issues"
fi

# Display service information
echo ""
echo "📋 Service Information:"
echo "Services: $(docker compose config --services | wc -l)"
echo "Networks: $(docker compose config | grep -c 'networks:')"
echo "Volumes: $(docker compose config | grep -c 'volumes:')"

# Show resource requirements
echo ""
echo "💾 Estimated Resource Requirements:"
echo "   Memory: ~4GB (all services)"
echo "   Disk: ~2GB (images)"
echo "   Ports: 8080-8090, 6379, 9092, 29092, 2003"

echo ""
echo "📝 Next Steps:"
echo "   1. Start all services: docker compose up -d"
echo "   2. Check service health: docker compose ps"
echo "   3. View logs: docker compose logs -f [service]"
echo "   4. Test APIs: curl http://localhost:8080"


#!/bin/bash

# Script to fix common microservices build issues
# Run this if you encounter build problems

set -e

echo "🔧 Fixing Microservices Build Issues"
echo "===================================="

# Set environment variables
export PLATFORM=linux/amd64
export ENVIRONMENT=local
export PROJECT_NAME=astroverse
export DOCKERFILE=Dockerfile_i386

echo "🧹 Step 1: Cleanup existing resources..."

# Stop all containers
docker compose down --remove-orphans --volumes 2>/dev/null || true

# Remove all project images
echo "Removing old images..."
docker images | grep "$PROJECT_NAME" | awk '{print $3}' | xargs -r docker rmi -f 2>/dev/null || true

# Clean up build cache
echo "Cleaning build cache..."
docker builder prune -f

echo "✅ Cleanup completed"

echo ""
echo "🔍 Step 2: Validating Docker configuration..."

# Check docker-compose.yaml syntax
if docker compose config >/dev/null 2>&1; then
    echo "✅ docker-compose.yaml is valid"
else
    echo "❌ docker-compose.yaml has errors:"
    docker compose config
    exit 1
fi

echo ""
echo "🏗️  Step 3: Checking Dockerfile paths..."

# Check if Dockerfile paths exist
SERVICES=(
    "gw:api_gateway"
    "cs:config_server" 
    "sr:service_registry"
    "asv:account_service"
    "bsv:blockchain_service"
    "ctsv:content_service"
    "rsv:recommendation_service"
    "tsv:transaction_service"
)

MISSING_DOCKERFILES=()

for service_info in "${SERVICES[@]}"; do
    IFS=':' read -r service_name dockerfile_name <<< "$service_info"
    dockerfile_path="docker/local/${PROJECT_NAME}_backend/$dockerfile_name/$DOCKERFILE"
    
    if [ -f "$dockerfile_path" ]; then
        echo "✅ $service_name: $dockerfile_path"
    else
        echo "❌ $service_name: $dockerfile_path (MISSING)"
        MISSING_DOCKERFILES+=("$dockerfile_path")
    fi
done

# Check frontend Dockerfile
fe_dockerfile="docker/local/${PROJECT_NAME}_frontend/$DOCKERFILE"
if [ -f "$fe_dockerfile" ]; then
    echo "✅ fe: $fe_dockerfile"
else
    echo "❌ fe: $fe_dockerfile (MISSING)"
    MISSING_DOCKERFILES+=("$fe_dockerfile")
fi

# Check proxy Dockerfile
px_dockerfile="docker/local/${PROJECT_NAME}_proxy/$DOCKERFILE"
if [ -f "$px_dockerfile" ]; then
    echo "✅ px: $px_dockerfile"
else
    echo "❌ px: $px_dockerfile (MISSING)"
    MISSING_DOCKERFILES+=("$px_dockerfile")
fi

if [ ${#MISSING_DOCKERFILES[@]} -gt 0 ]; then
    echo ""
    echo "⚠️  Missing Dockerfiles detected!"
    echo "Creating placeholder Dockerfiles..."
    
    for dockerfile in "${MISSING_DOCKERFILES[@]}"; do
        mkdir -p "$(dirname "$dockerfile")"
        cat > "$dockerfile" << 'EOF'
# Placeholder Dockerfile - Please update with actual build steps
FROM openjdk:17-jdk-slim

# Set working directory
WORKDIR /app

# Copy application files
COPY . .

# Placeholder build command - update as needed
# RUN ./mvnw clean package -DskipTests

# Expose port - update as needed
EXPOSE 8080

# Placeholder run command - update as needed  
CMD ["java", "-jar", "app.jar"]
EOF
        echo "📄 Created placeholder: $dockerfile"
        echo "   ⚠️  Please update this Dockerfile with actual build steps"
    done
fi

echo ""
echo "🔧 Step 4: Fixing common build issues..."

# Fix Maven wrapper permissions
echo "Setting Maven wrapper permissions..."
find . -name "mvnw" -exec chmod +x {} \; 2>/dev/null || true

# Fix shell script permissions
echo "Setting shell script permissions..."
find . -name "*.sh" -exec chmod +x {} \; 2>/dev/null || true

# Create missing directories
echo "Creating missing directories..."
mkdir -p docker/local/astro_s3/init.d
mkdir -p docker/local/astro_geth/{config,scripts}

echo ""
echo "🧪 Step 5: Testing individual service builds..."

# Test build for each service
SERVICES_TO_TEST=(gw cs sr asv bsv ctsv rsv tsv px fe)

for service in "${SERVICES_TO_TEST[@]}"; do
    echo ""
    echo "🔨 Testing $service build..."
    
    if timeout 300 docker compose build --no-cache "$service" >/dev/null 2>&1; then
        echo "✅ $service: Build successful"
    else
        echo "❌ $service: Build failed"
        echo "   Running detailed build to show errors..."
        docker compose build --no-cache "$service" || true
    fi
done

echo ""
echo "🎯 Step 6: Final validation..."

# Final configuration check
echo "Validating final configuration..."
docker compose config --quiet

echo ""
echo "✅ Fix procedure completed!"
echo ""
echo "🚀 Try building again:"
echo "   docker compose build --no-cache"
echo "   docker compose up -d gw --build"
echo ""
echo "🔍 If issues persist:"
echo "   1. Check individual service logs: docker compose logs [service]"
echo "   2. Review Dockerfile content for each failed service"
echo "   3. Ensure all source code is present"
echo "   4. Check network connectivity for downloads"


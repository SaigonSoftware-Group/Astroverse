#!/bin/bash

# Function to map short codes to service names
get_service_name() {
  case "$1" in
    asv) echo "astro-account-service" ;;
    ctsv) echo "astro-content-service" ;;
    bsv) echo "astro-blockchain-service" ;;
    rsv) echo "astro-recommendation-service" ;;
    cs) echo "astro-config-server" ;;
    sr) echo "astro-service-registry" ;;
    gw) echo "astro-gateway" ;;
    tsv) echo "astro-transaction-service" ;;
    *) echo "" ;;
  esac
}

# Default values
ENV_MODE="local"
PLATFORM="linux/amd64"
SHORT_CODES=()
ACTION="build"

# Parse options for multiple short codes
while getopts "c:" opt; do
  case $opt in
    c)
      # Split by comma and create array
      IFS=',' read -ra CODE_ARRAY <<< "$OPTARG"
      for code in "${CODE_ARRAY[@]}"; do
        SHORT_CODES+=("$code")
      done
      ;;
    *)
      echo "Usage: $0 -c <short-service-code1,short-service-code2,...>"
      exit 1
      ;;
  esac
done

# Check if at least one short code is provided
if [ ${#SHORT_CODES[@]} -eq 0 ]; then
  echo "❌ Error: At least one short service code is required."
  exit 1
fi

# Navigate to the project directory
cd /home/ec2-user/be/

# Pull all images first
echo "🔄 Pulling the latest images for all services..."
for SHORT_CODE in "${SHORT_CODES[@]}"; do
  SERVICE_NAME=$(get_service_name "$SHORT_CODE")
  
  if [ -z "$SERVICE_NAME" ]; then
    echo "❌ Error: Unknown or missing service code '$SHORT_CODE'"
    continue  # Skip if service name is not valid
  fi
  
  echo "🔄 Pulling image for $SERVICE_NAME..."
  docker pull locph02032003/astroverse:$SERVICE_NAME
done

# Now, perform the other tasks for each short code
for SHORT_CODE in "${SHORT_CODES[@]}"; do
  # Resolve service name from short code
  SERVICE_NAME=$(get_service_name "$SHORT_CODE")

  if [ -z "$SERVICE_NAME" ]; then
    echo "❌ Error: Unknown or missing service code '$SHORT_CODE'"
    continue  # Skip this service and continue with the next one
  fi

  # Take down any existing containers for the short code service using docker-compose
  echo "🛑 Taking down the service '$SERVICE_NAME' using docker-compose down..."
  docker-compose down $SHORT_CODE

  # Source environment variables
  echo "🔧 Sourcing environment variables..."
  source env.sh -e $ENV_MODE

  # Tag the image
  echo "🏷️ Tagging the image as $SERVICE_NAME..."
  docker tag locph02032003/astroverse:$SERVICE_NAME $SERVICE_NAME

  # Remove the old image to free space
  echo "🗑️ Removing old image locph02032003/astroverse:$SERVICE_NAME..."
  docker rmi -f locph02032003/astroverse:$SERVICE_NAME

  echo "✅ Completed setup for service '$SERVICE_NAME'"
done

# Bring up the gateway service (if needed)
echo "🚀 Bringing up gateway service using docker-compose..."
docker-compose up -d gw

# Automatically run docker system prune to clean up unused Docker resources
echo "🧹 Running docker system prune to clean up unused resources..."
docker system prune -a -f

echo "🎉 All tasks completed for the provided services and cleanup is done."
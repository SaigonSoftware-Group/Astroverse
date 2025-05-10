#!/bin/bash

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
IMAGE_REPO="locph02032003/astroverse"
SHORT_CODES=()
ACTION="build"

# Parse options
while getopts "c:" opt; do
  case $opt in
    c)
      SHORT_CODES+=("$OPTARG")  # Add each short code to the list
      ;;
    *)
      echo "Usage: $0 -c <short-service-code> [more codes]"
      exit 1
      ;;
  esac
done

if [ ${#SHORT_CODES[@]} -eq 0 ]; then
  echo "❌ Error: At least one service code must be provided."
  exit 1
fi

# Loop through all provided service codes
for SHORT_CODE in "${SHORT_CODES[@]}"; do
  # Resolve service name
  SERVICE_NAME=$(get_service_name "$SHORT_CODE")

  if [ -z "$SERVICE_NAME" ]; then
    echo "❌ Error: Unknown or missing service code '$SHORT_CODE'"
    continue  # Skip this code and continue with the others
  fi

  # Load environment
  echo "🔧 Sourcing environment for $SERVICE_NAME..."
  source env.sh -e $ENV_MODE -p $PLATFORM

  # Build the service
  echo "🏗️  Building $SERVICE_NAME..."
  ./run.sh -c "$SHORT_CODE" -a "$ACTION"

  # Tag and push Docker image
  IMAGE_TAG="$IMAGE_REPO:$SERVICE_NAME"
  echo "🏷️  Tagging image as $IMAGE_TAG..."
  docker tag "$SERVICE_NAME" "$IMAGE_TAG"

  echo "📤 Pushing image to $IMAGE_TAG..."
  docker push "$IMAGE_TAG"

  echo "✅ Completed for $SERVICE_NAME"
done

echo "🎉 All tasks completed."

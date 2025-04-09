#!/bin/bash

# Get absolute path to script directory
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DOCKER_COMPOSE_FILE="$SCRIPT_DIR/docker-compose.yaml"

# Function to display usage
usage() {
    echo "Usage: $0 -c container1 [container2 container3 ...]"
    echo "Example: $0 -c asv gw"
    exit 1
}

# Check if we have arguments
if [ $# -lt 2 ]; then
    usage
fi

# Parse arguments
if [ "$1" != "-c" ]; then
    usage
fi

# Remove the -c option
shift

# The remaining arguments are container names
CONTAINERS=("$@")

if [ ${#CONTAINERS[@]} -eq 0 ]; then
    usage
fi

# Main execution
echo "Processing containers: ${CONTAINERS[*]}"
echo "Using docker-compose file: $DOCKER_COMPOSE_FILE"

# Stop and remove the containers
echo "Stopping specified containers..."
docker-compose -f "$DOCKER_COMPOSE_FILE" down "${CONTAINERS[@]}"

# Build each container
for CONTAINER in "${CONTAINERS[@]}"; do
    # Map container names to directory names
    case "$CONTAINER" in
        asv)
            COMPONENT="account-service"
            ;;
        gw)
            COMPONENT="api-gateway"
            ;;
        bsv)
            COMPONENT="blockchain-service"
            ;;
        ctsv)
            COMPONENT="content-service"
            ;;
        tsv)
            COMPONENT="transaction-service"
            ;;
        cs)
            COMPONENT="config-server"
            ;;
        sr)
            COMPONENT="service-registry"
            ;;
        *)
            echo "Unknown container: $CONTAINER, skipping build phase"
            COMPONENT=""
            ;;
    esac

    # If we have a valid component, build it
    if [ -n "$COMPONENT" ]; then
        echo "Building $COMPONENT for container $CONTAINER..."
        
        # Use absolute path for component directory
        COMPONENT_DIR="$SCRIPT_DIR/backend/$COMPONENT"
        
        if [ -d "$COMPONENT_DIR" ]; then
            echo "Building from directory: $COMPONENT_DIR"
            (cd "$COMPONENT_DIR" && mvn clean install -DskipTests)
        else
            echo "Directory not found: $COMPONENT_DIR"
        fi
    fi

    # Build the container with absolute path
    echo "Building container: $CONTAINER"
    docker-compose -f "$DOCKER_COMPOSE_FILE" build "$CONTAINER"
done

# Start all the containers with absolute path
echo "Starting containers: ${CONTAINERS[*]}"
docker-compose -f "$DOCKER_COMPOSE_FILE" up -d "${CONTAINERS[@]}"

echo "Done."
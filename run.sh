#!/bin/bash

# Get absolute path to script directory
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DOCKER_COMPOSE_FILE="$SCRIPT_DIR/docker-compose.yaml"

# Function to display usage
usage() {
    echo "Usage: $0 -c container1 [container2 ...] [-a action]"
    echo "Example: $0 -c asv gw -a up"
    echo ""
    echo "Actions:"
    echo "  up      - Stop, build code, build Docker image, and start containers (default)"
    echo "  install - Only build the code with Maven (mvn clean install)"
    echo "  build   - Stop containers, build code, and build Docker image but don't start"
    echo "  down    - Stop the specified containers without rebuilding"
    echo ""
    echo "Running without arguments: Will install proto-lib first, then rebuild all components and start gateway"
    exit 1
}

# Check if no arguments provided - execute the default comprehensive flow
if [ $# -eq 0 ]; then
    echo "Executing default comprehensive build and startup..."
    
    # First install proto-lib
    echo "Building proto-lib dependency first..."
    PROTO_DIR="$SCRIPT_DIR/backend/proto-lib"
    if [ -d "$PROTO_DIR" ]; then
        (cd "$PROTO_DIR" && mvn clean install -DskipTests)
    else
        echo "Warning: Proto-lib directory not found: $PROTO_DIR"
    fi
    
    # Set containers to all available components
    CONTAINERS=("asv" "gw" "bsv" "ctsv" "tsv" "cs" "sr")
    ACTION="up"
    
    echo "Rebuilding all components and starting gateway..."
else
    # Default action
    ACTION="up"
    CONTAINERS=()

    # Parse arguments
    while [[ $# -gt 0 ]]; do
        case "$1" in
            -c)
                shift
                # Collect container names until we hit another flag or end of args
                while [[ $# -gt 0 && ! "$1" == -* ]]; do
                    CONTAINERS+=("$1")
                    shift
                done
                ;;
            -a)
                shift
                if [[ "$1" == "up" || "$1" == "install" || "$1" == "build" || "$1" == "down" ]]; then
                    ACTION="$1"
                    shift
                else
                    echo "Error: Invalid action '$1'"
                    usage
                fi
                ;;
            *)
                echo "Error: Unknown option '$1'"
                usage
                ;;
        esac
    done

    # Validate containers
    if [ ${#CONTAINERS[@]} -eq 0 ]; then
        echo "Error: No containers specified"
        usage
    fi
fi

# Main execution
echo "Processing containers: ${CONTAINERS[*]}"

echo "Action: $ACTION"
echo "Using docker-compose file: $DOCKER_COMPOSE_FILE"

# For "down" action, just stop the containers and exit
if [[ "$ACTION" == "down" ]]; then
    echo "Stopping specified containers..."
    docker-compose -f "$DOCKER_COMPOSE_FILE" down "${CONTAINERS[@]}"
    echo "Done."
    exit 0
fi

# Stop containers if needed (for up and build)
if [[ "$ACTION" == "up" || "$ACTION" == "build" ]]; then
    echo "Stopping specified containers..."
    docker-compose -f "$DOCKER_COMPOSE_FILE" down "${CONTAINERS[@]}"
fi

# Process each container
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
        proto)
            COMPONENT="proto-lib"
            ;;
        *)
            echo "Unknown container: $CONTAINER, skipping build phase"
            COMPONENT=""
            ;;
    esac
    
    # If we have a valid component, build the code (except for install action)
    if [ -n "$COMPONENT" ] && [[ "$ACTION" == "up" || "$ACTION" == "build" || "$ACTION" == "install" ]]; then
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

    # Build the container image if needed (for up and build)
    if [[ "$ACTION" == "up" || "$ACTION" == "build" ]]; then
        echo "Building container image: $CONTAINER"
        docker-compose -f "$DOCKER_COMPOSE_FILE" build "$CONTAINER"
    fi
done

# Start all the containers if action is 'up'
if [ "$ACTION" == "up" ]; then
    echo "Starting containers: ${CONTAINERS[*]}"
    docker-compose -f "$DOCKER_COMPOSE_FILE" up -d gw
fi

echo "Done."
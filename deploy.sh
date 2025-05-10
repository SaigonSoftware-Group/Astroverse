#!/bin/bash
set -euo pipefail

# Default values
COMPONENTS=()

# Utility function for timestamped logs
log() {
  echo "[$(date '+%Y-%m-%d %H:%M:%S')] $1"
}

# Help function
usage() {
  echo "Usage: $0 [-c component1 component2 ...]"
  echo "If -c is not specified, all components will be processed."
  exit 1
}

# Parse command line arguments
if [ "$#" -gt 0 ]; then
  if [ "$1" == "-c" ]; then
    shift
    while [ "$#" -gt 0 ]; do
      if [[ "$1" == -* ]]; then
        break
      fi
      COMPONENTS+=("$1")
      shift
    done
  else
    usage
  fi
fi

# Step 1: Source environment
log "Step 1: Sourcing environment"
source env.sh -e local -p linux/amd64

# Function: Build a component or all
build_component() {
  local comp="$1"
  if [ "$comp" == "all" ]; then
    log "Building all components"
    ./run.sh -a build
  else
    log "Building component '$comp'"
    ./run.sh -a build -c "$comp"
  fi
}

# Function: Remove old images
remove_old_images() {
  local filter="$1"
  log "Removing old Docker images matching '$filter'"
  docker images | grep "^locph02032003" | grep "$filter" | awk '{print $1":"$2}' | xargs -r docker rmi || true
}

# Function: Tag images
tag_images() {
  local pattern="$1"
  log "Tagging images matching pattern '$pattern'"
  docker images --format "{{.Repository}}:{{.Tag}}" | grep "$pattern" | grep -v "^locph02032003" | while read -r img; do
    local img_name
    img_name=$(echo "$img" | cut -d':' -f1 | rev | cut -d'/' -f1 | rev)
    log "Tagging $img as locph02032003/astroverse:$img_name"
    docker tag "$img" "locph02032003/astroverse:$img_name"
  done
}

# Function: Push images
push_images() {
  local pattern="$1"
  log "Pushing images matching '$pattern'"
  docker images --format "{{.Repository}}:{{.Tag}}" | grep "$pattern" | xargs -r -L1 docker push
}

# Main Logic
if [ ${#COMPONENTS[@]} -eq 0 ]; then
  log "No '-c' option provided — defaulting to ALL components."
  COMPONENTS=("asv" "ctsv" "bsv" "rsv" "cs" "sr" "gw")

  build_component "all"
  remove_old_images ""
  tag_images "astroverse"
  push_images "^locph02032003/astroverse"
else
  for COMPONENT in "${COMPONENTS[@]}"; do
    log "Processing component: $COMPONENT"

    if build_component "$COMPONENT"; then
      remove_old_images "$COMPONENT"
      tag_images "astroverse.*$COMPONENT"
      push_images "^locph02032003/astroverse.*$COMPONENT"
      log "Local deployment of $COMPONENT completed"
      echo "--------------------------------"
    else
      log "Build failed for $COMPONENT. Skipping."
    fi
  done
fi

# Remote deployment
log "Step 6: Deploying to remote server"
ssh astro-be << 'EOF'
  set -euo pipefail
  cd /ec2-user/be

  update_service() {
    local component="\$1"
    echo "Updating service: \$component"

    docker-compose down \$component || true
    docker rmi "locph02032003/astroverse:\$component" || true
    docker pull "locph02032003/astroverse:\$component"
    docker-compose up -d \$component

    echo "Service \$component updated successfully"
  }

  for comp in "$@"; do
    update_service "\$comp"
  done

  echo "Remote deployment completed"
EOF "${COMPONENTS[@]}"

log "All deployments completed successfully"

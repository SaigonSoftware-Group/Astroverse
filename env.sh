#!/bin/bash

# Project configuration
PROJECT_NAME="astro"
Dockerfile_arm="Dockerfile_arm"
Dockerfile_amd="Dockerfile_i386"

# Environment configuration
ENV_LOCAL="local"
ENV_DEV="dev"
ENV_STG="stg" 
ENV_PRD="prod"

# Default environment
ENVIRONMENT=${ENV_DEV}

# Process environment argument
process_args() {
  local OPTIND opt OPTARG
  
  # Reset OPTIND for each call
  OPTIND=1
  
  while getopts ":e:" opt "$@"; do
    case ${opt} in
      e)
        case $OPTARG in
          local|dev|stg|prod)
            ENVIRONMENT=$OPTARG
            ;;
          *)
            echo "Invalid environment. Use: local, dev, stg, or prod"
            return 1
            ;;
        esac
        ;;
      \?)
        echo "Invalid option: -$OPTARG" 1>&2
        return 1
        ;;
      :)
        echo "Invalid option: $OPTARG requires an argument" 1>&2
        return 1
        ;;
    esac
  done
  
  return 0
}

# The critical fix - handle sourcing with arguments correctly
# This is the key issue in your script
process_args "$@"

# Export project name
export PROJECT_NAME=$PROJECT_NAME
export ENVIRONMENT=$ENVIRONMENT
export MAIL_PWD="Loc.Phuoc.0203@astromail"
# Check OS type
OS_TYPE=$(uname)

# Check architecture type
ARCHITECTURE=$(uname -m)

# OS and Architecture detection
if [[ "$OS_TYPE" == "Darwin" ]]; then
    echo "Operating System: macOS"
    if [[ "$ARCHITECTURE" == "arm64" ]]; then
        echo "Architecture: ARM"
        export DOCKERFILE=$Dockerfile_arm
    else
        echo "Architecture: AMD/Intel"
        export DOCKERFILE=$Dockerfile_amd
    fi
elif [[ "$OS_TYPE" == "Linux" ]]; then
    echo "Operating System: Linux"
    if [[ "$ARCHITECTURE" == "aarch64" ]]; then
        echo "Architecture: ARM"
        export DOCKERFILE=$Dockerfile_arm
    else
        echo "Architecture: AMD/Intel"
        export DOCKERFILE=$Dockerfile_amd
    fi
elif [[ "$OS_TYPE" == "CYGWIN"* || "$OS_TYPE" == "MINGW"* ]]; then
    echo "Operating System: Windows"
    if [[ "$ARCHITECTURE" == "x86_64" ]]; then
        echo "Architecture: AMD/Intel" 
        export DOCKERFILE=$Dockerfile_amd
    else
        echo "Architecture: Unknown"
        exit 1
    fi
else
    echo "Unknown Operating System"
    exit 1
fi

# Display current configuration
echo "----------------------------------------"
echo "Current Configuration:"
echo "Project: $PROJECT_NAME"
echo "OS: $OS_TYPE"
echo "Architecture: $ARCHITECTURE"
echo "Environment: $ENVIRONMENT"
echo "Dockerfile: $DOCKERFILE"
echo "----------------------------------------"

# Check if script is being sourced
if [[ "${BASH_SOURCE[0]}" != "${0}" ]]; then
    # We're being sourced, so don't exit
    return 0
else
    # We're being executed directly
    exit 0
fi
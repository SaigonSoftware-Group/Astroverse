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

# Platform configuration
PLATFORM_ARM="linux/arm64"
PLATFORM_AMD="linux/amd64"

# Default environment
ENVIRONMENT=${ENV_DEV}

# Default platform (will be detected automatically if not overridden)
PLATFORM_OVERRIDE=""

# Process environment argument
process_args() {
  local OPTIND opt OPTARG
  
  # Reset OPTIND for each call
  OPTIND=1
  
  while getopts ":e:p:" opt "$@"; do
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
      p)
        case $OPTARG in
          linux/arm64|linux/amd64)
            PLATFORM_OVERRIDE=$OPTARG
            echo "Platform manually set to: $PLATFORM_OVERRIDE"
            ;;
          *)
            echo "Invalid platform. Use: linux/arm64 or linux/amd64"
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

# Process args with the new parameter
process_args "$@"

# Export project name
export PROJECT_NAME=$PROJECT_NAME
export ENVIRONMENT=$ENVIRONMENT
export PLATFORM=$PLATFORM_OVERRIDE
export MAIL_PWD="Loc.Phuoc.0203@astromail"

# Check OS type
OS_TYPE=$(uname)

# Check architecture type (only if not overridden)
if [ -z "$PLATFORM_OVERRIDE" ]; then
  # No platform override, detect automatically
  ARCHITECTURE=$(uname -m)
  
  # OS and Architecture detection
  if [[ "$OS_TYPE" == "Darwin" ]]; then
      echo "Operating System: macOS"
      if [[ "$ARCHITECTURE" == "arm64" ]]; then
          echo "Architecture: ARM (detected)"
          export DOCKERFILE=$Dockerfile_arm
          export PLATFORM=$PLATFORM_ARM
      else
          echo "Architecture: AMD/Intel (detected)"
          export DOCKERFILE=$Dockerfile_amd
          export PLATFORM=$PLATFORM_AMD
      fi
  elif [[ "$OS_TYPE" == "Linux" ]]; then
      echo "Operating System: Linux"
      if [[ "$ARCHITECTURE" == "aarch64" ]]; then
          echo "Architecture: ARM (detected)"
          export DOCKERFILE=$Dockerfile_arm
          export PLATFORM=$PLATFORM_ARM
      else
          echo "Architecture: AMD/Intel (detected)"
          export DOCKERFILE=$Dockerfile_amd
          export PLATFORM=$PLATFORM_AMD
      fi
  elif [[ "$OS_TYPE" == "CYGWIN"* || "$OS_TYPE" == "MINGW"* ]]; then
      echo "Operating System: Windows"
      if [[ "$ARCHITECTURE" == "x86_64" ]]; then
          echo "Architecture: AMD/Intel (detected)" 
          export DOCKERFILE=$Dockerfile_amd
          export PLATFORM=$PLATFORM_AMD
      else
          echo "Architecture: Unknown"
          exit 1
      fi
  else
      echo "Unknown Operating System"
      exit 1
  fi
else
  # Platform override is set
  echo "Operating System: $OS_TYPE"
  if [[ "$PLATFORM_OVERRIDE" == "$PLATFORM_ARM" ]]; then
      echo "Architecture: ARM (manually set)"
      export DOCKERFILE=$Dockerfile_arm
  elif [[ "$PLATFORM_OVERRIDE" == "$PLATFORM_AMD" ]]; then
      echo "Architecture: AMD/Intel (manually set)"
      export DOCKERFILE=$Dockerfile_amd
  fi
fi

# Display current configuration
echo "----------------------------------------"
echo "Current Configuration:"
echo "Project: $PROJECT_NAME"
echo "OS: $OS_TYPE" 
echo "Environment: $ENVIRONMENT"
echo "Platform: $PLATFORM"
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
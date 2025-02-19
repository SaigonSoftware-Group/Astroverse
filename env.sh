#!/bin/zsh

PROJECT_NAME="astro"

Dockerfile_arm="Dockerfile_arm"
Dockerfile_amd="Dockerfile_i386"

export PROJECT_NAME=$PROJECT_NAME

# Check OS type
OS_TYPE=$(uname)

# Check architecture type
ARCHITECTURE=$(uname -m)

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
        # Optional: you could add an exit or error handling here
    fi
else
    echo "Unknown Operating System"
    # Optional: you could add an exit or error handling here
fi
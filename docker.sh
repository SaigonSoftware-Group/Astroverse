#!/bin/bash

# This script is a wrapper for docker-compose commands
# It is used to simplify the usage of docker-compose commands

# Function to display usage information
# usage() {
#     echo "Usage: $0 -e {local|dev|stg|prd} -c {cache|s3|px|be|fe|ld|db|all} -a {build|up|down|rm|prune|stop|restart|log|exec}"
#     exit 1
# }

# export COMPONENT="all"

# Parse input arguments
while getopts "e:c:a:" opt; do
    case $opt in
        e) export ENVIRONMENT=$OPTARG ;;
        c) export COMPONENT=$OPTARG ;;
        a) export ACTION=$OPTARG ;;
        *) usage ;;
    esac
done
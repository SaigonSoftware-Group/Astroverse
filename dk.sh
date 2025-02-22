#!/bin/bash

# Function to display usage information
usage() {
    echo "Usage: $0 -e {local|dev|stg|prd} -c {cache|s3|px|be|fe|ld|db|all} -a {build|up|down|rm|prune|stop|restart|log|exec}"
    exit 1
}

export COMPONENT="all"

# Parse input arguments
while getopts "e:c:a:" opt; do
    case $opt in
        e) export ENVIRONMENT=$OPTARG ;;
        c) export COMPONENT=$OPTARG ;;
        a) export ACTION=$OPTARG ;;
        *) usage ;;
    esac
done

# Check if all required arguments are provided
if [ -z "$ENVIRONMENT" ] || [ -z "$ACTION" ]; then
    usage
fi

export PROJECT_NAME="dotgen"

# Determine the architecture
ARCH=$(arch)

# Select the appropriate Dockerfile based on the architecture
if [ "$ARCH" == "arm64" ]; then
    export DOCKERFILE="Dockerfile_arm"
    export DB_IMAGE="arm64v8/postgres:16.3"
    export REDIS_IMAGE="arm64v8/redis:7.0"
else
    export DOCKERFILE="Dockerfile_i386"
    export DB_IMAGE="postgres:16.3"
    export REDIS_IMAGE="redis:7.0"
fi

# Execute the appropriate docker command based on the arguments
if [ "$COMPONENT" != "all" ]; then
    SERVICE="${PROJECT_NAME}_${COMPONENT}"
    CONTAINER="${PROJECT_NAME}-${COMPONENT}"
fi

case $ACTION in
    build)
        if [ "$COMPONENT" == "all" ]; then
            if [ "$ENVIRONMENT" == "local" ]; then
                for COMPONENT in s3 db cache; do
                    echo "$COMPONENT no need to build"
                done
                for COMPONENT in be fe ld px; do
                    SERVICE="${PROJECT_NAME}_${COMPONENT}"
                    docker compose -p ${PROJECT_NAME} stop $SERVICE
                    if [ "$COMPONENT" != "px" ]; then
                        docker compose -p ${PROJECT_NAME} rm -v -f $SERVICE
                        docker volume rm -f ${SERVICE}_node_modules
                        if [ "$COMPONENT" == "fe" ]; then
                            docker volume rm -f ${SERVICE}_next
                        fi
                        if [ "$COMPONENT" == "ld" ]; then
                            docker volume rm -f ${SERVICE}_next
                        fi
                    fi
                    docker compose -p ${PROJECT_NAME} build $SERVICE
                done
            else
                echo "Not allow all components build for non-local enviroments"
            fi
        else
            if [ "$ENVIRONMENT" == "local" ]; then
                docker compose -p ${PROJECT_NAME} stop $SERVICE
                if [ "$COMPONENT" != "px" ]; then
                    if [[ "$COMPONENT" == "s3" || "$COMPONENT" == "db" || "$COMPONENT" == "cache" ]]; then
                        echo "$COMPONENT no need to build"
                    else
                        docker compose -p ${PROJECT_NAME} rm -v -f $SERVICE
                        docker volume rm -f ${SERVICE}_node_modules
                        if [ "$COMPONENT" == "fe" ]; then
                            docker volume rm -f ${SERVICE}_next
                        fi
                        if [ "$COMPONENT" == "ld" ]; then
                            docker volume rm -f ${SERVICE}_next
                        fi
                    fi
                fi
            else
                docker rmi "${CONTAINER}:backup"
                docker tag "${CONTAINER}:latest" "${CONTAINER}:backup"
            fi
            docker compose -p ${PROJECT_NAME} build $SERVICE
        fi
        ;;
    up)
        if [ "$COMPONENT" == "all" ]; then
            if [ "$ENVIRONMENT" == "local" ]; then
                for COMPONENT in be fe ld px; do
                    SERVICE="${PROJECT_NAME}_${COMPONENT}"
                    IMAGE="${PROJECT_NAME}-${COMPONENT}:latest"
                    if ! docker images --format "{{.Repository}}:{{.Tag}}" | grep -w ${IMAGE}; then
                        docker compose -p ${PROJECT_NAME} stop $SERVICE
                        if [ "$COMPONENT" != "px" ]; then
                            docker compose -p ${PROJECT_NAME} rm -v -f $SERVICE
                            docker volume rm -f ${SERVICE}_node_modules
                            if [ "$COMPONENT" == "fe" ]; then
                                docker volume rm -f ${SERVICE}_next
                            fi
                            if [ "$COMPONENT" == "ld" ]; then
                                docker volume rm -f ${SERVICE}_next
                            fi
                        fi
                        docker compose -p ${PROJECT_NAME} build $SERVICE
                    fi
                done
                docker compose -p ${PROJECT_NAME} up -d --force-recreate
            else
                echo "Not allow all components up for non-local enviroments"
            fi
        else
            if [ "$ENVIRONMENT" != "local" ]; then
                docker compose -p ${PROJECT_NAME} -f cicd/$ENVIRONMENT/docker-compose.yml up -d $SERVICE --force-recreate
            else
                docker compose -p ${PROJECT_NAME} up -d $SERVICE --force-recreate
            fi
        fi
        ;;
    down)
        docker compose -p ${PROJECT_NAME} down
        ;;
    clean)
        docker image prune -f
        ;;
    prune)
        docker image prune -f
        for COMPONENT in be fe ld px; do
          IMAGE="${PROJECT_NAME}-${COMPONENT}:latest"
          docker rmi $IMAGE
        done
        ;;
    stop)
        if [ "$COMPONENT" == "all" ]; then
            docker compose -p ${PROJECT_NAME} stop
        else
            docker compose -p ${PROJECT_NAME} stop $SERVICE
        fi
        ;;
    restart)
        if [ "$COMPONENT" == "all" ]; then
            docker compose -p ${PROJECT_NAME} restart
        else
            docker compose -p ${PROJECT_NAME} restart $SERVICE
        fi
        ;;
    log)
        if [ "$COMPONENT" == "all" ]; then
            docker compose -p ${PROJECT_NAME} logs -f
        else
            docker compose -p ${PROJECT_NAME} logs -f $SERVICE
        fi
        ;;
    rm)
        if [ "$COMPONENT" == "all" ]; then
            docker compose -p ${PROJECT_NAME} rm -f
        else
            docker compose -p ${PROJECT_NAME} rm -f $SERVICE
        fi
        ;;
    exec)
        if [ "$COMPONENT" != "all" ]; then
            docker exec -it ${PROJECT_NAME}-${COMPONENT} /bin/bash
        else
            echo "Cannot exec into 'all' components. Please specify 'px' or 'bk' or 'fe' or 'ld' or 'db'."
            usage
        fi
        ;;
    *)
        usage
        ;;
esac
#!/bin/bash
CONTAINER="$1"
ENV=$2
CLUSTER="genworkflow-$2-$1-cluster"

aws configure set region ap-northeast-1
task_id=`aws ecs describe-tasks --cluster "$CLUSTER" --tasks $(aws ecs list-tasks --cluster "$CLUSTER" --desired-status RUNNING --query 'taskArns' --output text) --query 'tasks[*].[taskArn,createdAt]' --output text | sort -k2 -r | head -n1 | awk '{print $1}' | awk -F/ '{print $NF}'`
echo "Task ID: $task_id"
aws ecs execute-command --cluster "$CLUSTER" --container $CONTAINER --interactive --command "/bin/bash" --task $task_id

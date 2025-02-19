#!/bin/bash
set -e -x
ENVI=$1
if [ "$ENVI" == "dev" ]; then
  BRANCH="develop"
fi
cd /data/DotGen
git checkout $BRANCH
git fetch origin $BRANCH
LOCAL_COMMIT_HASH=$(git rev-parse HEAD)
REMOTE_COMMIT_HASH=$(git rev-parse origin/$BRANCH)
if [ "$LOCAL_COMMIT_HASH" != "$REMOTE_COMMIT_HASH" ]; then
  git pull origin $BRANCH
  COMMIT_HASH=$(git rev-parse HEAD)
else
  COMMIT_HASH=$LOCAL_COMMIT_HASH
fi
sed -i '/^COMMIT_HASH=/d' cicd/$ENVI/.env
echo "COMMIT_HASH=$COMMIT_HASH" >> cicd/$ENVI/.env

#!/bin/bash
set -e -x
ENVI=$1
cd /data/astro
echo "MIGRATION_JOB=enabled" >> cicd/$ENVI/.env
docker run --name astro-be-migration --rm --env-file /data/astro/cicd/$ENVI/.env astro-be
sed -i '/^MIGRATION_JOB=/d' cicd/$ENVI/.env
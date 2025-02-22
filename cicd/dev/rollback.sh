#!/bin/bash
set -e -x
COMP=$1
docker tag "astro-${COMP}:backup"  "astro-${COMP}:latest"
cd /data/astro
./dk.sh -e dev -c "$COMP" -a up

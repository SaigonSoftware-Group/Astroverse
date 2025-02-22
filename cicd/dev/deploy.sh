#!/bin/bash
set -e -x
COMP=$1
ACT=$2
cd /data/astro
./dk.sh -e dev -c "$COMP" -a "$ACT"

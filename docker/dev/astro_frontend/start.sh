#!/bin/bash
set -e

PLATFORM_CONFIGURATION=$(echo "$PLATFORM_CONFIGURATION" | base64 --decode | jq -r '.')
for key in $(echo "$PLATFORM_CONFIGURATION" | jq -r 'keys[]'); do
  value=$(echo "$PLATFORM_CONFIGURATION" | jq -r --arg key "$key" '.[$key]')
  export "$key"="$value"
done

if [[ ${APP_ENV} = "local" ]]; then
    yarn dev
else
    yarn start
fi
#!/bin/bash
set -e

API_CONFIGURATION=$(echo "$API_CONFIGURATION" | base64 --decode | jq -r '.')
for key in $(echo "$API_CONFIGURATION" | jq -r 'keys[]'); do
  value=$(echo "$API_CONFIGURATION" | jq -r --arg key "$key" '.[$key]')
  export "$key"="$value"
done

if [[ ${MIGRATION_JOB} = "enabled" ]]; then
    yarn migration:run
elif [[ ${APP_ENV} = "local" ]]; then
    yarn start:dev
else
    yarn start
fi
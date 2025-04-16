#!/bin/bash

if [ ! -f /password.txt ]; then
  echo "Password file not found!"
  exit 1
fi

# Create the account
ACCOUNT=$(geth --datadir /root/.ethereum account new --password /password.txt | grep -o '0x[0-9a-fA-F]\{40\}')

# Print the account address
echo "Created new account: $ACCOUNT"

# Update genesis.json with the new account address
sed -i "s/YOUR_ACCOUNT_ADDRESS_HERE/$ACCOUNT/g" /genesis.json

echo "Genesis file updated with the new account address"
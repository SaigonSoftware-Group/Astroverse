#!/bin/bash
# Initialize and start the Ethereum private network

# Check if we already have an account
# ACCOUNTS=$(geth --datadir /root/.ethereum account list | wc -l)

# if [ "$ACCOUNTS" -eq "0" ]; then
#   echo "No accounts found. Creating one..."
#   /scripts/create-account.sh
# fi

# Initialize the blockchain with genesis block
geth --datadir /root/.ethereum init /genesis.json

# Start the geth node
# geth --datadir /root/.ethereum \
#   --networkid 1234 \
#   --nodiscover \
#   --mine \
#   --miner.threads=1 \
#   --http \
#   --http.addr "0.0.0.0" \
#   --http.port 8545 \
#   --http.api "eth,net,web3,personal,miner,admin" \
#   --allow-insecure-unlock \
#   --unlock 0 \
#   --password /password.txt
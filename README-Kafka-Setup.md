# Kafka Integration Guide - Astroverse

## Quick Start
```bash
# Linux/WSL/macOS
bash scripts/start-kafka.sh

# Windows
start-kafka.bat
```

## Build Services
```bash
bash scripts/build/build-services.sh
```

## Test Integration  
```bash
bash scripts/test/test-compatibility.sh
```

## Troubleshooting
```bash
bash scripts/reset-environment.sh      # Reset environment
bash scripts/build/fix-issues.sh       # Fix build problems
bash scripts/check-docker.sh           # Check prerequisites
```

## Docker Prerequisites (WSL/Linux)
1. Enable Docker Desktop WSL integration
2. Restart WSL: `wsl --shutdown && wsl`
3. Verify: `docker --version && docker-compose --version`

## Architecture
- KRaft Mode (no Zookeeper needed)
- Services: Kafka + Redis + All microservices
- Network: astro-network
- Volumes: kafka-data, redis-data
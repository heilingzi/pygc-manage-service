#!/usr/bin/env bash
set -euo pipefail

APP_DIR="$(cd "$(dirname "$0")/.." && pwd)"

cd "$APP_DIR"

if [ ! -f deploy/.env ]; then
  cp deploy/.env.example deploy/.env
  echo "Created deploy/.env from deploy/.env.example. Please review it before production use."
fi

mvn -DskipTests package
docker compose --env-file deploy/.env up -d --build

echo "pygc-manage-service is starting on port configured by SERVICE_PORT."

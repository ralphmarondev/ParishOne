#!/usr/bin/env bash
set -euo pipefail

export JDBC_DATABASE_URL="${JDBC_DATABASE_URL:-jdbc:postgresql://localhost:5432/parish_one}"
export JDBC_DATABASE_USERNAME="${JDBC_DATABASE_USERNAME:-postgres}"
export JDBC_DATABASE_PASSWORD="${JDBC_DATABASE_PASSWORD:-postgres}"
export PORT="${PORT:-3333}"

echo "Starting ParishOne on port ${PORT}..."
./gradlew bootRun

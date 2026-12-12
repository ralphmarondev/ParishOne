#!/usr/bin/env bash
set -euo pipefail

# Clean up any accidental shell aliases from earlier attempts
unalias JDBC_DATABASE_URL JDBC_DATABASE_USERNAME JDBC_DATABASE_PASSWORD 2>/dev/null || true

# Export database environment variables (override if already set in environment)
export JDBC_DATABASE_URL="${JDBC_DATABASE_URL:-jdbc:postgresql://localhost:5432/parish_one}"
export JDBC_DATABASE_USERNAME="${JDBC_DATABASE_USERNAME:-postgres}"
export JDBC_DATABASE_PASSWORD="${JDBC_DATABASE_PASSWORD:-postgres}"

# Optional server port override (defaults to 3333 in application.yaml)
export PORT="${PORT:-3333}"

echo "Starting ParishOne server on port ${PORT}..."
./gradlew bootRun


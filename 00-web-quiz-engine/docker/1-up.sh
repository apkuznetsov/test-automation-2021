#!/usr/bin/env bash
# Requires JDK 17 + Maven on PATH (see AGENTS.md). Builds the app jar, then starts compose stack.
set -euo pipefail
cd "$(dirname "$0")/.."
# frontend bundle (Node 18): keeps the packaged jar self-contained UI-wise
npm ci --no-audit --no-fund
npx webpack --mode production
mvn -B -q package -DskipTests
cd docker
docker compose up -d --build
for i in $(seq 1 45); do
  code=$(curl -s -o /dev/null -w '%{http_code}' "http://localhost:8080/" || true)
  [ "$code" != "000" ] && break
  sleep 2
done
[ "$code" != "000" ] || { echo "app did not start responding on :8080" >&2; exit 1; }
echo "stack up: http://localhost:8080"

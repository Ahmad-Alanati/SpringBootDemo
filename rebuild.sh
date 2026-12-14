#!/usr/bin/env bash
# Rebuild the Docker image and restart the container.
set -euo pipefail

IMAGE="demo-app"
CONTAINER="demo"
PORT="8080"

# Always run from the folder this script lives in
cd "$(dirname "$0")"

echo "==> Building image '$IMAGE'..."
docker build -t "$IMAGE" .

echo "==> Removing old container (if any)..."
docker rm -f "$CONTAINER" 2>/dev/null || true

echo "==> Starting new container '$CONTAINER' on port $PORT..."
docker run -d --name "$CONTAINER" --restart unless-stopped \
  --network demo-net \
  -e DB_URL=jdbc:postgresql://demo-db:5432/demo \
  -p "$PORT:8080" "$IMAGE"

echo "==> Cleaning up old unused images..."
docker image prune -f >/dev/null

echo "==> Done! Showing logs (Ctrl+C to exit logs, app keeps running):"
docker logs -f "$CONTAINER"
#!/usr/bin/env bash
# Stop the app container. Pass --all to also stop the database.
#   ./stop.sh         stop the app
#   ./stop.sh --all   stop the app and the database
set -euo pipefail

CONTAINER="demo"
DB_CONTAINER="demo-db"

stop_container() {
  local name="$1"
  if [ "$(docker ps -q -f "name=^${name}$")" ]; then
    echo "==> Stopping '$name'..."
    docker stop "$name" >/dev/null
    echo "    '$name' stopped."
  else
    echo "==> '$name' is not running."
  fi
}

stop_container "$CONTAINER"

if [ "${1:-}" = "--all" ]; then
  stop_container "$DB_CONTAINER"
fi

echo "==> Done. Start again with: docker start $CONTAINER (or ./rebuild.sh to rebuild)"

#!/usr/bin/env bash
set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LOG_DIR="$SCRIPT_DIR/logs"

# Wait for an external process to exit after being killed (kill -0 works on Mac, Linux, Git Bash)
wait_for_exit() {
  local pid=$1
  local i
  for i in $(seq 1 20); do
    kill -0 "$pid" 2>/dev/null || return 0
    sleep 0.5
  done
  echo "Warning: process $pid did not exit within 10 seconds"
}

for SERVICE in customer-service account-service; do
  PID_FILE="$LOG_DIR/$SERVICE.pid"
  if [ -f "$PID_FILE" ]; then
    PID=$(cat "$PID_FILE")
    echo "=== Stopping $SERVICE (PID: $PID) ==="
    kill "$PID" 2>/dev/null || true
    wait_for_exit "$PID"
    rm -f "$PID_FILE"
  else
    echo "=== $SERVICE: no PID file found (already stopped?) ==="
  fi
done

echo "=== Stopping PostgreSQL and removing containers ==="
docker compose -f "$SCRIPT_DIR/docker-compose.yml" down

echo "=== Done ==="

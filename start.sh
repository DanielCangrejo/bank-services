#!/usr/bin/env bash
set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LOG_DIR="$SCRIPT_DIR/logs"

mkdir -p "$LOG_DIR"

# OS-aware Maven wrapper
case "$OSTYPE" in
  msys*|cygwin*|win32*) MVNW="$SCRIPT_DIR/mvnw.cmd" ;;
  *)                    MVNW="$SCRIPT_DIR/mvnw" ;;
esac

echo "=== Starting PostgreSQL ==="
docker compose -f "$SCRIPT_DIR/docker-compose.yml" up -d

echo "=== Waiting for PostgreSQL to be healthy ==="
until docker compose -f "$SCRIPT_DIR/docker-compose.yml" ps postgres | grep -q "healthy"; do
  printf '.'
  sleep 1
done
echo " ready."

echo "=== Building services (skipping tests) ==="
"$MVNW" -f "$SCRIPT_DIR/pom.xml" clean package -DskipTests

echo "=== Starting customer-service (port 8081) ==="
java -jar "$SCRIPT_DIR/customer-service/target/customer-service-1.0.0.jar" \
  > "$LOG_DIR/customer-service.log" 2>&1 &
CUSTOMER_PID=$!
echo $CUSTOMER_PID > "$LOG_DIR/customer-service.pid"

echo "=== Starting account-service (port 8083) ==="
java -jar "$SCRIPT_DIR/account-service/target/account-service-1.0.0.jar" \
  > "$LOG_DIR/account-service.log" 2>&1 &
ACCOUNT_PID=$!
echo $ACCOUNT_PID > "$LOG_DIR/account-service.pid"

echo ""
echo "Services started:"
echo "  customer-service → http://localhost:8081  (PID: $CUSTOMER_PID)"
echo "  account-service  → http://localhost:8083  (PID: $ACCOUNT_PID)"
echo ""
echo "Swagger UIs:"
echo "  customer-service → http://localhost:8081/swagger-ui.html"
echo "  account-service  → http://localhost:8083/swagger-ui.html"
echo ""
echo "Logs: $LOG_DIR/"
echo "Press CTRL+C to stop the Java services (Postgres keeps running)."
echo "Run ./stop.sh to stop everything including Postgres."

_cleaned=0
cleanup() {
  [[ $_cleaned -eq 1 ]] && return
  _cleaned=1
  echo ""
  echo "=== Stopping Java services ==="
  kill "$CUSTOMER_PID" "$ACCOUNT_PID" 2>/dev/null || true
  wait "$CUSTOMER_PID" "$ACCOUNT_PID" 2>/dev/null || true
  rm -f "$LOG_DIR/customer-service.pid" "$LOG_DIR/account-service.pid"
  echo "Java services stopped. Postgres still running — use ./stop.sh to shut it down."
}

trap cleanup EXIT INT TERM

wait "$CUSTOMER_PID" "$ACCOUNT_PID"

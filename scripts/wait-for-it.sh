#!/bin/bash
# wait-for-it.sh - Wait for a host:port to be ready
# Usage: ./wait-for-it.sh host:port -t timeout -- command

TIMEOUT=60
HOST=""
PORT=""
CMD=""

usage() {
    echo "Usage: $0 host:port -t timeout -- command"
    exit 1
}

while [[ $# -gt 0 ]]; do
    case "$1" in
        *:* )
            HOST="${1%:*}"
            PORT="${1##*:}"
            shift
            ;;
        -t)
            TIMEOUT="$2"
            shift 2
            ;;
        --)
            shift
            CMD="$@"
            break
            ;;
        *)
            usage
            ;;
    esac
done

if [ -z "$HOST" ] || [ -z "$PORT" ]; then
    echo "Error: host:port is required"
    usage
fi

echo "Waiting for $HOST:$PORT (timeout: ${TIMEOUT}s)..."

START_TIME=$(date +%s)
while true; do
    if nc -z "$HOST" "$PORT" 2>/dev/null; then
        echo "$HOST:$PORT is available!"
        break
    fi

    CURRENT_TIME=$(date +%s)
    ELAPSED=$((CURRENT_TIME - START_TIME))

    if [ $ELAPSED -ge $TIMEOUT ]; then
        echo "Timeout: $HOST:$PORT not available after ${TIMEOUT}s"
        exit 1
    fi

    sleep 1
done

if [ -n "$CMD" ]; then
    exec $CMD
fi

#!/usr/bin/env bash
# Start the task manager with Compose and use it: health, docs, then the main API flows.
#
#   bash .github/scripts/smoke.sh     (from the repository; needs Docker)
set -euo pipefail
here=$(cd "$(dirname "$0")" && pwd)
cd "$here/../../02-task-management"

finish() {
    rc=$?
    [ "$rc" -ne 0 ] && docker compose ps -a && docker compose logs --tail 80 backend frontend
    docker compose down -v >/dev/null 2>&1 || true
    exit "$rc"
}
trap finish EXIT

wait_for() {
    for _ in $(seq 1 120); do
        if curl -fsS -m 5 -o /dev/null "$1" 2>/dev/null; then
            echo "ok   $1"
            return 0
        fi
        sleep 2
    done
    echo "FAIL $1"
    return 1
}

docker compose up -d --build
wait_for http://localhost:8080/actuator/health
wait_for http://localhost:3000
wait_for http://localhost:3000/projects # client-side route served by nginx
wait_for http://localhost:8080/api-docs
wait_for http://localhost:8080/swagger-ui/index.html

bash "$here/taskflow.sh" http://localhost:8080

#!/usr/bin/env bash
# Start the task manager with Compose and use it: health, docs, sign-up, roles.
#
#   bash .github/scripts/smoke.sh     (from the repository; needs Docker)
set -euo pipefail
cd "$(dirname "$0")/../../02-task-management"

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

# register <name> <json-extra>: prints the role the new account got.
register() {
    curl -fsS -H 'Content-Type: application/json' http://localhost:8080/api/auth/register \
        -d "{\"username\":\"$1\",\"email\":\"$1@example.com\",\"password\":\"smoke-test-pw\",\"fullName\":\"Smoke $1\"$2}" |
        grep -o '"role":"[A-Z]*"' | cut -d'"' -f4
}

docker compose up -d --build
wait_for http://localhost:8080/actuator/health
wait_for http://localhost:3000
wait_for http://localhost:3000/projects # client-side route served by nginx
wait_for http://localhost:8080/api-docs
wait_for http://localhost:8080/swagger-ui/index.html

first=$(register first '')
second=$(register second ',"role":"ADMIN"')
echo "first account: $first, second account asking for ADMIN: $second"
[ "$first" = ADMIN ] && [ "$second" = USER ]

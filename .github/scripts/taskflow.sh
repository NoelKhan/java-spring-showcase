#!/usr/bin/env bash
# Exercise the task manager's main flows against a running backend (used by smoke.sh).
#   taskflow.sh <base-url>   e.g. http://localhost:8080
# Registers its own accounts, so the first one must become the admin (fresh database).
set -euo pipefail
base=${1:?base url}
json='Content-Type: application/json'
field() { sed -E "s/.*\"$1\":(\"([^\"]*)\"|([0-9]+)).*/\2\3/"; }
call() { # <method> <path> <token> [body] -> prints body, fails on non-2xx
    local out code
    out=$(curl -sS -X "$1" -H "$json" -H "Authorization: Bearer $3" "$base$2" ${4:+-d "$4"} -w '\n%{http_code}')
    code=${out##*$'\n'}
    out=${out%$'\n'*}
    if [ "${code:0:1}" != 2 ]; then
        echo "FAIL $1 $2 -> $code: ${out:0:300}" >&2
        return 1
    fi
    printf '%s' "$out"
}
register() {
    curl -sS -H "$json" "$base/api/auth/register" \
        -d "{\"username\":\"$1\",\"email\":\"$1@example.com\",\"password\":\"flow-test-pw\",\"fullName\":\"Flow $1\"$2}"
}

admin=$(register flowadmin '')
echo "$admin" | grep -q '"role":"ADMIN"' || { echo "first account is not admin: $admin"; exit 1; }
admin_token=$(echo "$admin" | field token)
user=$(register flowuser ',"role":"ADMIN"')
echo "$user" | grep -q '"role":"USER"' || { echo "second account got a role it asked for: $user"; exit 1; }
user_token=$(echo "$user" | field token)
user_id=$(echo "$user" | field userId)
echo "ok   sign-up: first account admin, later ones users"

me=$(call GET /api/users/me "$user_token")
echo "$me" | grep -q flowuser; echo "ok   GET /api/users/me"
code=$(curl -s -o /dev/null -w '%{http_code}' -X PUT -H "$json" -H "Authorization: Bearer $user_token" \
    "$base/api/users/$user_id" -d '{"role":"ADMIN"}')
[ "$code" = 403 ]; echo "ok   a user can't promote themselves (403)"

project=$(call POST /api/projects "$admin_token" "{\"name\":\"Flow project\",\"startDate\":\"2026-01-05\",\"endDate\":\"2026-02-01\",\"memberIds\":[$user_id]}")
project_id=$(echo "$project" | field id)
echo "ok   POST /api/projects (id $project_id)"
call GET "/api/projects/$project_id" "$user_token" >/dev/null; echo "ok   GET /api/projects/{id}"
call GET /api/projects/overdue "$admin_token" >/dev/null; echo "ok   GET /api/projects/overdue"
call GET "/api/projects/search?query=Flow" "$admin_token" >/dev/null; echo "ok   GET /api/projects/search"

task=$(call POST /api/tasks "$admin_token" "{\"title\":\"Flow task\",\"projectId\":$project_id,\"assigneeId\":$user_id,\"priority\":\"HIGH\",\"status\":\"TODO\"}")
task_id=$(echo "$task" | field id)
echo "ok   POST /api/tasks (id $task_id)"
call PATCH "/api/tasks/$task_id/status?status=IN_PROGRESS" "$user_token" >/dev/null; echo "ok   PATCH /api/tasks/{id}/status"
call GET /api/tasks/my-tasks "$user_token" | grep -q 'Flow task'; echo "ok   GET /api/tasks/my-tasks"
call GET "/api/tasks/search?query=Flow" "$user_token" >/dev/null; echo "ok   GET /api/tasks/search"
call GET /api/tasks/overdue "$user_token" >/dev/null; echo "ok   GET /api/tasks/overdue"

call POST /api/comments "$user_token" "{\"taskId\":$task_id,\"content\":\"On it\"}" >/dev/null; echo "ok   POST /api/comments"
call GET "/api/comments/task/$task_id" "$admin_token" | grep -q 'On it'; echo "ok   GET /api/comments/task/{id}"
call GET "/api/comments/task/$task_id/recent" "$admin_token" | grep -q 'On it'; echo "ok   GET /api/comments/task/{id}/recent"
call GET "/api/comments/author/$user_id" "$admin_token" | grep -q 'On it'; echo "ok   GET /api/comments/author/{id}"
echo "all flows ok"

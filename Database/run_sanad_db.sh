#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
CONTAINER="sanad-sqlserver"
GUI_SCRIPT="$SCRIPT_DIR/D2/sanad_gui.py"
QUERIES_SQL="$SCRIPT_DIR/D2/sanad_queries.sql"

if [[ -x "$REPO_ROOT/.venv/bin/python" ]]; then
    PYTHON="$REPO_ROOT/.venv/bin/python"
else
    PYTHON="python3"
fi

ensure_docker() {
    if docker info >/dev/null 2>&1; then
        return 0
    fi
    echo "Starting Docker service..."
    if [[ -t 0 ]]; then
        sudo systemctl start docker
    elif command -v pkexec >/dev/null 2>&1; then
        pkexec systemctl start docker
    else
        echo "Docker is stopped. Run: sudo systemctl start docker" >&2
        exit 1
    fi
}

get_password() {
    if [[ -n "${SANAD_DB_PASSWORD:-}" ]]; then
        printf '%s' "$SANAD_DB_PASSWORD"
        return 0
    fi
    local pwd
    pwd="$(docker inspect -f '{{range .Config.Env}}{{println .}}{{end}}' "$CONTAINER" \
        | grep -E '^(MSSQL_SA_PASSWORD|SA_PASSWORD)=' | head -n 1 | cut -d= -f2-)"
    if [[ -z "$pwd" ]]; then
        echo "Could not read SA password from container '$CONTAINER'." >&2
        exit 1
    fi
    printf '%s' "$pwd"
}

start_container() {
    ensure_docker
    if ! docker container inspect "$CONTAINER" >/dev/null 2>&1; then
        echo "Container '$CONTAINER' not found." >&2
        exit 1
    fi
    if [[ "$(docker inspect -f '{{.State.Running}}' "$CONTAINER")" != "true" ]]; then
        echo "Starting container $CONTAINER..."
        docker start "$CONTAINER" >/dev/null
    fi
}

wait_for_sql() {
    local pwd="$1"
    echo "Waiting for SQL Server (SanadDB)..."
    SANAD_DB_SERVER="localhost,1433" \
    SANAD_DB_NAME="SanadDB" \
    SANAD_DB_USER="sa" \
    SANAD_DB_PASSWORD="$pwd" \
    "$PYTHON" - <<'PY'
import os, sys, time, pyodbc

pwd = os.environ["SANAD_DB_PASSWORD"].replace("}", "}}")
conn_str = (
    "DRIVER={ODBC Driver 18 for SQL Server};"
    f"SERVER={os.environ['SANAD_DB_SERVER']};"
    f"DATABASE={os.environ['SANAD_DB_NAME']};"
    f"UID={os.environ['SANAD_DB_USER']};"
    f"PWD={{{pwd}}};"
    "Encrypt=yes;TrustServerCertificate=yes;"
)
for _ in range(30):
    try:
        with pyodbc.connect(conn_str, timeout=2) as conn:
            conn.cursor().execute("SELECT 1")
        print("SQL Server is ready.")
        sys.exit(0)
    except Exception:
        time.sleep(1)
print("Timed out waiting for SQL Server.", file=sys.stderr)
sys.exit(1)
PY
}

usage() {
    cat <<EOF
Usage: $(basename "$0") [command]

Commands:
  start      Start Docker/SQL Server and open the Sanad GUI (default)
  up         Start Docker/SQL Server only (for VS Code SQL Server extension)
  stop       Stop the $CONTAINER container
  status     Show Docker and $CONTAINER status
  queries    Run all queries in D2/sanad_queries.sql via sqlcmd
  pass       Print the SA password for pasting into VS Code
  help       Show this help message
EOF
}

cmd="${1:-start}"

case "$cmd" in
    start)
        start_container
        pwd="$(get_password)"
        wait_for_sql "$pwd"
        echo "Launching Sanad GUI..."
        SANAD_DB_SERVER="localhost,1433" \
        SANAD_DB_NAME="SanadDB" \
        SANAD_DB_USER="sa" \
        SANAD_DB_PASSWORD="$pwd" \
        exec "$PYTHON" "$GUI_SCRIPT"
        ;;
    up)
        start_container
        pwd="$(get_password)"
        wait_for_sql "$pwd"
        ;;
    stop)
        if docker info >/dev/null 2>&1; then
            docker stop "$CONTAINER"
        else
            echo "Docker is not running."
        fi
        ;;
    status)
        if ! docker info >/dev/null 2>&1; then
            echo "Docker: stopped"
            exit 0
        fi
        echo "Docker: running"
        docker ps -a --filter "name=^/${CONTAINER}$" --format "Container: {{.Names}} | {{.Status}}"
        ;;
    queries)
        start_container
        pwd="$(get_password)"
        wait_for_sql "$pwd"
        docker exec -i "$CONTAINER" /opt/mssql-tools18/bin/sqlcmd \
            -S localhost -U sa -P "$pwd" -C -d SanadDB < "$QUERIES_SQL"
        ;;
    pass)
        ensure_docker
        get_password
        echo
        ;;
    -h|--help|help)
        usage
        ;;
    *)
        echo "Unknown command: $cmd" >&2
        usage >&2
        exit 1
        ;;
esac

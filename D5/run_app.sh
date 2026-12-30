#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
APP_DIR="$SCRIPT_DIR/03_Sanad_Java_App"

cd "$APP_DIR"

compile() {
    mkdir -p out
    javac -cp "lib/*" -d out $(find view domain dataaccess SanadApp.java -name "*.java")
}

cmd="${1:-run}"

case "$cmd" in
    run)
        compile
        exec java -cp "out:lib/*" SanadApp
        ;;
    build)
        compile
        echo "Compiled successfully into $APP_DIR/out"
        ;;
    clean)
        rm -rf out sanad.db
        echo "Cleaned out/ and sanad.db"
        ;;
    -h|--help|help)
        echo "Usage: $(basename "$0") [run|build|clean]"
        ;;
    *)
        echo "Unknown command: $cmd" >&2
        echo "Usage: $(basename "$0") [run|build|clean]" >&2
        exit 1
        ;;
esac

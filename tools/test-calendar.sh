#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
: "${DEPS:?Set DEPS to absolute dependency directory from fetch-deps.sh}"
CP="$DEPS/kollavarsham-core.jar:$DEPS/kollavarsham-locale.jar:$DEPS/kollavarsham-astronomy.jar:$DEPS/kotlin-stdlib.jar"
OUT="$(mktemp -d)"
trap 'rm -rf "$OUT"' EXIT
java -jar "$DEPS/ecj.jar" -17 -encoding UTF-8 -cp "$CP" -d "$OUT" app/src/main/java/in/aswin/malayalamclock/CalendarText.java tests/CalendarTest.java
java -cp "$OUT:$CP" CalendarTest

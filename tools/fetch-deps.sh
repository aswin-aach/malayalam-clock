#!/usr/bin/env bash
set -euo pipefail
DEST="${1:-$PWD/deps}"
mkdir -p "$DEST"
BASE=https://repo.maven.apache.org/maven2
for module in core astronomy locale; do
    name="kollavarsham-$module"
    curl -fL --retry 2 "$BASE/io/github/anjalymsajeev/$name/0.2.0-alpha01/$name-0.2.0-alpha01.jar" -o "$DEST/$name.jar"
done
curl -fL --retry 2 "$BASE/org/jetbrains/kotlin/kotlin-stdlib/2.0.21/kotlin-stdlib-2.0.21.jar" -o "$DEST/kotlin-stdlib.jar"
curl -fL --retry 2 "$BASE/org/eclipse/jdt/ecj/3.39.0/ecj-3.39.0.jar" -o "$DEST/ecj.jar"

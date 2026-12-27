#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
: "${ANDROID_JAR:?Set ANDROID_JAR to API 35 android.jar}"
: "${BUILD_TOOLS:?Set BUILD_TOOLS to Android SDK build-tools/35.0.0}"
: "${DEPS:?Set DEPS to absolute directory containing ecj.jar and dependency jars}"
: "${KEYSTORE:?Set KEYSTORE to the test signing key (absolute path)}"
OUT="${OUT:-$PWD/direct-build}"
mkdir -p "$OUT"
OUT="$(realpath "$OUT")"
mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex" "$OUT/resources/io/github/anjalymsajeev/kollavarsham/core/boundary"
CP="$DEPS/kollavarsham-core.jar:$DEPS/kollavarsham-locale.jar:$DEPS/kollavarsham-astronomy.jar:$DEPS/kotlin-stdlib.jar"
"$BUILD_TOOLS/aapt2" compile --dir app/src/main/res -o "$OUT/res.zip"
"$BUILD_TOOLS/aapt2" link --debug-mode -I "$ANDROID_JAR" --manifest app/src/main/AndroidManifest.xml --java "$OUT/gen" -A app/src/main/assets -o "$OUT/base.apk" "$OUT/res.zip"
mapfile -t sources < <(find "$OUT/gen" app/src/main/java -name '*.java')
java -jar "$DEPS/ecj.jar" -8 -encoding UTF-8 -bootclasspath "$ANDROID_JAR" -cp "$CP" -d "$OUT/classes" "${sources[@]}"
mapfile -t classes < <(find "$OUT/classes" -name '*.class')
"$BUILD_TOOLS/d8" --min-api 31 --lib "$ANDROID_JAR" --output "$OUT/dex" "${classes[@]}" "$DEPS/kollavarsham-core.jar" "$DEPS/kollavarsham-astronomy.jar" "$DEPS/kollavarsham-locale.jar" "$DEPS/kotlin-stdlib.jar"
unzip -p "$DEPS/kollavarsham-core.jar" io/github/anjalymsajeev/kollavarsham/core/boundary/verified-overrides.csv > "$OUT/resources/io/github/anjalymsajeev/kollavarsham/core/boundary/verified-overrides.csv"
(cd "$OUT/resources" && unzip -oq "$DEPS/kotlin-stdlib.jar" '*.kotlin_builtins')
cp "$OUT/base.apk" "$OUT/unsigned.apk"
(cd "$OUT/dex" && zip -q "$OUT/unsigned.apk" classes*.dex)
(cd "$OUT/resources" && zip -q -r "$OUT/unsigned.apk" io kotlin)
"$BUILD_TOOLS/zipalign" -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
if [ ! -f "$KEYSTORE" ]; then
    keytool -genkeypair -keystore "$KEYSTORE" -storepass android -keypass android -alias androiddebugkey -dname 'CN=Android Debug,O=Android,C=US' -keyalg RSA -keysize 2048 -validity 10000
fi
"$BUILD_TOOLS/apksigner" sign --v2-signing-enabled true --v3-signing-enabled true --v4-signing-enabled false --ks "$KEYSTORE" --ks-pass pass:android --key-pass pass:android --out "$OUT/MalayalamClock-0.1.0-debug.apk" "$OUT/aligned.apk"
"$BUILD_TOOLS/apksigner" verify --verbose --print-certs "$OUT/MalayalamClock-0.1.0-debug.apk"
"$BUILD_TOOLS/zipalign" -c -p 4 "$OUT/MalayalamClock-0.1.0-debug.apk"

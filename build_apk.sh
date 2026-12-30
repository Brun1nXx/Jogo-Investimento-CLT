#!/usr/bin/env bash
# Build manual sem Gradle: compila Java, empacota recursos, gera DEX, alinha e assina.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/home/user/toolchain/android-sdk}}"
if [[ -z "${JAVA_HOME:-}" && -d /home/user/toolchain/extract/jdk-17.0.20.1+1 ]]; then
  export JAVA_HOME=/home/user/toolchain/extract/jdk-17.0.20.1+1
fi
: "${JAVA_HOME:?Defina JAVA_HOME ou instale o JDK 17}"
export PATH="$JAVA_HOME/bin:$PATH"

BUILD_TOOLS="$SDK/build-tools/34.0.0"
ANDROID_JAR="$SDK/platforms/android-34/android.jar"
AAPT2="$BUILD_TOOLS/aapt2"
D8="$BUILD_TOOLS/d8"
ZIPALIGN="$BUILD_TOOLS/zipalign"
APKSIGNER="$BUILD_TOOLS/apksigner"
BUILD="$ROOT/build/manual"

for file in "$ANDROID_JAR" "$AAPT2" "$D8" "$ZIPALIGN" "$APKSIGNER"; do
  if [[ ! -e "$file" ]]; then
    echo "Ferramenta não encontrada: $file" >&2
    exit 1
  fi
done

rm -rf "$BUILD"
mkdir -p "$BUILD"/{compiled,generated,classes,dex} "$ROOT/.signing"

"$AAPT2" compile --dir "$ROOT/app/src/main/res" -o "$BUILD/compiled/res.zip"
"$AAPT2" link \
  -o "$BUILD/base.apk" \
  -I "$ANDROID_JAR" \
  --manifest "$ROOT/app/src/main/AndroidManifest.xml" \
  --java "$BUILD/generated" \
  --min-sdk-version 23 \
  --target-sdk-version 34 \
  --version-code 4 \
  --version-name "4.0" \
  "$BUILD/compiled/res.zip"

mapfile -t JAVA_SOURCES < <(find "$ROOT/app/src/main/java" "$BUILD/generated" -name '*.java' -print | sort)
"$JAVA_HOME/bin/javac" -encoding UTF-8 -Xlint:-options -source 8 -target 8 \
  -classpath "$ANDROID_JAR" \
  -d "$BUILD/classes" "${JAVA_SOURCES[@]}"

mapfile -t CLASS_FILES < <(find "$BUILD/classes" -name '*.class' -print | sort)
"$D8" --lib "$ANDROID_JAR" --output "$BUILD/dex" "${CLASS_FILES[@]}"
cp "$BUILD/base.apk" "$BUILD/unsigned.apk"
(cd "$BUILD/dex" && zip -q "$BUILD/unsigned.apk" classes.dex)
"$ZIPALIGN" -f 4 "$BUILD/unsigned.apk" "$BUILD/aligned.apk"

KEYSTORE="$ROOT/.signing/debug.keystore"
if [[ ! -f "$KEYSTORE" ]]; then
  "$JAVA_HOME/bin/keytool" -genkeypair -noprompt \
    -keystore "$KEYSTORE" -storepass android -keypass android \
    -alias rico -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Rico CLT, OU=Demo, O=Rico CLT, L=Campo Grande, ST=MS, C=BR"
fi
"$APKSIGNER" sign \
  --ks "$KEYSTORE" --ks-key-alias rico \
  --ks-pass pass:android --key-pass pass:android \
  --out "$BUILD/RicoCLT.apk" "$BUILD/aligned.apk"
"$APKSIGNER" verify --verbose "$BUILD/RicoCLT.apk"
cp "$BUILD/RicoCLT.apk" "$ROOT/RicoCLT.apk"

"$AAPT2" dump badging "$ROOT/RicoCLT.apk" > "$BUILD/badging.txt"
head -8 "$BUILD/badging.txt"
echo "APK pronto: $ROOT/RicoCLT.apk"

#!/usr/bin/env bash
# Executa os testes das regras sem precisar de um aparelho Android.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
if [[ -z "${JAVA_HOME:-}" && -d /home/user/toolchain/extract/jdk-17.0.20.1+1 ]]; then
  export JAVA_HOME=/home/user/toolchain/extract/jdk-17.0.20.1+1
fi
: "${JAVA_HOME:?Defina JAVA_HOME ou instale o JDK 17}"
BUILD="$ROOT/build/tests"
rm -rf "$BUILD"
mkdir -p "$BUILD"
mapfile -t SOURCES < <(find "$ROOT/app/src/main/java/br/com/rico/clt" "$ROOT/tests" -name '*.java' \
  ! -path '*/ui/*' ! -name 'MainActivity.java' ! -name 'MarketChartView.java' -print | sort)
"$JAVA_HOME/bin/javac" -encoding UTF-8 -d "$BUILD" "${SOURCES[@]}"
"$JAVA_HOME/bin/java" -cp "$BUILD" br.com.rico.clt.GameStateTest

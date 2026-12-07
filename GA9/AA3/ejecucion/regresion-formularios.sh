#!/bin/bash
set -euo pipefail
cd "$GITHUB_WORKSPACE/GA8/AA2-EV02/MotoCore_Android"
set +e
./gradlew --no-daemon :app:connectedDebugAndroidTest -PmotocoreApiBaseUrl=http://127.0.0.1:18888/api --rerun-tasks 2>&1 | tee evidencia-regresion/gradle-espresso.log
result=${PIPESTATUS[0]}
set -e
for file in I003-M010-formulario-corregido.png I004-M010-formulario-corregido.png; do
  if ! adb pull "/sdcard/Download/$file" "evidencia-regresion/$file" || ! file "evidencia-regresion/$file" | grep -q "PNG image"; then
    rm -f "evidencia-regresion/$file"
    result=1
  fi
done
exit "$result"

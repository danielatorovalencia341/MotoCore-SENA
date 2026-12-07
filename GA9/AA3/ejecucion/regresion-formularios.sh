#!/bin/bash
set -euo pipefail
cd "$GITHUB_WORKSPACE/GA8/AA2-EV02/MotoCore_Android"
set +e
./gradlew --no-daemon :app:connectedDebugAndroidTest -PmotocoreApiBaseUrl=http://127.0.0.1:18888/api --rerun-tasks 2>&1 | tee evidencia-regresion/gradle-espresso.log
result=${PIPESTATUS[0]}
set -e
for file in I003-M010-formulario-corregido.png I004-M010-formulario-corregido.png; do
  if ! adb exec-out run-as com.motocore.mobile cat "files/$file" > "evidencia-regresion/$file"; then
    rm -f "evidencia-regresion/$file"
  fi
done
exit "$result"

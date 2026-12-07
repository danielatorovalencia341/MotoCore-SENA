#!/bin/bash
set -euo pipefail
cd "$GITHUB_WORKSPACE"
mkdir -p evidencia-movil/{logs,video}
apk=${MOTOCORE_APK:-GA9/AA3/ejecucion/MotoCore-1.1.apk}
{
  date -Iseconds
  adb version
  adb shell getprop ro.build.version.sdk
  sha256sum "$apk"
} | tee evidencia-movil/logs/ambiente-movil.log
adb shell settings put system show_password 0
adb shell settings put secure show_ime_with_hard_keyboard 1
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
adb shell input keyevent 82
adb install "$apk"
sleep 5
(
  for part in $(seq 1 8); do
    adb shell screenrecord --size 720x1280 --bit-rate 1500000 --time-limit 150 "/sdcard/ga9-$part.mp4" || true
    adb pull "/sdcard/ga9-$part.mp4" "evidencia-movil/video/Movil-parte-$part.mp4" || true
    test -f evidencia-movil/terminado && break
  done
) > evidencia-movil/logs/grabacion.log 2>&1 &
recorder=$!
set +e
python -u GA9/AA3/ejecucion/manual_qa.py --results evidencia-movil "$@" 2>&1 | tee evidencia-movil/logs/manual-android.log
code=${PIPESTATUS[0]}
set -e
touch evidencia-movil/terminado
adb shell 'pkill -INT screenrecord' || true
wait "$recorder" || true
rm evidencia-movil/terminado
exit "$code"

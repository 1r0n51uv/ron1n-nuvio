#!/usr/bin/env bash
# Gradle nel container (JDK 17 + SDK 36 + NDK), come ron1n-tv. Le uscite di build vanno nel volume Docker
# (disco grande), non nella cartella: il disco di sistema ha poco spazio.
#
# Il container resta acceso (ron1n-fork-gradle) e Gradle gira col daemon: la seconda build in poi
# riusa la JVM già scaldata e lo stato dei file, invece di ripartire da zero ogni volta.
# Il daemon si spegne da solo dopo un'ora senza build (libera la RAM); `tools/gradle.sh --stop`
# spegne daemon e container.
# Uso: tools/gradle.sh :app:assembleFullDebug -PronAppId=it.ron1n.tv.fork
set -euo pipefail
cd "$(dirname "$0")/.."
IMAGE=ron1n/android-builder:36-ndk
NAME=ron1n-fork-gradle
if [ "${1:-}" = "--stop" ]; then
  docker exec "$NAME" ./gradlew --stop >/dev/null 2>&1 || true
  docker rm -f "$NAME" >/dev/null 2>&1 || true
  exit 0
fi
docker image inspect "$IMAGE" >/dev/null 2>&1 || docker build -t "$IMAGE" -f tools/builder/Dockerfile.ndk tools/builder
if [ "$(docker inspect -f '{{.State.Running}}' "$NAME" 2>/dev/null)" != "true" ]; then
  docker rm -f "$NAME" >/dev/null 2>&1 || true
  docker volume create ron1n-gradle >/dev/null
  # Sorgenti OpenVPN e uscite della VPN (600 MB) in un volume: il disco di sistema ha poco spazio.
  docker volume create ron1n-fork-vpnbuild >/dev/null
  KEYSTORE="${RON1N_DEBUG_KEYSTORE:-$HOME/.android/debug.keystore}"
  KEY_ARGS=()
  # La stessa chiave di debug di ron1n-tv (non se ne crea una nuova): il fork firma con quella.
  [ -f "$KEYSTORE" ] && KEY_ARGS=(-v "$KEYSTORE":/keys/debug.keystore:ro \
    -e NUVIO_RELEASE_STORE_FILE=/keys/debug.keystore -e NUVIO_RELEASE_KEY_ALIAS=androiddebugkey \
    -e NUVIO_RELEASE_KEY_PASSWORD=android -e NUVIO_RELEASE_STORE_PASSWORD=android)
  docker run -d --name "$NAME" --init -u "$(id -u):$(id -g)" -e HOME=/tmp "${KEY_ARGS[@]}" \
    -v "$PWD":/work -v ron1n-fork-vpnbuild:/work/vpn-android/build -v ron1n-gradle:/gradle -w /work \
    "$IMAGE" sleep infinity >/dev/null
fi
exec docker exec "$NAME" ./gradlew --daemon -I /work/tools/builder/build-dir.init.gradle \
  -Dorg.gradle.daemon.idletimeout=3600000 \
  -Dorg.gradle.jvmargs="-Xmx5g -XX:MaxMetaspaceSize=1g -Dfile.encoding=UTF-8" \
  -Pkotlin.compiler.execution.strategy=in-process -Pkotlin.build.report.output=file -Pkotlin.build.report.file.output_dir=/gradle/kotlin-reports -Dorg.gradle.workers.max=1 "$@"

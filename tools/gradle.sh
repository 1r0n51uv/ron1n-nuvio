#!/usr/bin/env bash
# Gradle nel container (JDK 17 + SDK 36 + NDK), come ron1n-tv. Le uscite di build vanno nel volume Docker
# (disco grande), non nella cartella: il disco di sistema ha poco spazio.
# Uso: tools/gradle.sh :app:assembleFullDebug -PronAppId=it.ron1n.tv.fork
set -euo pipefail
cd "$(dirname "$0")/.."
IMAGE=ron1n/android-builder:36-ndk
docker image inspect "$IMAGE" >/dev/null 2>&1 || docker build -t "$IMAGE" -f tools/builder/Dockerfile.ndk tools/builder
docker volume create ron1n-gradle >/dev/null
KEYSTORE="${RON1N_DEBUG_KEYSTORE:-$HOME/.android/debug.keystore}"
KEY_ARGS=()
[ -f "$KEYSTORE" ] && KEY_ARGS=(-v "$KEYSTORE":/keys/debug.keystore:ro)
INIT=$(mktemp --suffix=.gradle)
cat > "$INIT" <<'GRADLE'
allprojects { layout.buildDirectory.set(new File("/gradle/fork-build/" + (project.path == ":" ? "root" : project.path.replace(":", "_")))) }
GRADLE
trap 'rm -f "$INIT"' EXIT
exec docker run --rm -u "$(id -u):$(id -g)" -e HOME=/tmp "${KEY_ARGS[@]}" \
  -v "$PWD":/work -v ron1n-gradle:/gradle -v "$INIT":/init.gradle:ro -w /work "$IMAGE" ./gradlew --no-daemon -I /init.gradle "$@"

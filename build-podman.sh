#!/usr/bin/env bash
# Allows for easier builds using musl
# Usage: ./build-podman.sh [extra gradle args]     e.g. ./build-podman.sh clean build --info
set -euo pipefail

cd "$(dirname "$(readlink -f "$0")")"

IMAGE="${JDK_IMAGE:-docker.io/library/eclipse-temurin:21-jdk}"
CACHE_DIR="$PWD/.gradle-podman" 
mkdir -p "$CACHE_DIR"

if ! command -v podman >/dev/null; then
    echo "podman not found" >&2
    exit 1
fi

ARGS=("$@")
[ ${#ARGS[@]} -eq 0 ] && ARGS=(build)

podman run --rm -it \
    --userns=keep-id \
    -v "$PWD:/work:Z" \
    -v "$CACHE_DIR:/gradle-home:Z" \
    -w /work \
    -e GRADLE_USER_HOME=/gradle-home \
    -e HOME=/gradle-home \
    "$IMAGE" \
    sh -c 'chmod +x ./gradlew 2>/dev/null; ./gradlew --no-daemon "$@"' sh "${ARGS[@]}"

echo
echo "Built jars:"
ls -1 build/libs/*.jar 2>/dev/null | grep -v -- '-sources' || echo "(none found, check the output above)"

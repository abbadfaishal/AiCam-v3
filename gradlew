#!/usr/bin/env sh
set -eu
GRADLE_VERSION=8.9
CACHE_ROOT="${GRADLE_USER_HOME:-$HOME/.gradle}/caches/aicamera-gradle"
GRADLE_HOME="$CACHE_ROOT/gradle-$GRADLE_VERSION"
if [ ! -x "$GRADLE_HOME/bin/gradle" ]; then
  mkdir -p "$CACHE_ROOT"
  ZIP="$CACHE_ROOT/gradle-$GRADLE_VERSION-bin.zip"
  echo "Downloading Gradle $GRADLE_VERSION for AiCamera build..."
  if command -v curl >/dev/null 2>&1; then
    curl -fL "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip" -o "$ZIP"
  elif command -v wget >/dev/null 2>&1; then
    wget "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip" -O "$ZIP"
  else
    echo "curl or wget is required to download Gradle." >&2
    exit 1
  fi
  unzip -q -o "$ZIP" -d "$CACHE_ROOT"
  rm -f "$ZIP"
fi
exec "$GRADLE_HOME/bin/gradle" "$@"

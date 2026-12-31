#!/usr/bin/env bash
# Builds the release APK signed with the key kept outside the repo.
# One-time key (the store and key share one password, kept in the .pass file):
#   umask 077 && head -c 24 /dev/urandom | base64 | tr -d '=+/' > ~/.android/loupe-release.pass && \
#   keytool -genkeypair -keystore ~/.android/loupe-release.jks -alias loupe -keyalg RSA -keysize 4096 \
#     -validity 36500 -dname "CN=Loupe, O=ninosh.us" -storepass "$(cat ~/.android/loupe-release.pass)" \
#     -keypass "$(cat ~/.android/loupe-release.pass)"
# An app signed with another key (the debug one) cannot be updated by this build: uninstall it once first.
set -euo pipefail
cd "$(dirname "$0")"
export LOUPE_KEYSTORE=${LOUPE_KEYSTORE:-$HOME/.android/loupe-release.jks}
LOUPE_STORE_PASS=${LOUPE_STORE_PASS:-$(cat "$HOME/.android/loupe-release.pass")}
export LOUPE_STORE_PASS
export LOUPE_KEY_PASS=$LOUPE_STORE_PASS
export LOUPE_KEY_ALIAS=loupe
./gradlew --no-daemon testDebugUnitTest lintRelease assembleRelease
echo app/build/outputs/apk/release/app-release.apk

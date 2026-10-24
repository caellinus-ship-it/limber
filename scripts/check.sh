#!/usr/bin/env bash
# check.sh: the one gate for Limber. Exit 0 means everything is green.
#
# The system default JDK on the dev Mac is 11, which this build rejects, and
# the Android SDK lives in a non-default Homebrew path, so both are pinned here.
set -euo pipefail

export JAVA_HOME="${JAVA_HOME_LIMBER:-/opt/homebrew/opt/openjdk@21}"
export ANDROID_HOME="${ANDROID_HOME:-/opt/homebrew/share/android-commandlinetools}"

cd "$(dirname "$0")/.."

# YogaBase's pose art and voice clips have unclear licensing (spec §4): none may ship.
# Matched by content, not name: scripts/yogabase-art-blobs.txt holds the git blob id of
# every image and clip in upstream YogaBase, so a renamed or overlooked copy still fails.
leftovers=$(git ls-files | grep -E 'composeResources/(drawable/pose_|files/audio/)|\.mp3$|^media/' || true)
leftovers+=$(git ls-files -s | awk '{print $2, $4}' | grep -F -f <(sed 's/$/ /' scripts/yogabase-art-blobs.txt) | awk '{print $2}' || true)
if [ -n "$leftovers" ]; then
  echo "YogaBase art/audio still tracked:" >&2
  echo "$leftovers" >&2
  exit 1
fi

# Compose refuses to package with Homebrew's JDK (JetBrains/compose-multiplatform#3107).
# Fine for this local smoke build; release packaging should use a vendor JDK.
./gradlew \
  -Pcompose.desktop.packaging.checkJdkVendor=false \
  spotlessCheck \
  :core:allTests \
  :core:koverVerify \
  :composeApp:desktopTest \
  :composeApp:createDistributable \
  :androidApp:assembleDebug \
  :screenshotTests:verifyPaparazziDebug \
  :composeApp:linkDebugFrameworkIosSimulatorArm64

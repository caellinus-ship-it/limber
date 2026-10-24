#!/usr/bin/env bash
# check.sh: the one gate for Limber. Exit 0 means everything is green.
#
# The system default JDK on the dev Mac is 11, which this build rejects, and
# the Android SDK lives in a non-default Homebrew path, so both are pinned here.
set -euo pipefail

export JAVA_HOME="${JAVA_HOME_LIMBER:-/opt/homebrew/opt/openjdk@21}"
export ANDROID_HOME="${ANDROID_HOME:-/opt/homebrew/share/android-commandlinetools}"

cd "$(dirname "$0")/.."

# Compose refuses to package with Homebrew's JDK (JetBrains/compose-multiplatform#3107).
# Fine for this local smoke build; release packaging should use a vendor JDK.
./gradlew \
  -Pcompose.desktop.packaging.checkJdkVendor=false \
  spotlessCheck \
  :composeApp:desktopTest \
  :composeApp:createDistributable \
  :androidApp:assembleFossDebug \
  :screenshotTests:verifyPaparazziDebug \
  :composeApp:linkDebugFrameworkIosSimulatorArm64

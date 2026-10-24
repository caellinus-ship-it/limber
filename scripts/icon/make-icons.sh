#!/usr/bin/env bash
# Regenerates every platform's app icon from LimberIcon.java (macOS: needs sips and iconutil).
set -euo pipefail
export JAVA_HOME="${JAVA_HOME_LIMBER:-/opt/homebrew/opt/openjdk@21}"
cd "$(dirname "$0")/../.."
java="$JAVA_HOME/bin/java"
src=scripts/icon/LimberIcon.java
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT

"$java" "$src" full 1024 composeApp/icon.png
cp composeApp/icon.png iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/app-icon-1024.png

# macOS .icns
iconset="$work/icon.iconset"
mkdir -p "$iconset"
for px in 16 32 128 256 512; do
  "$java" "$src" full "$px" "$iconset/icon_${px}x${px}.png"
  "$java" "$src" full "$((px * 2))" "$iconset/icon_${px}x${px}@2x.png"
done
iconutil -c icns -o composeApp/icon.icns "$iconset"

# Android: adaptive foreground (108dp) and legacy launcher icons (48dp).
res=androidApp/src/main/res
for pair in mdpi:1 hdpi:1.5 xhdpi:2 xxhdpi:3 xxxhdpi:4; do
  density=${pair%%:*}
  factor=${pair##*:}
  fg=$(awk "BEGIN { printf \"%d\", 108 * $factor }")
  legacy=$(awk "BEGIN { printf \"%d\", 48 * $factor }")
  "$java" "$src" foreground "$fg" "$res/drawable-$density/ic_launcher_foreground.png"
  "$java" "$src" full "$legacy" "$res/mipmap-$density/ic_launcher.png"
  "$java" "$src" round "$legacy" "$res/mipmap-$density/ic_launcher_round.png"
done
echo "icons written"

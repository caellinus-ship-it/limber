# Getting started

This guide gets Limber building and running on your machine. For how the code is organized, see [architecture.md](architecture.md).

## Prerequisites

| Tool | Version | Needed for |
|---|---|---|
| JDK | **21** (the build rejects 11) | Everything |
| Android SDK | API level from `gradle/libs.versions.toml` | Android builds and screenshot tests |
| Xcode | Recent, with an iOS simulator | iOS only |

On macOS with Homebrew:

```bash
brew install openjdk@21 android-commandlinetools
export JAVA_HOME=/opt/homebrew/opt/openjdk@21
export ANDROID_HOME=/opt/homebrew/share/android-commandlinetools
```

`scripts/check.sh` sets both paths for you. Set `JAVA_HOME_LIMBER` or `ANDROID_HOME` if yours live elsewhere.

## Run it

### Desktop (macOS and Linux)

```bash
./gradlew :composeApp:run
```

### Android

Start an emulator or plug in a device with USB debugging on, then:

```bash
./gradlew :androidApp:installDebug
```

### iOS

Open `iosApp/iosApp.xcodeproj` in Xcode, pick a simulator and press Run. Xcode builds the shared Kotlin framework as part of the build.

## The one check

```bash
scripts/check.sh
```

Exit code 0 means everything is green. It runs, in order:

1. A guard that fails if any YogaBase pose art or audio is tracked (matched by content, not just name).
2. `spotlessCheck` for formatting.
3. `:core:allTests` and `:core:koverVerify`, the core logic tests with a coverage gate.
4. `:composeApp:desktopTest`, the UI-layer tests on the JVM.
5. `:composeApp:createDistributable`, a desktop package smoke build.
6. `:androidApp:assembleDebug`.
7. `:screenshotTests:verifyPaparazziDebug`, which compares every screen against its snapshot.
8. `:composeApp:linkDebugFrameworkIosSimulatorArm64`, the iOS framework link.

Run it before every pull request.

## Screenshot tests

Every screen has a [Paparazzi](https://github.com/cashapp/paparazzi) snapshot in `screenshotTests/src/test/snapshots/images/`. When you change UI on purpose, re-record and review the images by eye:

```bash
./gradlew :screenshotTests:recordPaparazziDebug
```

Commit the updated PNGs with the change. The README images in `docs/images/` are copies of these snapshots.

## Formatting

```bash
./gradlew spotlessApply
```

## Packaging the desktop app

```bash
./gradlew -Pcompose.desktop.packaging.checkJdkVendor=false :composeApp:packageDistributionForCurrentOS
```

This produces a `.dmg` on macOS, and `.deb`, `.rpm` or AppImage on Linux, under `composeApp/build/compose/binaries/`. The flag is needed because Compose refuses to package with Homebrew's JDK ([compose-multiplatform#3107](https://github.com/JetBrains/compose-multiplatform/issues/3107)). Release builds should use a vendor JDK instead.

## Troubleshooting

| Symptom | Fix |
|---|---|
| `Unsupported class file major version` or the build asks for Java 21 | `JAVA_HOME` points at an older JDK. Export the JDK 21 path above. |
| `SDK location not found` | Set `ANDROID_HOME`, or add `sdk.dir=...` to `local.properties` (it's gitignored). |
| Screenshot tests fail after a UI change | Expected. Re-record, check the new images, and commit them. |
| `check.sh` fails on "YogaBase art/audio still tracked" | A file from upstream YogaBase came back. Remove it: its licensing is unclear, so it can't ship. |

# Limber

A personalized stretching app for Linux, Android, macOS and iOS. Each day starts with a short check-in that finds what's tight or sore, and that shapes three short routines: morning, during the day, and before bed. Built for one person and their teammates and friends; data syncs over end-to-end encrypted XMPP, like its sibling app [Lumen](https://github.com/Keylessboi/lumen).

Design: [`docs/superpowers/specs/2026-10-23-limber-design.md`](docs/superpowers/specs/2026-10-23-limber-design.md) · Roadmap: [`docs/superpowers/plans/2026-10-23-roadmap.md`](docs/superpowers/plans/2026-10-23-roadmap.md)

## Status

Foundation only: the session player runs a placeholder routine. The muscle map, onboarding, stretch library and routines arrive in later plans.

## Build

The dev Mac's default JDK is 11, which the build rejects; use JDK 21 and point at the Android SDK:

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21 ANDROID_HOME=/opt/homebrew/share/android-commandlinetools
```

`scripts/check.sh` runs everything (format check, tests with coverage, desktop/Android/iOS builds, screenshot tests). Run the desktop app with `./gradlew :composeApp:run`.

## License

GNU Affero General Public License v3.0 — see [`LICENSE`](LICENSE). Limber started as a fork of [YogaBase](https://github.com/SimonSchubert/YogaBase) (MIT); attributions are in [`NOTICE.md`](NOTICE.md) and on the in-app Credits screen.

<p align="center">
  <img src="docs/images/banner.svg" alt="Limber: stretching that starts from how your body feels today" width="100%">
</p>

<p align="center">
  <a href="LICENSE"><img alt="License: AGPL-3.0" src="https://img.shields.io/badge/license-AGPL--3.0-C54D4D?style=flat-square"></a>
  <img alt="Kotlin Multiplatform" src="https://img.shields.io/badge/Kotlin-Multiplatform-A12C2C?style=flat-square&logo=kotlin&logoColor=white">
  <img alt="Compose Multiplatform" src="https://img.shields.io/badge/Compose-Multiplatform-4A1414?style=flat-square&logo=jetpackcompose&logoColor=white">
  <img alt="Platforms" src="https://img.shields.io/badge/platforms-Android%20·%20iOS%20·%20macOS%20·%20Linux-252527?style=flat-square">
  <img alt="Status: early development" src="https://img.shields.io/badge/status-early%20development-3D2627?style=flat-square">
</p>

<p align="center">
  <b>Limber</b> is a personalized stretching app. Each day starts with a short check-in that finds what's tight or sore,<br>
  and that shapes three short routines: <b>morning</b>, <b>during the day</b> and <b>before bed</b>.
</p>

<p align="center">
  <a href="#screenshots">Screenshots</a> ·
  <a href="#why-limber">Why Limber</a> ·
  <a href="docs/getting-started.md">Getting started</a> ·
  <a href="docs/architecture.md">Architecture</a> ·
  <a href="#roadmap">Roadmap</a> ·
  <a href="CONTRIBUTING.md">Contributing</a>
</p>

---

> [!NOTE]
> Limber is in **early development**. The muscle map, the stretch figures and the session player work today. The daily check-in, onboarding and routines that adapt to you are next on the [roadmap](#roadmap).

## Screenshots

<table>
  <tr>
    <td align="center" width="25%"><img src="docs/images/menu.png" alt="Main menu with streak, muscle map card, routines and stretch library"><br><sub><b>Your day at a glance</b><br>Streak, routines and every stretch</sub></td>
    <td align="center" width="25%"><img src="docs/images/muscle-map.png" alt="Front and back muscle map with tight, sore and painful areas marked"><br><sub><b>Muscle map</b><br>Mark what's tight, sore or painful</sub></td>
    <td align="center" width="25%"><img src="docs/images/session-holding.png" alt="Session player holding a stretch with a countdown timer"><br><sub><b>Guided sessions</b><br>Timers and left/right sides</sub></td>
    <td align="center" width="25%"><img src="docs/images/stretch-figures.png" alt="Six stretch figures using a box, band, wall, floor and doorway"><br><sub><b>One posable figure</b><br>Every stretch drawn on the same rig</sub></td>
  </tr>
</table>

<details>
<summary><b>Desktop</b> (macOS and Linux)</summary>
<br>
<p align="center">
  <img src="docs/images/desktop-menu.png" alt="Limber main menu on a wide desktop window" width="49%">
  <img src="docs/images/desktop-muscle-map.png" alt="Limber muscle map on a wide desktop window" width="49%">
</p>
</details>

<details>
<summary><b>More of the session player</b></summary>
<br>
<p align="center">
  <img src="docs/images/session-intro.png" alt="Session intro with a get-ready countdown" width="30%">
  <img src="docs/images/session-finish.png" alt="Finish screen with the updated streak" width="30%">
</p>
</details>

## Why Limber

Most stretching apps hand everyone the same routine. Limber starts from **what you do** (running, wrestling, a desk job, gaming), **what you own** (a foam roller, a band, a wall, a doorway) and **how your body feels today**.

| | |
|---|---|
| 🩺 **A daily check-in** | A few test poses, then a muscle map you tap. That decides what today's routines work on. |
| 🫀 **A real-looking muscle map** | Anatomical fibers and tendons, zoomable down to single muscles, with every label in plain English: "Lower calf", not "soleus". |
| ⏱️ **Small and often** | About 5 minutes in the morning, 3 during the day and 10 at night. Short enough to actually do. |
| 🤝 **Better with friends** | Planned: groups, shared routines and streaks, synced end-to-end encrypted over XMPP, the same way [Lumen](https://github.com/Keylessboi/lumen) syncs. |
| 🖥️ **Everywhere you are** | Android, iOS, macOS and Linux from one Kotlin codebase. On desktop, Lumen will nudge you when it's time to stretch. |

### Promises

- **Pain comes first.** Anything you mark as painful is never loaded, whatever else a routine wants.
- **Limber never diagnoses.** Pain that lasts gets a gentle "consider seeing someone" note and nothing more.
- **Your health data stays yours.** Check-ins, injuries and body data never leave your devices unless you choose to share sore areas.
- **No nagging.** One nudge, snoozable. No guilt copy and no red badges for a missed day.
- **Never color alone.** Painful areas always carry a second cue, not just a color.

## Getting started

You need **JDK 21** and, for Android, the **Android SDK**. On the dev Mac:

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21 ANDROID_HOME=/opt/homebrew/share/android-commandlinetools
```

| Run on | Command |
|---|---|
| macOS / Linux desktop | `./gradlew :composeApp:run` |
| Android (device or emulator) | `./gradlew :androidApp:installDebug` |
| iOS | Open `iosApp/iosApp.xcodeproj` in Xcode and run |
| Everything (the CI gate) | `scripts/check.sh` |

See **[docs/getting-started.md](docs/getting-started.md)** for packaging, screenshot tests and troubleshooting.

## Built with

[Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html) · [Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/) · Material 3 · kotlinx.serialization · kotlinx.datetime · [Paparazzi](https://github.com/cashapp/paparazzi) screenshot tests · [Kover](https://github.com/Kotlin/kotlinx-kover) coverage · [Spotless](https://github.com/diffplug/spotless)

```
limber/
├── core/             Pure Kotlin: body areas, marks, map geometry, palette, plain-English copy
├── composeApp/       Shared Compose UI: screens, muscle map, session player, storage
├── androidApp/       Android entry point
├── iosApp/           Xcode project wrapping the shared UI
├── screenshotTests/  Paparazzi snapshots of every screen
├── art/body-atlas/   CC BY 4.0 muscle illustrations
└── docs/             Guides, design spec and per-feature plans
```

More in **[docs/architecture.md](docs/architecture.md)**.

## Roadmap

Each piece gets its own plan in [`docs/superpowers/plans`](docs/superpowers/plans), and every plan ends in working, tested software.

| | Piece | What it delivers |
|:-:|---|---|
| ✅ | **Foundation** | Fork of YogaBase renamed to Limber, AGPL and credits, the `core` module, one check script |
| ✅ | **Muscle map** | Fiber-textured front/back map, pan and zoom, region or single-muscle marking, "Marked today" |
| 🚧 | **Figure & stretch library** | One posable rig, keyframe animation, a growing library of stretches |
| ⬜ | Onboarding & profile | Activities, equipment, body basics, injuries and goals |
| ⬜ | Routine engine | Morning, daytime and bedtime routines built from today's check-in |
| ⬜ | Morning check-in | Test poses by activity, ratings, map pre-fill |
| ⬜ | Progress | Streaks, a muscle heatmap over time, pose trends |
| ⬜ | Sync & friends | E2EE sync on Lumen's transport, groups, shared routines and streaks |
| ⬜ | Health | Workout import from Health Connect and HealthKit |
| ⬜ | Reminders | Phone reminders and the Lumen desktop nudge |
| ⬜ | Distribution | TestFlight, notarized macOS, APK and Linux packages |

The full design lives in [`docs/superpowers/specs/2026-10-23-limber-design.md`](docs/superpowers/specs/2026-10-23-limber-design.md).

## Contributing

Ideas, bug reports and pull requests are welcome. Start with **[CONTRIBUTING.md](CONTRIBUTING.md)**: it covers the plan-first workflow, the one check script and the house rules (plain-English labels, no YogaBase art).

## Credits

- **[YogaBase](https://github.com/SimonSchubert/YogaBase)** by Simon Schubert (MIT) is where Limber started: the session player, timer, side switching and streaks.
- **Muscle illustrations** by Ryan Graves, [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/), via [flutter-body-atlas](https://github.com/kit-g/flutter-body-atlas). Recolored, with fiber texture and interactive regions added.
- **[Lumen](https://github.com/Keylessboi/lumen)**, Limber's sibling app, provides the sync components.

Full notices are in [`NOTICE.md`](NOTICE.md) and on the in-app Credits screen.

## License

Limber is licensed under the **[GNU Affero General Public License v3.0](LICENSE)**.

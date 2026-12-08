# Architecture

Limber is one Kotlin Multiplatform codebase that ships to Android, iOS, macOS and Linux. The UI is Compose Multiplatform end to end, so every platform shares the same screens.

```mermaid
flowchart TB
  subgraph Platforms
    A[androidApp]
    I[iosApp<br/>Xcode]
    D[composeApp desktopMain<br/>macOS · Linux]
  end
  subgraph Shared UI
    C[composeApp commonMain<br/>screens · muscle map · session player · storage]
  end
  subgraph Logic
    K[core<br/>body areas · marks · map geometry · palette · plain-English copy]
  end
  A --> C
  I --> C
  D --> C
  C --> K
  S[screenshotTests<br/>Paparazzi] -.snapshots.-> C
```

## Modules

### `core`: pure logic, no UI

Plain Kotlin with no Compose dependency, so it's fast to test and has a coverage gate (`koverVerify`).

| Package | Holds |
|---|---|
| `body` | The body-area catalog (`BodyAreas`, `BodyArea`) and the marks a person makes on it (`Marks`: tight, sore, pain) |
| `map` | Muscle-map geometry, hit-testing and the zoom/pan `Viewport`, plus `MuscleArt` that maps SVG regions to body areas |
| `theme` | `Palette`, the colors every marked view shares: body, highlight, and the tight, sore and pain marks |
| `copy` | `Jargon`, which keeps anatomy terms out of anything a person can see |

### `composeApp`: shared UI

| Package | Holds |
|---|---|
| `ui/screens` | Main menu, muscle map, practice (session player), finish, credits, onboarding and settings |
| `ui/components` | Cards, the streak header, pose previews and strips |
| `ui/theme` | The Material 3 color scheme built from `core`'s palette (dark by default) |
| `map` | `MuscleMapCanvas` draws the fiber-textured map, and `MuscleMapState` holds marking and zoom |
| `session` | `SessionController` runs a routine as a phase machine (idle, intro, holding each pose and its second side, finished) and exposes `SessionUiState`. Pause stops the clock at once; next, previous and jump-to move between stretches; `onFinished` hands navigation back to `App` |
| `data` | Poses, session categories and the repository that serves them |
| `navigation` | `Screen` destinations and `AppNavHost` |
| `storage` | `UserStorage` for completed routines, the streak and settings |
| `audio` | An `expect`/`actual` `AudioPlayer` per platform, and `Chimes`: short synthesized WAV cues for stretch start, side switch and finish, so no audio files ship |

Platform source sets: `androidMain`, `iosMain`, `desktopMain`, plus `nonIosMain` for code shared by the JVM targets (Android and desktop).

### `androidApp` and `iosApp`

Thin entry points. Android hosts the shared `App()` composable in an activity, and the Xcode project embeds the Kotlin framework.

### `screenshotTests`

[Paparazzi](https://github.com/cashapp/paparazzi) renders each screen, phone-sized and wide, without an emulator. `check.sh` verifies them on every run.

## Design rules that shape the code

These come from the [design spec](superpowers/specs/2026-10-23-limber-design.md) and are enforced in review:

- **Plain English everywhere a person can see.** Latin muscle names exist only as internal IDs.
- **Pain is never color alone.** Painful marks always get a second visual cue, like the dashed outline on the map.
- **Pain overrides selection.** A routine never loads an area marked painful.
- **Health data stays on the device** unless the person explicitly shares sore areas.
- **Immutable models.** State changes produce new objects. Logic lives in `core`, where it's easy to test.

## Where things are going

The [roadmap](superpowers/plans/2026-10-23-roadmap.md) lists the remaining pieces. The ones that change the architecture most:

- **Figure & stretch library** adds a rig format and a keyframe renderer to `core`.
- **Onboarding & profile** adds a local SQLDelight store.
- **Sync** reuses [Lumen](https://github.com/Keylessboi/lumen)'s `core` and `transport-xmpp` modules (Smack on the JVM targets). iOS stays local-only at first because Smack doesn't run there.

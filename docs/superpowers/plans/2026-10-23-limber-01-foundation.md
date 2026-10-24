# Limber Plan 1: Foundation Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Turn a copy of YogaBase into "Limber": renamed, relicensed AGPL-3.0, stripped to what Limber keeps, and given a `:core` module that holds the body-area catalog and the color palette. The app still runs a (placeholder) timed session end to end on desktop and Android, and compiles for iOS.

**Architecture:** Keep YogaBase's modules (`composeApp`, `androidApp`, `screenshotTests`, `iosApp`) and add `:core`, a pure Kotlin Multiplatform module (no Compose) for domain data and rules, mirroring Lumen's `core`/`ui` split. Platform-neutral logic lives in `:core` so it can be unit-tested on the JVM; `composeApp` depends on it.

**Tech Stack:** Kotlin 2.4.10, Compose Multiplatform 1.11.1, AGP 9.3.1 (all as pinned by YogaBase's `gradle/libs.versions.toml`); kotlin-test; Kover for coverage; Paparazzi screenshot tests (existing).

**Spec:** `docs/superpowers/specs/2026-10-23-limber-design.md` (§2 anti-goals, §4 constraints, §7 visual design, §10 credits)

## Global Constraints

- License: **AGPL-3.0** for the whole app; keep YogaBase's MIT notice for its original code.
- Platforms: Linux, Android, macOS, iOS. **No web (wasm) and no Windows.**
- Package / IDs: Kotlin package `dev.limber`; Android `applicationId` and iOS bundle ID `dev.limber.app`; desktop `packageName` `Limber`.
- **No anatomy jargon in any user-visible string.** Latin muscle names may exist only as internal IDs (spec §2).
- **No YogaBase pose art or audio may remain** (unclear licensing, spec §4).
- Palette (spec §7): body `#A12C2C`, body highlight `#C54D4D`, tight `#8AC64E`, sore `#4EC6C6`, pain `#8A4EC6`.
- Credits that must ship (spec §10): Ryan Graves muscle art CC BY 4.0 (modified, via flutter-body-atlas); YogaBase MIT (Simon Schubert); Lumen components AGPL-3.0.
- Build environment on this Mac: `export JAVA_HOME=/opt/homebrew/opt/openjdk@21 ANDROID_HOME=/opt/homebrew/share/android-commandlinetools` before any Gradle command. The system default JDK is 11, which won't work.
- House rules: TDD, ≥80% coverage on `:core`, conventional commits ending with the `Co-Authored-By` line from the session's attribution reminder.

## Review Focus

1. **Left/right swapped.** The art's `_l`/`_r` suffixes are the body's own left/right. "Hamstring (outer)" from `biceps_femoris_l` must be `Side.LEFT`. *(Task 4 test: `artKeySuffixMapsToTheBodysOwnSide`)*
2. **A Latin name leaking into the UI** through a region name, an area name or the placeholder copy. *(Task 4 tests: `noUserVisibleNameUsesAnatomyJargon` and `placeholderCopyHasNoJargon`)*
3. **Midline areas get a side.** Abs and throat have no `_l`/`_r`; they must be `Side.CENTER` and must not show "(left)". *(Task 4 test: `unsuffixedArtKeysAreCenter`)*
4. **Old YogaBase assets still shipping** after the strip, e.g. a stray `pose_*.xml` or `.mp3` in resources. *(Task 3 step: the asset check added to `scripts/check.sh`)*
5. **Credits not reachable in the app.** The CC BY license requires visible attribution. *(Task 5 screenshot test `creditsScreen`)*

---

### Task 1: Import YogaBase into the Limber repo and get a green baseline

**Files:**
- Create: `/Users/linus/Projects/limber/` as a git repo containing YogaBase's history, with the existing `docs/` kept
- Create: `scripts/check.sh`

**Interfaces:**
- Produces: `scripts/check.sh` (exit 0 = everything green). Later tasks append checks to it.

- [ ] **Step 1: Install the toolchain pieces YogaBase needs.** `brew install openjdk@21`, then `$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager "platforms;android-37" "build-tools;37.0.0"`. Expected: both finish without error. (The SDK currently only has android-35.)
- [ ] **Step 2: Import the history.** `~/Projects/limber` already holds `docs/`. Clone `https://github.com/SimonSchubert/YogaBase.git` into a temporary directory and move its contents (including `.git`) into `~/Projects/limber` without overwriting `docs/`. Rename the remote to `upstream`. Do **not** create a GitHub repo or push; that's a separate, user-approved step.
- [ ] **Step 3: Write `scripts/check.sh`** (`set -euo pipefail`, exports the two env vars above) running: `./gradlew spotlessCheck :composeApp:desktopTest :composeApp:packageDistributionForCurrentOS :androidApp:assembleDebug :screenshotTests:verifyPaparazziDebug :composeApp:linkDebugFrameworkIosSimulatorArm64`. Use the actual task names Gradle reports (`./gradlew tasks --all | grep -i -E 'paparazzi|linkDebug|assemble'`); the flavor suffix may change in Task 3.
- [ ] **Step 4: Run it.** `scripts/check.sh`. Expected: exit 0 on unmodified YogaBase. Anything that fails here is environment, not code. Fix the environment, don't patch YogaBase.
- [ ] **Step 5: Commit** `docs/` and `scripts/check.sh`: `chore: import YogaBase as the Limber base, add check script`.

### Task 2: Rename YogaBase → Limber

**Files:**
- Modify: `settings.gradle.kts` (`rootProject.name = "Limber"`)
- Modify: `composeApp/build.gradle.kts` (namespace `dev.limber`, `mainClass = "dev.limber.MainKt"`, `packageName = "Limber"`)
- Modify: `androidApp/build.gradle.kts` (namespace `dev.limber.app`, `applicationId = "dev.limber.app"`)
- Modify: `iosApp/Configuration/Config.xcconfig` (`BUNDLE_ID=dev.limber.app`, `APP_NAME=Limber`), plus the Xcode project's references to `YogaBase`
- Move: every `com/inspiredandroid/yogabase` source directory → `dev/limber` (all source sets and `screenshotTests`), updating `package`/`import` lines and the generated resources import (`limber.composeapp.generated.resources.Res`)
- Modify: `composeResources/values/strings.xml` app name, plus `flatpak/` and `.github/workflows/` names

- [ ] **Step 1: Do the move and rename** (IntelliJ-free: `git mv` for the directories, then `sed` over `*.kt`, `*.kts`, `*.xcconfig`, `*.pbxproj`, `*.xml`, `*.json`, `*.yml`).
- [ ] **Step 2: Prove nothing old remains.** `git grep -n -i -E 'yogabase|inspiredandroid'` must print **only** lines in `LICENSE` (YogaBase's MIT text, replaced in Task 5) and the `upstream` remote. Expected: no matches in code or config.
- [ ] **Step 3: Run `scripts/check.sh`.** Expected: exit 0. Screenshot goldens may differ only in the app name; if so, re-record with `./gradlew :screenshotTests:recordPaparazziDebug` and inspect the diff images before committing.
- [ ] **Step 4: Commit:** `refactor: rename YogaBase to Limber (dev.limber)`.

### Task 3: Strip what Limber doesn't keep, with placeholder content

Limber keeps the session player, timer, left/right switching, streaks and the screenshot tests (spec §4). Everything else from YogaBase goes.

**Files:**
- Modify: `composeApp/build.gradle.kts`: delete the `wasmJs` target, the `wasmJsMain` source set and its `nonIosMain` wiring; drop `TargetFormat.Msi` and the `windows {}` block. Keep `Dmg, Deb, Rpm, AppImage`.
- Delete: `composeApp/src/wasmJsMain/`, and the root web files the wasm target used (if any).
- Modify: `androidApp/build.gradle.kts`: remove the `distribution` flavors and the `play-review` dependency; delete `androidApp/src/playStore/` and `androidApp/src/foss/` (inline `ReviewHelper` usage away). Remove `play-review` from `libs.versions.toml`.
- Delete: the breathing feature (`breathing/`, `data/Breathing*.kt`, `ui/screens/Breathing*.kt`, `ui/components/breathing/`, `files/breathing_techniques.json`, the `BreathingMenu`/`BreathingSession` routes).
- Delete: XP and levels (`ui/components/PlayerLevelCard.kt`, `ui/components/XpReward.kt`, the XP/level functions and `title_*` strings in `UserStorage`/`strings.xml`). **Keep the streak functions.**
- Delete: `Difficulty.kt` and `ui/components/DifficultySelector.kt`. `SessionController` uses `pose.baseTime` directly (no multiplier) and loses `setDifficulty`.
- Delete: all `composeResources/drawable/pose_*.xml` (48 files) and `composeResources/files/audio/` (53 MP3s). `SessionController` keeps its `voice` flag and `AudioPlayer` but calls no `playRes` (Plan 5 brings voice back as text-to-speech). Delete `mp3spi` from desktop dependencies and the version catalog.
- Modify: `data/Pose.kt` → fields `id: Int`, `name: String`, `description: String`, `baseTime: Int` (`@SerialName("base_time")`), `hasTwoSides: Boolean` (`@SerialName("has_two_sides")`). Rename `englishName` usages to `name`; delete the Sanskrit, translation, benefits and difficulty fields and their UI.
- Modify: `ui/components/PoseImage.kt`: draw a neutral placeholder (a rounded box in the surface color with the stretch name). There is no per-pose art.
- Replace: `composeResources/files/poses.json` and `categories.json` with the placeholder content below.
- Modify: `screenshotTests/.../ScreenshotTestData.kt` to use the placeholder stretches; re-record goldens.
- Modify: `scripts/check.sh`: add an asset guard that fails if `git ls-files | grep -E 'composeResources/(drawable/pose_|files/audio/)|\.mp3$'` prints anything.

Placeholder content (exact copy; our own wording, no Latin):

```json
[
  {"id": 1, "name": "Standing hamstring stretch", "description": "Heel on a low step, leg straight. Hinge forward from the hips until you feel the back of your thigh.", "base_time": 30, "has_two_sides": true},
  {"id": 2, "name": "Doorway chest stretch", "description": "Forearms on the door frame at shoulder height. Step one foot through until your chest opens.", "base_time": 30, "has_two_sides": false},
  {"id": 3, "name": "Kneeling hip flexor stretch", "description": "One knee down, other foot forward. Tuck your hips under and shift forward gently.", "base_time": 30, "has_two_sides": true}
]
```

`categories.json`: one entry, `{"id": 1, "category_name": "Placeholder routine", "category_description": "Three stretches to check the player works. Real routines arrive in a later plan.", "poses": [1, 2, 3]}` (keep whatever other keys `SessionCategory` still requires after removing `difficulty`).

- [ ] **Step 1: Write the failing test** `composeApp/src/desktopTest/kotlin/dev/limber/data/PlaceholderContentTest.kt`: `placeholderStretchesLoad` reads both JSON files from disk (`File("src/commonMain/composeResources/files/…")`; Gradle runs tests from the module directory), decodes them into `Pose`/`SessionCategory` with the same `Json { ignoreUnknownKeys = true }` the repository uses, and asserts 3 poses, ids `[1, 2, 3]`, the category's pose list `[1, 2, 3]`, and `hasTwoSides` `[true, false, true]`. Add `desktopTest` dependencies (`kotlin("test")`) if YogaBase has none.
- [ ] **Step 2: Run it:** `./gradlew :composeApp:desktopTest --tests '*PlaceholderContentTest*'`. Expected: FAIL (the old JSON has 48 poses with Sanskrit fields).
- [ ] **Step 3: Make the strip changes listed above.**
- [ ] **Step 4: Run it again.** Expected: PASS.
- [ ] **Step 5: Run `scripts/check.sh`** after re-recording goldens. Expected: exit 0, and the asset guard prints nothing. Then launch the desktop app (`./gradlew :composeApp:run`), start the placeholder routine, and watch it count down, announce nothing, switch sides on stretches 1 and 3, finish, and show a streak of 1.
- [ ] **Step 6: Commit:** `refactor: strip web, Windows, breathing, XP, difficulty and YogaBase art/audio`.

### Task 4: `:core` module with the body-area catalog

The catalog is the single source of truth for every tappable area: the art key it maps to, its plain-English region and name, and its side. The muscle map (Plan 2), injuries (Plan 3) and routines (Plan 5) all speak in these IDs.

**Files:**
- Create: `core/build.gradle.kts`: KMP with `androidLibrary` (namespace `dev.limber.core`, compile/min SDK from the catalog), `iosArm64()`, `iosSimulatorArm64()`, `jvm("desktop")`; `commonTest` with `kotlin("test")`; Kover with a **minimum line coverage of 80%** (`kover { reports { verify { rule { minBound(80) } } } }`).
- Modify: `settings.gradle.kts` (`include(":core")`), `composeApp/build.gradle.kts` (`commonMain` depends on `project(":core")`), `scripts/check.sh` (add `:core:allTests :core:koverVerify`).
- Create: `core/src/commonMain/kotlin/dev/limber/core/body/BodyArea.kt`
- Create: `core/src/commonMain/kotlin/dev/limber/core/body/BodyAreas.kt`
- Create: `core/src/commonMain/kotlin/dev/limber/core/copy/Jargon.kt`. This is product code, not a test helper: Plan 4 uses it to validate authored stretch copy.
- Test: `core/src/commonTest/kotlin/dev/limber/core/body/BodyAreasTest.kt`, `core/src/commonTest/kotlin/dev/limber/core/copy/JargonTest.kt`

**Interfaces:**
- Produces:
  ```kotlin
  enum class Side { LEFT, RIGHT, CENTER }
  enum class BodyView { FRONT, BACK }
  enum class Region(val displayName: String) // one entry per region name below
  data class BodyArea(
      val id: String,          // stable ID, e.g. "biceps_femoris_l"; for overlays e.g. "lower_back_l"
      val region: Region,
      val name: String,        // plain English, e.g. "Hamstring (outer)"
      val side: Side,
      val artKey: String?,     // SVG element id without view prefix; null for overlay areas
  ) { val label: String }      // "Hamstring (outer) (left)"; CENTER areas have no suffix
  object BodyAreas {
      val all: List<BodyArea>
      fun byId(id: String): BodyArea?
      fun inRegion(region: Region, side: Side): List<BodyArea>
      fun fromArtKey(artKey: String): BodyArea?   // "biceps_femoris_l" -> LEFT area
  }
  object Jargon {   // dev.limber.core.copy
      val terms: List<String>   // exactly: soleus, gastrocnemius, deltoid, trapezius, latissimus, pectoralis, rectus, oblique,
                                // gluteus, sartori, gracilis, adductor, vastus, femoris, tibialis, fibularis, brachii, brachialis,
                                // brachioradialis, sternocleidomastoid, platysma, infraspinatus, semitendinosus, semimembranosus,
                                // tensor, fasciae, pronator, flexor, extensor, palmaris, anconeus, pectineus, iliotibial, erector,
                                // psoas, iliacus, sternohyoid
      fun find(text: String): List<String>   // terms found, case-insensitive substring match, in list order
  }
  ```

**Data source:** port the `NAMES` table in `docs/prototypes/muscle-map/map_template.html` **verbatim** (region and name strings, including the `external_oblique_1..8` loop). Build the `_l`/`_r` areas by applying the suffixes to each base key; a base key that never appears with a suffix in the art (the `rectus_abdominis_*` and `sternohyoid` keys) is `CENTER`. Check the suffixes against the actual SVG ids by running `grep -o 'id="[^"]*"' docs/prototypes/muscle-map/index.html`. Add the four **overlay areas** missing from the art (spec §6.2), left and right each, `artKey = null`:

| id base | Region | name |
|---|---|---|
| `lower_back` | Lower back *(new region)* | "Lower back" |
| `hip_flexor` | Hip flexors *(new region)* | "Hip flexor (front of hip)" |
| `lower_calf` | Calves | "Lower calf" |
| `foot_sole` | Feet *(new region)* | "Bottom of the foot" |

- [ ] **Step 1: Write the failing tests** in `BodyAreasTest.kt`:
  - `artKeySuffixMapsToTheBodysOwnSide`: `fromArtKey("biceps_femoris_l")` has `side == LEFT`, `name == "Hamstring (outer)"`, `region == Region.HAMSTRINGS`; `fromArtKey("biceps_femoris_r")!!.side == RIGHT`.
  - `unsuffixedArtKeysAreCenter`: `fromArtKey("rectus_abdominis_1")!!.side == CENTER` and its `label == "Abs"`.
  - `labelsCarrySide`: `byId("gastrocnemius_r")!!.label == "Calf (right)"`.
  - `overlayAreasExistOnBothSides`: for each of `lower_back`, `hip_flexor`, `lower_calf`, `foot_sole`, both `_l` and `_r` exist with `artKey == null`.
  - `idsAreUnique`: `all.map { it.id }` has no duplicates.
  - `noUserVisibleNameUsesAnatomyJargon`: `Jargon.find(text)` returns empty for every `name` and `Region.displayName`.
  - In `core/src/commonTest/kotlin/dev/limber/core/copy/JargonTest.kt`: `findsTermsCaseInsensitively` (`Jargon.find("Tight Soleus") == listOf("soleus")`) and `plainEnglishPasses` (`Jargon.find("Lower calf").isEmpty()`, `Jargon.find("Outer thigh (IT band)").isEmpty()`).
  - In Task 3's `PlaceholderContentTest`: `placeholderCopyHasNoJargon` asserts `Jargon.find(...)` is empty for every stretch `name`/`description` and the category name/description.
- [ ] **Step 2: Run:** `./gradlew :core:desktopTest`. Expected: FAIL (types don't exist).
- [ ] **Step 3: Implement** `BodyArea.kt` and `BodyAreas.kt` per the Interfaces block. The table is a plain Kotlin list literal: no runtime parsing, no resources.
- [ ] **Step 4: Run:** `./gradlew :core:allTests :core:koverVerify`. Expected: PASS, coverage ≥ 80%.
- [ ] **Step 5: Commit:** `feat(core): body-area catalog, plain-English names, jargon guard`.

### Task 5: Licensing and an in-app Credits screen

**Files:**
- Replace: `LICENSE` with the full AGPL-3.0 text (copy `/Users/linus/Projects/lumen/LICENSE`, which is AGPL-3.0 verbatim).
- Create: `NOTICE.md` with three sections: (1) YogaBase: "Portions © Simon Schubert, originally released under the MIT License", followed by YogaBase's original MIT license text verbatim (from `git show upstream/HEAD:LICENSE`); (2) muscle art: "Muscle illustrations based on work by Ryan Graves (https://www.figma.com/community/file/1320468164820924031), licensed CC BY 4.0 (https://creativecommons.org/licenses/by/4.0/), via flutter-body-atlas (https://github.com/kit-g/flutter-body-atlas). Modified: recolored, fiber texture added, interactive regions." (3) "Sync components from Lumen (https://github.com/Keylessboi/lumen), AGPL-3.0."
- Create: `composeApp/src/commonMain/composeResources/files/credits.md` (same text as `NOTICE.md`, minus the MIT license body)
- Create: `composeApp/src/commonMain/kotlin/dev/limber/ui/screens/CreditsScreen.kt` and a `Credits` route in `navigation/Screen.kt`; a "Credits" entry on the main menu.
- Modify: `README.md`: what Limber is (one paragraph from spec §1), AGPL notice, link to `NOTICE.md`, the build env vars and `scripts/check.sh`.
- Test: a `creditsScreen` Paparazzi test in `screenshotTests/.../ScreenshotTest.kt`.

- [ ] **Step 1: Write the failing screenshot test** `creditsScreen` that renders `CreditsScreen` with the bundled `credits.md` text.
- [ ] **Step 2: Run** `./gradlew :screenshotTests:verifyPaparazziDebug`. Expected: FAIL (no screen, no golden).
- [ ] **Step 3: Add the files above.** The screen renders the text in a scrollable column; links are plain text (no link handling needed).
- [ ] **Step 4: Record and verify** (`recordPaparazziDebug`, inspect the PNG, then `verifyPaparazziDebug`). Expected: PASS, and the golden shows all three credit sections.
- [ ] **Step 5: Run `scripts/check.sh`.** Expected: exit 0.
- [ ] **Step 6: Commit:** `docs: relicense AGPL-3.0, add NOTICE and in-app credits`.

### Task 6: Palette in `:core`, theme in the app

**Files:**
- Create: `core/src/commonMain/kotlin/dev/limber/core/theme/Palette.kt`
- Test: `core/src/commonTest/kotlin/dev/limber/core/theme/PaletteTest.kt`
- Modify: `composeApp/src/commonMain/kotlin/dev/limber/ui/theme/Theme.kt`: dark color scheme by default; primary = `Palette.BODY_HIGHLIGHT`, plus a `LimberColors` holder (`body`, `bodyHighlight`, `tight`, `sore`, `pain`) exposed through a `CompositionLocal` for later screens.

**Interfaces:**
- Produces:
  ```kotlin
  enum class Mark { TIGHT, SORE, PAIN }
  object Palette {
      const val BODY: Long = 0xFFA12C2C
      const val BODY_HIGHLIGHT: Long = 0xFFC54D4D
      const val TIGHT: Long = 0xFF8AC64E
      const val SORE: Long = 0xFF4EC6C6
      const val PAIN: Long = 0xFF8A4EC6
      fun forMark(mark: Mark): Long
  }
  ```
  `Mark` lives in `dev.limber.core.body` (the map and the routine engine share it); `Palette.forMark` maps it.

- [ ] **Step 1: Write the failing tests:**
  - `constantsMatchSpec`: the five constants equal the hex values above.
  - `marksFollowTheSquareScheme`: with a test-local `hue(argb: Long): Double` (standard RGB→HSL hue), `hue(TIGHT) − hue(BODY_HIGHLIGHT) ≈ 90`, `SORE ≈ 180`, `PAIN ≈ 270` (mod 360, within 1.5°).
  - `forMarkMapsEachMark`: TIGHT→`TIGHT`, SORE→`SORE`, PAIN→`PAIN`.
- [ ] **Step 2: Run** `./gradlew :core:desktopTest --tests '*PaletteTest*'`. Expected: FAIL.
- [ ] **Step 3: Implement** `Palette.kt` and `Mark`, then update `Theme.kt` to use them (replacing YogaBase's colors).
- [ ] **Step 4: Run `scripts/check.sh`** (re-record goldens for the new colors, inspect, verify). Expected: exit 0.
- [ ] **Step 5: Commit:** `feat: Limber palette (square scheme from sinew red) and dark theme`.

---

**Done when:** `scripts/check.sh` exits 0, and the desktop app launches as "Limber" with a dark red-accented theme, runs the placeholder routine, and shows Credits. No YogaBase art or audio remains, and `:core` coverage is ≥ 80%.

## Post-review corrections (2026-10-24)

The final review found two errors in this plan. The code follows the corrections below, not the original text.

- **Abs are not suffix-free.** The art splits ab segments 2–4 into `_l`/`_r`; only `rectus_abdominis_1`, `platysma` and `sternohyoid` lack a suffix. The catalog is also now unique by **name + side**: several art shapes can belong to one area (all ab segments → one center "Abs"; the 8 side-abs shapes → one "Side abs (left)"; three shapes → "Hamstring (inner)"). So `BodyArea.artKey: String?` became **`artKeys: Set<String>`** (empty for overlays), and ids are name slugs plus `_l`/`_r` (`hamstring_outer_l`, `calf_r`, `abs`). Plan 2 consumes this shape.
- **The YogaBase app icon was pose art too.** It is replaced on every platform by a generated placeholder (`scripts/icon/`), and `check.sh` now matches every tracked file against the git blob ids of all upstream YogaBase artwork (`scripts/yogabase-art-blobs.txt`), so renamed copies are caught.

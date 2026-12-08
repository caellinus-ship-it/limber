# Limber Plan 3: Onboarding & Profile Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** A first-run setup that asks what you do, what you own, a few body basics, past and current injuries (marked on the muscle map) and your goals, saves it on the device, and lets you change any of it later from Settings. This is the profile the routine engine (plan 5) reads.

**Architecture:** `:core` gets the profile model as plain immutable Kotlin: the activity, equipment and goal catalogs (stable string ids, plain-English labels), body basics with input parsing and unit conversion, injuries with their "avoid" flag, and the rules later plans need (`avoidedAreaIds`, `standingMarks`). It also defines the `ProfileRepository` interface. `composeApp` stores the profile in a local **SQLDelight** database (one file per device, nothing sent anywhere), holds draft state for the forms, and draws the onboarding steps, the injury editor (the existing muscle map in a toggle mode) and the Settings screens. The same step composables serve onboarding and Settings.

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform, SQLDelight 2.4.1 (android-driver, native-driver, sqlite-driver), `kotlin.uuid`, kotlin-test, Compose UI test (desktop), Paparazzi.

**Spec:** `docs/superpowers/specs/2026-10-23-limber-design.md` §6.1 (onboarding), §6.3 ("avoid" flags act like a standing pain mark), §2 (plain English, health data never leaves the device), §9 (data model, flow order and copy are the builder's call).

## Global Constraints

- **Plain English only** on screen (spec §2). Every catalog label passes `Jargon.find`; injury areas are named by `BodyAreas` labels.
- **Nothing leaves the device.** No network, no logging of profile values. The database file lives in the app's private data directory.
- **Stable ids.** Activities, equipment, goals, details and sexes are stored by a string id that never changes once shipped (same rule as `BodyAreas`). Unknown ids read back from the database (a removed option, a newer version) are skipped, never a crash.
- **Everything is optional.** Every step can be left empty; blank body fields are fine. Only a value that is filled in and impossible (height 3 m) blocks Next/Save, with a plain message.
- **Immutable models**: every change returns a new `Profile`. Compose state holders are the only mutable layer.
- **Onboarding shows once**: it is the start screen while `ProfileRepository.load()` is null. Finishing or "Skip setup" saves a profile (possibly empty), so it never shows again; Settings edits it.
- **Muscle map rules unchanged** for the daily map (plan 2). Injury marking reuses the same map, granularity (region when zoomed out, single area past 2.5×) and left/right rules, but a tap toggles instead of cycling.
- Don't edit `core/.../stretch/` or `core/.../figure/` (plan 4 is in flight on another branch).
- `scripts/check.sh` stays the gate; `:core` keeps ≥ 80% coverage. New screens get Paparazzi snapshots, recorded and opened to check.
- Build env: `export JAVA_HOME=/opt/homebrew/opt/openjdk@21 ANDROID_HOME=/opt/homebrew/share/android-commandlinetools`.

## Review Focus

1. **An "avoid" injury not acting as pain**, or on the wrong side. *(Task 2: `avoidedInjuriesBecomeStandingPain`, `pastInjuryWithoutAvoidIsNotStanding`)*
2. **Saving loses data**: a partial write, or editing one section wiping another. *(Task 3: `saveIsOneTransaction`, `saveReplacesEverything`; Task 6: `editingGoalsKeepsInjuries`)*
3. **A future or removed option id crashes the app on load.** *(Task 3: `unknownIdsAreSkipped`)*
4. **Body fields reject reasonable input or accept nonsense** (unit mix-ups, 5'11" vs 180 cm). *(Task 2 parsing tests)*
5. **Onboarding shows again** after it was finished or skipped, or never shows on a fresh install. *(Task 6: `skipSetupSavesAnEmptyProfile`, `freshInstallStartsAtWelcome`)*
6. **The iOS app fails to link sqlite.** *(Task 3: `-lsqlite3` in the Xcode config; `linkDebugFrameworkIosSimulatorArm64` in check.sh)*

---

### Task 1: Core catalogs: activities, equipment, goals

**Files:**
- Create: `core/src/commonMain/kotlin/dev/limber/core/profile/Catalogs.kt`
- Test: `core/src/commonTest/kotlin/dev/limber/core/profile/CatalogsTest.kt`

**Interfaces:**
- Produces (`dev.limber.core.profile`):
  ```kotlin
  interface Choice { val id: String; val label: String }                 // stored by id, shown by label

  enum class ActivityGroup(val label: String) { ENDURANCE, COMBAT_FIELD, COURT_LIFTING_SKILL, EVERYDAY }
  enum class Activity(override val id: String, val group: ActivityGroup, override val label: String) : Choice
  enum class EquipmentGroup(val label: String) { ROLLERS_BALLS, BANDS_STRAPS, FURNITURE_SURFACES, BARS_BLOCKS }
  enum class Equipment(override val id: String, val group: EquipmentGroup, override val label: String) : Choice
  enum class RollerLength : Choice   { SHORT, MEDIUM, LONG }              // "Short (about 30 cm / 12 in)" …
  enum class RollerDiameter : Choice { SLIM, STANDARD }
  enum class RollerDensity : Choice  { SOFT, MEDIUM, FIRM }
  enum class BandStyle : Choice      { LOOP, LONG }                       // "Loops", "Long bands or tubes"
  enum class BandLevel : Choice      { LIGHT, MEDIUM, HEAVY }
  enum class Goal(override val id: String, override val label: String) : Choice
  enum class Sex : Choice { FEMALE, MALE }                                // picks the stretch figure (plan 4/5)
  enum class Units { METRIC, IMPERIAL }

  inline fun <reified T> choiceById(id: String): T? where T : Enum<T>, T : Choice
  fun <T> Set<T>.toggled(item: T): Set<T>
  ```
- Content (spec §6.1, ids in brackets):
  - *Endurance:* Running (track) [running_track], Running (cross-country) [running_xc], Running (road) [running_road], Running (trail) [running_trail], Cycling, Swimming, Rowing, Hiking.
  - *Combat & field sports:* Wrestling, Brazilian jiu-jitsu [bjj], Boxing or MMA [boxing_mma], Judo, Football (American) [football], Soccer, Rugby, Lacrosse, Hockey.
  - *Court, lifting & skill:* Basketball, Volleyball, Tennis, Weightlifting [lifting], CrossFit, Climbing, Gymnastics, Dance, Yoga, Skating.
  - *Everyday life:* Desk or sitting a lot [desk], Gaming, Standing job, Manual labor, Long drives, Lots of phone time (tech neck) [phone_use], Playing an instrument [musician].
  - *Rollers & balls:* Foam roller, Lacrosse or massage ball [massage_ball], Peanut ball, Massage gun. *Bands & straps:* Resistance bands, Stretch or yoga strap [strap], Towel. *Furniture & surfaces:* Yoga mat, Wall, Doorway, Sturdy chair [chair], Couch, Stairs or a step [step], Bed. *Bars & blocks:* Pull-up bar, Yoga blocks, Slant board, Wedge.
  - *Goals:* Touch my toes [touch_toes], Do the splits [splits], Stay injury-free [injury_prevention], Recover faster after training [recovery], Better posture [posture], Sleep better [sleep], Feel less stiff day to day [less_stiff], Move better in my sport [sport].
- [ ] **Step 1: Write the failing tests:** `idsAreUniqueWithinEachCatalog`; `idsAreSnakeCase`; `idsAreFrozen` (the full id list of each enum equals a literal list in the test, so a rename fails loudly); `labelsAreJargonFree` (every label of every `Choice` enum and group passes `Jargon.find`); `everyGroupHasEntries`; `choiceByIdRoundTripsAndUnknownIsNull`; `toggledAddsThenRemoves`.
- [ ] **Step 2: Run** `./gradlew :core:desktopTest --tests '*CatalogsTest*'`. Expected: FAIL.
- [ ] **Step 3: Implement.** **Step 4: Run.** Expected: PASS.
- [ ] **Step 5: Commit** `feat(core): activity, equipment and goal catalogs`.

### Task 2: Core profile model and rules

**Files:**
- Create: `core/src/commonMain/kotlin/dev/limber/core/profile/Profile.kt` (Profile, Injury, FoamRoller, Bands, ProfileRepository)
- Create: `core/src/commonMain/kotlin/dev/limber/core/profile/BodyBasics.kt` (basics, parsing, conversion)
- Create: `core/src/commonMain/kotlin/dev/limber/core/profile/OnboardingStep.kt` (steps)
- Modify: `core/src/commonMain/kotlin/dev/limber/core/body/Marks.kt` (add `toggle`)
- Test: `ProfileTest.kt`, `BodyBasicsTest.kt`, `OnboardingStepTest.kt` in `core/src/commonTest/.../profile/`; `MarksToggleTest.kt` in `.../body/`

**Interfaces:**
- Produces:
  ```kotlin
  data class FoamRoller(val length: RollerLength? = null, val diameter: RollerDiameter? = null, val density: RollerDensity? = null)
  data class Bands(val styles: Set<BandStyle> = emptySet(), val levels: Set<BandLevel> = emptySet())
  data class BodyBasics(val heightCm: Int? = null, val weightKg: Double? = null, val birthYear: Int? = null, val sex: Sex? = null) {
      fun ageIn(year: Int): Int?
  }
  data class Injury(val id: String, val areaIds: Set<String>, val note: String = "", val current: Boolean = true, val surgery: Boolean = false, val avoid: Boolean = true) {
      val mapMark: Mark            // avoid → PAIN (spec §6.3), otherwise SORE: how the injury looks on the map
      fun areaLabels(): List<String>   // via Marks.rows(), so a whole region collapses to "Hamstrings (left)"
      companion object { const val MAX_NOTE = 120; fun new(areaIds: Set<String> = emptySet()): Injury }   // id = Uuid.random()
  }
  data class Profile(
      val activities: Set<Activity> = emptySet(), val equipment: Set<Equipment> = emptySet(),
      val foamRoller: FoamRoller = FoamRoller(), val bands: Bands = Bands(),
      val basics: BodyBasics = BodyBasics(), val units: Units = Units.METRIC,
      val injuries: List<Injury> = emptyList(), val goals: Set<Goal> = emptySet(),
  ) {
      val avoidedAreaIds: Set<String>
      fun standingMarks(): Marks                       // PAIN on every avoided area; plan 5 merges it over the day's marks
      fun withInjury(injury: Injury): Profile          // replaces by id, else appends
      fun withoutInjury(id: String): Profile
  }
  interface ProfileRepository { fun load(): Profile?; fun save(profile: Profile) }   // load() == null → never onboarded

  sealed interface Parsed<out T> { data object Blank; data class Ok<T>(val value: T); data object Invalid }
  object BodyInput {
      val HEIGHT_CM = 90..250; val WEIGHT_KG = 25.0..300.0; val AGE = 8..100
      fun heightCm(text: String): Parsed<Int>
      fun heightFeetInches(feet: String, inches: String): Parsed<Int>     // blank inches = 0; inches 0–11
      fun weight(text: String, units: Units): Parsed<Double>              // returns kg
      fun birthYear(ageText: String, thisYear: Int): Parsed<Int>
      fun feetInches(cm: Int): Pair<Int, Int>; fun pounds(kg: Double): Int; fun displayKg(kg: Double): String
  }
  fun summarize(labels: List<String>, max: Int = 3): String?    // "A, B, C +2 more"; null when empty

  enum class OnboardingStep { WELCOME, ACTIVITIES, EQUIPMENT, ABOUT_YOU, INJURIES, GOALS;
      val next: OnboardingStep?; val previous: OnboardingStep?; val number: Int /* 1–5, 0 for WELCOME */
      companion object { const val COUNT = 5 } }

  // Marks.kt
  fun Marks.toggle(targets: List<BodyArea>, tapped: BodyArea, mark: Mark): Marks   // tapped marked → clear targets, else set mark
  ```
- [ ] **Step 1: Write the failing tests:**
  - `ProfileTest`: `avoidedInjuriesBecomeStandingPain` (avoid injury on `hamstring_outer_l` + `hamstring_inner_l` → standing marks PAIN on exactly those two); `pastInjuryWithoutAvoidIsNotStanding`; `withInjuryReplacesById` and `appendsNew`; `withoutInjuryRemoves`; `mapMarkFollowsAvoid`; `areaLabelsCollapseAWholeRegion` (both left hamstring areas → `["Hamstrings (left)"]`); `newInjuriesGetDistinctIds`; `injuryNoteLongerThanMaxIsRejected` (`require`).
  - `BodyBasicsTest`: `blankIsBlank`; `heightCmInRange`/`outOfRange`/`notANumber`; `feetInchesConverts` (5′11″ → 180, 6′0″ → 183); `inchesOver11AreInvalid`; `weightPoundsConvertsToKg` (165 lb → 74.8 kg ±0.1); `weightAcceptsDecimalComma` ("70,5"); `ageBecomesBirthYear` (16 in 2026 → 2010) and `ageInRoundTrips`; `ageOutOfRange`; `feetInchesOfCm` (180 → 5′11″); `poundsOfKg`.
  - `OnboardingStepTest`: `stepsRunInOrder`; `welcomeHasNoNumberAndGoalsIsFive`; `ends` (`GOALS.next == null`, `WELCOME.previous == null`).
  - `MarksToggleTest`: `toggleSetsThenClears`; `toggleClearsTheWholeRegionWhenTheTappedAreaIsMarked`.
  - `summarize`: empty → null, 2 → "A, B", 5 → "A, B, C +2 more".
- [ ] **Step 2: Run** `./gradlew :core:desktopTest`. Expected: FAIL.
- [ ] **Step 3: Implement.** Uuid needs `@OptIn(ExperimentalUuidApi::class)`. **Step 4: Run.** Expected: PASS; `:core:koverVerify` ≥ 80%.
- [ ] **Step 5: Commit** `feat(core): profile model, body basics parsing and injury rules`.

### Task 3: Local SQLDelight store

**Files:**
- Modify: `gradle/libs.versions.toml` (sqldelight 2.4.1: plugin, runtime, android/native/sqlite drivers), `composeApp/build.gradle.kts` (plugin, `sqldelight { databases { create("LimberDatabase") { packageName = "dev.limber.db" } } }`, drivers per source set)
- Create: `composeApp/src/commonMain/sqldelight/dev/limber/db/Profile.sq`
- Create: `composeApp/src/commonMain/kotlin/dev/limber/storage/SqlProfileRepository.kt`
- Create: `composeApp/src/{androidMain,desktopMain,iosMain}/kotlin/dev/limber/storage/Database.<platform>.kt` (driver factories; desktop also `desktopDataDir(osName, home, env)`)
- Modify: `iosApp/Configuration/Config.xcconfig` (`OTHER_LDFLAGS = $(inherited) -lsqlite3`; the Kotlin framework is static, so the app links sqlite itself)
- Test: `composeApp/src/desktopTest/kotlin/dev/limber/storage/SqlProfileRepositoryTest.kt`, `DesktopDataDirTest.kt`

**Interfaces:**
- Schema (version 1; later changes go in `.sqm` migrations):
  ```sql
  CREATE TABLE profile (id INTEGER NOT NULL PRIMARY KEY CHECK (id = 1), units TEXT NOT NULL,
    height_cm INTEGER, weight_kg REAL, birth_year INTEGER, sex TEXT,
    roller_length TEXT, roller_diameter TEXT, roller_density TEXT);
  CREATE TABLE profile_choice (kind TEXT NOT NULL, value TEXT NOT NULL, PRIMARY KEY (kind, value));
      -- kind: activity | equipment | goal | band_style | band_level
  CREATE TABLE injury (id TEXT NOT NULL PRIMARY KEY, position INTEGER NOT NULL, note TEXT NOT NULL,
    current INTEGER AS kotlin.Boolean NOT NULL, surgery INTEGER AS kotlin.Boolean NOT NULL, avoid INTEGER AS kotlin.Boolean NOT NULL);
  CREATE TABLE injury_area (injury_id TEXT NOT NULL, area_id TEXT NOT NULL, PRIMARY KEY (injury_id, area_id));
  ```
- `class SqlProfileRepository(db: LimberDatabase) : ProfileRepository`: `save` deletes and rewrites all four tables in **one transaction**; `load` returns null when the `profile` row is absent, skips unknown choice ids and area ids not in `BodyAreas`, and keeps injury order by `position`.
- Drivers: Android `AndroidSqliteDriver(Schema, context, "limber.db")`; iOS `NativeSqliteDriver(Schema, "limber.db")`; desktop `JdbcSqliteDriver("jdbc:sqlite:<dataDir>/limber.db", Properties(), Schema)` with `dataDir` = `~/Library/Application Support/Limber` (macOS), `$XDG_DATA_HOME/limber` or `~/.local/share/limber` (Linux), `~/.limber` otherwise.
- `App(profileRepository: ProfileRepository, colorScheme: ColorScheme? = null)`; `AndroidApp`, `Main.kt` and `MainViewController` build the repository once.
- [ ] **Step 1: Write the failing tests** (in-memory `JdbcSqliteDriver(IN_MEMORY)` + `LimberDatabase.Schema.create`): `freshDatabaseLoadsNull`; `fullProfileRoundTrips` (every field set, two injuries); `saveReplacesEverything` (save A then B with fewer activities and one injury removed → load == B); `injuryOrderIsKept`; `unknownIdsAreSkipped` (insert raw rows `activity/ice_dancing`, an injury area `no_such_area` → load ignores them); `saveIsOneTransaction` (a profile whose save throws midway, via a repository subclass hook, leaves the previous profile intact); `reopeningAFileKeepsTheProfile` (temp file driver, close, reopen). `DesktopDataDirTest`: macOS, Linux with and without `XDG_DATA_HOME`, other.
- [ ] **Step 2: Run** `./gradlew :composeApp:desktopTest --tests '*storage*'`. Expected: FAIL.
- [ ] **Step 3: Implement.** **Step 4: Run.** Expected: PASS. Also `:composeApp:compileKotlinIosSimulatorArm64` and `:androidApp:assembleDebug` build.
- [ ] **Step 5: Commit** `feat(storage): keep the profile in a local SQLDelight database`.

### Task 4: The muscle map in toggle mode (for injuries)

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/dev/limber/map/MuscleMapState.kt`
- Test: `composeApp/src/desktopTest/kotlin/dev/limber/map/MuscleMapToggleTest.kt`

**Interfaces:**
- `class MuscleMapState(scene: MapScene, toggleMark: Mark? = null)`. With `toggleMark == null` (the daily map) nothing changes. Otherwise a tap calls `Marks.toggle(targets, tapped, toggleMark)`. Adds `fun recolor(mark: Mark)` (sets `toggleMark` and repaints every marked area with it, used when "avoid" is flipped) and `fun load(areaIds: Set<String>)`.
- [ ] **Step 1: Failing tests:** `toggleModeMarksTheRegionThenClearsIt` (tap a left hamstring at fit twice → marked PAIN, then cleared); `toggleModeZoomedInMarksOneArea`; `recolorRepaintsEverything`; `cycleModeIsUnchanged` (one tap → TIGHT).
- [ ] **Step 2: Run** → FAIL. **Step 3: Implement.** **Step 4: Run** → PASS (existing map tests too).
- [ ] **Step 5: Commit** `feat(map): toggle mode for marking injuries`.

### Task 5: Form state: draft profile, injury editor, body fields, onboarding steps

**Files:**
- Create: `composeApp/src/commonMain/kotlin/dev/limber/profile/ProfileDraft.kt` (`ProfileDraft`, `InjuryEditorState`)
- Create: `composeApp/src/commonMain/kotlin/dev/limber/profile/BasicsForm.kt`
- Create: `composeApp/src/commonMain/kotlin/dev/limber/profile/OnboardingState.kt`
- Test: `composeApp/src/desktopTest/kotlin/dev/limber/profile/ProfileDraftTest.kt`, `BasicsFormTest.kt`, `OnboardingStateTest.kt`

**Interfaces:**
- `class ProfileDraft(initial: Profile)`: `val profile` (Compose state), `fun update(transform: (Profile) -> Profile)`, `var injuryEditor: InjuryEditorState?`, `fun editInjury(existing: Injury?, scene: MapScene)`, `fun saveInjury()` (only when at least one area is picked), `fun cancelInjury()`, `fun deleteInjury(id: String)`.
- `class InjuryEditorState(initial: Injury, scene: MapScene)`: `val map: MuscleMapState` (toggle mode, color from `avoid`), `var note`, `var current`, `var surgery`, `var avoid` (setting it recolors the map), `val canSave`, `fun result(): Injury` (area ids from the map's marks).
- `class BasicsForm(basics: BodyBasics, units: Units, thisYear: Int)`: text for cm / ft / in / weight / age, `sex`, `units` (switching converts the filled values), `val errors: Set<BasicsField>`, `fun result(): BodyBasics?` (null while any field is invalid).
- `class OnboardingState(draft: ProfileDraft, thisYear: Int)`: `var step`, `val basicsForm`, `val canGoNext` (false only when About you has errors), `fun next()` (applies the basics form when leaving About you), `fun back()`, `val isLast`.
- [ ] **Step 1: Failing tests:** `ProfileDraftTest`: `savingAnInjuryAddsIt`, `editingKeepsItsIdAndPosition`, `cancelLeavesTheProfileAlone`, `cannotSaveWithoutAnArea`, `flippingAvoidRecolorsTheMap`, `deleteRemoves`. `BasicsFormTest`: `startsFromSavedValues` (180 cm in imperial shows 5 / 11), `switchingUnitsConverts`, `invalidHeightBlocks`, `blankIsFine`. `OnboardingStateTest`: `nextWalksAllSteps`, `aboutYouErrorsBlockNext`, `leavingAboutYouAppliesTheBasics`, `backFromWelcomeDoesNothing`.
- [ ] **Step 2: Run** → FAIL. **Step 3: Implement.** **Step 4: Run** → PASS.
- [ ] **Step 5: Commit** `feat(profile): draft state for onboarding and settings forms`.

### Task 6: Onboarding screens and first-run routing

**Files:**
- Create: `composeApp/src/commonMain/kotlin/dev/limber/ui/profile/ProfileSections.kt` (stateless `ActivitiesSection`, `EquipmentSection` with foam roller and band details shown under their checkbox when ticked, `AboutYouSection`, `InjuriesSection`, `GoalsSection`, plus shared `ChoiceChips`/`GroupHeader`)
- Create: `composeApp/src/commonMain/kotlin/dev/limber/ui/profile/InjuryEditor.kt` (map + note, Current/Past, "It was surgery", "Avoid this area in routines"; wide: side panel, narrow: map on top)
- Create: `composeApp/src/commonMain/kotlin/dev/limber/ui/screens/OnboardingScreen.kt` (welcome, progress "Step 2 of 5" + bar, title and one-line why, content capped at 640dp wide, bottom Back / Next / Finish)
- Modify: `navigation/Screen.kt` (`Onboarding`), `App.kt` (load the profile off the main thread; start at `Onboarding` when it is null; finish/skip saves and replaces the back stack with `MainMenu`), `strings.xml`
- Test: `composeApp/src/desktopTest/kotlin/dev/limber/ui/OnboardingUiTest.kt` (with an in-memory `FakeProfileRepository`); Paparazzi in `screenshotTests/.../ProfileScreenshotTest.kt`

**Copy (plain, short, no guilt):** Welcome: "Let's set up Limber" / "A few quick questions so your stretches fit what you do, what you have and how your body feels. Everything is optional and stays on this device." Buttons "Get started", "Skip setup". Step titles: "What do you do?", "What do you have?", "About you" (why: "Used to pick your stretch figure and sensible ranges."), "Any injuries?" (why: "Mark them on the map. Areas you avoid are left out of routines until you change it."), "What are you after?". Finish: "Done".
- [ ] **Step 1: Failing tests** (`OnboardingUiTest`, screen level with callbacks; `App` routing goes through `startDestination(profile)`): `freshInstallStartsAtWelcome` (`startDestination(null) == Onboarding`, the welcome shows); `skipSetupSavesAnEmptyProfile` (Skip calls `onSkip`, which `App` turns into saving `Profile()`); `walkThroughSavesChoices` (tick "Running (cross-country)", next ×4 picking "Foam roller" + "Long (about 90 cm / 36 in)", "Touch my toes", Done → repository holds exactly those); `badHeightBlocksNext` (the message shows, Next disabled); `addingAnInjuryListsIt` (open the editor, tap a hamstring via `MuscleMapState.onTap`, save → the list shows "Hamstrings (left)" and "Avoided").
- [ ] **Step 2: Run** → FAIL. **Step 3: Implement.** **Step 4: Run** → PASS.
- [ ] **Step 5: Screenshots** (phone): `onboardingWelcome`, `onboardingActivities` (two ticked), `onboardingEquipment` (foam roller and bands ticked, details showing), `onboardingAboutYou` (imperial, filled), `onboardingInjuries` (one avoided, one past), `injuryEditor` (left hamstrings marked, avoid on); wide: `injuryEditorWide`; `onboardingGoals`. Record, **open every PNG and check** spacing, the progress text, the detail pickers and the pain outline on the injury. Verify.
- [ ] **Step 6: Commit** `feat: first-run onboarding for activities, equipment, body, injuries and goals`.

### Task 7: Settings: edit the profile later

**Files:**
- Create: `composeApp/src/commonMain/kotlin/dev/limber/profile/ProfileSection.kt` (the five sections, their Settings summaries, `basicsSummary`), tested in `ProfileSectionTest`
- Create: `composeApp/src/commonMain/kotlin/dev/limber/ui/screens/SettingsScreen.kt` ("Your profile" rows: Activities, Equipment, About you, Injuries, Goals, each with a one-line `summarize` of what's saved or "Not set")
- Create: `composeApp/src/commonMain/kotlin/dev/limber/ui/screens/ProfileSectionScreen.kt` (one section from `ProfileSections.kt` in a top bar with Back and Save; Back discards)
- Modify: `navigation/Screen.kt` (`Settings`, `ProfileSection(section: String)`), `App.kt`, `MainMenuScreen.kt` (a small "Settings" button with a gear icon at the top right of the menu; `onSettingsClick`), `strings.xml`
- Test: `composeApp/src/desktopTest/kotlin/dev/limber/ui/SettingsUiTest.kt`; Paparazzi `settings` (filled profile) and re-record `mainMenu`/`mainMenuWide` (the new button)

- [ ] **Step 1: Failing tests:** `summariesShowWhatIsSaved` (3 activities + 2 more → "Running (cross-country), Wrestling, Weightlifting +2 more"; nothing → "Not set"); `editingGoalsKeepsInjuries` (save goals in Settings → repository profile still has its injuries); `backDiscards`.
- [ ] **Step 2: Run** → FAIL. **Step 3: Implement.** **Step 4: Run** → PASS.
- [ ] **Step 5: Screenshots:** record `settings`, re-record `mainMenu` and `mainMenuWide`; open and check.
- [ ] **Step 6: Commit** `feat: edit activities, equipment, body, injuries and goals in Settings`.

### Task 8: Gate, docs, manual check

- [ ] **Step 1:** Roadmap: row 3 → `[written](2026-12-07-limber-03-onboarding-profile.md)`; row 2's status → `[written](2026-10-24-limber-02-muscle-map.md)` (it shipped but still says "to write").
- [ ] **Step 2: Manual check on desktop** with a throwaway data dir: first launch shows Welcome; walk through, add an injury on the map; relaunch → menu, not Welcome; Settings → Goals → change, Save; relaunch → kept.
- [ ] **Step 3: `scripts/check.sh`** → exit 0.
- [ ] **Step 4: Commit** `docs: plan 3 written`. Open a PR against `main` with the snapshots and a test plan.

---

**Done when:** a fresh install opens on a skippable five-step setup, the answers survive a restart, Settings can change each part, injuries marked "avoid" come back from `Profile.standingMarks()` as pain on the right areas, and `scripts/check.sh` is green.

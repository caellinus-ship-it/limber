# Limber Plan 2: Muscle Map Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Bring the muscle map we designed in the prototype into the app as its own screen: red fiber-textured muscle art (front and back), pan and zoom, tap to mark tight, sore or pain (whole areas when zoomed out, single muscles when zoomed in), the four extra areas the art lacks, and the "Marked today" list with one-tap Tight/Sore/Pain/✕ buttons.

**Architecture:** A build script turns the CC-BY muscle SVGs into one JSON resource (shapes, kinds, art keys, overlay ellipses). `:core` parses it and does all geometry (path flattening, hit tests, fiber angles, the zoom/pan transform) and all marking rules, as pure tested Kotlin. `composeApp` only draws a `Canvas` from that model and turns gestures into core calls. The map's marks live in screen state for now; saving them is the diagnostic plan's job.

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform `Canvas`/`DrawScope`, kotlinx-serialization (JSON), kotlin-test, Paparazzi. Python 3 (stdlib only) for the art build script.

**Spec:** `docs/superpowers/specs/2026-10-23-limber-design.md` §6.2 (muscle map), §7 (visual design). Reference: the prototype `docs/prototypes/muscle-map/map_template.html` (behavior and look).

## Global Constraints

- **Plain English only** on screen (spec §2); every label comes from `BodyAreas` (`dev.limber.core.body`), which already passes the jargon guard.
- **Palette** (spec §7): body `#A12C2C` / highlight `#C54D4D`, tight `#8AC64E`, sore `#4EC6C6`, pain `#8A4EC6`, via `Palette` / `LocalLimberColors`. **Pain also gets a dashed white outline and a slow pulse**, never color alone.
- **Left/right are the body's own sides.** Art keys ending `_l` are the body's left (on the viewer's right in the front view, the viewer's left in the back view).
- Zoomed out (scale < **2.5×** the fit scale) a tap marks the **whole region on that side** ("Hamstrings (left)"); at or past 2.5× it marks **the single area** ("Hamstring (inner) (left)"). Tapping cycles **tight → sore → pain → clear**.
- Art credit (Ryan Graves, CC BY 4.0) is already on the Credits screen; the vendored SVGs keep their `CREDITS.md` next to them.
- `scripts/check.sh` stays the gate; `:core` keeps ≥ 80% coverage.
- Build env: `export JAVA_HOME=/opt/homebrew/opt/openjdk@21 ANDROID_HOME=/opt/homebrew/share/android-commandlinetools`.

## Review Focus

1. **A tap lands on the wrong muscle or side** (z-order, mirrored views, the scene offset of the back view). *(Task 5 test: `tapInsideAShapeHitsItsArea` over every muscle shape)*
2. **Overlay areas on the wrong side or view** (hip flexor/foot on the front, lower back/lower calf on the back). *(Task 1 test: `overlaysSitOnTheRightSideOfTheirView`)*
3. **Zoom runs away or the map gets lost** (zoom to 0, pan off-screen with no way back). *(Task 3 tests: zoom clamped to 0.6×–16× of fit; `fit` always recovers)*
4. **Mode confusion at the 2.5× boundary**, where the same tap marks a region or a muscle. *(Task 4 tests on `granularityAt`; Task 6 shows the current mode on screen)*
5. **Pain readable without color** (dashed outline present). *(Task 5 screenshot with a pain mark, inspected)*

---

### Task 1: Art pipeline: SVGs → JSON resource → core model

**Files:**
- Create: `art/body-atlas/muscle_layer_front.svg`, `art/body-atlas/muscle_layer_back.svg`, `art/body-atlas/CREDITS.md` (copied verbatim from kit-g/flutter-body-atlas; CC BY 4.0)
- Create: `scripts/muscle-art/build_muscle_map.py` (stdlib only: `xml.etree`, `re`, `json`)
- Create: `composeApp/src/commonMain/composeResources/files/muscle_map.json` (generated, committed)
- Create: `core/src/commonMain/kotlin/dev/limber/core/map/MuscleArt.kt`
- Modify: `core/build.gradle.kts` (kotlinx-serialization plugin + `kotlinx-serialization-json` in commonMain)
- Test: `composeApp/src/desktopTest/kotlin/dev/limber/map/MuscleArtResourceTest.kt`

**Interfaces:**
- Produces (`dev.limber.core.map`):
  ```kotlin
  enum class ShapeKind { DEEP, SKIN, TENDON, MUSCLE, LINE }
  @Serializable data class ArtShape(val kind: ShapeKind, val d: String, val artKey: String? = null)
  @Serializable data class Ellipse(val cx: Float, val cy: Float, val rx: Float, val ry: Float)
  @Serializable data class ArtOverlay(val areaId: String, val ellipse: Ellipse)
  @Serializable data class ArtView(val id: BodyView, val width: Float, val height: Float, val shapes: List<ArtShape>, val overlays: List<ArtOverlay>)
  @Serializable data class MuscleArt(val views: List<ArtView>) { companion object { fun parse(json: String): MuscleArt } }
  enum class BodyView { FRONT, BACK }   // dev.limber.core.body (the BodyView the review noted was missing)
  ```
- Shape kind rules (mirror the prototype): an element whose own or nearest ancestor `id` is a key the catalog knows (`BodyAreas.fromArtKey`) → `MUSCLE` with that key; else `fill="none"` → `LINE`; else inside `non_muscle` → `TENDON`; else inside `face|head|hand|hands|palm|wrist|foot|ankle` → `SKIN`; else `DEEP`. Shapes keep SVG document order (it is the paint order). The script reads the catalog's keys from the prototype `NAMES` table (the same source the catalog was generated from); the test below proves the two agree.
- Overlay ellipses, computed in the script from the bounding boxes of anchor shapes (bbox = min/max over all coordinate pairs in `d`; the art uses absolute commands only), one per side:
  - `hip_flexor_*` (FRONT): centered on `rectus_femoris_*`'s bbox center-x, at its top edge − 14, `rx` = 0.45 × its width, `ry` = 16.
  - `foot_sole_*` (FRONT): centered on `foot_*`'s bbox center, `rx` = 0.4 × width, `ry` = 0.25 × height.
  - `lower_back_*` (BACK): x halfway between the view's center line and `gluteus_maximus_*`'s bbox center-x, y = its top − 28, `rx` = 22, `ry` = 26.
  - `lower_calf_*` (BACK): `gastrocnemius_*`'s bbox center-x, y = its bottom + 18, `rx` = 0.35 × its width, `ry` = 22.

- [ ] **Step 1: Write the failing test** `MuscleArtResourceTest` (reads `src/commonMain/composeResources/files/muscle_map.json` from disk, parses with `MuscleArt.parse`):
  - `bothViewsLoad`: views `[FRONT, BACK]`, sizes `587×1137` and `596×1133`.
  - `muscleKeysMatchTheCatalog`: the set of `artKey`s on `MUSCLE` shapes == `BodyAreas.all.flatMap { it.artKeys }.toSet()` (119 keys).
  - `everyShapeHasPathData`: no blank `d`.
  - `overlaysSitOnTheRightSideOfTheirView`: each of the 8 overlay area ids appears exactly once; hip flexor and foot sole in FRONT, lower back and lower calf in BACK; in FRONT a `_l` overlay's `cx` > `width/2`, in BACK a `_l` overlay's `cx` < `width/2` (and the reverse for `_r`).
- [ ] **Step 2: Run** `./gradlew :composeApp:desktopTest --tests '*MuscleArtResourceTest*'`. Expected: FAIL (no model, no resource).
- [ ] **Step 3: Implement** the model, the script, run it (`python3 -I scripts/muscle-art/build_muscle_map.py`), commit its output.
- [ ] **Step 4: Run the test.** Expected: PASS.
- [ ] **Step 5: Commit** `feat(map): muscle art as a JSON resource with overlay areas`.

### Task 2: Core geometry: path parsing, flattening, hit tests, fiber angle

**Files:**
- Create: `core/src/commonMain/kotlin/dev/limber/core/map/Geometry.kt`
- Test: `core/src/commonTest/kotlin/dev/limber/core/map/GeometryTest.kt`

**Interfaces:**
- Produces:
  ```kotlin
  data class Pt(val x: Float, val y: Float)
  data class Bounds(val left: Float, val top: Float, val right: Float, val bottom: Float) { val width; val height; val centerX; val centerY; fun contains(p: Pt): Boolean }
  sealed interface Seg { data class Move(val p: Pt); data class Line(val p: Pt); data class Cubic(val c1: Pt, val c2: Pt, val p: Pt); data object Close }
  object SvgPath { fun parse(d: String): List<Seg> }          // absolute M L H V C Z; anything else → IllegalArgumentException naming the command
  fun flatten(segs: List<Seg>, stepsPerCurve: Int = 8): List<List<Pt>>   // one polygon per subpath
  fun boundsOf(polygons: List<List<Pt>>): Bounds
  fun containsEvenOdd(polygons: List<List<Pt>>, p: Pt): Boolean
  fun principalAngleDegrees(points: List<Pt>): Float           // long axis, in (-90, 90]; 0 = horizontal
  ```
- [ ] **Step 1: Write the failing tests:** `parsesAbsoluteCommands` (`"M0 0L10 0V10H0Z"` → Move, Line, Line(10,10), Line(0,10), Close); `cubicEndsAtItsEndPoint`; `rejectsRelativeCommands` (`"m0 0 l1 1"` throws, message contains `'m'`); `squareContainsCenterNotOutside`; `holeIsExcludedEvenOdd` (outer square + inner square subpath, center is outside); `boundsOfTriangle`; `principalAngleOfAHorizontalBarIs0` and `OfAVerticalBarIs90` (±1°); `parsesNumbersWithoutSeparators` (`"M1.5-2L3e1 4"` → (1.5,−2), (30,4)).
- [ ] **Step 2: Run** `./gradlew :core:desktopTest --tests '*GeometryTest*'`. Expected: FAIL.
- [ ] **Step 3: Implement.** Flatten cubics by evaluating the Bézier at `stepsPerCurve` even t's. Even-odd ray casting over all subpaths.
- [ ] **Step 4: Run.** Expected: PASS; `:core:koverVerify` still ≥ 80%.
- [ ] **Step 5: Commit** `feat(core): SVG path geometry for the muscle map`.

### Task 3: Core viewport: fit, zoom around a point, pan

**Files:**
- Create: `core/src/commonMain/kotlin/dev/limber/core/map/Viewport.kt`
- Test: `core/src/commonTest/kotlin/dev/limber/core/map/ViewportTest.kt`

**Interfaces:**
- Produces:
  ```kotlin
  /** Scene → screen: screen = scene * scale + offset. fitScale is the scale that fits the whole scene. */
  data class Viewport(val scale: Float, val offsetX: Float, val offsetY: Float, val fitScale: Float) {
      val relativeZoom: Float                                   // scale / fitScale
      fun toScene(screen: Pt): Pt
      fun zoomAt(factor: Float, focus: Pt): Viewport            // keeps the scene point under focus fixed; clamps relativeZoom to [MIN_ZOOM, MAX_ZOOM]
      fun pan(dx: Float, dy: Float): Viewport
      companion object {
          const val MIN_ZOOM = 0.6f; const val MAX_ZOOM = 16f
          fun fit(scene: Bounds, viewWidth: Float, viewHeight: Float, padding: Float = 24f): Viewport
      }
  }
  ```
- [ ] **Step 1: Failing tests:** `fitCentersTheScene`; `zoomKeepsTheFocusPointFixed` (scene point under the focus is the same before and after); `zoomIsClampedBothWays` (zoomAt(1000) → relativeZoom 16; zoomAt(0.0001) → 0.6); `toSceneInvertsTheTransform`; `panMovesTheOffset`.
- [ ] **Step 2: Run** → FAIL. **Step 3: Implement.** **Step 4: Run** → PASS.
- [ ] **Step 5: Commit** `feat(core): muscle map viewport math`.

### Task 4: Core marking rules and the "Marked today" rows

**Files:**
- Create: `core/src/commonMain/kotlin/dev/limber/core/body/Marks.kt`
- Test: `core/src/commonTest/kotlin/dev/limber/core/body/MarksTest.kt`

**Interfaces:**
- Produces:
  ```kotlin
  enum class Granularity { REGION, AREA }
  const val DETAIL_ZOOM = 2.5f
  fun granularityAt(relativeZoom: Float): Granularity          // >= DETAIL_ZOOM → AREA
  fun tapTargets(area: BodyArea, granularity: Granularity): List<BodyArea>   // REGION → BodyAreas.inRegion(area.region, area.side)
  data class MarkRow(val label: String, val mark: Mark, val areaIds: List<String>)
  data class Marks(val byArea: Map<String, Mark> = emptyMap()) {
      fun markOf(areaId: String): Mark?
      fun cycle(targets: List<BodyArea>): Marks                 // next after the first target's mark: null → TIGHT → SORE → PAIN → null, applied to all
      fun set(targets: List<String>, mark: Mark?): Marks         // null clears
      fun rows(): List<MarkRow>
  }
  ```
  `rows()`: group marked areas by (region, side). If **every** area in that region+side carries the **same** mark → one row labelled `region.displayName` + side suffix (`" (left)"`, `" (right)"`, none for CENTER). Otherwise one row per (area label, mark). Rows ordered by `Region` order, then LEFT, RIGHT, CENTER, then area order in the catalog.
- [ ] **Step 1: Failing tests:** `granularitySwitchesAt2point5`; `regionTapTargetsTheWholeRegionOnThatSide`; `areaTapTargetsJustTheArea`; `cycleGoesTightSorePainClear`; `cycleAppliesTheFirstTargetsNextMarkToAll`; `setNullClears`; `wholeRegionCollapsesToOneRow` (both hamstring areas left tight → `["Hamstrings (left)" tight]`); `mixedRegionListsAreas` (outer tight, inner sore → two rows with area labels); `centerAreaRowHasNoSide` (only abs tight → row `"Abs"`, because the Core region also holds the side abs, so it isn't whole); `rowsAreOrderedByRegion`.
- [ ] **Step 2: Run** → FAIL. **Step 3: Implement** (immutable: every operation returns a new `Marks`). **Step 4: Run** → PASS.
- [ ] **Step 5: Commit** `feat(core): marking rules for the muscle map`.

### Task 5: The map drawing and hit testing (static)

**Files:**
- Create: `composeApp/src/commonMain/kotlin/dev/limber/map/MapScene.kt` (render model built once from `MuscleArt`: per shape a Compose `Path`, polygons, bounds, fiber angle; the two views laid out side by side with a 40-unit gap; scene `Bounds`)
- Create: `composeApp/src/commonMain/kotlin/dev/limber/map/MuscleMapCanvas.kt` (`@Composable fun MuscleMapCanvas(scene: MapScene, marks: Marks, viewport: Viewport, hoverArea: String?, modifier: Modifier)`)
- Test: `composeApp/src/desktopTest/kotlin/dev/limber/map/MapSceneTest.kt`; Paparazzi `muscleMapMarked` in `ScreenshotTest.kt`

**Interfaces:**
- Consumes: Task 1–4 types.
- Produces: `class MapScene { val bounds: Bounds; fun hitTest(scenePoint: Pt): BodyArea? }` (topmost hit wins: overlays first, then muscles in reverse paint order; skin/deep/tendon/line never hit) and `fun MapScene.Companion.from(art: MuscleArt): MapScene`.
- Drawing (per frame, in this order): DEEP (`#2A0A08`-ish dark red), SKIN (`#4A3530`), TENDON (`#E9DFCD`), MUSCLE (radial gradient highlight→body→`#5A1410` over the shape's bounds; then fiber lines clipped to the shape, 2.6 scene units apart, along `principalAngleDegrees`; then a thin dark outline), LINE (stroke `#2A0503`), overlays (drawn like muscles with a soft edge). Marked shapes swap the gradient for the mark color (light→mark→dark) and add a glow stroke in the mark color; PAIN adds a dashed white outline and an alpha pulse (`rememberInfiniteTransition`, ~1.3 s).
- [ ] **Step 1: Failing tests** in `MapSceneTest` (built from the real JSON): `tapInsideAShapeHitsItsArea`: for every MUSCLE shape, find a point inside its own polygon that no shape painted later also contains, and assert `hitTest` returns `BodyAreas.fromArtKey(shape.artKey)`; skip shapes fully covered (assert at least 110 of 119 keys were checkable). `overlayHits`: each overlay ellipse center hits its overlay area. `backViewIsOffsetRight`: a point inside `biceps_femoris_l`'s polygon (back view) is at scene x > front width.
- [ ] **Step 2: Run** → FAIL. **Step 3: Implement** `MapScene` and `MuscleMapCanvas`. **Step 4: Run** → PASS.
- [ ] **Step 5: Screenshot:** add `muscleMapMarked` (phone size; fit viewport; marks: left hamstrings TIGHT, right calf PAIN, left shoulders SORE). Record, **open the PNG and check**: red fibered muscles, tendons off-white, three mark colors visible, dashed outline on the calf. Then `verifyPaparazziDebug` → PASS.
- [ ] **Step 6: Commit** `feat(map): draw the muscle map and hit-test taps`.

### Task 6: Interaction and the Muscle map screen

**Files:**
- Create: `composeApp/src/commonMain/kotlin/dev/limber/map/MuscleMap.kt` (stateful map: viewport state, gestures, buttons, mode label)
- Create: `composeApp/src/commonMain/kotlin/dev/limber/ui/screens/MuscleMapScreen.kt` (map + "Marked today" list + key)
- Modify: `navigation/Screen.kt` (`object MuscleMap`), `App.kt` (route; art loaded once with the other resources), `MainMenuScreen.kt` (a "Muscle map" card under Routines: "Mark what's tight or sore"), `strings.xml`
- Test: `MuscleMapScreenStateTest` (desktop) for the screen's state holder; Paparazzi `muscleMapScreen` and `muscleMapScreenWide`

**Interfaces:**
- `class MuscleMapState(scene: MapScene) { var viewport; var marks; fun onTap(screen: Pt); fun onZoom(factor: Float, focus: Pt); fun onPan(dx: Float, dy: Float); fun onResize(width: Float, height: Float); fun setRow(row: MarkRow, mark: Mark?); fun clearAll(); val granularity: Granularity }` — plain class holding Compose `mutableStateOf`, all logic delegated to core.
- Gestures: pinch and drag (`detectTransformGestures`), tap and double-tap (`detectTapGestures`: tap → `onTap`, double-tap → zoom 2× at the point), mouse wheel / trackpad scroll → zoom at the cursor (pointer events of type `Scroll`). Buttons over the map: **+**, **−**, **⟲ fit**, **Front**, **Back**. A small label shows the mode: "Marking whole areas · zoom in for single muscles" or "Marking single muscles".
- List: one card per `MarkRow` with **Tight / Sore / Pain** buttons (selected one filled in its mark color, text dark) and **✕**; "Clear all"; "Nothing marked yet." when empty. Key: three swatches with "Tight: more stretching here today", "Sore: gentle work, no deep stretch", "Pain: skipped today".
- Layout: wide (≥ 840dp) → map on the left, list on the right (320dp); narrow → map on top (60% height), list below.
- [ ] **Step 1: Failing tests** (`MuscleMapScreenStateTest`, with a real `MapScene`): `tapAtFitMarksTheWholeRegion` (tap inside `biceps_femoris_l` at fit → both left hamstring areas TIGHT); `tapZoomedInMarksOneArea` (zoom 3× at that point, tap → only `hamstring_outer_l`); `tapOnEmptySpaceDoesNothing`; `setRowChangesEveryAreaInIt`; `resizeRefitsWhenNeverZoomed`.
- [ ] **Step 2: Run** → FAIL. **Step 3: Implement** state, `MuscleMap`, screen, navigation, menu card. **Step 4: Run** → PASS.
- [ ] **Step 5: Screenshots** `muscleMapScreen` (phone, two rows marked) and `muscleMapScreenWide` (PIXEL_C). Record, open both PNGs and check the list buttons, the key and the mode label; verify.
- [ ] **Step 6: Manual check on desktop:** `./gradlew :composeApp:createDistributable`, open the app, go to Muscle map: scroll-zoom around the cursor, drag to pan, tap a hamstring at fit (whole area), zoom past 2.5× and tap (single muscle), use the list buttons, ⟲ fit.
- [ ] **Step 7: `scripts/check.sh`** → exit 0. **Commit** `feat: muscle map screen with marking and the Marked today list`.

---

**Done when:** the app's main menu opens a Muscle map screen that looks and behaves like the prototype, with all tests and `scripts/check.sh` green.

# Limber Plan 4: Stretch Figure & Library Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Replace the placeholder glyphs with a posable figure drawn in code. Each stretch is a few keyframes, and the same data gives both the still picture and the animation. Ship a first library of about 26 stretches covering every body region, shown in the menu and animated in the player (mirrored on the second side).

**Architecture:** `:core` owns the rig (bones, absolute-angle poses, forward kinematics that sets the figure on the ground), interpolation, mirroring, and the stretch library as a typed Kotlin DSL with validation tests. A JVM-only test tool renders every stretch to a contact-sheet PNG with AWT, for authoring and review. `composeApp` draws the figure (capsule limbs in the palette reds, equipment props) and animates keyframes. The player keeps its `Pose`/`SessionCategory` view models, now built from the library, until Plan 5 rebuilds routines.

**Tech Stack:** Kotlin Multiplatform, Compose `Canvas`, Java AWT (test-only contact sheet), kotlin-test, Paparazzi.

**Spec:** `docs/superpowers/specs/2026-10-23-limber-design.md` §6.5 (stretch library & figure), §6.4 (routines mix dynamic and holds), §7 (palette), §2 (plain English, no loading painful areas).

## Global Constraints

- **Scope cut (ruling, stated to the user):** this plan ships the system plus **~26 stretches**; the rest of the spec's ~80 are a follow-up content pass in the same format.
- Every stretch carries (spec §6.5): plain-English name, target areas (BodyArea ids), dynamic or hold, seconds (or reps for dynamic), sides, required equipment, contraindications (areas whose PAIN mark excludes it), a voice cue, and keyframes.
- Names and cues pass `Jargon.find(...)` empty. Targets and contraindications must be real `BodyAreas` ids.
- Figure colors: near-side limbs `#C54D4D` (body highlight), far-side limbs and torso shading `#A12C2C`, outline `#3A0906`; props neutral grey.
- Two-sided stretches mirror the figure for the second side.
- `scripts/check.sh` stays green; `:core` ≥ 80% coverage.

## Review Focus

1. **A pose a person would get hurt copying** (e.g. knee bent the wrong way, rounded spine where it should be flat). *(Task 4: every stretch reviewed on the contact sheet; bone angle limits tested in Task 1 `jointLimitsHold`)*
2. **Figure floating or sinking** relative to the floor. *(Task 1 test `lowestPointRestsOnTheGround`)*
3. **Mirroring changes the stretch** instead of just the side. *(Task 1 test `mirrorFlipsXAndKeepsLengths`)*
4. **A target or contraindication pointing at a non-existent area.** *(Task 2 test `everyAreaIdExists`)*
5. **Library gaps:** a region nobody can stretch. *(Task 2 test `everyRegionHasAStretch`)*

---

### Task 1: Rig, poses and forward kinematics (`:core`)

**Files:** Create `core/src/commonMain/kotlin/dev/limber/core/figure/Rig.kt`; Test `core/src/commonTest/kotlin/dev/limber/core/figure/RigTest.kt`

**Interfaces:**
```kotlin
enum class View { SIDE, FRONT }
enum class Bone { TORSO, NECK, UPPER_ARM_L, FOREARM_L, UPPER_ARM_R, FOREARM_R, THIGH_L, SHIN_L, FOOT_L, THIGH_R, SHIN_R, FOOT_R }
enum class Joint { PELVIS, CHEST, HEAD, SHOULDER_L, ELBOW_L, HAND_L, SHOULDER_R, ELBOW_R, HAND_R, HIP_L, KNEE_L, ANKLE_L, TOE_L, HIP_R, KNEE_R, ANKLE_R, TOE_R }
/** Absolute bone directions in degrees: 0 = forward (screen right), 90 = down, -90 = up, 180 = back. */
data class Pose(val view: View, val angles: Map<Bone, Float>) {
    fun with(vararg changes: Pair<Bone, Float>): Pose
    fun mirrored(): Pose                         // angle a → 180 − a
    companion object { fun standing(view: View): Pose }
}
data class Figure(val view: View, val joints: Map<Joint, Pt>)   // y down; ground is y = 0, so every joint has y <= 0
object Rig {
    fun solve(pose: Pose): Figure                // forward kinematics, then shift so the lowest joint rests on y = 0
    fun interpolate(a: Pose, b: Pose, t: Float): Pose   // shortest-arc per bone, eased (smoothstep)
    val HEAD_RADIUS: Float
}
```
Bone lengths (figure units, standing ≈ 180 tall): torso 55, neck 12, upper arm 30, forearm 28, thigh 44, shin 42, foot 16; head radius 11. Shoulders attach at the chest, hips at the pelvis, offset sideways along the torso's normal by ±14 / ±9 in FRONT view and ±2 / ±2 in SIDE view (depth hint).

- [ ] **Step 1: Failing tests:** `standingIsUpright` (FRONT: head above pelvis, feet on y=0, symmetric); `lowestPointRestsOnTheGround` (a lying pose and a squat both have max y = 0); `bonesKeepTheirLengths` (|CHEST − PELVIS| = 55 for any pose); `mirrorFlipsXAndKeepsLengths`; `interpolateHalfwayTakesTheShortArc` (170° → −170° passes through 180°, not 0°); `jointLimitsHold` (`Pose.standing` and a deep kneel never put the knee's shin direction more than 180° from the thigh's).
- [ ] **Step 2: Run** `./gradlew :core:desktopTest --tests '*RigTest*'` → FAIL. **Step 3: Implement.** **Step 4: Run** → PASS.
- [ ] **Step 5: Commit** `feat(core): stretch figure rig with forward kinematics`.

### Task 2: Library schema, DSL and validation (`:core`)

**Files:** Create `core/src/commonMain/kotlin/dev/limber/core/stretch/Stretch.kt`, `.../stretch/StretchLibrary.kt` (starts with 3 stretches: the old placeholders); Test `core/src/commonTest/kotlin/dev/limber/core/stretch/StretchLibraryTest.kt`

**Interfaces:**
```kotlin
enum class Equipment { FOAM_ROLLER, MASSAGE_BALL, LOOP_BAND, LONG_BAND, STRAP, TOWEL, MAT, WALL, DOORWAY, CHAIR, COUCH, STEP, BED, PULL_UP_BAR, BLOCKS }
enum class StretchKind { HOLD, DYNAMIC }
enum class Sides { BOTH, NONE }
enum class PropKind { WALL, STEP, CHAIR, DOOR_FRAME, BAND, ROLLER, BALL, MAT }
data class Prop(val kind: PropKind, val at: Joint, val to: Joint? = null)   // BAND spans at→to; others sit at/under a joint
data class Keyframe(val pose: Pose, val holdMs: Int, val moveMs: Int)
data class Stretch(
    val id: String, val name: String, val cue: String,
    val targets: Set<String>, val avoidIfPain: Set<String>,
    val kind: StretchKind, val seconds: Int, val sides: Sides,
    val equipment: Set<Equipment>, val props: List<Prop>, val keyframes: List<Keyframe>,
) { val view: View; val keyPose: Pose /* last keyframe: the still picture */ }
object StretchLibrary { val all: List<Stretch>; fun byId(id: String): Stretch? }
```
`avoidIfPain` defaults to `targets` (never load a painful muscle, spec §6.3). DSL: `stretch(id, name) { cue(...); targets(...); hold(seconds) or dynamic(seconds); bothSides(); needs(...); prop(...); key(pose, holdMs, moveMs) }`.
- [ ] **Step 1: Failing tests:** `idsAreUnique`; `namesAndCuesArePlainEnglish`; `everyAreaIdExists` (targets and avoidIfPain ∈ `BodyAreas`); `everyStretchHasAKeyframeAndSaneTiming` (seconds 10..120, keyframe ms > 0); `holdStretchesEndInTheirHold` (last keyframe holdMs ≥ 1000); `propsMatchEquipment` (a BAND prop requires LOOP_BAND/LONG_BAND/STRAP, ROLLER → FOAM_ROLLER, etc.); `avoidIfPainCoversTargets`.
- [ ] **Step 2: Run** → FAIL. **Step 3: Implement** the schema, DSL and the 3 starting stretches. **Step 4: Run** → PASS.
- [ ] **Step 5: Commit** `feat(core): stretch library schema with validation`.

### Task 3: Contact-sheet preview tool (JVM test, AWT)

**Files:** Create `core/src/desktopTest/kotlin/dev/limber/core/stretch/ContactSheet.kt` (test that writes `core/build/figures/contact-sheet.png`: one cell per stretch, key pose plus the first keyframe ghosted, name under it, ground line, props).
- [ ] **Step 1: Write** the test `renderContactSheet` (asserts the PNG exists and has one cell per stretch). **Step 2: Run** `./gradlew :core:desktopTest --tests '*ContactSheet*'` → PASS; **open the PNG** and check the 3 starting stretches read correctly.
- [ ] **Step 3: Commit** `test(core): contact sheet for authoring stretch poses`.

### Task 4: Author the first library (~26 stretches)

**Files:** Modify `StretchLibrary.kt`; extend `StretchLibraryTest`.

The set (plain names; ✦ = needs equipment):
Standing hamstring stretch ✦step · Seated forward fold · Band hamstring stretch ✦band · Kneeling hip flexor stretch · Couch stretch ✦couch · Standing quad stretch · Wall calf stretch ✦wall · Bent-knee calf stretch ✦wall · Kneeling shin stretch · Figure-four stretch · Pigeon stretch · Butterfly stretch · Side lunge (dynamic) · Child's pose · Cat-cow (dynamic) · Lying spinal twist · Thread the needle · Standing side bend · Doorway chest stretch ✦doorway · Cross-body shoulder stretch · Overhead arm stretch (back of arm) · Neck side stretch · Wrist and forearm stretch · Leg swings (dynamic) · Arm circles (dynamic) · Foam roller calf roll ✦roller (dynamic) · Foot roll ✦ball (dynamic).
- [ ] **Step 1: Failing test** `everyRegionHasAStretch`: for every `Region`, some stretch targets an area in it. Run → FAIL (3 stretches).
- [ ] **Step 2: Author** the stretches, regenerating the contact sheet after each few. **Check every figure on the sheet** against how the stretch is actually done (Review Focus 1): spine shape, knee direction, foot on the floor, which limb is stretched. Fix angles until each reads correctly at thumbnail size.
- [ ] **Step 3: Run** `:core:allTests :core:koverVerify` → PASS.
- [ ] **Step 4: Commit** `feat(core): first stretch library, 27 stretches across every region`.

### Task 5: Compose figure renderer and animation

**Files:** Create `composeApp/src/commonMain/kotlin/dev/limber/figure/StretchFigure.kt`; Test Paparazzi `stretchFigures` (a grid of 6 key poses) + desktop test `FigureTimelineTest`.

**Interfaces:**
```kotlin
/** Pose at time t (ms) through the keyframes, looping; hold stretches stay in their last pose with a slow breath sway. */
fun poseAt(stretch: Stretch, timeMs: Long): Pose     // in dev.limber.figure (pure, testable)
@Composable fun StretchFigure(stretch: Stretch, modifier: Modifier = Modifier, animate: Boolean = false, mirrored: Boolean = false)
```
Drawing: fit the figure's bounding box (plus props) into the canvas with padding; ground line; far-side limbs first in `#A12C2C`, torso, then near-side limbs in `#C54D4D` as round-capped strokes (torso 16, thigh 13, shin 11, upper arm 10, forearm 9 figure units) with a thin `#3A0906` outline under each; head as a filled circle. Props in grey (`#6B6B70`): wall/door frame as vertical bars, step/chair as blocks at the joint, band as a thin line between two joints, roller/ball as circles under the joint.
- [ ] **Step 1: Failing tests** (`FigureTimelineTest`): `holdEndsInItsKeyPose` (t = total keyframe time + 10 s → angles within 2° of keyPose); `dynamicLoops` (poseAt(t) == poseAt(t + cycle)); `startsAtFirstKeyframe`.
- [ ] **Step 2: Run** → FAIL. **Step 3: Implement** `poseAt` and `StretchFigure` (animation via `withFrameMillis` when `animate`). **Step 4: Run** → PASS.
- [ ] **Step 5: Screenshot** `stretchFigures`; record, open the PNG, check; verify.
- [ ] **Step 6: Commit** `feat: draw and animate the stretch figure`.

### Task 6: Real stretches in the menu and the player

**Files:**
- Modify `data/Pose.kt` → a plain view model `Pose(id: Int, stretchId: String, name: String, description: String, baseTime: Int, hasTwoSides: Boolean)` (no longer serialized), built from `StretchLibrary`.
- Replace `data/YogaRepository.kt` with `data/StretchRepository.kt`: poses from the library (stable int ids by library order); three sample routines until Plan 5: **Morning sampler** (~5 min, mixes dynamic + holds), **Desk reset** (~3 min), **Wind-down** (~8 min, holds).
- Delete `files/poses.json`, `files/categories.json`; update `PlaceholderContentTest` → `SampleRoutinesTest` (every routine's stretches exist; morning has both kinds; desk reset ≤ 3.5 min; names plain English).
- Modify `ui/components/PoseImage.kt` → draws `StretchFigure` for the pose's stretch (still image in thumbnails); `PracticeScreen` animates it and mirrors on the second side (`phase.sideSwitched`).
- Update screenshot data and goldens.
- [ ] **Step 1: Failing test** `SampleRoutinesTest`. **Step 2: Run** → FAIL. **Step 3: Implement.** **Step 4: Run** → PASS; `scripts/check.sh` → 0 after re-recording goldens (open them: menu shows figures, player shows the current stretch).
- [ ] **Step 5: Manual check** on desktop: menu shows figures; start the Morning sampler; the figure animates, flips for the second side, and the dynamic moves loop.
- [ ] **Step 6: Commit** `feat: routines and menu show the stretch figure`.

---

**Done when:** the menu and player show real stretches as an animated figure, the library passes validation with every region covered, and `scripts/check.sh` is green.

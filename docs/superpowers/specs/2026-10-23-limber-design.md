# Limber: Design

**Status:** draft for review · **Date:** 2026-10-23 · **License:** AGPL-3.0

Limber is a personalized stretching app for Linux, Android, macOS and iOS. Each day starts with a short check-in that finds what's tight or sore. That result shapes three short routines: morning, during the day, and before bed. It is built for one person and a small circle of teammates and friends, not for an app store audience (yet).

A companion design, [Lumen extensions](2026-10-23-lumen-extensions-design.md), covers the desktop "time to stretch" nudge. That nudge comes from Lumen, the sibling screen-time app.

---

## 1. Intent: why this exists

Generic stretching apps hand everyone the same routine. Limber starts from **what you do** (running, wrestling, a desk job, gaming, and so on), **what you own** (foam roller, bands, a wall, a doorway) and **how your body feels today**. It turns those into routines short enough to actually do three times a day.

What makes it Limber:

- **A daily diagnostic.** A few test poses, then a muscle map you tap. That decides what today's routines work on.
- **A real-looking muscle map.** Anatomical fibers and tendons, zoomable down to single muscles, but every label is in plain English.
- **Small and frequent.** About 5 minutes in the morning, 3 during the day, 10 at night.
- **Shared with friends.** Groups, shared routines and streaks, synced the same way Lumen syncs (end-to-end encrypted XMPP).

## 2. Goals, non-goals, anti-goals

### Goals (v1)

1. Onboarding that captures activities, equipment (with sizes and types), body basics, injury history and goals.
2. A once-a-day morning diagnostic: test poses chosen by activity, plus a zoomable, tappable muscle map.
3. Three daily routines whose content adapts to the diagnostic, the equipment and the activities.
4. A library of about 80 stretches, each illustrated and animated on one posable figure.
5. Runs on Linux, Android, macOS and iOS, with a person's data synced across their Android, macOS and Linux devices (iOS sync comes later).
6. Groups: share routines, see group streaks, optionally share sore areas.
7. Progress: streaks, a muscle heatmap over time, test-pose trends, and soreness linked to imported workouts.
8. On desktop, a "time to stretch" nudge driven by Lumen's activity data.

### Non-goals (v1)

- Public App Store or Play Store release. Distribution is sideloading, TestFlight and direct builds.
- Camera pose detection that measures flexibility. Design so it can come later; don't build it.
- Video demos or recorded voice clips.
- A coach view of teammates' data.
- Reading sleep or heart-rate data from Health. Workouts only (see §6.6).
- Sync and friends on iOS (iOS is local-only at v1).
- End-to-end encryption for group content. Only one-to-one sore-area sharing is encrypted (§6.7).
- Windows and web.
- A desktop nudge for people without Lumen (the user decided the nudge requires Lumen).

### Anti-goals (failures even if everything technically works)

- **Anatomy jargon anywhere a person can see it.** No "soleus" or "TFL". Every label is everyday English: "Lower calf", "Outer hip", "Hamstring (inner)". Latin names may exist only as internal IDs.
- **Loading a muscle the person marked as painful.** Pain overrides everything else in routine selection.
- **Acting like a doctor.** Limber never diagnoses. Pain that lasts gets a "consider seeing someone" note and nothing more.
- **Leaking health data.** Diagnostic, injury and body data never leave the person's own devices unless they explicitly share them (only "sore areas" are shareable; see §6.7).
- **Nagging.** One nudge, snoozable. No guilt copy, and no red badges for a missed day.
- **Pain that relies on color alone.** Pain always has a second, non-color cue too (§7).

## 3. Who it's for

The user and their circle: teammates (for example a cross-country or wrestling team) and friends. People without much technical knowledge must be able to install a build, sign up and join a group without help. Expect teenage users: copy must be plain, and nothing should push through pain.

## 4. Constraints

| Constraint | Detail |
|---|---|
| License | **AGPL-3.0** for the whole app. Required anyway, because Limber reuses Lumen code, which is AGPL-3.0. |
| Platforms | Linux, Android, macOS, iOS. |
| Stack | **Kotlin Multiplatform + Compose Multiplatform**, the same as Lumen. |
| Fork base | **[SimonSchubert/YogaBase](https://github.com/SimonSchubert/YogaBase)** (MIT; Compose Multiplatform; already runs on Android, iOS, Linux and macOS). Keep the code (session player, timer, voice cues, left/right side switching, streaks, screenshot tests). **Replace all of its pose art and audio**: their provenance is unclear and may be Flaticon assets that can't be sublicensed. Relicense the fork AGPL-3.0, keeping YogaBase's MIT notice for the original code. |
| Sync | Reuse Lumen's `core` and `transport-xmpp` (E2EE envelope, multi-device, public-server sign-up). Limber uses **its own XMPP account**, separate from the person's Lumen account. |
| iOS sync gap | Lumen's XMPP client is Smack, a Java library, so it runs on JVM desktop and Android but **not iOS**, and Lumen's encryption code is JVM-only too. **Decision: iOS ships local-only first.** It has the full app except sync and friends; iOS sync (its own transport plus a port of the encryption and device protocol) comes in a later version. |
| Muscle art | Ryan Graves' front and back muscle SVGs, **CC BY 4.0** (via `kit-g/flutter-body-atlas`). Attribution must appear in the app (About/Credits). Recolored and fiber-textured; see §7 and the prototype. |
| Distribution | Me + team/friends. **The user has a paid Apple Developer account:** TestFlight for iOS, HealthKit entitlement, notarized macOS builds. Android: direct APK; Linux: direct builds. GPL-family licenses and Apple's App Store terms conflict, which matters only if iOS ever goes public; it doesn't block TestFlight. |

## 5. Platforms at a glance

| | Android | iOS | macOS | Linux |
|---|---|---|---|---|
| Routines, diagnostic, map | ✓ | ✓ | ✓ | ✓ |
| Sync | Smack | **later version** (local-only at v1) | Smack | Smack |
| Health import | Health Connect | HealthKit | — | — |
| Reminders | fixed-time notification | fixed-time notification | Lumen-driven nudge | Lumen-driven nudge |

Health data imported on a phone syncs to desktop like any other record.

## 6. What the user decided, part by part

### 6.1 Onboarding

Onboarding has four parts. Everything can be edited later in settings.

**Activities** (multi-select checkboxes, grouped):
- *Endurance:* running (track / cross-country / road / trail), cycling, swimming, rowing, hiking
- *Combat & field:* wrestling, BJJ, boxing/MMA, judo, football, soccer, rugby, lacrosse, hockey
- *Court, lifting & skill:* basketball, volleyball, tennis, lifting, CrossFit, climbing, gymnastics, dance, yoga, skating
- *Lifestyle:* sedentary/desk, gaming, standing job, manual labor, long drives, heavy phone use (tech neck), musician posture

**Equipment** (multi-select, with follow-up details):
- *Rollers & balls:* foam roller (**length, diameter, density**), lacrosse/massage ball, peanut ball, massage gun
- *Bands & straps:* resistance bands (**loop vs long, resistance level**), stretch/yoga strap, towel as a stand-in
- *Furniture & surfaces:* yoga mat, wall, doorway, sturdy chair, couch, stairs/step, bed (for the night routine)
- *Bars & blocks:* pull-up bar (for hangs), yoga blocks, slant board, wedge

**Profile:**
- *Body basics:* height, weight, age, sex. Sex picks the **stretch figure** (drawn in code) and adjusts some flexibility norms. *(My call:)* the muscle map stays one body in v1; a second muscle-map body would need new licensed art.
- *Injury history:* past or current injuries and surgeries, marked on the same muscle map plus a short note, with "avoid this area" flags.
- *Goals:* e.g. touch toes, splits, injury prevention, recovery, posture, sleep better.

**Optional:** connect Health (phones only), and pair with Lumen (desktop only; see §6.8).

### 6.2 The morning diagnostic (once a day)

It runs once, in the morning, and sets all three routines for that day. The day and night routines only open with a quick "anything new?" muscle-map tap, which is skippable.

**Step 1: test poses.** About 4 poses, **chosen from the person's activities and rotated day to day.** A runner might get toe touch, knee-to-wall (ankle), kneeling lunge (hip flexor) and calf raise; a wrestler might get neck, shoulder and hip tests. Each pose is rated **easy / tight / painful**. Reach checkpoints (e.g. toe touch: knees / shins / ankles / floor / palms) are optional extra detail where a pose has a natural scale. The user was lukewarm but not against them. *(My call: use checkpoints only on poses where they're obvious; they feed the pose-trend charts.)*

**Step 2: muscle map.** The person marks muscles **tight, sore or pain**.
- *(My call:)* test-pose results pre-fill suggestions on the map (a tight toe touch suggests the hamstrings and calves), which the person confirms or clears.
- Front and back views side by side, with pan and zoom: scroll or pinch, drag, double-tap, +/− buttons, and quick jumps (Front, Back, Legs, Shoulders).
- **Zoomed out, a tap marks a whole area** ("Hamstrings (left)"). **Past about 2.5× zoom, a tap marks a single muscle** ("Hamstring (inner) (left)").
- Tapping a muscle cycles tight → sore → pain → clear. The **"Marked today"** list below the map shows each marked area with **Tight / Sore / Pain / ✕ buttons**, so changing a mark never means tapping the muscle several times.
- Left and right are separate everywhere.
- **Areas the source art doesn't have but stretching needs:** lower back, hip flexors, lower calf, bottom of the foot. Add them as extra tappable areas (overlay shapes) at the right spots.

**Skipped check-in:** yesterday's map carries over **at reduced weight**, and the app shows a gentle "quick re-check?" prompt.

### 6.3 How the diagnostic changes routines

- **Tight →** *swap* the routine's generic stretches for ones that target the tight areas. **Routine length stays the same.**
- **Sore →** gentle work only: rolling, light mobility, no deep or long stretching.
- **Pain →** nothing that loads that muscle. If the same spot is marked painful **3 or more days in a row**, show a calm "consider seeing a physio or doctor" note. No diagnosis.
- **Injury-history "avoid" flags** act like a standing "pain" mark until the person removes them.
- Activities set the baseline emphasis (a runner gets more calves, hips and hamstrings; a desk worker gets more hip flexors, upper back and neck) when nothing is marked.
- Equipment decides which variation of a stretch is used (a band-assisted hamstring stretch only if they have a band; foam-roller work sized to their roller).

### 6.4 The three routines

| Routine | Length | When |
|---|---|---|
| Morning | ~5 min | after the check-in |
| Day | ~3 min | desktop: when Lumen's nudge fires; phone: a fixed time set in settings |
| Night | ~10 min | before bed; can use the bed as equipment |

- **Every routine mixes moving (dynamic) stretches and holds.** The user chose this over "moving in the morning, holds at night".
- **Playback:** the timer advances automatically, with voice cues ("switch sides", "next: couch stretch"). Tap to pause or skip. Left/right switching is automatic (YogaBase already does this).
- *(My call:)* the voice uses each platform's built-in text-to-speech, so new stretches never need recorded audio.

### 6.5 Stretch library and figure

- About **80 stretches** in v1, including the equipment-specific variations, so equipment choices really do change routines. The test poses are included.
- **One posable 2D figure, drawn in code.** Each stretch is a short list of keyframes of joint angles. The same data produces both the still illustration and the animation, in one consistent style. Adding a stretch is data work, not drawing.
- Each stretch carries (at least) its plain-English name, the muscles it targets (map IDs), whether it's dynamic or a hold, its duration or reps, which side it works or both, required equipment, contraindications (which "pain" marks exclude it), and a cue script for the voice.
- **Content sources:** stretch *knowledge* (which stretches exist, what they target) can come from anywhere. **Do not copy images** from free-exercise-db (its photos were scraped and aren't licensed) or ExerciseDB. wger (CC-BY-SA) and the GPL apps LibreFit and SECUSO pausing-healthily are now license-compatible thanks to AGPL, but the figure system means their images aren't needed.

### 6.6 Health data (optional, phones only)

Import **workouts** from HealthKit (iOS) and Health Connect (Android). Android imports sync to desktop; iOS imports stay on the iPhone until iOS sync arrives. *(My call: workouts only in v1, i.e. type, duration, distance and date; no sleep or heart rate.)* Used for "training correlation" insights (e.g. "calves marked sore after 4 of your last 5 long runs") and as a light routine hint the next morning.

### 6.7 Friends and groups

- **Joining:** an **invite link or QR code** for groups (an XMPP group chat underneath), **and** adding someone **by username** for one-to-one sharing.
- **Shared:** routines (send one to a friend or a group) and **group streaks** (who stretched today).
- **Private by default:** test results, the muscle map, injuries, body stats and Health data stay on the person's own devices. The one exception is **opt-in sharing of sore areas** (e.g. "sore calves today").
- **Encryption:**
  - **Streaks and shared routines** go through the group chat **readable by the XMPP server**. They aren't health data, and Lumen has no group encryption to reuse.
  - **Sore areas are only ever sent one-to-one, end-to-end encrypted** with the same envelope as personal sync, never posted to a group.
  - To share with several friends, the app sends one encrypted copy to each.
- iOS has no friends features until iOS sync arrives.

### 6.8 The desktop nudge (Linux, macOS)

- Driven by **Lumen**, through the extension system in the companion design. Limber is the first extension.
- Fires after **about 60 minutes of continuous screen activity**; the count resets when the person steps away (Lumen's idle signal).
- Shows as a **normal system notification**: "Time for a 3-min reset?" with **Start** and **Snooze 15 min**.
- **Needs Lumen installed and paired.** Without it, desktop has no nudge (the routines still work). Phones use fixed-time notifications.
- While Limber is paired, Lumen hands its own break reminder over to Limber, so the person never gets two nudges (companion design §6). Limber must not re-nudge right after a routine done at the computer.
- **Timeline:** the Lumen side (extension system plus real idle detection) is a separate project and needs Travis's agreement. **Limber v1 does not wait for it.** Desktop ships without a nudge, with the day routine still a tap away, and the nudge switches on once Lumen supports it. No stand-in timer (that follows from "Lumen required").

### 6.9 Progress

- **Streaks:** per routine and overall.
- **Muscle heatmap history:** which areas were marked most over recent weeks, plus plain sentences like "Hamstrings tight 9 of the last 14 days".
- **Test-pose trends:** each pose's rating (and checkpoint, where it has one) over time.
- **Training correlation:** soreness alongside imported workouts (§6.6).

## 7. Visual design

The palette uses the **Square** color scheme (four hues 90° apart on the color wheel), built from the sinew red.

| Role | Color | Hex | Notes |
|---|---|---|---|
| Body (muscle) | sinew red | `#A12C2C`, highlight `#C54D4D` | Shading runs from highlight to base to a dark edge |
| Tight | yellow-green | `#8AC64E` | hue +90°, same saturation and lightness as `#C54D4D` |
| Sore | cyan | `#4EC6C6` | hue +180° |
| Pain | purple | `#8A4EC6` | hue +270°; **also a dashed white outline and a slow pulse** |

- These four are the app's theme colors everywhere: buttons, chips, charts, streaks. Not just the map.
- **Muscle art:** each muscle is filled with a highlight-to-shadow gradient and fine fiber lines that follow its long axis; tendons are off-white. Marks show as tint plus glow on the muscle. Thin outlines between muscles keep their shapes readable at every zoom.
- The demo uses a dark background. A light theme hasn't been designed and is left to the builder.
- **Reference prototype:** `docs/prototypes/muscle-map/index.html`. Open it in a browser to try pan, zoom, region vs single-muscle marking, the "Marked today" buttons and the final palette. `build_map.py` rebuilds it from `map_template.html` plus the two body-atlas SVGs. The plain-English names table lives in the `NAMES` object in the template; use it as the starting list for the real app.

## 8. Sync and data

- Everything the person owns (profile, equipment, diagnostics, marks, routine history, streaks, imported workouts) syncs to their other devices through Lumen's E2EE XMPP transport, on Limber's **own account**.
- Sign-up uses Lumen's public-server provider picker.
- Group features use XMPP group chats; one-to-one sharing goes directly between accounts.
- *(My call:)* Limber consumes Lumen's modules as a **pinned dependency** (a git submodule or Gradle composite build), never as a copy. That way, sync fixes in Lumen flow into Limber deliberately.
- *(My call:)* **Limber reuses only Lumen's transport and encryption pieces, not its sync engine.** Lumen's `SyncEngine` is built around screen-time data (`LumenStore`, the fixed `RecordKind` list of event / rollup / setting), so Limber writes **its own small sync layer and record types** on top of `transport-xmpp` and the E2EE envelope. That avoids asking Travis to generalize a frozen core API just for Limber.
- *(My call:)* **Pin to PR #68's head commit** (`b/fix/sync-accounts-scrobble`: multi-device OMEMO-2-style envelope, public-server sign-up, device approval) until it merges, then to the first Lumen tag that contains it. Where `docs/e2ee.md` and that branch's code disagree on the envelope, **the code is the source of truth** for Limber and the iOS client, and the mismatch gets reported to Travis.

## 9. Left to the builder

- Data model, schema and migrations.
- The routine-selection algorithm, within the rules in §6.3.
- The figure rig format, the keyframe tooling, and authoring the ~80 stretches. Their medical sensibility is worth a check by someone who knows stretching.
- *(Later version)* which iOS XMPP approach to use (a Kotlin/Native client, or a Swift library behind an interop seam), as long as it implements Lumen's `SyncTransport` and envelope. v1 only needs the sync layer kept behind that seam so iOS can plug in later.
- Exactly how the fork is restructured (module layout, what of YogaBase survives).
- Screen layouts beyond the muscle map, onboarding flow order, and copywriting (within the plain-English rule).
- How the "areas missing from the art" overlays are drawn.
- Light theme.
- Test strategy, beyond the house standard (TDD, ≥80% coverage, YogaBase's screenshot tests kept).

## 10. Credits that must ship in the app

- Muscle art: Ryan Graves, CC BY 4.0 (modified), via flutter-body-atlas.
- YogaBase: MIT, Simon Schubert (original code).
- Lumen components: AGPL-3.0.

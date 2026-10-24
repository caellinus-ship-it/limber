# Lumen L1: macOS Break Reminder Idle Fix Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Make Lumen's macOS break reminder fire after a long session in one app and reset after a real break, by feeding it real "time since last input" on a clock tick.

**Architecture:** Today `BreakReminder.onActivity` is only called from the focus-change stream (`app-macos/.../Main.kt`, the `collector.focusChanges().collect` block), so a long session in one app looks like a gap. This plan adds a 30-second ticker in `app-macos` that reads the system's input-idle time (`ioreg -c IOHIDSystem`, the same shell-out style `LsAppInfoCollector` already uses) and feeds `BreakReminder` through a small pure class. **No change to `core`.** `BreakReminder`'s existing API (`onActivity(nowMs, isIdle)`, `IDLE_RESET_MS`) is enough, so everything stays in Zone B and needs no freeze review.

**Tech Stack:** Kotlin/JVM (Compose Desktop app), kotlin-test, coroutines.

**Spec:** `docs/superpowers/specs/2026-10-23-lumen-extensions-design.md` §2a (macOS part only). The Linux idle work and the core session-tracker split are Lumen plan L2 and wait for Travis.

## Global Constraints

- Work only inside Zone B paths: `app-macos/**`. `tools/ownership-check.sh B origin/main HEAD` must pass.
- Branch: `b/fix/macos-break-idle`, cut from `origin/main` **in a separate git worktree** (`git worktree add ../lumen-L1 -b b/fix/macos-break-idle origin/main`). The main checkout is on PR #68's branch and has an untracked file that isn't ours; leave both alone.
- Build env: `export JAVA_HOME=/opt/homebrew/opt/openjdk@17 ANDROID_HOME=/opt/homebrew/share/android-commandlinetools` before Gradle (system JDK 11 is rejected).
- Copy and behavior rules from `BreakReminder`'s KDoc stay intact: idle threshold is `BreakReminder.IDLE_RESET_MS` (5 min); do not add a second threshold.
- Do not push or open the PR without the user's go-ahead. Lumen's repo is public and posts appear under Linus's name.

## Review Focus

1. **Locked screen / display asleep.** No input arrives, so idle time grows past 5 minutes and the session resets. Expected: no nudge on return. *(Task 2 test `fiveMinutesWithoutInputResets`; Task 3 manual check)*
2. **A short pause (coffee, 3 min)** must not reset a long session. *(Task 2 test `shortPauseDoesNotReset`)*
3. **`ioreg` missing or its output changed.** The ticker must feed nothing and keep the old focus-change behavior, never crash or spam. *(Task 1 tests `unparseableOutputIsNull`; Task 2 test `missingIdleSignalFeedsNothing`)*
4. **Double nudge** from the focus stream and the ticker firing in the same minute. `BreakReminder`'s repeat interval already guards this, and both paths share one instance. *(Task 2 test `focusChangeAndTickShareOneReminder`)*
5. **Ticker stops when the window is hidden.** Tracking is tied to the application, not the window (see the comment in `Main.kt`). *(Task 3: the ticker sits next to the collector `LaunchedEffect`, not inside window content; manual check with the window closed)*

---

### Task 1: Read input-idle time from the system

**Files:**
- Create: `app-macos/src/desktopMain/kotlin/dev/lumen/macos/idle/HidIdle.kt`
- Test: `app-macos/src/desktopTest/kotlin/dev/lumen/macos/idle/HidIdleTest.kt`

**Interfaces:**
- Produces:
  ```kotlin
  object HidIdle {
      /** Milliseconds since the last keyboard/mouse input, from `ioreg` output; null if absent or unparseable. */
      fun parseIdleMs(ioregOutput: String): Long?
      /** Runs `/usr/sbin/ioreg -c IOHIDSystem -d 4` and parses it; null on any failure. */
      fun idleMs(): Long?
  }
  ```

- [ ] **Step 1: Capture a real sample.** Run `/usr/sbin/ioreg -c IOHIDSystem -d 4 | grep HIDIdleTime` and paste one line into the test as a fixture (shape: `    | |   "HIDIdleTime" = 1234567890`). The value is nanoseconds.
- [ ] **Step 2: Write the failing tests:**
  - `parsesNanosecondsToMillis`: the fixture with value `1234567890` → `1234L`.
  - `takesTheFirstMatch`: two `HIDIdleTime` lines (`5000000000`, then `9000000000`) → `5000L`.
  - `unparseableOutputIsNull`: `""`, `"no such key"`, and `"\"HIDIdleTime\" = abc"` → `null`.
  - `liveReadIsPlausible` (runs only on macOS; skip otherwise): `HidIdle.idleMs()` is non-null and `< 24h`.
- [ ] **Step 3: Run:** `./gradlew :app-macos:desktopTest --tests '*HidIdleTest*'`. Expected: FAIL (no `HidIdle`).
- [ ] **Step 4: Implement** `HidIdle`: a regex `"HIDIdleTime"\s*=\s*(\d+)` takes the first match, divided by 1_000_000. `idleMs()` uses `ProcessBuilder` with a 2-second timeout, mirroring `LsAppInfoCollector.exec`.
- [ ] **Step 5: Run the tests again.** Expected: PASS.
- [ ] **Step 6: Commit:** `fix(macos): read system input-idle time for the break reminder`.

### Task 2: Feed the break reminder on a tick

**Files:**
- Create: `app-macos/src/desktopMain/kotlin/dev/lumen/macos/idle/IdleFeed.kt`
- Test: `app-macos/src/desktopTest/kotlin/dev/lumen/macos/idle/IdleFeedTest.kt`

**Interfaces:**
- Consumes: `BreakReminder(settings)`, `BreakReminder.onActivity(nowMs: Long, isIdle: Boolean): BreakNudge?`, `BreakReminder.continuousMsAt(nowMs)`, `BreakReminder.IDLE_RESET_MS` (all in `core`, unchanged).
- Produces:
  ```kotlin
  class IdleFeed(private val reminder: BreakReminder) {
      /** One clock tick. idleMs = time since last input, or null if unknown (then nothing is fed). */
      fun tick(nowMs: Long, idleMs: Long?): BreakNudge?
      companion object { const val TICK_MS: Long = 30_000L }
  }
  ```
  Rule: `idleMs == null` → return null without touching the reminder. Otherwise call `reminder.onActivity(nowMs, isIdle = idleMs >= BreakReminder.IDLE_RESET_MS)`.

Tests drive a simulated clock: a helper `run(feed, fromMs, minutes, idleAt: (Long) -> Long): List<BreakNudge>` ticks every `TICK_MS`. All use default `NudgeSettings()` (50 min after, 30 min repeat).

- [ ] **Step 1: Write the failing tests:**
  - `fiftyMinutesOfInputFiresOnce`: 55 minutes with `idleMs = 0` → exactly one nudge, at `continuousMs >= 50 min`.
  - `fiveMinutesWithoutInputResets`: 40 min active, then 6 min where `idleMs` grows from 0 by 30 s per tick, then 15 min active → **no** nudge, and `continuousMsAt(end) < 16 min`.
  - `shortPauseDoesNotReset`: 30 min active, 3 min with `idleMs` growing, 25 min active → exactly one nudge.
  - `missingIdleSignalFeedsNothing`: 60 min of `tick(now, null)` → no nudges and `continuousMsAt(end) == 0`.
  - `focusChangeAndTickShareOneReminder`: 55 min of ticks, plus a direct `reminder.onActivity(t, false)` at the 50-minute tick time → still exactly one nudge in total.
- [ ] **Step 2: Run:** `./gradlew :app-macos:desktopTest --tests '*IdleFeedTest*'`. Expected: FAIL.
- [ ] **Step 3: Implement `IdleFeed`** per the rule above.
- [ ] **Step 4: Run the tests again.** Expected: PASS.
- [ ] **Step 5: Commit:** `fix(macos): drive the break reminder from input-idle ticks`.

### Task 3: Wire the ticker into the app

**Files:**
- Modify: `app-macos/src/desktopMain/kotlin/dev/lumen/macos/Main.kt`: next to the existing collector `LaunchedEffect(Unit)` (the one that calls `breakReminder.onActivity` around line 145), add a second `LaunchedEffect(Unit)` that loops every `IdleFeed.TICK_MS` and, on `Dispatchers.IO`, calls `idleFeed.tick(System.currentTimeMillis(), HidIdle.idleMs())?.let(notifier::notify)`. `idleFeed` is `remember { IdleFeed(breakReminder) }`, so it is the **same** `breakReminder` instance the focus stream uses. Keep the focus-stream call as it is.
- Modify: the comment above `breakReminder` ("Fed from the same focus stream…") to say it's fed by both focus changes and a 30-second input-idle tick, and why (a long session in one app produces no focus changes).

- [ ] **Step 1: Make the change.**
- [ ] **Step 2: Run the module's whole test suite and the ownership check:** `./gradlew :app-macos:desktopTest :core:test` and `tools/ownership-check.sh B origin/main HEAD`. Expected: tests PASS; ownership check exit 0.
- [ ] **Step 3: Manual check, short thresholds.** Temporarily run with `NudgeSettings(afterMs = 2 * 60_000L)` (local edit, **not committed**). (a) Stay in one app typing for 3 minutes: expect one notification. (b) Lock the screen for 6 minutes, unlock, keep working 1 minute: expect no notification. (c) Close the window (app stays in the tray), keep typing 3 minutes: expect one notification. Revert the temporary edit and confirm `git diff` shows only the intended changes.
- [ ] **Step 4: Commit:** `fix(macos): break reminder now fires after long single-app sessions`.
- [ ] **Step 5: Stop and ask the user** before pushing `b/fix/macos-break-idle` or opening a PR on `Keylessboi/lumen`. Draft the PR body (problem, fix, tests, manual check results, "Zone B only, no core change") for them to review.

## Post-review correction (2026-10-24)

Task 2's rule ("call `onActivity(nowMs, isIdle = idleMs >= IDLE_RESET_MS)`") let a nudge fire during the first five minutes after someone walked away, because every idle tick under five minutes counted as screen time. `IdleFeed` now reports activity at the moment of the last input, `onActivity(nowMs - idleMs, isIdle = false)`, and resets outright at `idleMs >= IDLE_RESET_MS`. During a break the reported moment stops moving, so no nudge can fire; on return BreakReminder's gap rule decides whether it was a break (which also catches breaks just over five minutes that end between ticks).

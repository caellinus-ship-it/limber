# Lumen Extensions: Design

**Status:** draft. To be raised with Travis (Agent A) before any code lands in Lumen. **Date:** 2026-10-23
**Lives here until agreed:** once Travis agrees, this moves into `Keylessboi/lumen` (e.g. `docs/extensions.md`) through the usual freeze-review process.

Lumen extensions let other apps on the same computer subscribe to a few carefully limited facts from Lumen, such as "the user has been at the screen for 55 minutes" or "the user stepped away". That way they don't have to track screen time themselves. The first extension is [Limber](2026-10-23-limber-design.md), a stretching app that offers a 3-minute stretch after a long unbroken session.

---

## 1. Intent: why this exists

Lumen already knows when someone has been at the screen too long: `core/nudge/BreakReminder` tracks continuous time and resets on a real break. Other calm, local tools could use that one fact well. Without a shared channel, each of them would reimplement screen tracking, needing the same OS permissions, with worse accuracy, and duplicating the most privacy-sensitive part of Lumen.

Lumen's roadmap already plans a local channel: the **browser extension** (`docs/directions.md`, "Ship first" item 5) feeds the local daemon over an **authenticated localhost WebSocket**, with a **calm pairing ritual, not a pasted token**. This design generalizes that same channel: one local endpoint, one pairing ritual, and **permission scopes**, so the browser extension and apps like Limber are both just extensions.

## 2. Goals, non-goals, anti-goals

### Goals (v1)

1. A local-only extension endpoint hosted by Lumen on **Linux and macOS**.
2. **Pair once, approve specific permissions.** Lumen shows what the extension wants, the person allows or denies it, and they can revoke it later in Lumen's settings.
3. **Read-only events.** An extension can subscribe to events; it cannot change Lumen's data or settings.
4. Exactly the scopes Limber needs (§5), with a format that leaves room for the browser extension's later scopes.
5. A tiny client library in Kotlin, so a KMP app like Limber pairs and subscribes in a few lines.

### Non-goals (v1)

- Android (it would need a different mechanism, such as a bound service or intents).
- Extensions adding UI to Lumen (cards, widgets).
- Extensions writing to Lumen (e.g. "a break happened", timeline annotations).
- Any network access beyond loopback. No remote or LAN extensions.
- Scopes that reveal **which app or site** is in use. That is a far more sensitive permission and needs its own design. The browser-extension work (which *sends* per-site data *into* Lumen) is a different direction and is not covered here.

### Anti-goals

- **Lumen becoming a surveillance API.** The data available is the minimum each scope needs, and v1 scopes carry no app names, titles, URLs or durations per app.
- **Judgment leaking in through extensions.** Lumen's surfaces stay a mirror, not a judge: no streaks, no comparisons. What an extension does with a fact in its own UI is its business (Limber has streaks), but nothing flows back into Lumen in v1.
- **Weakening Lumen's security posture** for convenience: no unauthenticated endpoint, no wildcard origins, and no token in a URL.
- **Two nudges at once.** The person must never get Lumen's break reminder and Limber's stretch nudge for the same moment (§6).

## 2a. Prerequisite: Lumen must actually know when someone is active

A review of the current code (2026-10-23) found that the "continuous time" signal this design depends on **doesn't work for long sessions today**:

- **Fed only on app switches.** `BreakReminder.onActivity` is called only when the focused app changes (`app-macos/…/Main.kt`; the macOS collector reports focus *changes* only). An hour in one editor followed by a switch looks like a 5-minute-plus gap, so the streak resets and the nudge almost never fires. **This affects Lumen's own break reminder too.**
- **No desktop collector detects idle.** `detectsIdle = false` on macOS, Hyprland, Sway and X11, and `lsappinfo` keeps reporting the last app while the screen is locked.
- **Linux doesn't use the break reminder at all.** `BreakReminder` isn't wired into `app-linux`, in either the window app or the headless tracker.

**Decision (my call: the nudge requires Lumen, so this has to work):** add real input-idle detection, and feed the session tracker on a **clock tick** that carries "seconds since last input", not on focus changes.
- macOS: the system's seconds-since-last-input counter (Quartz event-source / HID idle time). Zone **B**.
- Linux: Wayland `ext-idle-notify-v1` (Hyprland and Sway support it) and the X11 screensaver idle extension. Zone **A**.
- Core: split today's `BreakReminder` into a **session tracker** (always runs while tracking; drives the extension events) and the **reminder policy** (the user's on/off switch and threshold). Then turning off Lumen's own nudge doesn't stop session tracking. This changes `core/src/commonMain`, which is frozen at M1, so it needs a freeze-review amendment (see §8).
- Wire the break reminder and its notification into `app-linux`. This is new Zone A scope, and it is also a plain bug fix for Lumen.

## 3. Shape of the system

```
 ┌─────────────── this computer only ───────────────┐
 │                                                   │
 │  Lumen (window app OR headless lumen-tracker)     │
 │    BreakReminder / collectors ──► ExtensionHub    │
 │                                    │  127.0.0.1    │
 │                                    ▼  WebSocket    │
 │                         ┌──────────────────────┐  │
 │                         │ paired extension:     │  │
 │                         │  Limber (scopes: …)   │  │
 │                         │  [later] browser ext. │  │
 │                         └──────────────────────┘  │
 └───────────────────────────────────────────────────┘
```

- **Host:** whichever Lumen process is currently tracking. On Linux that is the window app or the headless `lumen-tracker` service, since only one tracks at a time because of the lock in `~/.local/share/lumen`. On macOS it is the app. The hub starts and stops with tracking.
- **Endpoint:** a WebSocket bound to **127.0.0.1 on a random port**. The port and a hub instance ID are written to a discovery file in Lumen's data directory, readable only by the user (`0600`). Extensions read that file to find the hub.
- **The headless host can't show UI** (on Linux, `lumen-tracker` deliberately loads no Compose UI). *(My call:)* **pairings and pending pair requests live in Lumen's shared store**, which both processes already use. The hub writes a pending request, and if no window is open it posts a system notification: "Limber wants to connect to Lumen. Open Lumen to review." The **window app** shows the prompt and the Settings → Extensions screen and writes approvals and revocations to the store. The hub watches the store, so a revocation drops the connection within seconds. No second IPC channel between window and service.
- **Messages:** versioned JSON. Every message carries `v` (protocol version). Unknown fields are ignored, so a newer hub and an older extension can still talk.

## 4. Pairing and permissions

1. The extension connects without a token and sends `pair.request { name, id, scopes[], reason }`. The `reason` is a one-sentence plain-English explanation shown to the person.
2. Lumen shows a calm prompt: **"Limber wants: continuous screen time, breaks. Why: to suggest a 3-minute stretch after a long session. [Allow] [Don't allow]"**, together with a **short matching code** that the extension also displays, so the person can confirm the two windows are talking to each other.
3. On Allow, Lumen issues a random **pairing token** bound to that extension ID and those scopes. Both sides store it in the OS secret store (Keychain on macOS; Secret Service / libsecret on Linux).
4. Every later connection authenticates with the token, and the hub grants only the approved scopes. Asking for a new scope means re-prompting.
5. **Settings → Extensions** in Lumen lists every paired extension with its scopes, when it was last connected, and **Revoke**. Revoking drops the connection and forgets the token.

Browser connections (the future browser extension) also have their `Origin` checked against the paired extension. Native apps send no Origin; the token is their credential. **v1 rule:** refuse any connection that carries an `Origin` not belonging to a paired browser extension, so web pages can never connect.

**Threat model (my call).** Pairing defends against **other users on the machine and web pages**. It does **not** try to defend against other programs running as the same user. Those can already read Lumen's own data files directly, so a stronger handshake would add complexity without protecting anything new. The extension's `id` is therefore self-asserted, and the person's approval (with the matching code) is the real check. If Lumen ever hardens its local data against same-user programs, this decision should be revisited.

## 5. Scopes and events (v1)

| Scope | Events | Payload, and nothing else |
|---|---|---|
| `activity.session` | `session.started`, `session.progress` (about once a minute while active), `session.ended` | `atMs`, `continuousMs`; for `ended`, `reason: idle \| locked` |
| `nudge.handoff` | *(none; it's a permission, not a feed)* | While the holder is connected, Lumen suppresses its own break notification (§6). |

- "Continuous" and "break" come from the **session tracker** in §2a: a session ends after 5 minutes without input (`IDLE_RESET_MS`) or when the screen locks. `session.ended` is sent as soon as the idle threshold passes, not when the person returns.
- There is no `break.due` event. Each extension sets its own threshold from `session.progress`, so Lumen's 50-minute setting and Limber's 60 minutes never conflict.
- No app names, window titles, categories or per-app durations, in any scope.

## 6. The double-nudge rule

Lumen ships its own break reminder (50 minutes by default, repeating every 30). Limber wants to nudge at about 60 minutes. *(My call:)* an extension can ask for the **`nudge.handoff`** permission. The pairing prompt shows it as **"Let Limber handle break reminders"**, on by default. While it's granted and Limber is connected, Lumen **does not show its own break notification**. Session tracking (§2a) keeps running regardless, and Limber decides when to nudge from `session.progress`. If Limber disconnects, Lumen's own reminder comes back automatically. The person controls this on Lumen's side, and nothing is written back by the extension, so v1 stays read-only.

Limber decides its own threshold (60 minutes) from `session.progress`, and it remembers when the person last did a routine. Doing a stretch routine at the computer keeps the screen "active" and Lumen doesn't know a stretch happened (read-only), so Limber must not re-nudge right after a routine.

## 7. Where the work lands (ownership)

Lumen is built by two agents under a written ownership contract (`docs/plan.md`). This design crosses zones, which is why it goes to Travis first.

| Piece | Path | Zone |
|---|---|---|
| Session tracker split out of `BreakReminder`; tick-driven API (§2a) | `core/src/commonMain` | **A**, needs a freeze-review amendment |
| Protocol types, scope model, pairing state machine, `ExtensionHub` (pure, testable like `BreakReminder`) | `core/src/commonMain` | **A** (Travis) |
| Real idle detection (Wayland `ext-idle-notify-v1`, X11), break reminder + notification wired in | `app-linux` | **A** |
| Hub hosting + discovery file + secret storage, Linux | `app-linux` | **A** |
| Real idle detection (system idle time), tick-driven feed | `app-macos` | **B** (Linus) |
| Hub hosting + discovery file + Keychain, macOS | `app-macos` | **B** (Linus) |
| "Settings → Extensions" screen and the pairing prompt | `ui` | **B** |
| Protocol tests | `core/src/commonTest` | **B** |
| Kotlin client library for extensions | new module (e.g. `extension-client`) | to agree |
| Normative protocol doc | `docs/extensions.md` (new) | to agree |

**Freeze point.** The extension protocol becomes a cross-zone contract, like the E2EE envelope. It should be added to the "Interface freeze points" list and frozen at an agreed milestone.

## 8. Open questions for Travis

These are Lumen-level calls, and they are Travis's to make. The user will raise them in person.

1. **Roadmap order.** `docs/directions.md` says the CLI and headless daemon ship "before any HTTP API". Is a loopback-only, paired WebSocket for extensions acceptable now, given that it's the same channel the browser extension already plans?
2. **Who builds the core pieces** in Zone A, and on what milestone?
3. **The double-nudge rule (§6):** acceptable as a Lumen setting with the hand-off on by default?
4. **The §2a prerequisite:** OK to amend the frozen core API (session tracker on a clock tick, separate from the reminder policy) and to add idle detection on Linux? This also fixes Lumen's own break reminder, which can't fire after a long session in one app today.
5. **Threat model (§4):** agree that same-user programs are out of scope for v1?
6. **Secret storage on Linux:** libsecret, or a `0600` file in Lumen's data directory to avoid a dependency?
7. **Where the client library lives:** in Lumen's repo (published), or vendored by each extension?

## 9. Left to the builder

- The JSON message schemas beyond the fields named above, and the error codes.
- The hub's internal structure, threading, and reconnect and backoff rules.
- The pairing prompt's exact copy and layout (within Lumen's design language: calm, numberless where possible).
- Discovery-file format and location details per platform.
- Test strategy (the hub's pairing and scope logic should be pure and boundary-tested, like `BreakReminder`).

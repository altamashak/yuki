# YUKI — COMPLETE BUG FIX MASTER PROMPT

**To the AI Builder:** you will receive this document, nine screenshots (Y01–Y09) and the **existing YUKI source code**. Fix the bugs **directly in the existing project**. Do not create a new app, rewrite working modules, migrate frameworks or replace the backend.

---

## 0. Rules

### 0.1 What is known
This document was written from the requirements and screenshots only. **The source code, backend, database, logs and a running app were not examined. No root cause below is confirmed.** Items listed as causes are hypotheses to test.

| Tag | Meaning |
|---|---|
| **[REPORTED]** | The product owner says it happens |
| **[OBS]** | Visible in a screenshot |
| **[HYP]** | Possible cause. Prove or rule out in code |
| **[REQ]** | Required behaviour |
| **[DEFAULT]** | Proposed choice where the requirement is silent. Keep unless the code or owner shows otherwise, and report it |

### 0.2 Working method for every bug
1. **Reproduce** on the current build. Record steps, device, Android version, build and account role.
2. **Trace** the path: UI → state → API or socket → server logic → database → realtime update → UI.
3. **Prove** the cause with a log, stack trace, query result, network capture or failing test.
4. **Fix the cause** with the smallest safe change.
5. **Add a regression test** that fails before the fix and passes after, where the project can support it.
6. **Verify** on a real device or emulator and record the result.

If you cannot reproduce a bug, say so, add targeted logging and list what you need. Do not call it fixed. A screen that looks right is not proof.

### 0.3 Forbidden shortcuts
- Hiding a bad state with CSS, z-index, visibility, alpha, delays or transparent covers.
- Reordering avatars only in the UI while server roles or seats are wrong.
- Deleting all room messages to imitate temporary chat.
- Hardcoding Partner as unlocked, skipping validation or editing a user's record by hand to make a demo pass.
- Fixing a freeze by disabling animations or features, blocking repeated taps for long periods, or reloading the app.
- Catching errors and ignoring them.
- Using mock data or fake success in production.

### 0.4 Safety
Back up before any data change. Make migrations additive and reversible. Test on development or staging data. **Ask the owner before** deleting or bulk-changing production data. Keep secrets, tokens and personal chat text out of logs.

### 0.5 Relationship to earlier redesign instructions
If you also received `COMPLETE_APP_UI_REDESIGN_MASTER_PROMPT.md`, **this document wins on any conflict**. In particular, the top seat is now **reserved for the Owner** even while the Owner is away (§4). This replaces any instruction to release that seat. Admin continuation after the Owner leaves still applies if implemented.

---

## 1. First task: project audit
Before editing, report:
- Platform and UI stack: native Views, Jetpack Compose, React Native, Flutter, Capacitor/WebView or another.
- Navigation library and how the five bottom tabs are mounted.
- Backend, database, realtime transport, voice SDK, push system.
- Files, services, tables and endpoints for: rooms, membership, presence, seats, roles, room messages, Partner, Home, Chats, Moments, promotions.
- How to build, run and test. Record failures that exist **before** your changes.

Use the sections below that match the real stack. Ignore advice for stacks the app does not use.

---

## 2. Screenshot evidence

### 2.1 Index
Suggested IDs in the order supplied. Bottom navigation in the main screens: **Home, Voice Rooms, Chats, Moments, Profile**.

| ID | Sender's filename (all end .jpeg) | Screen |
|---|---|---|
| Y01 | WhatsApp_Image_2026-11-26_at_11.48.50_PM_1 | Voice Rooms › Related › Following |
| Y02 | …11.48.50_PM_2 | Voice Rooms › Related › Recents |
| Y03 | …11.48.51_PM | Voice Rooms › All, with floating elements |
| Y04 | …11.48.51_PM_1 | Inside a Voice Room; widgets circled in red |
| Y05 | …11.48.51_PM_2 | Home with red markings |
| Y06 | …11.48.51_PM_3 | Home without those markings |
| Y07 | …11.48.52_PM | Voice Rooms › Popular with a box behind the tab |
| Y08 | …11.48.52_PM_1 | Home and Voice Rooms side by side |
| Y09 | …11.48.50_PM | Following list with "Voice Room no longer exists." |

If the filenames differ, match by the screen description.

### 2.2 Individual analysis

**Y01 [OBS].** Top tabs Related (active), All, Popular; search and cyan "+" buttons. "Create Voice Room / Have a party with friends" banner. Sub-tabs Recents, I joined, Following (active). Rooms: "☠UNDRWLD" (Admin overlay on art, Friends, Offline), "Cozyvintage🍂" (Music, Offline), "𝔇ARKSIDE"-style name reading "DARKSIDE" (Chat, 3), and a Bengali-named room (Friends, 5). Some rows have hexagon badges. The DARKSIDE row has a **full-width grey highlight**. A black capsule sits over the status area.

**Y02 [OBS].** Recents shows three rows all named "Altamash Khan's room", each with a home placeholder, **"Admin"** overlay, Friends, Offline. The middle row has the full-width grey highlight.

**Y03 [OBS].** All tab: robot banner with pager dots; filters All, Chats, Friends, Music, Games. Six rows (five "Altamash Khan's room", one "ss"), all "Offline"; some have "Admin". At the same time there is:
- a floating capsule "Altamash Kh…" with a power button;
- a full-width bar "● Altamash Khan's room — Open" above bottom navigation;
- a floating "₹299" promotion with "4 d 21 h", a "03:05:54" timer, close button and dots.

The floating capsule covers a room row.

**Y04 [OBS].** Dark room. Header: back, capsule with home icon, level 1, "Alta…" and a **"Friends" line cut off at the bottom**; minimise, count **1**, overflow. A "Friends" chip below. **Top seat:** pink "A", "Altamash Khan". **First lower row, third seat:** the same pink "A", "Altamash Kh…". Other lower seats are empty.
Feed, in order: "Room created…" with "Regulations Of The Voice Room"; entered; "Owner changed the background"; left; entered; user message **"Altamash Khan: hal"**; left; entered; left; part of another bubble.
Bottom bar: speaker, cyan mic, "Type…", emoji, gift, chest, menu. The owner's hand-drawn **red outline** circles: a "PK Fun Clash Mode" tile with "NEW" and a close ×; a blue crystal/tower-like icon with coins; a navy envelope with a red dot. The red stroke itself covers part of the menu button, so do not treat that button's partial icon as a confirmed bug.

**Y05 [OBS].** Home: avatar, "125 +" gold pill, "Mystery Society" and "Events" at top right; Ranking, Tasks, Friends; a feed post whose image is a Gold Shop picture, with action icons over its lower edge; "19m ago". It has a **red rectangle** around Mystery Society and Events, and a **solid red blob** on the inactive Voice Rooms icon.

**Y06 [OBS].** Same Home content without the red rectangle or blob. A pixel comparison with Y05, using a strong-difference threshold, found notable differences only in those two areas (the images also differ by 4 px in height).

**Y07 [OBS].** Popular list. A **pale grey square-cornered box** sits behind the "Popular" tab label. A "₹49" promotion with "8 d 3 h", close button and dots is lower right.

**Y08 [OBS].** Home occupies the left part and Voice Rooms Popular the right part, with a blank gap. Bottom navigation shows Voice Rooms selected.

**Y09 [OBS].** Following list; the DARKSIDE row is faintly highlighted and shows **3** participants. A toast says **"Voice Room no longer exists."**

### 2.3 What the images do and do not prove
| Observation | Interpretation |
|---|---|
| Grey row highlight (Y01, Y02, Y09) | Looks like a pressed, ripple, hover or focus state. A still cannot show whether it **stays stuck** |
| Box behind Popular (Y07) | Possible tap, focus or selection highlight. Strongest visual candidate for Bug 1 |
| Red blob (Y05) | Its flat red matches the hand-drawn marking style. It may be a pointer added by the owner, or may mark the bug location. **Do not assume the app drew it** |
| Red rectangle (Y05) | Looks like an annotation. **Its intent is not stated. Do not remove or replace Mystery Society or Events** |
| Black capsule (Y01–Y03), small green mark at top, right-edge grey tab | May be OS or third-party overlays. Confirm by testing on a clean device; do not build or "fix" them blindly |
| Two identical seats, count 1 (Y04) | Strong sign of duplicate seat or participant state. Confirm user IDs; two accounts could share a name and fallback avatar |
| Y08 | Could be a normal transition captured mid-animation or a stuck one. It shows **Home ↔ Voice Rooms**, not Chats or Moments |
| Not supplied | No screenshot of Chats, Moments or any Partner screen, and no logs. Do not invent their layouts |

---

## 3. Bug register

| ID | Bug | Source | Priority [DEFAULT] |
|---|---|---|---|
| B1 | Unwanted visual artifact on tap | REPORTED; possible evidence Y07, Y05 | P1 |
| B2 | Unwanted game widgets in Voice Room | REPORTED, Y04 | P1 |
| B3 | Owner not reliably in top seat; duplicate occupancy | REPORTED, Y04 | **P0** |
| B4 | Old user chat reappears after re-entry | REPORTED, consistent with Y04 | **P0** |
| B5 | Partner unlock fails | REPORTED | **P0** |
| F6 | Partner entry on Home (feature) | REQUESTED | P1, after B5 |
| B7 | Freeze switching Chats ↔ Moments | REPORTED | **P0** |

Additional observations are in §11. They were not in the original request.

Suggested order: audit → B7 → B3 → B4 → B5 → F6 → B2 → B1. Change it if the audit shows dependencies.

---

## 4. B3 — Owner must always sit in the top seat

### 4.1 Problem
[REPORTED] After creating a room, the creator sometimes appears in a lower seat. [OBS Y04] The same name and avatar appear in the top seat **and** a lower seat while the count reads 1. Y04 does not show the "lower seat only" case, but may share its cause.

Related [OBS]: rooms apparently named for this user show **"Admin"** (Y02, Y03, Y07). Verify the viewer's real role in each. If the creator is stored or rendered as Admin, that is part of this bug.

### 4.2 Required behaviour [REQ]
- The authenticated creator becomes **Owner** when the room is created.
- The Owner is seated in the **top/main seat immediately**, with no leave, rejoin, refresh or setup.
- Role and seat are correct **in the database or authoritative server state**, not only on screen.
- Others use the remaining seats.
- It stays correct after refresh, reconnect, app restart, minimise and return, background change and seat-layout change.
- One user occupies **at most one seat** per live session. One seat holds **at most one user**.

[DEFAULT]
- Top seat index is a single constant (use the existing one, e.g. `0`). It is **reserved for the Owner**. Admins, visitors and auto-assignment can never take it.
- When the Owner is away, the reserved seat shows an empty or "Away" state. The Owner reclaims it on return.
- The Owner cannot move to a lower seat.
- Where a second top "Intimacy/partner" seat exists, it is a separate seat index and the Owner stays in the primary one.
- Creator ≠ Admin. `ownerId` is the authority; do not duplicate it into conflicting role flags.

### 4.3 Investigate
- Room creation: is `ownerId` taken from the authenticated session on the server? Does it ever use a client-supplied or empty value?
- Is room creation, owner membership, owner role and seat 0 written **atomically**? Or does the client create the room, then join, then claim a seat?
- **Races:** auto-join assigning "first free seat" before the role loads; two join calls (create screen and room screen); socket reconnect joining again; double mount or repeated effect; double tap on Create.
- Zero-versus-one indexing; `seatIndex = 0` treated as false or missing (`if (!seatIndex)`, `seatIndex || next`).
- Mismatched ID types or IDs: auth UID, profile ID, voice SDK UID, member document ID; string versus number.
- Client ordering: participants rendered by join order or array position instead of `seatIndex`.
- Two sources of truth: a dedicated host slot drawn from `ownerId` **plus** a seat list that also contains the owner. This could produce Y04.
- Stale presence rows after leave or reconnect, keyed by connection ID instead of user ID.
- Local optimistic seat not reconciled with the server event.
- Cache restoring an older seat map.
- Duplicate listeners left from earlier visits.

### 4.4 Implement
- One idempotent server operation, **createRoomWithOwner**: creates room, owner membership and owner seat reservation in one transaction (or the safest equivalent in this backend). A retried request returns the same room.
- One idempotent **joinRoom(userId, roomId)**: if the user is the Owner, assign or restore the top seat; if already seated, return that seat. Separate live-session creation must also seat the Owner correctly.
- Enforce uniqueness of `(liveSessionId, userId)` and `(liveSessionId, seatIndex)` for active seats.
- Server rejects non-owners claiming the top seat, including through direct API or database calls.
- Voice publishing rights follow the authoritative seat.
- Clients render strictly by `seatIndex` from a versioned snapshot; ignore older versions; resync after reconnect. The screen must not draw one user twice.
- **Existing bad data:** write a read-only check for wrong owner roles, owner outside seat 0, non-owner in seat 0, and duplicate seats. Report counts. Propose a reversible repair; get approval before running it in production. Identify the true Owner from reliable creation data, never from display names.

### 4.5 Accept when
Create 20 new rooms, including on a slow network, with double-taps on Create, and with the app interrupted mid-creation: every successful room has exactly one Owner, in the top seat, once. Reconnect, force-close and return, and two-device tests preserve it.

---

## 5. B4 — Temporary chat and persistent system announcements

### 5.1 Problem
[REPORTED] Messages typed in a room reappear after leaving and re-entering. [OBS Y04] The message "hal" is still listed between several leave and enter events.

### 5.2 Required behaviour [REQ]
- **User chat is temporary:** after a user leaves and re-enters, that user does not see temporary chat from before the new visit.
- **System announcements remain visible.**
- Old chat is never shown or notified as new.
- Room information and important events are never accidentally deleted.

This is **per user**. User A leaving must **not** clear the screens of users who stayed.

| Message class | Examples | After re-entry |
|---|---|---|
| `user` (temporary) | typed text, emoji; user media if supported | hidden if from before this visit |
| `system` (persistent) | room created, entered, left, background changed, other important room events | visible |
| `announcement` (persistent) | official Owner/Admin announcement made through the announcement feature | visible |

- A normal chat message typed by an Owner or Admin is still **temporary**. Role alone does not make it an announcement.
- Typed text such as "system: …" stays `user`.
- Classification is set by the **server**. Clients cannot create `system` messages. Only permitted roles can create `announcement` through a checked action.
- The pinned room announcement/description field and rules link are room data and stay.
- [DEFAULT] Gift, moderation and other event types: map each existing type explicitly and list the mapping in your report. Unknown types are not assumed persistent.

### 5.3 What counts as leaving [DEFAULT]
| Event | New visit? |
|---|---|
| Explicit Leave or power button | Yes |
| Kick or ban; live session ends; logout | Yes |
| Minimise, or navigate elsewhere while still connected | No |
| App backgrounded while still connected | No |
| Short network loss or screen recreation within 30 s grace (server-configurable) | No |
| Disconnect or process kill beyond grace | Yes |
| Force-close and reopen within grace | No |

Confirm what Back does today. If Back truly leaves, it starts a new visit; if it minimises, it does not.

### 5.4 Investigate
- Where messages are stored and every source that loads them: history API, realtime "initial snapshot", socket replay, local database, memory store, view model, persisted query cache, offline cache, notifications.
- Whether the query filters by visit.
- Whether leave actually reaches the server, clears local state and removes listeners.
- Whether a rejoin appends cached and fetched messages, creating duplicates.
- Whether system and user messages share a type field.
- Why Y04 has repeated entered/left events: distinguish real visits from lifecycle or reconnect duplicates.

### 5.5 Implement
- Server creates a **visitId** and **visitStartedAt** (or a message sequence number `visitStartSeq`) when a new visit begins. Reconnect within grace returns the same values. Use server order, never device clocks.
- Every fetch, pagination and realtime replay returns: persistent messages according to room history, **plus** only `user` messages with sequence after `visitStartSeq` **in the current live session**.
- The server derives the cutoff from the authenticated user's active visit. It does not trust a cutoff sent by the client. Apply equivalent database rules where clients read the database directly.
- On a new visit, clear that room's temporary client cache. Key caches by user, room and visit. Ignore late events from an old visit.
- Fix leave cleanup and listener duplication.
- Persistent items stay in chronological order; paginate them; deduplicate by message ID.
- **Do not hard-delete messages as part of this fix.** Reports, moderation or legal retention may need them. If the owner wants server deletion later, treat it as a separate, approved retention policy.
- Existing untyped records: classify only from trustworthy fields, never by whether text starts with "system:". Treat uncertain records as temporary (hidden, not deleted).
- Write **one** entered event per new visit and **one** left event when a visit ends; none for minimise or in-grace reconnect.
- [DEFAULT] Keep all system events stored. If volume makes the feed unusable, suggest a display window to the owner; do not silently drop history.

### 5.6 Accept when
A and B are in a room. Both chat. A minimises and returns: chat remains. A explicitly leaves and re-enters: A sees persistent items and **no earlier user chat**; B, who stayed, still sees it. A then receives new messages exactly once. Repeat after force-close, offline cache, pagination to the top, account switch and a new live session.

---

## 6. B5 — Partner unlock does not work

### 6.1 Problem
[REPORTED] Unlocking fails. There is **no screenshot, error message, rule description or log** for it. Do not guess the Partner rules or design.

### 6.2 Discover the real rules first
Search UI, backend, database, configuration and seed data for Partner (also related names such as relationship, couple, CP, intimacy seat; confirm they are the same feature before changing them). Document:
- every unlock condition (level, XP, gold, item, friendship, time, task or other), where each value comes from and where it is checked;
- who can send, accept, reject, cancel and remove;
- limits, cooldowns, expiry, costs and refunds;
- current states and transitions;
- endpoints, tables, security rules, realtime events and notifications.

If rules conflict or are missing, **ask the owner**. Do not invent or remove a requirement.

### 6.3 Trace one real attempt
Use two test accounts. For each step record request, response status and body, server log, database before and after, event emitted and UI state:
`open feature → check eligibility → send request → recipient sees it → accept or reject → unlock evaluation → both users refresh → restart both apps`

### 6.4 Failure points to check
| Area | Look for |
|---|---|
| Eligibility | client and server disagree; wrong level or balance source; `>` instead of `>=`; stale profile; string/number comparison; timezone errors |
| Button/UI | no handler; permanently disabled; loading flag never reset; error swallowed |
| API | wrong URL or environment; 400/401/403/404/409/500; undeployed function; wrong method or field names; success status with failure body |
| Identity | wrong requester or target ID; requester allowed to accept own request; self-partnering |
| Database | missing migration or row; constraint or index error; security rule denial; partial write; wrong status value |
| Cost | gold charged without unlock; unlock without required charge; double charge |
| Concurrency | duplicate or reverse requests; both accept; one user matched twice |
| Sync | cache not invalidated; no realtime subscription; only one user's record updated; old cached value overrides new |

### 6.5 Implement
- Keep the existing state model. If none is coherent, propose this for approval: relationship `NONE → PENDING → ACCEPTED`, with `REJECTED`, `CANCELLED`, `EXPIRED`, `REMOVED`; unlock tracked separately as `LOCKED / ELIGIBLE / UNLOCKED`. Follow the real product rule about whether unlock comes before or after a request.
- Server checks every legitimate condition when the action runs.
- Accept and unlock-related writes (status, both users, required cost or ledger) happen atomically and idempotently.
- Only the intended recipient accepts or rejects; only the sender cancels.
- Enforce the real partner limit under concurrent requests.
- Return clear error codes. Show the specific unmet requirement with current and required values when the real rules allow it.
- Prevent double submission; always clear loading state.
- Update both users through existing realtime or push; also refetch on screen focus and reconnect. **No restart required.**
- Rejection must never unlock.
- For users already harmed (stuck pending, charged without result): report first; propose an audited, reversible repair for approval.

### 6.6 Accept when
Eligible, just-below, exactly-at and above each real threshold; accept; reject; cancel; expiry if present; duplicate taps; simultaneous requests; offline and server error; insufficient balance if relevant; direct API bypass attempt. Both devices show the same correct state without restart, and it persists after relogin.

**If the true cause needs backend access or credentials you do not have, mark B5 BLOCKED and say what is needed.**

---

## 7. F6 — Partner entry on Home

### 7.1 Current layout [OBS Y06]
Top row (avatar, gold, Mystery Society, Events) → Ranking / Tasks / Friends row → feed post → bottom navigation. No Partner entry is visible.

### 7.2 Requirement [REQ]
Add a visible entry that opens the **actual Partner feature**, in YUKI's existing style, with correct alignment and navigation.

### 7.3 Placement [DEFAULT]
A single full-width **Partner row card** between the Ranking/Tasks/Friends row and the first feed post. This leaves the three balanced entries and top-right shortcuts unchanged.

Values are for a roughly 393 dp wide screen; prefer existing design tokens.
- Outer width and horizontal edges match the feed card (about 12 dp from screen edges); height at least 64 dp; radius matching the feed card (about 12–16 dp).
- About 12 dp above and below; light surface with 1 dp subtle border.
- Left: 40 dp Partner icon in the soft organic style of the three Home icons, using the existing Partner asset if there is one.
- Middle: "Partner" (15–16 sp, navy, semibold) and one-line real status (12 sp, muted).
- Right: chevron; red dot or count only for real pending requests.
- Part of scrolling content, not floating. Whole card is tappable. Accessible label includes status.

| Real state | Subtitle [DEFAULT copy] | Tap |
|---|---|---|
| Loading | placeholder | open Partner when route is safe |
| Locked | "See how to unlock" | Partner screen with real requirements |
| Eligible/unlocked, no partner | "Find your partner" | Partner screen |
| Request sent | "Request pending" | pending view |
| Request received | "New partner request" | accept/reject view |
| Partnered | "Partnered with {name}" | status view |
| Load error | "Couldn't load status" | screen with Retry |

Adapt the states to the real model. Use the same data source as the Partner screen, so they cannot disagree. Use the existing route. Prevent duplicate screens on rapid taps; Back returns to Home with scroll preserved. If no usable Partner screen exists in the code, report it and agree its scope before building one. **Never ship a decorative or dead card.**

---

## 8. B2 — Remove unwanted Voice Room widgets

### 8.1 Remove from inside the Voice Room [REQ, OBS Y04]
1. "PK Fun Clash Mode" tile, NEW badge and its × button.
2. Blue crystal/tower icon with coins.
3. Navy envelope with red dot. Identify what it opens before removal. If it is the only route to a real inbox, invitation or reward, report it; keep that function reachable through an existing room control or screen, without a floating shortcut.
4. Any other floating game or promotional shortcut or carousel the code can place over a room, including variants that appear only by time, campaign, user level or server configuration. If unsure whether an item is promotional or a core function, list it and ask.

The red outline is the owner's marking, not an app element.

### 8.2 Investigate and implement
- Find each component, its parent mount point and data source: room layout, **app-root overlay host**, remote config, campaign API, feature flags, WebView or SDK overlays, timers.
- Remove room eligibility at the source: do not mount, fetch, animate, subscribe or reserve space for these in a Voice Room.
- Add a rule at the shared overlay or campaign host: **no promotional overlays on the Voice Room route**, including after restart, reconnect, minimise/restore or new server campaigns.
- Do not rely on invisible views, opacity 0, off-screen positioning or a user dismissing the ×. No invisible touch area may remain.
- **Do not delete** the underlying game, PK or reward features, APIs or data if used elsewhere.
- Entry points from the existing menu are not floating widgets; leave them unless the owner says otherwise.

### 8.3 Must keep working
Mic and permissions, speaker, seats, speaking audio, chat, emoji, gift button and gift panel, chest function if it is a legitimate room feature, room menu and settings, minimise, members, leave, role controls. Legitimate gift animations, toasts and dialogs stay.

The promotions in Y03 and Y07 are **outside** a room. They are not part of this removal. Do not remove them app-wide without approval.

### 8.4 Accept when
Owner, Admin and visitor see none of these on any room theme or seat count, after cold start and with campaigns active; the area where widgets were is fully touchable; the controls above work; intended non-room placements are unchanged.

---

## 9. B1 — Unwanted tap/touch overlay

### 9.1 Problem
[REPORTED] Sometimes tapping anywhere shows an image-like marker or artifact. Its exact appearance is **not confirmed**. Y07's box and Y05's blob are candidates only (§2.3). **If you cannot reproduce it, ask the owner for a screen recording showing the tap, and the phone model.**

### 9.2 Isolate the source first
Record the screen while tapping. Then test in this order:
1. Check Android Developer options: **Show taps**, **Pointer location**, **Show layout bounds**, GPU/surface debug options. Note and disable them for the comparison. These are device settings, not app bugs.
2. Test with accessibility services off and on (selection and focus outlines can be legitimate).
3. Disable third-party overlay apps, floating tools and screen recorders; test another clean device.
4. Compare release and debug builds.
5. If it is inside YUKI only, inspect the view or DOM hierarchy while it is visible.

| Stack | Check |
|---|---|
| Web / Capacitor / WebView | `-webkit-tap-highlight-color`, `:hover` left active on touch, `:active`, `:focus` vs `:focus-visible`, text selection, image drag ghost, long-press callout, custom ripple elements never removed, click-effect libraries, debug scripts |
| Compose | `indication`, ripple bounds and clipping, `InteractionSource` press never released, focus background, debug pointer overlays |
| Android Views | `selectableItemBackground`, `foreground`, state-list drawables, wrong pressed/focused/activated drawable, unbounded or unmasked ripple, drag shadow, custom `onTouch` or `dispatchTouchEvent` drawing |
| React Native | `Touchable*` underlay, `Pressable` pressed style, `android_ripple`, state not reset after cancel |
| Flutter | `InkWell` splash and highlight, `debugPaintPointersEnabled`, `showSemanticsDebugger`, `OverlayEntry` not removed, drag feedback |
| Any | placeholder or marker image attached to a touch handler; global overlay; stale shared-element or transition snapshot |

A rectangle like Y07 would be consistent with a default web highlight, an unmasked ripple or a stuck focus/pressed background. That is only a hypothesis.

### 9.3 Fix and expected behaviour [REQ]
- Fix the component or setting that creates the artifact, and any shared component it comes from.
- Taps, long press and scrolling keep working.
- Keep intentional press feedback: clipped to the control's shape, ending immediately on release or cancel, including when a gesture becomes a scroll or navigation happens.
- Selected tab indicators stay.
- Keep keyboard and accessibility focus indication. Do **not** globally disable focus, pointer events, ripples or all selection.
- If the cause is a device setting or another app, show the evidence and report it; do not add a fake app fix.

### 9.4 Accept when
On every main screen, repeat quick taps, long press, press-and-drag-away, scroll starting on a row, tab switching, and return after opening an item. No unwanted artifact, and no highlight remains after the interaction ends (compare Y01, Y02, Y07, Y09).

---

## 10. B7 — Chats ↔ Moments freezing

### 10.1 Problem
[REPORTED] Switching sometimes freezes or sticks the app. No Chats or Moments screenshot or log was supplied. Y08 shows another transition between pages and may or may not be related.

### 10.2 Classify the failure first
| Symptom | Likely direction to test |
|---|---|
| System "App isn't responding" | main thread blocked or lock |
| Process exits | crash or out-of-memory |
| Animations run but taps do nothing | invisible overlay or blocked pointer events |
| Selected tab changes but page does not | state or route mismatch |
| Two pages stay half visible | transition or gesture cancellation |
| Spinner forever | hung request or unresolved state |
| Slows more with each switch | leaked listeners, timers, players or screens |

### 10.3 Capture evidence
Reproduce with a script: Chats ↔ Moments 50+ times, fast and slow, including taps during animation and swipes, on a lower-end phone, slow and offline network, large chat lists and image/video-heavy Moments.

Use the tools suited to the stack: Android Studio Profiler (CPU, memory), Logcat, system traces, Layout Inspector, StrictMode in debug, LeakCanary where suitable, React or Flutter profiler, Chrome remote inspector for WebView, and server logs. Useful commands:
```
adb logcat -v time
adb shell dumpsys activity activities
adb shell dumpsys meminfo <applicationId>
adb shell dumpsys gfxinfo <applicationId>
adb bugreport
```
Check Play Console or the project's crash reporter for ANRs and crashes if access exists. Bug reports can contain personal data; handle them privately. Correlate the last navigation event with the stack trace.

### 10.4 Investigate
- **State:** two sources of truth for the selected tab (route, pager index, store); effects that navigate back and forth; recursive updates; re-entrant navigation.
- **Transitions:** pager or swipe conflicting with tab taps or nested horizontal tabs; cancelled animation leaving an offset or "transitioning" lock set; old transparent page still catching touches.
- **Android:** duplicate Fragment transactions, state-loss commits, Activity recreation, back stack growth.
- **Compose:** navigation or side effects during composition; unstable effect keys; missing `popUpTo`, `launchSingleTop` or state restore where intended; heavy recomposition.
- **Main thread:** synchronous database, file, network or JSON work; image decoding; large sorting; waits, locks or `runBlocking`.
- **Lifecycle:** sockets, database listeners, polling, timers and media players added on each visit and never released; late responses updating inactive screens.
- **Network:** no timeout or cancellation; retry loops; duplicate or out-of-order requests.
- **Rendering and memory:** full-size images, unvirtualised or unstable-key lists, several videos playing, layout loops.

### 10.5 Implement and expected behaviour [REQ]
- Fix the proven cause.
- Chats and Moments open reliably; bottom navigation stays responsive, including while either is loading or has failed.
- The highlighted tab matches the visible page; the latest tap wins.
- Cancelled transitions settle fully on one page.
- Blocking work leaves the main thread; screen-scoped work is cancelled or paused when inactive. App-wide chat connection and notifications remain intact.
- One listener per intended subscription.
- Preserve tab state and scroll where the app currently does so.
- Pages show content, loading, empty, offline or error with Retry.
- Existing sending, unread counts, notifications, deep links, posting, likes, comments and media keep working.

### 10.6 Accept when
At least **3 runs of 100 switches** on a real lower-end Android device, plus offline, slow network, background/restore and cold-start deep link: no ANR, crash, stuck transition or unresponsive navigation. After repeated cycles, listener count does not keep growing and memory settles rather than rising without limit. Report before/after traces. If the original freeze was never reproduced, mark it **"mitigated, not verified"**, not fixed.

---

## 11. Additional observations (outside the original list)
Record and investigate these. Fix one only if it shares a root cause with a bug above, or the owner approves. Report findings separately.

| ID | Observation | Check |
|---|---|---|
| X1 | Y09: DARKSIDE showed 3 people, with a "Voice Room no longer exists." toast. The faint row highlight suggests it was the tapped room, but this is not proven | stale list or cache, ended session versus deleted room, presence count, refresh list after the error |
| X2 | Y03: floating room capsule **and** bottom "Open" bar appear together | whether both represent one minimised room; normally keep one; neither should block content; ask which to keep |
| X3 | Y03 shows an active/minimised room while listed rows say "Offline" | match by room ID, then check presence data |
| X4 | Y02, Y03, Y07: many identically named rooms | may be intentional; check duplicate creation from retries or double taps. **Do not delete rooms** |
| X5 | Y02, Y03, Y07: "Admin" overlay on some of these rooms | include in the B3 role check |
| X6 | Y04: "Friends" header line is clipped | fix container height and line height; test large fonts |
| X7 | Y08: two pages side by side | determine whether this is normal mid-animation; include in B7 transition testing |

---

## 12. Backend and frontend requirements

### Backend and data
- Server is authoritative for Owner, roles, seats, visits, message type and Partner state.
- Authenticate and authorise every mutation; never trust client-sent user ID, role, eligibility or status.
- Make create, join, leave, seat claim and Partner actions idempotent.
- Use transactions and uniqueness constraints, or this backend's safe equivalents.
- Version realtime snapshots/events; deduplicate; resync after reconnect.
- Update database security rules or row-level policies with the API changes.
- Additive migrations with backup, dry run and rollback; test with old data.
- Consider older installed app versions: keep API compatibility or state the required upgrade. Server enforcement must not depend on the new client.
- Add structured logs with request, user, room, session and visit IDs; never message text or secrets.

### Frontend
- One source of truth for tab, seats, visit and Partner status.
- Render server state; reconcile or roll back optimistic updates.
- Handle loading, empty, error, offline and retry.
- Cancel screen work correctly; avoid duplicate listeners.
- Clear user-specific caches on logout or account switch.
- Test safe areas, keyboard, 320–430 dp widths, large fonts and TalkBack.

### Preserve
Authentication, profiles, rooms and memberships, voice, microphones, speakers, chat, gifts, gold balances and purchases, friends, ranking, tasks, Chats, Moments, notifications, deep links, moderation and safety controls.

---

## 13. Testing and verification checklist

Use at least **two accounts on two devices** for room and Partner tests, plus a third for role and concurrency cases. For each test record build, device, steps, expected, actual and evidence.

### B1 Tap overlay
- [ ] Source identified with evidence
- [ ] All main screens tested; no unwanted or stuck artifact
- [ ] Buttons, scroll, long press and accessibility focus work

### B2 Widgets
- [ ] All circled widgets and other floating room promotions absent for every role
- [ ] No hidden touch area; stays absent after restart and campaign refresh
- [ ] Mic, speaker, chat, emoji, gift, chest and menu work
- [ ] Features used elsewhere still work

### B3 Owner seat
- [ ] New room immediately seats creator on top
- [ ] No duplicate user or seat
- [ ] Refresh, reconnect, restart, minimise, leave and return correct
- [ ] Simultaneous joins and claims correct
- [ ] Non-owner cannot take top seat through UI or API
- [ ] Other devices show the same seat map
- [ ] Existing-data check reported

### B4 Chat
- [ ] Old user chat hidden for the user who re-enters
- [ ] Users who stayed keep their feed
- [ ] System events and official announcements remain
- [ ] Typed "system:" text stays temporary
- [ ] Minimise and short reconnect keep the visit
- [ ] History, pagination, cache and socket replay obey the cutoff
- [ ] No duplicate messages or events; no old-message notifications
- [ ] No destructive deletion

### B5 Partner
- [ ] Real rules documented
- [ ] Root cause proven
- [ ] Request, accept, reject and any cancel/expiry work
- [ ] Conditions enforced server-side; bypass refused
- [ ] No partial, duplicate or fake unlock or charge
- [ ] Both users update without restart and after relogin

### F6 Home
- [ ] Entry visible and aligned at all widths
- [ ] Opens the real feature; Back works
- [ ] Status matches every Partner state
- [ ] Ranking, Tasks, Friends, Mystery Society, Events and feed still work

### B7 Navigation
- [ ] Failure classified; before-fix evidence captured
- [ ] 3 × 100 switches pass
- [ ] Offline, slow, large-data, rapid-tap, swipe and lifecycle tests pass
- [ ] No growing listeners or unbounded memory
- [ ] Chats and Moments functions intact

### Release
- [ ] Release build succeeds
- [ ] Existing tests compared with baseline
- [ ] Login, voice, gifts, gold, notifications and all five tabs pass regression
- [ ] Migrations and rollback tested
- [ ] No debug overlay or sensitive logging ships

---

## 14. Required final report from the AI Builder

For **each** of B1, B2, B3, B4, B5, F6 and B7:

| Field | Content |
|---|---|
| Status | Fixed and verified / Implemented, not verified / Mitigated, not verified / Blocked / Not reproduced |
| Reproduction | exact steps, or why not reproduced |
| Root cause | evidence with file, line, query or log (for F6: integration approach) |
| Changes | files, services, schema, rules |
| Tests | actually run, with results |
| Evidence | screenshots, recording, traces; two-device proof where required |
| Risks | remaining issues, data repair, rollback |
| Questions | decisions needed from the owner |

Also list X1–X7 findings and every [DEFAULT] you changed. Never describe an untested item as verified.

### Open questions (do not block unrelated work)
1. What exactly does the tap marker look like? Is there a recording?
2. What do the red rectangle and blob in Y05 indicate?
3. What are the official Partner rules, and what error appears?
4. Is the Home Partner placement in §7.3 acceptable?
5. Should the capsule or the bottom bar represent a minimised room?

### Start instruction
Begin with §1. Reproduce and prove each cause before fixing it. Modify the **existing YUKI project**. Keep working features intact.

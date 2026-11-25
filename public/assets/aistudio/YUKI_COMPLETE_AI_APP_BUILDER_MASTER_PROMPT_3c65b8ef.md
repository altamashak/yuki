# YUKI — COMPLETE AI APP BUILDER MASTER PROMPT

> Self-contained. The AI App Builder does NOT need the original screenshots or the chat that produced this file.
> Source: reverse engineering of **53 reference screenshots** (batches of 19 + 19 + 15; the owner estimated ~43, the real total received was 53; no image was unreadable). The reference app is a third-party voice-room social app; it is the **visual** source of truth only. The existing YUKI codebase is the **functionality** source of truth.

Legend used throughout:
- `[VERIFY]` = inspect the YUKI codebase and map to what exists. Do not invent.
- `[INFERRED]` = behavior not visible in a screenshot; best-guess, confirm against code.
- `[NO REF]` = no screenshot exists for this screen; apply the design system and the visual language of the references.
- `[EXCLUDED]` = reference shows it, YUKI must NOT build it.

---

## 1. PROJECT OVERVIEW AND MISSION

You are redesigning the **existing** native Android app **YUKI** (Kotlin, Jetpack Compose, Material 3, Firebase Auth + Google Sign-In, Cloud Firestore, `YukiRepository`, `VoiceRoomRepository`, WebRTC, `VoiceRoomSessionManager`, `VoiceRoomAudioEngine`, `VoiceRoomForegroundService`, Coil, Material Icons Extended).

Mission:
1. Inspect the project first. Modify it **in place**. Never create a new app, never rebuild from scratch.
2. Replace the old Forest Green look with the YUKI Cyan / White / Charcoal system (section 3).
3. Reproduce the reference layouts as closely as possible (card proportions, spacing, hierarchy, placement), translated into YUKI colors.
4. Wire every visible control to existing YUKI functionality. No decorative buttons, no mock data, no fake users/balances/statistics.
5. Build, test, fix, and report honestly.

Hard rules:
- Do not copy any third-party brand names, logos, mascots, sticker art, badges, avatar frames, banners, or user content from the references. The word "WePlay" must never appear. All copy is YUKI copy. Layout and structure are reproduced; assets are original or system icons.
- The screenshots contained device chrome (status bars, Dynamic Island, keyboard skin, floating promo widgets, other apps' notification icons). **Ignore all of it.** It is not part of the design.

---

## 2. COMPLETE REFERENCE ANALYSIS

### 2.1 Visual language of the reference (what to reproduce)
- Light screens: white `#FFFFFF` canvas, light-gray grouped backgrounds, hairline dividers, large soft rounded cards, pill buttons, pill chips, circular avatars (rounded-square for room covers).
- Primary action color is a bright cyan (matches `#00CBF8`): filled pill buttons with white label, underline tab indicators, selected-state outlines, switches, links.
- Immersive dark voice room: charcoal canvas, circular seats with thin outline ring and "+" icons, translucent dark message bubbles, circular dark control buttons, dark bottom/top sheets, light bottom sheets for info/members.
- Large bold tab titles on top-level tabs; centered 17sp-ish titles on pushed screens with back chevron left and text action ("Save", "Confirm", "Edit") right.
- Unread badges are small filled circles with white numerals; notification dot is a small filled circle.
- Settings = full-width white rows (≈56dp) grouped by 8dp gray gaps, label left, value + chevron right.

### 2.2 Screenshot inventory → YUKI treatment (all 53)

| # | Reference screen | States seen | YUKI treatment |
|---|---|---|---|
| 1 | Voice Room tab — "Related" (Recents) | list, create banner, sub-tabs | **Implement** → Voice Rooms Discovery (S-VR1) |
| 2 | Voice Room tab — Related / Following | list, mini-player pill overlay | Implement (Following `[VERIFY]` follow system exists) |
| 3 | Voice Room tab — Related / "I joined" sub-tab (header only visible via tab row) | tab state | Implement |
| 4 | Voice Room tab — "All" with banner + category chips | list | Implement without banner (S-VR1) |
| 5 | Voice Room tab — "Popular" + search dialog (Room ID / User ID) | dialog over list, keyboard | Implement dialog (S-VR2); Events strip `[EXCLUDED]` |
| 6 | Voice Room list with floating mini player pill | pill (avatar, name, cyan power button) | Implement → Mini Player (S-VR12) |
| 7 | "Exit from the room?" dialog | confirm dialog | Implement (S-VR11) |
| 8 | Create Voice Room | default, keyboard open | Implement (S-VR3) |
| 9 | Set New Password (4 boxes) | with numeric keyboard / without | Implement (S-VR4) |
| 10 | Active room — empty seats, system welcome | owner view | Implement (S-VR5) |
| 11 | Active room — chat messages, system events | text chat | Implement |
| 12 | Active room — keyboard / chat input open | input with image + emoji | Implement |
| 13 | Active room — emoji/sticker panel | dark panel grid | Adapt → emoji picker (system emoji) |
| 14 | Active room — "Room Tools" panel (games, lottery, PK, music…) | bottom panel | **Mostly `[EXCLUDED]`**; replace with supported-only sheet (S-VR9) |
| 15 | Active room — top sheet: Room mode + Room function | Invite Friends, Gift Sounds, Report Room, Exit, Settings | Implement reduced (S-VR8) |
| 16 | Active room — mic active indicator variant | mic live | Implement mic state |
| 17 | Active room — "No Songs" music pill + "0 songs ordered" sheet | music | `[EXCLUDED]` (no Music Queue) |
| 18 | Room info bottom sheet (cover, gear, share, owner, Online, Announcement) | sheet | Implement (S-VR6) |
| 19 | Online members bottom sheet | list + search | Implement (S-VR7) |
| 20 | Room Settings list | grouped rows + toggles | Implement (S-VR10) |
| 21 | Title edit | text + clear | Implement (S-VR10a) |
| 22 | Announcement editor | multiline + helper | Implement (S-VR10b) |
| 23 | Room Tag picker | pills | Implement (S-VR10c) |
| 24 | Room Background picker | preview + 4 thumbs | Implement (S-VR10d) |
| 25 | Partner Seat settings | 2 toggles | `[EXCLUDED]` unless a matching seat concept already exists `[VERIFY]` |
| 26 | Chats list | list, unread badges, mute icon | Implement (S-CH1) |
| 27 | Chats "+" popup menu | Add Friend, Search Group, Create Group, Scan | Implement (S-CH2) |
| 28 | Search group (search field + Cancel, keyboard) | empty | Implement (S-CH3) |
| 29 | Select Friends (alphabetical, circle checkboxes, index rail, Confirm) | none selected | Implement (S-CH4) |
| 30 | Contacts — Friends / Group Chat tabs, Edit, New Friends | list | Implement (S-PR5) |
| 31 | New Friends (Add / Added) | list | Implement as contact requests/added state `[VERIFY]` (S-PR6) |
| 32 | Add Friends (search ID, My QR, Scan, Invite) | screen | Implement (S-PR7) |
| 33 | Scan (camera, cyan corners, scan line, My QR Code, Album) | camera | Implement (S-PR8) |
| 34 | Discover tab (Moments row + church/family/nearby tiles) | tab | **Removed.** Moments row becomes the Moments tab. Tiles `[EXCLUDED]` |
| 35 | Nearby list | list | `[EXCLUDED]` unless YUKI already has a nearby feature `[VERIFY]` |
| 36 | Moments feed (bell, camera, own post, broadcast, post w/ shared card) | feed | Implement (S-MO1); broadcast strips `[EXCLUDED]` |
| 37 | Me (profile) top | header, level bar, quick actions, menu | Implement adapted (S-PR1) |
| 38 | Me scrolled (Security Center, Settings w/ "Low account security") | menu | Implement adapted |
| 39 | Home header crop (avatar, coin pill, Ranking/Tasks/Friends tiles) | header | Adapt (S-HO1): avatar + quick-contacts tiles only; coin pill `[EXCLUDED]` |
| 40 | Visitors | hero + purchase button | Implement with real visitors list; purchase `[EXCLUDED]` (S-PR9) |
| 41 | Invite Friends for Rewards | promo | `[EXCLUDED]` rewards; plain invite share only |
| 42 | Settings (Account Management, Notification, Privacy, General, Cache, …, Log Out) | list ×2 | Implement (S-ST1) |
| 43 | Account Management | linked providers | Implement reduced (S-ST2) |
| 44 | Message Notifications | 3 switches | Implement (S-ST3) |
| 45 | General (Preference, Set Chat Background) | list | Implement as Appearance (S-ST4) |
| 46 | Language (English / Hindi, cyan check) | list | Implement only if app localization exists `[VERIFY]` |
| 47 | Help Center (search, FAQ rows, category grid, Feedback) | screen | Implement (S-ST5) |
| 48 | Safety Center (5 illustrated banner cards) | cards | Adapt → Privacy & Security hub header cards (S-ST6) |
| 49 | Ranking — Popularity | leaderboard | `[EXCLUDED]` (gift-currency based) |
| 50 | Ranking — VIP | leaderboard | `[EXCLUDED]` |
| 51 | Ranking — Couple | leaderboard | `[EXCLUDED]` |
| 52 | Ranking — Room | leaderboard | `[EXCLUDED]` |
| 53 | Duplicate Settings capture | same as #42 | merged |

Same-screen/different-state merges: Create Voice Room (default+keyboard), Set New Password (+keyboard), Active Room (empty / chatting / keyboard / emoji / mic-live / top sheet), Voice Room list (Recents / I joined / Following / All / Popular, with and without mini player), Settings (two scroll captures).

### 2.3 Screens with NO reference (`[NO REF]`)
Splash, Login, auth loading/error, Home feed, Stories viewer, one-to-one chat, group chat, communities, message bubbles, attachments, voice notes, reply, disappearing messages, hidden chats, call history, incoming/outgoing/active call, video call overlay, moments composer, camera, saved moments, edit profile, other profiles, QR profile, new group/community creation, app lock, storage, legal documents. Apply the design system + the visual language in 2.1 and keep existing behavior.

---

## 3. FINAL BRAND DESIGN SYSTEM

### 3.1 Mandatory color tokens (exact hex)

| Token | Hex | Use |
|---|---|---|
| `YukiCyan` (PRIMARY) | `#00CBF8` | primary buttons, selected states, switches (on), links, tab indicators, scan corners, focus ring |
| `YukiWhite` (MAIN) | `#FFFFFF` | normal-screen canvas, cards, text on cyan/dark |
| `YukiShell` (SECONDARY BG) | `#F6F6F6` | grouped backgrounds, input fields, chips (unselected fill), circular quick-action backgrounds |
| `YukiCharcoal` (ROOM) | `#282830` | Voice Room canvas, dark sheets, dark control circles |
| `YukiDeepBlue` (DARK ROOM BG) | `#0D1420` | immersive deepest background, dark-mode app background, mini-call/video screens |
| `YukiPink` | `#FF618D` | unread badges, destructive actions, "Friends" tag accent, like-heart active, error text |
| `YukiOrange` | `#FD753B` | warnings (e.g. "low security"), Owner chip, system-message label, secondary accent |
| `YukiTextPrimary` | `#17191F` | primary text (light mode) |
| `YukiTextSecondary` | `#858B96` | secondary text, placeholders, inactive icons |
| `YukiDivider` | `#ECEEF1` | dividers, hairlines, outlines of unselected pills |

### 3.2 Derived tokens (allowed ONLY as alpha/tint of the above; list each in `YukiColors` with a comment)
- `CyanTint8/12` = cyan @ 8%/12% → selected card fill, "Online" card, info banners.
- `PinkTint12`, `OrangeTint12` → tag pills, Owner chip fill.
- `OnDarkPrimary` = white @ 100%, `OnDarkSecondary` = white @ 60%, `DarkSurfaceOverlay` = white @ 6–8% (message bubbles, control circles over charcoal), `Scrim` = black @ 50% (dialogs), `SwitchOffTrack` = `YukiDivider` darkened by 10% (the only allowed neutral derivation).
- **No other hues.** The old Forest Green must be fully removed (search all `Color(0x…)`, `colorScheme`, XML colors, `Color.Green*`, hard-coded greens; replace everything with tokens).
- Reference greens (online card, "In Voice Room" pill, Chats tag, "Official" teal) → translate to cyan tint. Reference reds (badges) → `YukiPink`. Reference yellows/golds (system label, owner chip, seat ring) → `YukiOrange` for labels/chips, `YukiCyan` for seat rings. Reference purples/blues in tag pills → cyan tint. Reference gradients (create banner, ranking art) → vertical/diagonal gradients only between cyan, white and cyan tints.

### 3.3 Material 3 mapping
- Light: `primary=YukiCyan`, `onPrimary=YukiWhite`, `background=YukiWhite`, `surface=YukiWhite`, `surfaceVariant=YukiShell`, `onSurface=YukiTextPrimary`, `onSurfaceVariant=YukiTextSecondary`, `outline/outlineVariant=YukiDivider`, `error=YukiPink`, `tertiary=YukiOrange`, `secondary=YukiPink`.
- Dark mode (existing, must remain): `background=YukiDeepBlue`, `surface=YukiCharcoal`, `surfaceVariant=white@8%`, `onSurface=white`, `onSurfaceVariant=white@60%`, `outline=white@12%`, `primary=YukiCyan`.
- Voice Room / call / full-screen media: always dark palette regardless of system theme (`YukiCharcoal` canvas, `YukiDeepBlue` for call screens and the darkest layers).
- Centralize in `YukiTheme` (colors, typography, shapes, dimensions, spacing). No screen may hard-code a hex, sp, or corner value.

### 3.4 Typography — `FontFamily.Default` only

| Token | Size | Weight | Use |
|---|---|---|---|
| `Title20` | 20sp | Bold | top-level tab titles ("Chats", "Voice Rooms", "Moments", "Profile"), main titles |
| `Heading17` | 17sp | SemiBold | pushed-screen app-bar titles, sheet headings, section headings ("Online 1", "Select Room Tag") |
| `Body16` | 16sp | Medium/Regular | important content: row titles, list labels, button labels (SemiBold) |
| `Body14` | 14sp | Regular | standard content: chat previews, descriptions, inputs |
| `Support12` | 12sp | Regular | supporting text: helper text, tag pills, counts |
| `Meta11` | 11sp | Regular | metadata: timestamps, bottom-nav labels, ID lines, seat names |

Reference tab titles are visibly larger than 20sp; compress to `Title20` Bold (mandated scale wins over reference size). Do not add other sizes.

### 3.5 Shapes and dimensions (approximate, measured from 612px-wide captures ≈ 411dp → 1.49 px/dp; treat as targets, `±2dp`)

| Token | Value |
|---|---|
| Screen horizontal margin | 16dp |
| Section gap | 16dp; grouped-list gap 8dp |
| App bar height | 56dp (content below status bar inset) |
| List row (settings) | 56dp, 16dp horizontal padding |
| Voice-room list row | 84dp pitch; cover 64dp rounded-square r=14dp |
| Chat list row | 80dp pitch; avatar 48dp circle |
| Contact row | 56–60dp; avatar 40dp circle |
| Standard card radius | 16dp (create-room banner 16dp, height ≈108dp) |
| Primary button | height 48dp, full pill (r=24dp), horizontal margin 16dp when pinned bottom |
| Dialog | width ≈ 322dp (≈ screen −48dp), r=16dp, inner padding 24dp, buttons 44dp tall pill |
| Chip/pill | height 32–36dp, r=full, horizontal padding 14dp, 1dp `YukiDivider` outline |
| Search field | height 40–44dp, r=full (or 12dp inside screens with Shell background), `YukiShell` fill, 16dp leading search icon |
| Bottom nav | 64dp + bottom inset; 24dp icon, `Meta11` label |
| Switch | track 51×31dp, cyan on / `SwitchOffTrack` off, white thumb |
| Voice-room seat | 54dp circle, 1.5dp cyan ring, "+" icon white@70% |
| Voice-room control circle | 44dp, `DarkSurfaceOverlay` |
| Bottom sheet | top radius 20dp, drag handle 36×4dp |
| Badge | 16dp circle (count), 8dp dot (notification) |

---

## 4. COMPONENT LIBRARY (build once in `ui/components`, reuse everywhere)

1. `YukiTopBar` — variants: (a) **Tab title** (left `Title20`, right icon actions 40dp touch), (b) **Pushed** (back chevron left, centered `Heading17`, optional right text action; text action disabled color = secondary, enabled = cyan), (c) **Search** (search field + "Cancel" text action).
2. `YukiBottomNavBar` — exactly 5 items (section 11). Selected: cyan filled icon + `Meta11` SemiBold primary-text label; unselected: outlined icon secondary color. Unread badge (pink count) on Chats and Moments.
3. `YukiPrimaryButton` (cyan fill, white label, pill, disabled = `YukiShell` fill + secondary text), `YukiOutlineButton` (cyan 1dp outline, cyan label), `YukiTextAction`.
4. `YukiChip` / `YukiTagPill` (unselected: white fill + `YukiDivider` outline + primary text; selected: cyan outline + cyan text + `CyanTint8` fill) and `YukiTagLabel` (small colored tag shown on room rows: Friends→`PinkTint12`/pink text, Music/Chats/Game→`CyanTint12`/cyan text).
5. `YukiSearchField`, `YukiTextField` (Shell fill, trailing clear ✕ circle when non-empty).
6. `YukiSettingsRow` (label, optional value, chevron or switch), `YukiSettingsGroup` (white card block separated by 8dp Shell gaps).
7. `YukiSwitch` (Material3 Switch themed).
8. `YukiDialog` (centered, scrim, title/message centered `Body16`, two equal pill buttons: Cancel outline left, Confirm filled right).
9. `YukiBottomSheet` (light) and `YukiDarkSheet` (charcoal) with drag handle.
10. `YukiAvatar` (circle; optional ring/frame slot), `YukiCoverImage` (rounded-square), `YukiBadge`, `YukiDot`.
11. `YukiListRow` (avatar + title/subtitle + trailing meta) for chats, rooms, contacts, members.
12. `YukiTabRow` (text tabs with 2dp cyan underline, selected `Heading17`-weight Bold primary-text color, unselected secondary; sliding indicator).
13. `YukiEmptyState` (centered 96dp line illustration/icon in secondary tint, `Body14` secondary text, optional outline button), `YukiErrorState` (same + "Retry"), `YukiLoading` (cyan circular progress / shimmer rows Shell→white).
14. `YukiSnackbar` (charcoal pill; error variant uses pink icon).
15. `YukiSeat` (voice room), `YukiRoomControlButton`, `YukiSystemMessage`, `YukiChatBubbleDark`.

---

## 5. NAVIGATION ARCHITECTURE

Bottom navigation — **exactly five tabs, in this order**:

| # | Tab | Icon (Material Icons Extended) | Root screen | Reference origin |
|---|---|---|---|---|
| 1 | Home | `Home` (outlined/filled) | Home feed | reference "home" header crop |
| 2 | Voice Rooms | `GraphicEq` / `Mic` in house-like container | Voice Rooms discovery | reference "Voice Room" tab |
| 3 | Chats | `ChatBubbleOutline` / `Chat` | Chat list | reference "Chats" |
| 4 | Moments | `AutoAwesome`/`Explore`-style or `PhotoLibrary` | Moments feed | reference "Discover → Moments" |
| 5 | Profile | `PersonOutline` / `Person` | My profile | reference "Me" |

- The reference **Discover** tab is removed. Its Moments entry becomes the Moments tab. Its church/family/nearby tiles are not built.
- The reference "Calls" does not appear in the bottom bar. **Calls is reached from a Phone / Call-history icon in the Chats top bar** (top-bar action order, right side: Phone → Contacts → "+").
- Preserve existing `CallsScreen`, `CallOverlay`, Voice Call and Video Call buttons in conversations and profiles.
- Preserve each tab's back stack (`saveState`/`restoreState`), reselect = scroll to top.
- The bottom bar is hidden on: active Voice Room, call screens, camera, story viewer, QR scanner, full-screen media, pushed detail screens with a keyboard-driven input (chat). It is visible on the five root screens.
- The **Voice Room Mini Player** (existing) floats above the bottom bar on all non-room screens while a room session is active (S-VR12).
- Transitions: push = horizontal slide 300ms (`FastOutSlowIn`); tab switch = 150ms crossfade; Voice Room entry = slide-up + fade 300ms; sheets = spring; dialogs = scale-in 0.95→1 + fade 180ms.

Route map (add missing destinations in the existing nav graph; keep existing route names where they exist): `home`, `voiceRooms`, `voiceRoomSearch`, `createVoiceRoom`, `voiceRoomPassword`, `voiceRoom/{id}`, `voiceRoomSettings/{id}` + sub-routes (`title`, `announcement`, `tag`, `background`, `password`), `chats`, `chatSearch`, `chat/{id}`, `group/{id}`, `communities`, `hiddenChats`, `calls`, `contacts`, `addContact`, `newContacts`, `selectMembers`, `qrScanner`, `qrProfile`, `moments`, `momentComposer`, `momentCamera`, `savedMoments`, `visitors`, `profile`, `profile/{uid}`, `editProfile`, `settings` + `account`, `notifications`, `privacyHub`, `security`, `appLock`, `appearance`, `language`, `storage`, `help`, `legal`.

---

## 6. FULL-SCREEN AND EDGE-TO-EDGE REQUIREMENTS

- `enableEdgeToEdge()` in the activity; transparent status/navigation bars; the app draws behind system bars everywhere.
- Normal screens: top bar consumes `WindowInsets.statusBars` + `displayCutout`; content consumes `navigationBars`; lists use `contentPadding` so the last row clears the bottom bar/gesture area; bottom-pinned buttons (Confirm) sit above `navigationBars` + `ime`.
- Keyboard: `imePadding()` / `WindowInsets.ime` on every screen with inputs (Create Room, Title, Announcement, chat inputs, search). The chat input bar rides above the keyboard; room chat list keeps last message visible.
- Voice Room, calls, video, story viewer, camera, QR scanner: full-bleed dark layouts; status/nav bar icons forced light (`isAppearanceLightStatusBars=false`) on these screens only, restored on exit. Do **not** hide system bars blindly; only video playback/story/camera may use immersive hiding with swipe-reveal.
- Cutouts: `windowLayoutInDisplayCutoutMode = shortEdges`, content padded by `displayCutout`. Test punch-hole, notch, no cutout.
- Gesture nav: 20dp edge back-gesture region—no horizontally scrolling element hugging the screen edge without inset; support predictive back.
- Responsive: phones 320–480dp width, tall 20:9, foldables/tablets (≥600dp: constrain content to max width 600dp centered for forms and settings; voice-room seat grid keeps 4 columns; chat lists may use two panes only if the app already supports it).
- Font scale up to 1.3×: rows grow, nothing clips; use `heightIn(min=…)` not fixed heights for text rows.
- Orientation: portrait primary; do not break rotation behavior that exists today.

---

## 7. ICONS AND ASSETS

- Use Material Icons Extended (outlined) wherever possible; stroke style ≈ 1.5–2dp, rounded joins, matching the reference line-icon look. List: `ArrowBackIosNew` (back chevron), `Close`, `Search`, `Add`, `MoreHoriz`, `Settings`, `Share`, `ContentCopy`, `QrCode2`, `QrCodeScanner`, `PersonAdd`, `GroupAdd`, `Call`/`Phone` (call history), `Contacts`/`PeopleAlt`, `MicOff`/`Mic`, `VolumeUp`/`VolumeOff`, `EmojiEmotions`, `Image`, `Lock`, `Visibility`, `NotificationsNone`, `CameraAlt`, `FavoriteBorder`/`Favorite`, `ChatBubbleOutline`, `Reply`/`Share`, `PowerSettingsNew` (mini-player leave), `Flag`/`ReportGmailerrorred` (report), `ExitToApp` (exit), `Check`, `ChevronRight`, `HelpOutline`, `Shield`, `Language`, `DeleteOutline`.
- **Assets that need original artwork (do not copy reference art):**
  - Create Room banner illustration (right-side friendly character on cyan→white gradient) → create a simple vector/gradient with Material icons; no mascot copying.
  - Room mode card glyphs, empty-state illustrations (no rooms, no chats, no songs, no moments), Privacy Hub banner artwork → create simple vector drawables in the palette.
  - Room Background thumbnails → drawn gradients (section 9, S-VR10d).
- Avatar frames/badges/levels/VIP crowns in the reference are `[EXCLUDED]`. Role chips (Owner/Admin) are the only badges.
- Images load through Coil with crossfade 150ms, Shell placeholder, and a person/room-icon error fallback.

---

## 8. GLOBAL BEHAVIOR RULES

**State convention (applies to every interaction unless a row overrides it):**
- Loading: button shows 20dp white progress and is disabled; list screens show Shell shimmer rows; full-screen first load shows `YukiLoading`.
- Success: close/navigate as specified and show `YukiSnackbar` only where the action has no visible result.
- Error: map repository/Firebase exceptions to a human message in a `YukiSnackbar` (pink icon); retain user input; list screens show `YukiErrorState` with Retry. Never silently swallow; never show raw stack traces.
- Permission denied (mic, camera, notifications, contacts/storage if used): rationale dialog (`YukiDialog`) → system prompt → if permanently denied, "Open Settings" button.
- Offline: banner under top bar (`CyanTint12`, `Body14`) using existing connectivity logic `[VERIFY]`.
- Every tappable has ripple, 48dp min touch target, content description.
- Pressed state = Shell/`white@8%` overlay; disabled = 38% alpha.

---

## 9. SCREEN-BY-SCREEN SPECIFICATIONS AND INTERACTION MAPPING

Format per screen: Layout → Components & Interactions table (Component | Appearance | Action → Destination | Existing functionality | Notes).

### 9.1 VOICE ROOMS (section 14 repeats the redesign summary)

#### S-VR1 — Voice Rooms Discovery (tab, light) — reference screens 1–4
**Layout (top→bottom, white canvas, status-bar inset):**
1. Row: tab switcher `Related | All | Popular` on the left (`Title20` for the selected item, unselected `Title20` Bold at secondary color, ~20dp gaps), right: search icon button (40dp) and a cyan filled circular "+" button (36dp, white plus).
2. **Create Voice Room banner card** (visible in *Related* only): full width − 32dp, ≈108dp tall, r=16dp, cyan→white horizontal gradient (`CyanTint12`→`YukiWhite`), left 56dp rounded-square of the user's avatar, title "Create Voice Room" `Body16`, subtitle "Have a party with friends" `Body14` secondary, right chevron.
3. Secondary tab row (*Related*): `Recents | I joined | Following` — `Heading17`, cyan sliding underline/dot under the selected tab. (*All*): category chips row `All | Friends | Music | Game | Chats` (horizontal scroll; selected = bold primary text + underline dot). (*Popular*): list only.
4. Room rows: 64dp rounded-square cover, title `Body16` (single line, ellipsize), below it a `YukiTagLabel` + listener count with small person icon (`Support12`, secondary) or "Offline"; trailing area empty (reference badge icons `[EXCLUDED]`). Admin/owner label overlay at the bottom of the cover (cyan pill "Admin"/"Owner" `Meta11` white text) when the user holds that role.
5. Bottom nav (Voice Rooms selected). Mini player floats above it when a session is active.

| Component | Action | Existing functionality |
|---|---|---|
| Related/All/Popular | switch list source; remember last | `VoiceRoomRepository` queries: Related = rooms user created/joined/follows `[VERIFY]`; All = all active rooms; Popular = ordered by current listener count |
| Search icon | opens S-VR2 dialog | repository lookup by room id/user id |
| "+" button and Create banner | navigate `createVoiceRoom` (S-VR3) | `VoiceRoomRepository.createRoom` |
| Sub-tab Recents / I joined / Following | filters | recents from local/Firestore history `[VERIFY]`; Following only if room-follow exists else hide the tab |
| Category chip | filters by tag | tag field on room doc `[VERIFY]` |
| Room row | join room: if `isLocked` → S-VR4b password dialog; else enter `voiceRoom/{id}` via `VoiceRoomSessionManager` | existing join flow incl. permissions |
| Pull to refresh / infinite scroll | refetch/paginate | existing |
| Loading/empty/error | shimmer rows / `YukiEmptyState` "No rooms yet — create one" with outline button → S-VR3 / `YukiErrorState` | — |

Excluded here: Events strip, promo banner carousel, gift-pack timer widget, per-row medal badges, PK/Official tags.

#### S-VR2 — Room/User search dialog — reference screen 5
Centered `YukiDialog` (r=16dp, ≈322dp wide) over scrim. Top: two text tabs `Room ID | User ID` with 2dp cyan indicator; pill search field (Shell, hint "Search Room"/"Search User ID"); buttons row: `Cancel` (outline) and `Confirm` (filled). Keyboard up; dialog stays above keyboard (`imePadding`).
- Confirm (Room ID): look up room → found: close and open join flow (password if locked); not found: inline error under the field "Room not found".
- Confirm (User ID): look up user → open their profile, with "In room" shortcut if currently in a public room `[VERIFY]`.
- Loading: Confirm spinner. Error: inline text in pink `Support12`.

#### S-VR3 — Create Voice Room — reference screen 8
**Layout:** top bar: ✕ at left, centered `Heading17` "Create Voice Room". Body (16dp margins): Shell text field (height 44–48dp, r=12dp) prefilled with a default name (user display name + "'s room" `[INFERRED]`) + clear ✕; row "Password" (`Body16`) + `YukiSwitch`; label "Room mode" (`Body14` secondary); room-mode card grid (2–3 per row, cards ≈ 116×60dp, r=12dp, 1dp divider outline; selected = cyan outline + `CyanTint8` fill + cyan label; small glyph bottom-right); label "Select Room Tag"; tag pills `Friends | Music | Game | Chats` (selected = cyan outline + cyan text); bottom: pinned **Confirm** primary button (48dp, 16dp margins, above nav/ime).
- Only render room modes that YUKI's `VoiceRoomRepository` supports: **Normal is mandatory**; Acquaint/Auction/Video/Games are `[EXCLUDED]` unless a matching mode already exists `[VERIFY]` — never render disabled/decorative cards. "NEW" ribbon and "Create Advanced Voice Room" link are `[EXCLUDED]`.
- Password switch ON → navigates to S-VR4 (set password); if the user returns without a code, switch turns off again.
- Confirm: validate non-empty title (error "Enter a room name") → `createRoom(title, mode, tag, password?)` → on success replace route with `voiceRoom/{newId}`; loading = button spinner; error = snackbar.

#### S-VR4 — Set New Password — reference screen 9
Pushed light screen. Title `Heading17`-left-aligned variant is acceptable but centered preferred; back chevron. Centered label "Enter Password" `Body16`; below, four 48×56dp boxes (Shell fill, r=10dp, 12dp gap) that fill with dots/digits; numeric keyboard (`KeyboardType.NumberPassword`) opens automatically. On the 4th digit: auto-confirm → returns code to caller (Create Room or Room Settings) and pops. Wrong length can't submit. Store/compare exactly as the **existing** password mechanism does (do not change hashing/storage semantics `[VERIFY]`).
- S-VR4b **Enter room password dialog** (joining a locked room): same four boxes in a `YukiDialog` with title "Enter Password", Cancel/Confirm; wrong code → boxes shake + pink "Incorrect password".

#### S-VR5 — Active Voice Room (immersive dark) — reference screens 10–16
**Canvas:** `YukiCharcoal` (optionally replaced by chosen Room Background, S-VR10d), edge-to-edge, light status icons.
**Top bar (inside status inset):** back chevron (white) → minimizes to the mini player (does NOT end the session) or exits per existing behavior `[VERIFY]`; a rounded pill (white@8%) containing room name (`Body14` white SemiBold) over "ID: {id}" (`Meta11` white@60%) — tap opens S-VR6; right: online-count circle (28dp pill with number; tap opens S-VR7) and "⋯" (opens S-VR8).
**Host block:** centered owner/host avatar 76dp with optional ring, name beneath (`Body14` white), mic-live indicator.
**Seat grid:** 2 rows × 4 columns, 54dp seats, 24dp row gap; each empty seat = cyan 1.5dp ring + "+" (tap = request/take seat); occupied = avatar circle, name `Meta11` white under it, muted-mic badge (`MicOff` 14dp), speaking animation = cyan pulsing ring (scale 1→1.15, 800ms loop, alpha 0.6→0). Seat count/layout must follow the real room model `[VERIFY]` (reference shows 1 host + 8 seats).
**Message area:** scrolling list under the seats: `YukiSystemMessage` (white@6% bubble r=12dp, bell icon + "System:" in `YukiOrange`, message in white `Body14`); user messages: 24dp avatar, name `Meta11` white@60% with role chip, bubble white@8% r=12dp, text white `Body14`. Auto-scroll to newest unless user scrolled up. First message = original YUKI welcome/guidelines text (be respectful, no harassment, report violations; link "Room guidelines" in white@60%).
**Bottom bar (inside nav inset, 8dp margins, 44dp controls):** speaker toggle (`VolumeUp`/`VolumeOff`), mic toggle (`Mic`/`MicOff`), "Type…" pill input (white@8% fill, `Body14` white@60% hint, flexible width), emoji button. [EXCLUDED: gift button, treasure-chest button, grid "game/room tools" button, PK floating widget, business-life widget, red notification dots on them.]
**Interactions:**

| Component | Action | Existing functionality |
|---|---|---|
| Back | minimize room → mini player, return to previous screen | `VoiceRoomSessionManager` keeps session; `VoiceRoomForegroundService` continues |
| Name pill | open room info sheet (S-VR6) | room doc |
| Online count | open members sheet (S-VR7) | members stream |
| "⋯" | open top sheet (S-VR8) | — |
| Empty seat "+" | take/request seat (owner/admin take directly; others per existing seat policy `[VERIFY]`), mic permission flow first | existing seat + `VoiceRoomAudioEngine` publish |
| Occupied seat | seat action sheet: View profile, (admin) Mute/Remove from seat, (self) Leave seat | existing |
| Mic toggle | real mic mute/unmute; disabled with hint if not on a seat | `VoiceRoomAudioEngine.setMicEnabled` |
| Speaker toggle | mute all remote audio locally | `VoiceRoomAudioEngine` |
| Input → send | send room text message; disabled & hint "Text chat is off" when owner banned text | room chat repository |
| Image icon (shown when keyboard open, left of input) | pick image → send photo message; hidden when photo chat is banned | existing room image message `[VERIFY]` else omit icon |
| Emoji button | toggles emoji panel (S-VR5a) | local picker |
| Report (from S-VR8) / message long-press | report dialog | existing report flow `[VERIFY]` |
| Loading | join spinner overlay with room title while connecting | session state |
| Error | "Couldn't connect" dialog with Retry/Leave; WebRTC failure mapped to existing error states | — |

**S-VR5a Emoji panel:** dark sheet (`YukiCharcoal` lighter overlay), 6-column grid of system emoji with category tabs; reference's custom sticker art is `[EXCLUDED]`. Tapping inserts into the input (or sends if tapped with empty input `[INFERRED]`). Sheet height = keyboard height; no layout jump.

#### S-VR6 — Room info bottom sheet — reference screen 18
Light sheet (white, top r=20dp) rising over the dark room (upper ≈ 35% of room stays visible). Room cover 80dp rounded-square (r=18dp) **overlapping the top edge** at left; at right two 40dp circular Shell buttons: **Settings gear** (owner/admin only → S-VR10) and **Share** (system share of room link/ID). Below: room name `Title20`, "ID: {id}" `Support12` secondary + copy icon (copies, snackbar "Copied"). Owner row: avatar 48dp + name `Body14` + "Owner" chip (`OrangeTint12` fill, orange text, person icon). **Online card:** full width, r=12dp, `CyanTint8` fill + 1dp cyan-tint outline, label "Online" `Body14` cyan, count `Heading17` cyan, right chevron → S-VR7. Section "Announcement" `Body14` secondary with announcement text `Body14` primary or empty-state "No announcement yet" (owner sees "Add announcement" link → S-VR10b).

#### S-VR7 — Online members sheet — reference screen 19
Light sheet, drag handle; header row: "Online {n}" `Heading17` left, right 40dp manage icon (`ManageAccounts`; owner/admin only → role management list `[VERIFY]`); Shell search field "Search Nickname or ID"; member rows (avatar 44dp, role chips—Owner orange chip with mic icon, Admin cyan chip—name `Body16`, secondary line optional). Tap row → member action sheet: View profile, Message, (admin) Mute, Invite to seat, Kick, Make/Remove admin — each mapped to existing room-admin repository functions `[VERIFY]`; actions not supported are not shown. Empty search → `YukiEmptyState`.

#### S-VR8 — "⋯" top sheet (room mode & functions) — reference screen 15
Dark top-anchored panel (`YukiCharcoal`, bottom r=20dp) sliding down under the top bar, scrim over the room. Section "Room mode" (owner only): horizontal row of modes (supported only; at least Normal) with the current one highlighted (white@12% pill) and, under it, the tag pill row (Friends/Music/Game/Chats) editing the room tag in place. Section "Room function": 4-column icon grid with 11sp labels: **Invite Friends** (→ S-CH4 member picker in "invite" mode, sends room invite message/notification via existing chat/notification infrastructure `[VERIFY]`), **Report Room** (→ report dialog), **Exit** (→ S-VR11 dialog), **Settings** (owner/admin → S-VR10). "Gift Sounds" `[EXCLUDED]`.

#### S-VR9 — Room tools sheet (replaces the reference games/tools panel)
Reference shows Red Packets, Draw, Big Winner, Bingo, Lucky Number, Business Life, Inventory, Lottery, PK, Music, Sound Effect, Scoreboard — **all `[EXCLUDED]`**. Do not build this sheet or its entry button. If the product later adds tools, reuse `YukiDarkSheet` with a 5-column icon grid.

#### S-VR10 — Room Settings (owner/admin) — reference screens 20–24
Light pushed screen, centered `Heading17` "Settings", Shell background with white grouped blocks.
Block 1 (rows 56dp, label `Body16`, value `Body14` secondary, chevron): **Title** (value = name) → S-VR10a; **Announcement** → S-VR10b; **Room Mode** (value Normal; only if >1 supported mode, else show non-clickable value) ; **Room Tag** (value or "Unselected") → S-VR10c; **Room Background** (value name) → S-VR10d.
Block 2: ~~Partner Seat~~ `[EXCLUDED]`.
Block 3 (switches): **Mute text chat** (reference "Ban Text Chatting") ; **Mute photo chat** (reference "Ban Photo Chatting") — each persisted and immediately reflected live in the room (system message "Owner disabled/enabled Text Chat"); ~~Ban Red Packet~~ `[EXCLUDED]`.
Block 4: **Password** switch → ON opens S-VR4; OFF removes the password (confirm dialog).
All writes via `VoiceRoomRepository.updateRoom*`; permissions enforced (only owner/admin). Optimistic switch with revert on failure + snackbar.
- S-VR10a **Title**: pushed screen, white row on Shell with input + clear ✕; "Save" right (disabled until changed & non-empty; cyan when enabled); max length per existing validation.
- S-VR10b **Announcement**: Shell screen, large multiline field (hint "Enter content in the announcement"), helper text (`Body14` secondary): "People entering the room will see this at the top of the chat."; Save.
- S-VR10c **Room Tag**: helper text centered `Body14` secondary: "A suitable tag helps more people find your room"; pill row (wrap); single selection; Save.
- S-VR10d **Room Background**: "Save" in header. Upper area (Shell): a **live miniature preview** of the room (rounded 16dp, ≈55% width, 9:19 ratio) showing header pill, host avatar, seat grid, a system message bubble and bottom bar, rendered with the selected background. Bottom strip: horizontally laid thumbnails (≈ 90×90dp r=12dp) with captions `Support12`; selected = 2dp cyan outline + cyan caption. Backgrounds (original gradients, no imagery): **Brief** (solid `YukiCharcoal`, default), **Cyan Glow** (charcoal→deep blue with cyan radial highlight), **Rose** (charcoal→pink@40%), **Ember** (charcoal→orange@35%). Persist as an **optional additive field** on the room doc (default "brief" when absent) — see section 25; if `VoiceRoomRepository` already has a background/theme field, use it.

#### S-VR11 — Exit confirmation dialog — reference screen 7
`YukiDialog`: message "Exit from the room?" `Body16` centered; `Cancel` outline, `Confirm` filled. Confirm → `VoiceRoomSessionManager.leave()`, stop foreground service via existing path, pop to discovery; success none; error snackbar. Owner exit follows the existing rule (close room vs transfer) `[VERIFY]`.

#### S-VR12 — Voice Room Mini Player — reference screens 2/6
Floating white pill (r=full, 56dp tall, soft shadow 6dp, ~300dp wide, centered above bottom bar): 40dp avatar (room cover circle), room name `Body14` centered/ellipsized, 36dp cyan circular **power** button (white `PowerSettingsNew`). Tap pill → re-open active room; tap power → S-VR11. Draggable vertically within safe area `[INFERRED]`. Shows speaking animation (cyan ring) when someone talks. Hidden inside the room itself and on call screens. Uses existing mini player state; do not change service lifecycle.

#### Voice-room-adjacent: Report dialog, Password dialogs, Permission prompts
- Report Room/User: `YukiDialog`/sheet with reason list (radio rows) + optional text + Submit (cyan); reuse existing report path `[VERIFY]`; if none exists, store to a `reports` write path only if the project already has one, otherwise hide Report.
- Mic permission rationale dialog: title "Microphone access", message, `Not now` / `Allow`.

### 9.2 CHATS

#### S-CH1 — Chats list (tab) — reference screen 26
**Top bar (Tab-title variant):** "Chats" `Title20`; next to the title a small 20dp icon button for **Hidden Chats** (reference shows a small locker-like icon next to the title; map to existing Hidden Chats entry, PIN/lock flow preserved `[INFERRED]`); right icons (40dp): **Phone** (call history → `calls`), **Contacts** (→ S-PR5), **"+"** (→ S-CH2 popup).
**Rows:** 48dp circular avatar with, on the avatar's top-left, a pink dot (unread, muted) or pink count badge (unread count, 16dp, white `Meta11` numerals); title `Body16` single line; preview `Body14` secondary single line (shows "[n messages]" prefix style only if existing logic produces it); top-right time `Meta11` secondary; bottom-right muted-bell-slash icon when muted; 80dp pitch; hairline divider inset to text start (`YukiDivider`).
**Interactions:** row tap → conversation (`chat/{id}` or `group/{id}`); long-press → context menu (Pin, Mute, Mark read, Hide/Move to hidden `[VERIFY]`, Delete); swipe not required unless existing; Hidden Chats icon → existing hidden-chats gate; Phone → CallsScreen; Contacts → Contacts; "+" → popup. Search: reuse existing chat search (pull-down or search row `[VERIFY]`). Empty: `YukiEmptyState` with "Start a chat" button → S-CH4/S-PR7.
**Data:** `YukiRepository` conversations flow; unread counts real.

#### S-CH2 — "+" popup menu — reference screen 27
Anchored dropdown card (white, r=12dp, elevation 8dp, ≈ 220dp wide) under the "+" button: rows with 24dp line icon + `Body16`: **Add Contact** (`PersonAdd` → S-PR7), **Search Group** (`GroupSearch`-style → S-CH3), **New Group** (`ChatBubbleOutline`+ → S-CH4 then group creation), **New Community** (existing communities create flow `[VERIFY]`), **Scan** (`QrCodeScanner` → S-PR8). Dismiss on outside tap.

#### S-CH3 — Search group/community — reference screen 28
`Search` top bar: Shell pill field with hint "Search for group name or ID" (leading search icon) + "Cancel" text action. Keyboard auto-opens. Results rows (avatar, name, member count, "Join/Request" cyan outline small button) from existing group/community search `[VERIFY]`; empty prompt = blank white + hint; no results = `YukiEmptyState`; loading = shimmer.

#### S-CH4 — Select Friends (member picker) — reference screen 29
Pushed screen. Top bar: back, centered `Heading17` "Select Friends", right **Confirm** pill button (small, 36dp; disabled = Shell fill + secondary text; enabled = cyan fill + white; shows count "Confirm (3)" `[INFERRED]`). Under it Shell pill search field "Search Nickname". List grouped alphabetically: section letters `Meta11` secondary bold at 16dp; rows 60dp: 22dp circle checkbox (unchecked: 1.5dp `YukiDivider` ring; checked: cyan fill + white check), 40dp avatar, name `Body16`. Right-edge fast-scroll **index rail** (A…Z, #) `Meta11` secondary; dragging scrolls and shows a magnifier letter. Used for: New Group, Add members to group, Invite to Voice Room, Forward. Confirm → returns selected ids to caller; New Group continues to name/avatar step (existing flow). Data = existing contacts.

#### One-to-one chat, Group chat, Communities, bubbles, attachments, voice notes, reply, disappearing messages, hidden chats `[NO REF]`
Keep **all** existing logic. Restyle only:
- App bar: back chevron, avatar 36dp + name `Heading17` + subtitle `Meta11` (online/typing), right icons: Voice Call, Video Call (existing actions), "⋯".
- Canvas: `YukiWhite` (light) / `YukiDeepBlue` (dark), or the user's chat background from Appearance (S-ST4).
- Bubbles: outgoing = `YukiCyan` fill, white text; incoming = `YukiShell` fill (dark: `white@8%`), primary text; radius 18dp with 4dp tail corner; max width 78%; time `Meta11`; reply quote strip = 3dp cyan bar on `CyanTint12`; read ticks cyan.
- Input bar: Shell pill field (r=full) with leading attach (`Add`/`AttachFile`) and emoji, trailing cyan circular send (when text) / mic (voice note). Voice note recording UI: cyan waveform, red→pink cancel zone.
- Attachment sheet: `YukiBottomSheet` 4-col icon grid (Gallery, Camera, Document, Location if existing) with 56dp circular Shell icon backgrounds.
- Disappearing-message banner, reply preview, hidden-chat lock screens: Shell cards, cyan accents.
- Group info/community screens: header avatar 72dp, name `Title20`, member list rows like S-VR7.

### 9.3 CALLS

#### S-CL1 — Call history `[NO REF]` (reached from Chats top-bar Phone icon)
Pushed screen (`CallsScreen` preserved). Top bar pushed variant "Calls" + filter text tabs `All | Missed` (cyan underline). Rows: avatar 48dp, name `Body16` (missed = pink), direction icon (↗ outgoing, ↙ incoming, ↙ pink missed) + time `Support12`, trailing cyan outline **call-back** icon (voice) and video icon. Tap row → profile/chat; call-back icons → existing audio/video call flows. Empty state "No calls yet".
#### S-CL2 — Incoming / outgoing / active audio / video `[NO REF]`
Keep `CallOverlay` and the WebRTC call stack untouched. Restyle: full-screen `YukiDeepBlue` with large avatar (120dp) and soft cyan radial glow, name `Title20` white, status `Body14` white@60%; controls = 64dp circles (mute, speaker, video, flip, end). Accept = cyan circle; Decline/End = pink circle. Video: remote full-bleed, local 96×128dp r=16dp pip bottom-right. Honors insets, keeps screen on, handles PiP/overlay exactly as today.

### 9.4 HOME

#### S-HO1 — Home `[PARTIAL REF]`
Reference only shows a header crop: avatar at left with a pill, text/shortcut actions at right, and a row of three large rounded tiles. Apply:
- Top bar (tab-title variant): avatar 40dp (tap → Profile tab) + "YUKI"/greeting `Title20`; right icons: Search, Notifications (badge pink).
- **Stories row** (existing): 64dp avatar rings (unseen = cyan 2dp ring; seen = divider ring), "Your story" first with cyan "+" overlay; tap → full-screen story viewer; "+" → story composer.
- **Quick contacts** row: horizontally scrolling avatars + names (`Meta11`), tap → chat; trailing "More" → Contacts. (Replaces reference tile row; Ranking/Tasks tiles `[EXCLUDED]`, Friends tile → Contacts.)
- **Recent conversations** (top 3–5 chat rows → `chat/{id}`; "See all" → Chats tab).
- **Voice rooms now** horizontal cards (cover 112dp r=16dp, title, listener count) → join flow; "See all" → Voice Rooms.
- **Moments** preview (latest 2–3 posts, → Moments tab).
- **Quick Call access**: Phone button chip → `calls`.
All data from existing repositories; empty sections collapse (no fake placeholders).

### 9.5 MOMENTS

#### S-MO1 — Moments feed (tab) — reference screen 36
Top bar (tab-title variant): "Moments" `Title20`; right: bell icon with pink count badge (→ moments notifications: likes/comments `[VERIFY]`) and camera icon (→ composer, S-MO2). Feed on Shell/white: each post card full width on white with 8dp Shell gap: 44dp avatar, name `Body16` (SemiBold), time `Support12` secondary (+ lock icon and privacy label e.g. "Only Me" when not public), "⋯" menu (Delete/Save/Report/Hide), text `Body14`, media (single full-width ≤ 4:3 / grid up to 9, tap → full-screen viewer with pinch), optional **shared-card** (rounded Shell card with cover, title, member count) for shared rooms/groups `[VERIFY]`, action row: outline heart (cyan→pink when liked) + count, comment bubble + count, share arrow. Comments → bottom sheet with input. Viewers list on own posts (tap view-count → sheet) `[VERIFY]`. Broadcast/highlight strips `[EXCLUDED]`.
States: shimmer, empty ("No moments yet" + "Post a moment" button), error w/ Retry.
#### S-MO2/3/4 Composer, Camera, Saved Moments `[NO REF]`
Composer: pushed screen, text area, media grid with "+" tile, privacy selector row (Public / Contacts / Only me — existing options), Post cyan pill (disabled until content). Camera: full-bleed dark, shutter 72dp white ring, flip, flash, gallery. Saved Moments: grid/list of saved posts (existing).

### 9.6 PROFILE

#### S-PR1 — My Profile (tab) — reference screens 37–38
Header (white, optional soft cyan-tint gradient fading to white, **no photo blur dependency**): 88dp rounded-square avatar (r=20dp), display name `Title20`, secondary line "ID: {id}" + copy; right chevron/button → Edit Profile. Reference level/XP bar, VIP Center, Shop, PLAY Show, My Home quick row are `[EXCLUDED]` (gamification/purchases). Replace the quick row with 4 real 56dp circular Shell shortcuts: **Edit Profile**, **My QR**, **Contacts**, **Visitors**.
Menu (white rows 56dp, line icon 24dp primary-text, label `Body16`, chevron; groups separated by 8dp Shell gaps): Moments (my moments + Saved Moments) → `moments` mine; Visitors → S-PR9; Invite Friends → share sheet with app link + QR (no rewards); Privacy & Security → S-ST6; Hidden Chats; App Lock; Appearance (Dark Mode) → S-ST4; Language (if exists) → S-ST7; Help Center → S-ST5; Settings (with orange "Low account security" hint **only if the app computes a real security status** `[VERIFY]`) → S-ST1. Reference Stats, Badge, Contributions, Parental control, Safety Center (as separate entry) are `[EXCLUDED]` (Safety content lives inside Privacy hub).
#### S-PR2 — Other profile `[NO REF]`
Header like S-PR1 without edit; actions row: **Message** (cyan filled), **Voice Call**, **Video Call** (existing), **Add Contact/Contact** state; sections: About, Moments grid, mutual groups; "⋯": Block/Report/Share. If user is currently in a public voice room: cyan-tint pill "In Voice Room ›" → join flow (reference "Nearby" pill pattern, only if presence data exists `[VERIFY]`).
#### S-PR3 Edit Profile `[NO REF]`: pushed form; avatar tap → picker/crop; fields in Shell rows; Save in app bar (cyan when dirty); loading/err states.
#### S-PR4 Member Preview `[NO REF]`: bottom sheet profile preview used from rooms/groups (avatar 72dp, name, ID, Message/Call/Add buttons, "View full profile").
#### S-PR5 — Contacts — reference screen 30
Pushed. Top: back, centered tab pair `Friends | Group Chat` (`Heading17`, cyan underline), right "Edit" text action (enter delete/select mode). Shell search "Search Nickname or ID". First row **Requests / New Contacts** (40dp circular `CyanTint12` icon `PersonAdd`, label `Body16`, chevron, pink count badge if pending) → S-PR6. Alphabetical contact list (rows 56dp, 40dp avatar, name `Body16`; special-colored names in the reference are `[EXCLUDED]`). Tap → profile/chat per existing behavior. Group Chat tab lists groups/communities.
#### S-PR6 — New contacts/requests — reference screen 31
Rows: 48dp avatar, name `Body16`, subtitle `Body14` secondary (the request message / "Wants to connect"), trailing: **Accept/Add** (cyan filled pill 32dp, white `Body14`) or "Added" `Body14` secondary. Header text action "Add" `[INFERRED]` → S-PR7. Maps to the existing contact request/add functionality `[VERIFY]`; if YUKI has no request model, this screen shows contacts added recently with their state.
#### S-PR7 — Add Contact — reference screen 32
Pushed. Shell pill search "Search User ID" (full-width −32dp, 48dp) → on submit looks up user and shows result card (avatar, name, ID, **Add** button / Message). Below: centered "ID: {myId}" + copy icon `Support12`. Row of three 66dp circular Shell buttons with 28dp line icons and `Body14` labels: **My QR Code** (→ QR Profile), **Scan to add** (→ S-PR8), **Invite Friends** (→ system share sheet with invite link).
#### S-PR8 — QR Scanner — reference screen 33
Full-bleed dark camera; top bar overlay: back (white), centered "Scan" `Heading17` white, right "Album" text (pick image → decode QR); central 280dp square viewfinder with four cyan L-shaped corner brackets (4dp stroke, 24dp arms) and a 2dp cyan scan line sweeping top↔bottom (2s, `LinearEasing`, infinite); below: "My QR Code" cyan `Body16` link → QR Profile. Result: valid YUKI profile/group/room QR → open the matching preview/profile with Add action; invalid → snackbar "Not a YUKI code". Camera permission flow per section 8. Uses existing scanner implementation `[VERIFY]` (restyle only).
#### S-PR9 — Visitors — reference screen 40
Pushed. Header hero card (white→`CyanTint8` gradient, 160dp, subtle star/cloud shapes optional) with title "Hi, {name}"; up to three overlapping 56dp visitor avatars; summary sentence with numbers highlighted in cyan `Heading17`: "You have **{N}** visitors — **{M}** visited recently." (gender statistic `[EXCLUDED]` unless real). **No purchase button.** Below: real visitor list rows (avatar, name, "visited {time ago}") from existing Visitors data; empty state "No visitors yet".
#### S-PR10 — QR Profile `[NO REF]`: white card centered on cyan-tint background, QR (primary text on white), avatar overlay, name, "Scan to add me", actions Share / Save image / Scan.
#### S-PR11 New Group / New Community `[NO REF]`: S-CH4 → details step (avatar picker 88dp, name field, description, Create cyan button).

### 9.7 SETTINGS — reference screens 42–48

#### S-ST1 — Settings — reference screens 42/53
Pushed, Shell background, centered `Heading17` "Settings". Groups (white blocks, 56dp rows, label `Body16`, right value `Body14` secondary/orange, chevron):
1. **Account** (value: security hint in orange if real) → S-ST2.
2. **Notifications** → S-ST3; **Privacy & Security** → S-ST6/privacy hub; **Appearance** (reference "General") → S-ST4.
3. **Storage / Clear cache** → S-ST8 (reference "Clear Cache": confirm dialog → clear Coil/disk caches via existing logic, snackbar with freed size).
4. **Help Center** → S-ST5; **Legal Documents** → legal list; **About YUKI** (value = `BuildConfig.VERSION_NAME`) → about screen.
5. Full-width centered rows: **Log Out** (pink text) → confirm dialog → Firebase sign-out + Google sign-out + existing session cleanup → Login. Reference "Switch Account", "Quick Repair", "Test Network", "Upload log" are `[EXCLUDED]` unless equivalents exist `[VERIFY]` (then keep as rows).
#### S-ST2 — Account — reference screen 43
Top banner (`CyanTint8` fill, cyan `Body14` text): "Link more than one sign-in method to keep your account safe." Rows: Phone/Email (masked value) if applicable `[VERIFY]`; section "Linked accounts": **Google** (Linked/Unlinked orange; link via existing Google Sign-In/`linkWithCredential`); Facebook/Twitter `[EXCLUDED]` unless existing; Passkey and gold reward `[EXCLUDED]`; **Delete Account** (pink) → warning dialog → existing deletion flow `[VERIFY]` (hide if no flow exists).
#### S-ST3 — Notifications — reference screen 44
Shell screen, three separate white rows with `YukiSwitch`: **Notify me when I receive a message**, **Sound**, **Vibration**. Persist to existing preferences/DataStore and drive notification channel behavior (channels updated accordingly; deep-link to system settings when OS-level permission is off with an inline `CyanTint12` banner).
#### S-ST4 — Appearance (General) — reference screen 45
Rows: **Dark Mode** (System / Light / Dark chooser, existing), **Chat Background** (→ wallpaper picker: grid of solid/gradient presets in palette + "From gallery", existing logic `[VERIFY]`), Preference row only if real settings exist.
#### S-ST5 — Help Center — reference screen 47
Top bar back + centered `Heading17` "Help Center"; Shell pill search "Search your problems" (filters FAQ locally). FAQ list: 32dp cyan circular "?" icon, question `Body16` (up to 2 lines), chevron → answer detail. Bottom pinned 2×3 category grid (cells with 32dp colored circle icon + `Body14` label; colors from cyan/pink/orange tints only; selected cell = Shell fill): Account & Login, Using YUKI, Voice Rooms, Chats & Calls, Privacy & Safety, Other. Pinned "Feedback" cyan `Body16` text button → email/feedback intent or in-app form `[VERIFY]`. **Author real, accurate FAQ content in string resources; keep it short; flag for owner review.**
#### S-ST6 — Privacy & Security hub — reference screen 48 (visual only)
Top: stack of 16dp-radius banner cards (≈ 112dp tall, gradients between cyan/pink/orange tints, white bold `Body16` headline + `Body14` subline, simple vector icon on the right) as **entry cards to real content**: "Stay cautious when meeting people online", "Spot scams", "Respect others' privacy" (static tips). Below: existing Privacy Hub rows: Who can see my profile/last seen, Visitors visibility, Blocked users, Hidden Chats, App Lock, Security (login methods), Screen-capture protection if existing. The reference "Youth Mode / Parental control" card is `[EXCLUDED]`.
#### S-ST7 — Language — reference screen 46
Only if app localization exists: white rows (English, हिंदी) with cyan check at right; selecting applies `AppCompatDelegate.setApplicationLocales`/existing mechanism and recreates. Otherwise omit the row and screen.
#### App Lock, Hidden Chats, Storage, Legal `[NO REF]`: restyle with Settings row/dialog components; PIN pad = 72dp circular Shell keys, dots in cyan, existing biometric flow untouched.

### 9.8 AUTHENTICATION `[NO REF]`
Splash: `YukiWhite`/`YukiDeepBlue` per theme, centered YUKI wordmark/logo (use the existing asset) with cyan accent, 600ms fade. Login: white canvas, logo, headline `Title20`, **"Continue with Google"** primary pill (existing Google Sign-In), terms/privacy links `Support12` secondary with cyan link color. Loading: button spinner + disabled; error: inline pink `Support12` + snackbar. New-user onboarding (profile name/avatar) follows Edit Profile styling.

---

## 10. USER FLOWS (must all work end-to-end)
1. Launch → Splash → (signed in? Home : Login → Google → Home).
2. Home → story ring → full-screen viewer → exit.
3. Voice Rooms → "+" → Create (title, mode, tag, optional password) → Confirm → room → mic permission → take seat → speak → minimize (mini player) → browse → tap mini player → return → power → Exit dialog → leave.
4. Voice Rooms → room row (locked) → password dialog → join.
5. Voice Rooms → search → Room ID → join.
6. Room → name pill → info sheet → gear → Settings → change title/announcement/tag/background/toggles/password → back → changes visible live.
7. Room → "⋯" → Invite Friends → select friends → Confirm → invites sent.
8. Chats → "+" → New Group → select friends → Confirm → name → Create → group chat.
9. Chats → Phone icon → Calls → call-back (voice/video) → CallOverlay.
10. Chats → Contacts → New contacts → Accept/Add; Contacts → Add Contact → ID search → Add; Scan → QR → profile.
11. Moments → camera icon → composer → post → appears at top; like/comment/share.
12. Profile → Edit Profile → save; Visitors; Settings → Notifications toggles persist; Appearance → Dark Mode; Log Out → Login.

---

## 11. VOICE ROOM REDESIGN — SUMMARY CHECKLIST
Discovery (light) + immersive room (charcoal/deep blue) + sheets (light info/members, dark top sheet, dark emoji panel) + settings (light grouped) + dialogs + mini player. Cyan seat rings, orange system/owner accents, pink badges. All gift/game/PK/music/coin/ranking/partner-seat/red-packet elements removed. Preserve: `VoiceRoomSessionManager`, `VoiceRoomAudioEngine` (mic/speaker), `VoiceRoomForegroundService` (notification, lifecycle), room chat, members, admin actions, password, report, mini player.

## 12. CHAT AND CALLS REDESIGN — SUMMARY CHECKLIST
List rows per S-CH1; top-bar icon order Phone, Contacts, "+"; popup menu per S-CH2; pickers per S-CH4; bubbles cyan/Shell; calls on `YukiDeepBlue`; all existing features (groups, communities, disappearing messages, hidden chats, replies, voice notes, attachments, WebRTC calls, `CallOverlay`) intact.

## 13. HOME / MOMENTS / PROFILE / SETTINGS — SUMMARY CHECKLIST
Home = stories + quick contacts + recents + live rooms + moments preview + quick call. Moments = feed with bell/camera, composer/camera/saved. Profile = header + 4 shortcuts + menu. Settings = grouped rows, real toggles, Log Out, no maintenance/diagnostic rows unless they exist.

---

## 14. DIALOGS, BOTTOM SHEETS, MENUS (catalog)
Dialogs: search room/user, exit room, password entry, password remove confirm, report, mic/camera/notification permission rationales, delete/hide chat, clear cache, delete account, log out, discard changes (on Title/Announcement/Tag/Background back with edits).
Bottom sheets: room info, members, member actions, seat actions, attachment, emoji (dark), comment sheet, message actions, member preview, share.
Menus/dropdowns: Chats "+" popup, message long-press menu, Moments "⋯", room "⋯" top sheet, chat list long-press.

## 15. LOADING / EMPTY / ERROR STATES (minimum copy)
- Voice Rooms: "No rooms right now — start one!" / "Couldn't load rooms" + Retry.
- Chats: "No chats yet. Say hi to someone." / retry.
- Moments: "No moments yet." / retry.
- Visitors: "No visitors yet."
- Members search: "No results".
- Calls: "No calls yet."
- Help: "No matching questions."
- Offline banner: "You're offline. Some features may not work."
- Permission-denied: explain + "Open Settings".
Skeletons: 6 shimmer rows matching the real row geometry.

## 16. ANIMATION REQUIREMENTS
Tab underline slide 200ms; bottom-nav icon scale 0.9→1 on select; shimmer 1.2s loop; seat speaking pulse; scanner line 2s sweep; sheet spring (`dampingRatio 0.8`); dialog scale+fade 180ms; mini-player slide-in/out 220ms; switch thumb 120ms; like-heart pop 1→1.3→1 (200ms); list item placement `animateItem`; password box shake (3 cycles, 250ms) on error; respect "Remove animations" (reduce to fades). Navigation transitions per section 5. No jank on mid-range devices; no animations that block WebRTC/audio threads.

## 17. RESPONSIVE BEHAVIOR
See section 6. Additionally: horizontal rows must scroll, not wrap, on narrow screens; tag pills wrap to a second line; seat circles scale to `min(54dp, (width−32dp−3*gap)/4)`; dialogs cap at 360dp wide; sheets cap at 600dp wide centered on large screens; two-line titles ellipsize; RTL-safe paddings (`start/end`).

---

## 18. EXISTING FUNCTIONALITY PRESERVATION (must remain working)
Authentication (Firebase + Google Sign-In), Home, Chats, Group Chats, Communities, Stories, Calls (audio/video, `CallsScreen`, `CallOverlay`), Moments (+ saved, viewers), Profiles (mine/other/edit), Contacts, Visitors, QR Profile, QR Scanner, Privacy & Security, Hidden Chats, App Lock, Dark Mode, Voice Room Discovery, Create Room, Active Rooms, Room Settings, Room Members, Room Chat, Mini Player, foreground service, notifications.
Procedure: before editing any screen, read its current composable + ViewModel + repository calls; keep the ViewModel/repository API unchanged; change only UI (theme, layout, components) unless a missing wiring is explicitly listed here.

## 19. BACKEND PROTECTION REQUIREMENTS
- Do **not** modify Firestore security rules, collection names, existing field names/types, auth flows, WebRTC signaling, ICE/STUN/TURN config, `VoiceRoomAudioEngine` internals, or `VoiceRoomForegroundService` lifecycle.
- Allowed schema change: **additive, optional** fields with safe defaults (e.g. room `background` = "brief"). Old clients/documents must keep working. List every new field in the final report.
- No mock/fake data in production code paths; previews/tests may use fakes in `debug`/`test` source sets only.
- No new network calls, SDKs, or permissions without necessity; if a permission is needed, justify it in the report.
- No new "currency", balance, or purchase code anywhere.
- Never log tokens, passwords, or room passwords.

## 20. EXCLUDED FEATURES (do not build, do not leave placeholders)
Gold/coin wallet and balances, coin purchases, VIP subscriptions/VIP center/VIP ranking, gift currency ledger and gift button/panel, Shop/Play Show, levels/XP, BFF slots, guard ranking and all Ranking screens (Popularity/VIP/Couple/Room/BFF/Family), Family/Church discover tiles, parental/youth mode, music queue/player ("No Songs" pill, "songs ordered" sheet), red packets (incl. "Ban Red Packet" toggle), Draw, Bingo, Lucky Number, Big Winner, Lottery, Scoreboard, PK modes, Business Life, Inventory, treasure chests, Events/Gift Pack/limited-time promo widgets, invite-for-reward campaigns, Visitor Notebook purchase, passkey gold reward, Partner Seat (unless an equivalent already exists), Nearby (unless it already exists), promotional banners, avatar frames/medal badges.

---

## 21. FILE-BY-FILE IMPLEMENTATION GUIDANCE
First run discovery (do not assume names): `rg -n "MaterialTheme|colorScheme|Color\(0x" app/src`, `rg -n "NavHost|composable\(" app/src`, locate `VoiceRoom*`, `YukiRepository`, `CallsScreen`, `CallOverlay`, `*Mini*Player*`, theme files, `AndroidManifest.xml`, `MainActivity`. Then, adapting to actual package paths:

1. **Theme** (`ui/theme/`): `Color.kt` (tokens §3), `Type.kt` (6 styles, `FontFamily.Default`), `Shape.kt`, `Dimens.kt`/`Spacing.kt`, `Theme.kt` (light/dark schemes + `YukiTheme` + CompositionLocals for tokens). Remove Forest Green everywhere (also `res/values/colors.xml`, `themes.xml`, splash theme, notification accent, launcher adaptive background if green).
2. **Components** (`ui/components/`): files for each component in §4.
3. **System UI**: `MainActivity` (`enableEdgeToEdge`, cutout mode), per-screen insets helpers, `SystemBarsEffect` for dark screens.
4. **Navigation** (`navigation/`): 5-tab scaffold, route additions §5, mini-player host above bottom bar, bottom-bar visibility rules.
5. **Voice Rooms** (`ui/voiceroom/`): Discovery, Search dialog, Create, Password, Room screen, seat/chat components, info/members/top sheets, settings + 4 sub-screens, mini player, dialogs. Touch repositories only for the optional additive `background` field and any missing thin wrapper functions for existing Firestore operations.
6. **Chats** (`ui/chats/`): list, popup menu, group search, member picker, conversation restyle, hidden chats.
7. **Calls** (`ui/calls/`): CallsScreen restyle, CallOverlay visual restyle only.
8. **Home**, **Moments**, **Profile**, **Contacts/QR**, **Settings** packages per §9.
9. **Resources**: string resources for all new copy (English; keep existing translations working), vector drawables for new art, remove unused green assets.
10. **Tests**: update screenshot/UI tests broken by restyle; add unit tests for new pure logic (e.g. password box state, member selection, search filter) and Compose UI tests for bottom nav (5 tabs), Create Room validation, Settings toggles.

## 22. BUILD INSTRUCTIONS
1. Ensure the project opens; sync Gradle. Do not upgrade AGP/Kotlin/Compose BOM unless required to compile; if required, document why.
2. `./gradlew clean assembleDebug` — must succeed. Fix all compilation errors and new lint errors; also run `./gradlew lintDebug`.
3. `./gradlew testDebugUnitTest`; `./gradlew connectedDebugAndroidTest` when an emulator/device is available (otherwise state it was not run).
4. If `ktlint`/`detekt`/`spotless` are configured, run and fix.
5. Verify `assembleRelease` configuration still resolves (R8 keep rules for any new reflective code none expected).

## 23. TESTING INSTRUCTIONS (manual matrix — report results honestly)
- Devices/sizes: small (360×640 dp), normal (411×891 dp), tall/cutout, tablet/foldable (≥600dp), font scale 1.0/1.3, light/dark, gesture + 3-button nav, keyboard open on every input screen.
- Auth: Google sign-in/out; session persistence.
- Voice Rooms (two accounts/devices): create, password join (right/wrong), seat take/leave, mic/speaker toggles, speaking indicator, text chat on/off live toggle, image toggle, members sheet, kick/mute (if existing), settings changes propagating, minimize → mini player → return, exit dialog, foreground service notification persists in background, rotate/kill/restore.
- Calls: audio and video incoming/outgoing/active, call history, missed calls.
- Chats: 1:1, group, communities, attachments, voice notes, reply, disappearing, hidden chats, unread badges.
- Moments, stories, profile edit, QR show/scan, contacts add, visitors.
- Settings: notification toggles persist; dark mode; clear cache; log out/in.
- Visual QA: compare each screen against §9 specs for margins/radii/typography; confirm zero green, zero hard-coded colors (`rg` check), no clipped text, no content under system bars, no dead buttons (tap every control).
- Regression: existing tests pass or failures documented with cause.

## 24. FINAL ACCEPTANCE CRITERIA
1. Palette is exclusively the approved YUKI tokens (+ allowed alpha derivations); no Forest Green remains.
2. Exactly five bottom tabs: Home, Voice Rooms, Chats, Moments, Profile; Calls via Chats top-bar Phone icon.
3. Every in-scope screen in §9 redesigned, including secondary screens, dialogs, sheets, menus, and empty/loading/error/permission states.
4. Layouts follow the specs in §9 with the stated dimensions; typography only from the 6-style scale using `FontFamily.Default`.
5. Edge-to-edge correct on all screens; immersive only where specified; insets, cutouts, IME, gesture nav verified.
6. Every visible control is functional and mapped to existing functionality; none decorative.
7. Excluded features (§20) are absent; no fake balances/statistics/users.
8. Existing authentication, chats, calls (WebRTC), Voice Rooms (audio engine, service, mini player), Moments, profiles, Dark Mode, App Lock, Hidden Chats still work.
9. No third-party branding or copied assets.
10. `assembleDebug` succeeds; `testDebugUnitTest` passes (or failures documented); lint has no new errors.

## 25. REPORTING REQUIREMENTS (final message from the builder)
Provide: (a) what is complete, screen by screen; (b) what is partial or not done and why; (c) every file added/changed/removed (grouped); (d) every additive schema field or permission added; (e) every `[VERIFY]`/`[INFERRED]` decision and what was found in code; (f) commands run with real outcomes (build/test/lint); (g) known visual deviations from the spec; (h) anything excluded that the owner might want to revisit. **Do not claim completion unless the build succeeded and verification above was actually performed.**

## 26. FINAL EXECUTION CHECKLIST FOR THE BUILDER
- [ ] Inspected the project; modified in place.
- [ ] Theme/tokens centralized; green removed.
- [ ] Components built and reused.
- [ ] Navigation: 5 tabs + mini player + Calls icon.
- [ ] Voice Rooms fully reskinned and wired.
- [ ] Chats/Calls/Home/Moments/Profile/Settings/Auth reskinned.
- [ ] Edge-to-edge + IME + cutouts handled.
- [ ] Excluded features absent.
- [ ] Backend untouched except documented additive fields.
- [ ] Built, tested, fixed, reported honestly.

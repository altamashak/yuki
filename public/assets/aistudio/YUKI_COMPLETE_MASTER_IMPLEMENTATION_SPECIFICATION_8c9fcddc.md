# YUKI — MASTER IMPLEMENTATION & UI REPLICATION SPECIFICATION

Document type: implementation specification for an AI coding agent (Claude Code or equivalent)
Basis: 62 unique reference images collected across 7 batches in this conversation (+ the earlier 53-image Voice Room set, already specified in `YUKI_COMPLETE_AI_APP_BUILDER_MASTER_PROMPT.md`).

---

## 0. READ THIS FIRST — WHAT THIS DOCUMENT IS AND IS NOT

**Honesty notes (do not skip):**

1. **The repository was NOT inspected.** The author of this document worked in a chat session with no access to the YUKI source. Section 2 is therefore a *mandatory discovery protocol* for you, the builder. It contains **no findings**. Anything marked `[VERIFY]` must be confirmed in code before you act on it.
2. **All measurements and colors are estimates** read from screenshots (720px-wide captures ≈ 411dp → ~1.75 px/dp; 612px-wide captures ≈ 1.49 px/dp). Use them as targets, not facts. Where the owner supplies source design files, those override this document.
3. **Fonts are unknown.** The YUKI-styled screens use a rounded geometric sans-serif; its family cannot be identified from screenshots. A close, freely licensed candidate is *Nunito* (suggestion only, not a finding).
4. **Four decisions were left unanswered by the owner** (palette, excluded features, tab set, logo ownership/voice-room look). This document applies the stated defaults in §1.3 and marks each `DECISION-PENDING`. Change the defaults only if the owner says so.
5. **"Veeplay Inspire" was not researched** — no reliable information about it was retrieved. Treat it as an unspecified inspiration source; do not assume its behavior.
6. **Pricing/free-tier figures** in §11 come from public pages and third-party comparisons dated 2026. They change often. Re-verify on the vendor's page before committing.
7. The references contain screenshots of **another company's product** (names, avatars, badges, mascots, game art, sticker art, a logo-style cat icon). You may reproduce **layout, hierarchy, spacing and interaction patterns** but must **not copy** third-party branding, artwork, or any real users' names/photos. The word "WePlay" must not appear anywhere in YUKI.

---

## 1. SCOPE AND DECISIONS

### 1.1 Mission
Modify the **existing** YUKI Android app **in place** so that it: (a) matches the supplied YUKI-styled references (violet, rounded, friendly), (b) has real working chat, stories/feed and voice rooms on the existing Firebase project, (c) has no fake data or dead buttons, (d) feels premium (finger-following gestures, 60 fps), (e) is secure and honest about what is done.

### 1.2 Reference groups
| Group | What it is | How to use it |
|---|---|---|
| **A — YUKI-styled designs (8 screens)** | Sign In, Complete Your Profile, app icon, Chats list with stories, Home feed, Chat conversation with attachment tray, Video call, Audio call | **Primary visual source of truth** (§3.1, §5) |
| **B — Third-party app screenshots (54 images)** | A voice-room social app's chat, voice rooms (seats, invitations, moderation, settings, block list, operation record), profile, rankings, games, music, rewards | **Behavior/structure reference only**, not visual (§3.2, §8) |
| **C — Earlier 53-image Voice Room set** | Specified in `YUKI_COMPLETE_AI_APP_BUILDER_MASTER_PROMPT.md` (cyan palette) | Reuse its *structure/interaction* sections; **its cyan color system is superseded** by this document unless the owner reverses decision D1 |

### 1.3 Decisions (defaults applied; owner may override)
| ID | Question | Default applied here | Status |
|---|---|---|---|
| D1 | Palette: violet (these references) or cyan #00CBF8 (earlier doc) | **Violet.** The "selected Home Screen reference" (ref A5) and logo are violet; the Phase-3 rule says preserve that palette. | DECISION-PENDING |
| D2 | Coins, gifts, games, red packets, VIP, PK, Guard, BFF, rankings, music queue, tasks/rewards, membership fees | **Excluded** (no backend exists for them; fake balances forbidden) | DECISION-PENDING |
| D3 | Bottom tabs | **Home · Voice Rooms · Chats · Moments · Profile** (5). Reconcile with the *existing* tabs in code — "maintain all existing bottom navigation tabs" wins if the app already has a different set; report the conflict. | DECISION-PENDING |
| D4 | Logo | **Do not change the logo.** Inspect existing assets first. The cat icon in refs A1–A3 may be a stock/portfolio icon: **owner must confirm they own/license it** before shipping it as the launcher icon. | DECISION-PENDING |
| D5 | Voice-room look | **YUKI-styled dark room** reproducing the *layout* of the references (host + 8 seats, announcement, system messages, bottom bar) with original art — no neon "club" sign, no copied backgrounds | DECISION-PENDING |
| D6 | Which governing prompt | The newest prompt's flow (repo inspection → images → `DONE`) governs process; the first prompt's 19-part deliverable list governs content (this document follows it) | resolved here |

---

## 2. REPOSITORY INSPECTION PROTOCOL (BUILDER MUST EXECUTE FIRST)

Do not modify anything until this report exists as `yuki_reference_analysis/repository_inspection.md`.

Read actual source (not filenames) and record:

1. **Stack:** language, Kotlin/Compose versions, Compose BOM, AGP, minSdk/targetSdk, Gradle modules, DI (Hilt/Koin/manual), architecture (MVVM/MVI), navigation lib (Navigation-Compose/other).
2. **Entry/theme:** `MainActivity`, `Application`, theme files (colors, type, shapes), fonts, icon set, logo/launcher assets (`mipmap`, `drawable`, adaptive icon).
3. **Screens inventory:** every composable screen + route. Map to §5 screens (exists / partial / missing / broken).
4. **Navigation:** bottom tabs, back-stack handling, deep links, transitions.
5. **Firebase:** `google-services.json` presence (do not print secrets), enabled products in code (Auth providers, Firestore, Storage, FCM, Functions, RTDB, App Check), collections actually written/read, **Firestore rules and Storage rules files** (read them), indexes, any Cloud Functions folder.
6. **Realtime/voice:** existing WebRTC code (`VoiceRoomSessionManager`, `VoiceRoomAudioEngine`, `VoiceRoomForegroundService`, repositories). Determine **topology**: mesh peer-to-peer, SFU, or simulated. Determine signaling mechanism. State whether real audio flows between two devices.
7. **Chat:** message model, send path, listeners, media upload, read/delivery fields, typing/presence, pagination.
8. **Stories/feed/profile:** models, upload, expiry handling.
9. **Fake data scan** (see §17) — produce a list with file:line.
10. **Dependencies and build:** outdated/vulnerable libs, build variants, ProGuard/R8 rules, existing tests.
11. **Working / broken / missing matrix** per feature.
12. **Permissions and manifest:** declared permissions, foreground service types, notification channels.

Output also: `image_inventory.md`, `screen_mapping.md`, `design_tokens.md`, `interaction_observations.md` (see §20).

---

## 3. COMPLETE IMAGE ANALYSIS

### 3.1 Group A — YUKI-styled designs (primary visual reference)

All Group A screens share: near-white background with extremely faint cool/lavender gradient, deep navy text, violet primary, rounded pill shapes, soft lavender-tinted fills, 1px lavender borders, friendly rounded sans-serif.

#### A1 — Sign In / Entrance
- Layout (top→bottom): top-right text button **"Help"** (navy, ~16sp); vertical-center logo tile (~84dp rounded-square, ~22dp radius), wordmark **"Yuki"** (bold ~30sp navy), tagline **"Connect • Chat • Have Fun"** (~16sp, muted indigo `#5A5A8C`-ish); lower third: full-width pill button (≈ 316dp wide, ~52dp tall, white fill, 1dp lavender-gray border, soft shadow) containing Google "G" logo, 1dp vertical divider, label **"Sign in with Google"** (semi-bold navy ~17sp); footer legal line (~12sp, muted) with **"Terms of Service"** and **"Privacy Policy"** as violet underlined links.
- Background: white with subtle noise/gradient (estimate).
- Interactions: Google button → existing Google Sign-In → if user doc missing/incomplete → A2, else Home. Help → help/support screen or mailto. Links → in-app web view/legal screens.
- States to build: loading (button spinner, disabled), error (inline message + retry), offline.

#### A2 — Complete Your Profile (onboarding)
- Back chevron (navy) top-left. Centered logo (~72dp), "Yuki" wordmark, title **"Complete Your Profile"** (bold ~24sp navy), subtitle **"Just a few details to get started!"** (~16sp muted violet-gray).
- Decorative lavender paw-print shapes (left mid-screen and top-right) at ~15–25% opacity — decorative only.
- Avatar: ~136dp circle with 3dp violet ring and white gap; small ~36dp white circular camera badge (navy icon, violet ring) overlapping bottom-right. Beneath: pill button **"Change Photo"** (lavender fill `#F1ECFF`-ish, violet bold label, image icon, ~44dp tall, ~140dp wide).
- **Your Name** field: outlined, ~52dp tall, ~16dp radius, floating label "Your Name" on the border, leading person icon (muted violet), text navy.
- **Gender** label with icon; three selectable cards (each ~120×92dp, ~16dp radius): illustrated avatar (Male/Female/Other), label below. Selected state: violet 2dp border, pale lavender fill, violet filled check circle top-right; unselected: 1dp light border, empty radio circle.
- **Age** label with calendar icon; dropdown field (~52dp, chevron) showing **"18+"**; helper row with info icon: **"You must be 18 or older to use Yuki"**.
- Primary CTA: full-width pill (~54dp), solid violet `#7B4FE8`-ish, white bold **"Continue →"**.
- Build requirements: photo from camera/gallery (Photo Picker; camera permission only when "camera" chosen) → upload to Storage; validate name (non-empty, length, policy); age is **self-declared** (do not describe as verification); persist to `users/{uid}`; Continue disabled until required fields valid; loading/error states.

#### A3 — App icon / logo (standalone)
- Rounded-square tile (~22% radius), purple gradient background (`#C77DFF`→`#9B6BFF`, estimates), glossy yellow cat (`#FFC93C`-ish) with large eyes, heart nose, pink paw. Soft yellow glow shadow.
- **Do not replace or "improve" automatically.** Ownership/licensing must be confirmed (D4). If an improvement is wanted, owner supplies a separate logo design brief; none is generated here.

#### A4 — Chats list (with Stories)
- Header: **"Chats"** (bold ~28sp navy) + small brush/compose glyph beside it; right: circular outlined buttons (~44dp, 1dp lavender border): **Search** (magnifier) and **⋯** (three dots menu). (This realizes the "replace Plus with three dots; add Search; add Brush/Compose beside Chats" requirement.)
- **Stories row** directly under the header: horizontal scroll; 64dp avatars with 2.5dp gradient ring (cyan→violet, estimate) for unseen, **"Your Story"** first with a small white "+" badge bottom-right; name labels ~13sp below.
- **Conversation rows** (~84dp pitch): 56dp circular avatar (group chats use 2×2 collage), unread badge **coral-red circle with white count** at avatar top-right (counts like 54, 48, 1) — large counts shown as-is up to a cap (`99+`); name ~17sp (navy, medium; supports unusual Unicode names), last-message preview ~15sp muted indigo, single-line ellipsis; timestamp right-aligned ~14sp muted (`HH:mm` today, "yesterday" prefixed time); muted-bell icon bottom-right when muted; "Official" outlined violet pill beside verified/official accounts only if YUKI has such accounts `[VERIFY]` (else omit).
- Bottom nav: 5 items, selected = filled violet icon + bold navy label; unselected = outlined gray-violet icon + muted label; red numeric/dot badges on Chats and others where unread.
- Build: all data from Firestore listeners; no static counts; swipe actions (§16); unread = server-derived.

#### A5 — Home feed (the palette-defining screen)
- Top row: user avatar (~48dp circle), a gold coin pill (**excluded**), top-right shortcuts "Mystery Society" and "Events" (**excluded**). A second row of three ringed tiles "Ranking / Tasks / Friends" — **only "Friends" (→ Contacts/friends list) is kept**; the other two are excluded (D2).
- **Feed post card:** white card, ~20dp radius, 1dp faint border + soft shadow, 12dp inner padding. Header: 40dp avatar, username (semi-bold ~17sp) + violet **verified** check badge (only if YUKI has verification), pale-cyan **"Follow"** pill (hidden if already following/own post), kebab menu (⋮). Media: full-width rounded (~16dp) image, aspect ≈ 3:4, with top-right page indicator pill **"1/16"** (dark translucent). Overlay action row at bottom of image: ♥ like count (e.g., "12.5K"), 💬 comment count, ⟲ repost count, share/send icon, bookmark (right-aligned). Under media: stacked 3 small liker avatars + "12.5K Liked", caption (semi-bold ~18sp, emoji allowed), relative time "2h ago" (muted).
- Counters format: `1.2K/12.5K/1.2M` abbreviations; counts must come from real aggregates (no fake numbers).
- Pagination: infinite scroll with cursor-based queries; image placeholder skeleton; pull-to-refresh.

#### A6 — Chat conversation (with attachment tray)
- App bar: back chevron; 48dp avatar; name (**semi-bold ~18sp**) with decorative symbols as typed; presence line: green dot + **"Online"** (or "Last seen …" when offline); right actions: **voice call**, **video call**, **⋮ menu** (navy line icons ~28dp).
- Chat canvas: very pale lavender/white. **Date chip** center ("Today, 9:24 PM") — lavender pill. **System chip** ("You are now friends. Say hello!" with people icon + 💙) — wider lavender pill.
- **Outgoing bubble:** right-aligned, pale blue/lavender fill (`#E6F0FF`-ish), ~22dp radius, navy text ~18sp, timestamp ~13sp muted + **double-check** icon (blue when read; gray when delivered; single check when sent), with a 40dp sender avatar to the right (group-style avatars shown; in 1:1 you may hide your own avatar `[owner choice]`).
- **Incoming bubble:** left-aligned, very light gray-lavender fill, same radius, 40dp avatar left.
- **Voice message bubble:** solid blue circular play button (~40dp), animated waveform bars (played = blue, unplayed = lavender), duration "0:12", time below.
- **Image message:** ~230×200dp rounded (~22dp) image, top-right circular download icon button, bottom-right time + status pill, tail on the sender side.
- **Composer:** mic icon (left), pill input "Type a message…" (~48dp tall, lavender-gray fill), emoji icon inside right, then a **gift** icon (**excluded**) and a dark circular **✕/＋** toggle that opens the **attachment tray**.
- **Attachment tray (2 rows of rounded-square 70dp tiles, labels below ~15sp):** Album, Camera, Private Photos *(see below)*, Games *(excluded)*, Red Packet *(excluded)*, Contact Card, Voice Chat. **YUKI keeps:** Album (gallery/Photo Picker), Camera, Contact Card (share a YUKI user card), Voice Call (starts audio call), and **File** (add — required by Phase 6) and **Video** (via Album). "Private Photos" (view-once/hidden photo) is **excluded unless implemented** with real view-once semantics `[VERIFY]`.
- Required behaviors (Phase 6): see §7.

#### A7 — Video call
- Full-bleed remote video; top-left expand/minimize icon; center-top camera-glyph + call timer **"00:12"**; below it avatar (~52dp) with green online dot + name + "Online"; **self-view PiP** top-right (~106×170dp, 20dp radius, 2dp white border); bottom control row (~64dp translucent dark circles with labels): **Mute, Switch (camera), End (red `#FF2D55`-ish, larger), Speaker**.
- Dark-tinted gradient scrim at the bottom for legibility.
- Behavior: real WebRTC video; swap PiP by tap; draggable PiP (snap to corners); screen kept on; proximity handling for audio.

#### A8 — Audio call
- Light background with soft translucent wave shapes (bottom-left/right). Top-left back chevron; top-right **shield-check** icon (tap → "this call is end-to-end/encrypted" info **only if true**, else omit).
- Centered name (bold ~28sp navy); large **circular avatar (~180dp)** with blue glow ring and concentric faint rings; **animated side equalizer bars** (left/right) reacting to voice activity; timer **"00:00"** (bold ~44sp navy); label **"📞 Audio Call"** (~20sp muted blue).
- Bottom control tray: rounded (~28dp) lavender-white panel containing four circular buttons (~56dp) with labels: **Speaker, Video (upgrade to video), Mute (mic-off), End (red)**.
- **Design-system note:** audio call is *light*, video call is *dark/full-bleed*. Keep both (content dictates); define call tokens accordingly (§4.4).

### 3.2 Group B — Third-party screenshots: what to learn (structure only)

Treat these as **functional references**. Their visuals (neon sign, gold seat rings, cyan/white sheets, badges, level pills, game art) are not YUKI's.

| Topic | What the screenshots show | YUKI usage |
|---|---|---|
| Chat (4 captures) | Header chip with unread count, centered date chip, card-style system messages, composer with mic/emoji/gift/plus, attachment tray, keyboard open/closed | Layout of composer + tray logic → covered by A6 |
| Chats tab (3) | List with dim overlay dialogs (weekly rewards, "You were kicked out" with single full-width button), floating mini-player | "Kicked out" notice → real kick event dialog (§8). Rewards → excluded |
| Voice room main (≈12) | Host seat top, 2×4 guest seats with "+" for empty, speaking glow, mic badge, locked seat icon, announcement block, system-message cards, bottom bar (speaker, mic, Type…, emoji), "New message at the bottom" pill | Room layout (§5.14, §8) |
| Seat management (≈8) | Seat action sheet (Sit / Close Seat / Mute / Invite / Cancel), "Invite … to use mic" with seat picker + Confirm, "Select a player to use the mic", waiting list "Waiting (n pp)", "invited to sit" dialog with countdown Reject/Agree, "Invitation sent" toast | Speaker invitation/request flow (§8.3) |
| Room admin (≈9) | Settings list (title, cover, announcement, mode, tag, background, toggles, password), Admins n/m with Add + ⋮, Select Admin sheet, Blocklist, Operation Record (Kicked / Mute-Lift Mute / Lifted tabs with operator + timestamp), in-room user card (Mute / Lift Up / Change User) | Moderation set (§8.4); needs real audit log |
| Block list (1) | Search + rows with **Unblock** | User blocking (§7.9) |
| Profile (4) | Cover header + sheet, Moments strip, signature, country, ID copy, "Chat" CTA; Guard/BFF/Gift Wall | Keep: cover, name, ID, signature, Moments strip, Chat/Call CTAs. Exclude: gift wall, BFF, guard, level |
| Me tab (2) | Avatar + level bar + shortcuts + menu | Profile tab menu structure (§5.17) |
| Games, PK, Lottery, Tools panel, Music library/player, Rankings (≈14) | Entertainment systems built on a currency | **Excluded** |
| Mini player | Floating pill with room avatar/name + power button, persists across screens | Keep (§8.6) |

### 3.3 Cross-reference conflicts (resolved)
1. Violet (A) vs cyan (earlier doc): resolved by D1 → violet.
2. Third-party "Add Friend / Search Group / Create Group / Scan" plus-menu vs A4 "three dots + search": A4 wins; the ⋮ menu contains **New group, Add friend, Scan QR, Hidden chats, Settings** (items must map to existing features `[VERIFY]`).
3. Call styling: light audio vs dark video — keep both.
4. Gradient CTAs (pink/blue on third-party profile) vs flat violet CTA (A2): **flat/gradient violet** is YUKI; do not use pink "Send Gift".

---

## 4. DESIGN SYSTEM (ESTIMATED TOKENS — VERIFY WITH A COLOR PICKER ON SOURCE FILES)

### 4.1 Color tokens
| Token | Value (est.) | Use |
|---|---|---|
| `Primary` | `#7B4FE8` | CTA, selected borders, links, active nav icon |
| `PrimaryContainer` | `#F1ECFF` | pills ("Change Photo"), selected-card fill, soft buttons |
| `OnPrimary` | `#FFFFFF` | text on CTA |
| `Navy` (text/icon) | `#1B1A4B` | titles, body, icons |
| `TextMuted` | `#6E6C9A` | subtitles, previews, timestamps |
| `Outline` | `#DCD6F5` | field borders, card borders |
| `Surface` | `#FFFFFF` | cards, bars |
| `Background` | `#FAFAFF` | screens (very faint cool tint) |
| `BubbleOut` | `#E6F0FF` | outgoing bubble |
| `BubbleIn` | `#F3F2FA` | incoming bubble |
| `Accent` (logo yellow) | `#FFC93C` | brand moments only (logo, paw accents) |
| `LogoPurpleStart/End` | `#C77DFF` / `#9B6BFF` | logo tile only |
| `Badge` | `#FF4D4F` | unread badges, destructive emphasis |
| `Online` | `#22C55E` | presence dot |
| `Link` | `#6B3FE0` | underlined legal links |
| `Read` (blue ticks / play) | `#1E5BFF` | read receipts, voice-message play |
| `CallEnd` | `#FF2D55` | End call |
| `CallGlow` | `#3B6BFF` | audio-call ring/waves |
| Story ring | gradient cyan→violet (`#4DD6F0`→`#7B4FE8`) | unseen story ring |
| Dark call/room | `#0F0B1F` (room base), `#1A1630` (surface) | video call scrims, voice room canvas |

Do not introduce any other hue. Provide a **dark theme** derived from these (Background `#0F0B1F`, Surface `#1A1630`, text `#F4F2FF`, Primary stays violet, bubbles darkened) — **only if the existing app already supports dark mode `[VERIFY]`**; if so, it must be preserved.

### 4.2 Typography (estimates; family unknown → default `Nunito` suggestion, else `FontFamily.Default`)
| Role | Size | Weight |
|---|---|---|
| Display (tab titles "Chats") | 28sp | Bold |
| Screen title | 24sp | Bold |
| Section title | 18sp | SemiBold |
| Body / bubble text | 16–18sp | Regular/Medium |
| Button | 17sp | SemiBold |
| Caption / time | 12–14sp | Regular |
| Nav label | 12sp | Medium (selected Bold) |
Support Unicode decorative names (do not strip glyphs); test fallback fonts for CJK/Indic/emoji; respect system font scale up to 1.3×.

### 4.3 Shapes & spacing
- Screen horizontal margin 16–20dp; section gap 16–24dp.
- Radii: logo tile 22dp; cards 20dp; media 16–22dp; fields 16dp; pills full; bubbles 22dp (tail corner 6dp); sheets 24dp top.
- Heights: primary button 52–54dp; fields 52dp; composer 48dp; list row 80–84dp; bottom nav 64dp + inset; app bar 56dp.
- Borders 1dp `Outline`; shadows: card elevation ≈ 2–4dp soft, violet-tinted shadow optional.

### 4.4 Components (build once; reuse)
`YukiTopBar` (tab title / pushed / search variants), `YukiBottomBar` (5 tabs + badges), `YukiPrimaryButton`, `YukiSoftButton` (lavender), `YukiOutlinedField` (floating label), `YukiChip`, `YukiAvatar` (ring/badge slots), `StoryRing`, `ConversationRow`, `MessageBubble` (text/image/voice/file/system), `Composer`, `AttachmentTray`, `YukiDialog` (see rule below), `YukiBottomSheet`, `PostCard`, `SeatView`, `CallControlButton`, `EmptyState`, `ErrorState`, `SkeletonRow`.
**Dialog rule (one style):** centered white card, 24dp radius, centered message, two equal pill buttons: *secondary* (lavender fill, violet text) left and *primary* (violet fill, white text) right; single-action dialogs use one full-width primary pill. Destructive confirm uses `Badge` color text-button emphasis.
**Icons:** rounded line icons ~2dp stroke (Material Icons Extended *Rounded/Outlined* acceptable); custom glyphs only for logo/paws.

### 4.5 Motion tokens
Tab/page swipe: finger-following; settle with spring (damping 0.85, stiffness medium). Push transitions 300ms `FastOutSlowIn`; shared-element for avatar/room cover → detail where Compose version supports `SharedTransitionLayout` `[VERIFY]`; press feedback scale 0.97 / 100ms; skeleton shimmer 1.2s.

---

## 5. SCREEN-BY-SCREEN SPECIFICATION

Legend: ✅ reference exists (Group A) · ◻ derived from design system `[NO REF]` · ⚠ third-party structure only.

### 5.1 Splash / Entrance ◻ (+A1)
Logo tile scales in (0.9→1, 400ms) on `Background`; wordmark fades; routes: signed-in & profile complete → Home; signed-in & incomplete → A2; signed out → Sign In. Use Android 12+ SplashScreen API with the same background. No fake loading delay (max 1s if auth restore pending).

### 5.2 Onboarding ◻
Only if the app already has one `[VERIFY]`; otherwise skip (Sign In → Complete Profile is the onboarding). Do not invent extra pages.

### 5.3 Sign In ✅ (A1) · 5.4 Sign Up
Auth is Google-only in the reference. **Sign Up = first Google sign-in followed by A2.** If the existing app supports email/password `[VERIFY]`, keep it behind a secondary "Use email" text link; implement Forgot Password via `sendPasswordResetEmail` with generic success message (do not reveal account existence). If email/password does not exist, **do not add it** (no Sign Up / Forgot Password screens) — report as "not applicable".

### 5.5 Complete Profile ✅ (A2) — see §3.1.

### 5.6 Home ✅ (A5)
Tab **Home**: feed of posts from followed users + discoverable posts (§9). Top: avatar (→ Profile), notifications bell with real unread count, friends shortcut. Pull-to-refresh, infinite scroll, skeletons. Post card interactions in §9.

### 5.7 Chats list ✅ (A4)
Real-time conversation list ordered by `lastMessageAt`; stories row from followed/contact users' active stories; search (conversation + message search §7.7); ⋮ menu; swipe-left on a row → Mute / Archive-Hide / Delete; long-press → multi-select `[optional]`.

### 5.8 Conversation ✅ (A6) · 5.9 New chat ◻
New chat: "+"-entry via ⋮ → **Select contact** (alphabetical list, search, A–Z fast-scroll rail like the third-party "Select Friends"), single select opens/creates 1:1 (idempotent conversation id from sorted uid pair); multi-select → New Group (name, avatar, Create).

### 5.10 Search ◻
Global search sheet: tabs People / Chats / Messages / Rooms; debounce 300ms; Firestore prefix queries on lowercase-normalized fields; **note:** Firestore has no full-text search — for message full-text across history, either restrict to loaded/local index (Room FTS) or use a free search service (§11). Empty/error states required.

### 5.11 Stories ◻ (+ chat-list row A4) — §9.1
### 5.12 Social feed ✅ (A5) — §9.2
### 5.13 User profile ⚠/◻ — §5.17 and §5.18

### 5.14 Voice Rooms (tab + room) ⚠ + earlier spec
**Discovery tab:** header "Voice Rooms" with search + "＋ create" buttons; sub-tabs *Recents / Joined / Following(if follow exists) / All / Popular*; room card = 64dp rounded-square cover, title, tag pill, live listener count; **no Join button** — **tap card opens the room directly** (password dialog if locked; "Room full" error if at capacity). Create banner at top of first tab. Skeletons/empty/error states.
**Room screen (dark, immersive; edge-to-edge):**
- Top bar: back (minimize to mini-player), name + ID pill (tap → Room details sheet §5.15), online-count chip (→ Participants §5.16), ⋮ (→ top sheet: Invite, Report, Settings(admin), Leave).
- Host seat (centered, 72dp) + **8 guest seats** (2×4, 56dp circles) — seat count from the room model `[VERIFY]`. Empty seat: dashed/outlined ring with "+"; occupied: avatar, name, mic badge (muted/active), **speaking pulse ring** from real audio-level events; locked seat: lock icon.
- Announcement block (pinned, collapsible), system messages (original YUKI copy), chat list with "New message ↓" pill when scrolled up, bottom bar: speaker toggle, mic toggle, "Type…" input, emoji (system emoji only). **Excluded:** gift button, treasure chest, game/tool grid, PK widget, music pill.
- Dark tokens: base `#0F0B1F`, bubbles white@8%, seat ring violet `#B79CFF` (original; not gold).
**Room details / Participants / Settings / Moderation / Mini-player:** §8.

### 5.15 Room details ⚠
Bottom sheet: cover (rounded-square 80dp), title, ID + copy, owner row, "Online n" card (→ participants), announcement, share, settings gear (owner/admin only).

### 5.16 Room participants ⚠
Sheet: "Online n", manage icon (owner/admin), search (name/ID), rows (avatar, name, role chip: Owner / Admin / Speaker). Row tap → user card: View profile, Message, and for admins: Invite to speak / Lift down (remove from seat), Mute, Remove from room, Block. Real-time via Firestore `members` subcollection + audio SFU participant events.

### 5.17 Profile tab (self) ⚠/◻
Header: 88dp rounded-square avatar, name, ID + copy, chevron → Edit Profile. Menu rows (white cards, 56dp rows): **Moments**, **Visitors** `[only if existing/real]`, **Invite Friends** (share link; no rewards), **Contacts / Blocked users**, **Privacy & Security**, **Hidden chats / App lock** `[if existing]`, **Appearance**, **Help Center**, **Settings**. Excluded: VIP, Shop, Play Show, level/XP, Stats(if fake), Badge, Contributions, Parental mode.

### 5.18 Other user's profile ⚠
Cover (full-bleed, from profile photo or optional cover) with rounded sheet: name, gender glyph (if user chose to show), country (if collected), ID copy, **Signature/bio**, Moments strip (3–4 thumbnails), mutual groups; sticky bottom CTAs: **Chat** (violet) + **Call** (outlined); ⋮: Block, Report, Share profile; follow/unfollow pill. Gift Wall/BFF/Guard/Level excluded.

### 5.19 Settings ⚠ + 5.20 Notifications ⚠
**Settings** (grouped white rows, 56dp): Account (linked providers: Google; Delete account `[required by Play policy if accounts can be created in-app]`), Notifications, Privacy, Appearance/Chat background, Storage/Clear cache, Help Center, About (version), Log out. **Notifications:** switches — *Message notifications*, *Sound*, *Vibration* (+ *Voice room invites*, *Story replies* optional) persisted to `users/{uid}/settings` and applied to Android notification channels; deep link to OS settings when OS permission is denied. Excluded: Quick Repair, Test Network, Upload log, Switch account (unless they exist).

### 5.21 Other existing screens
Anything else found in §2 stays functional and receives the design system styling; do not delete.

---

## 6. NAVIGATION FLOW

```
Splash ─┬─ signed out ─ SignIn ─ (Google) ─┬─ profile incomplete ─ CompleteProfile ─ Home
        │                                   └─ complete ─ Home
        └─ signed in ─────────────────────────────────────────── Home

Bottom tabs: Home | VoiceRooms | Chats | Moments | Profile        (D3)
Home       → PostDetail/Comments | OtherProfile | StoryViewer | Notifications | Search
VoiceRooms → Search dialog | CreateRoom(→SetPassword) | Room(→Details|Participants|Settings→{Title,Announcement,Tag,Background,Password,Admins,Blocklist,OperationRecord}|Invite|Report) 
Chats      → Conversation | Group | NewChat/Select | Search | Calls(phone icon, if existing) | HiddenChats | StoryViewer
Conversation → OtherProfile | VoiceCall | VideoCall | MediaViewer | ForwardPicker | Info
Moments    → Composer(Camera/Gallery) | PostDetail | Saved
Profile    → EditProfile | Settings→{Account,Notifications,Privacy,Appearance,Storage,Help,About} | Blocked | Invite | Saved
Global: IncomingCall overlay, Voice-room mini-player (above bottom bar), FCM deep links (message → Conversation, invite → Room, story reply → Conversation)
```
Back-stack: each tab keeps state; reselecting scrolls to top; system back from a tab root returns to Home then exits. Deep links must work from cold start.

---

## 7. CHAT SYSTEM (FULLY FUNCTIONAL)

### 7.1 Data model (Firestore; adapt to existing collections `[VERIFY]` — do not rename existing fields)
```
users/{uid}: displayName, displayNameLower, photoUrl, gender, ageRange, bio, createdAt, fcmTokens[], settings{}, blocked{uid:true}
conversations/{cid}: type('direct'|'group'), members[uid], memberMap{uid:true}, lastMessage{id,senderId,type,preview,createdAt}, lastMessageAt,
                     unread{uid:int}, mutedBy{uid:true}, hiddenBy{uid:true}, title?, photoUrl?, createdBy
conversations/{cid}/messages/{mid}: senderId, type('text'|'image'|'video'|'file'|'voice'|'contact'|'system'), text?, media{url,thumbUrl,w,h,size,durationMs,mime,name}?,
                     replyTo{mid,senderId,preview}?, forwardedFrom?, createdAt (serverTimestamp), clientId (idempotency),
                     deliveredTo{uid:ts}, readBy{uid:ts}, editedAt?, deletedForAll?, deletedFor{uid:true}, reactions{uid:emoji}
conversations/{cid}/typing/{uid}: at (ts)   // TTL ~5s; or RTDB
presence (RTDB): /status/{uid}: state('online'|'offline'), lastChanged
reports/{id}, users/{uid}/blocks/{blockedUid}
```
Keep documents small; paginate messages 30 at a time with `startAfter` cursors; index on `(conversationId, createdAt desc)`.

### 7.2 Feature requirements (each must work end-to-end; none faked)
| Feature | Implementation requirement |
|---|---|
| Real-time messaging | Firestore snapshot listener on latest page; optimistic local echo using `clientId`; offline queue via Firestore persistence; send state: pending → sent → delivered → read |
| Delivery/read | Receiver client writes `deliveredTo` when message arrives (listener) and `readBy` when conversation visible and message on screen; sender UI: ✓ sent, ✓✓ gray delivered, ✓✓ blue read; group shows per-member in message info |
| Typing | write `typing/{uid}` on keystroke (throttle 2s), clear on send/blur; observers show "typing…" (group: "A, B typing…") |
| Online/offline/last seen | RTDB presence with `onDisconnect`; honor privacy setting (hide last seen) |
| Edit | sender-only, within policy window (e.g., 15 min — owner choice); set `editedAt`; show "edited" |
| Delete | "Delete for me" (`deletedFor`) and "Delete for everyone" (`deletedForAll`, content cleared server-side-visible as tombstone) |
| Reply | `replyTo` snapshot; swipe-right-to-reply gesture; tap quote → scroll/highlight original |
| Forward | picker (conversations/contacts); copy as new message with `forwardedFrom`; strip view-once content |
| Reactions | long-press → emoji row; one reaction per user per message; real-time updates |
| Image/video/file | upload to Storage under `chat/{cid}/{mid}/…`; compress images (max 1600px, ~80% JPEG), generate thumbnails; video size cap (owner choice, e.g., 50 MB); progress + cancel + retry; file type/size validation; no executable types |
| Voice messages | record with `MediaRecorder` (AAC/Opus), hold-to-record with slide-to-cancel, waveform amplitudes saved with message, playback with seek, speed `[optional]`, single active player |
| Search | conversation search (title/participant); in-chat message search over loaded + locally indexed history; global message search per §5.10 |
| Chat history | paginated, scroll-position restore, jump-to-latest |
| Unread counters | server-maintained `unread[uid]` via transaction or Cloud Function; badge on bottom bar = sum of unread (muted excluded); reset when conversation opened |
| Push notifications | FCM via Cloud Function trigger on message create → notify other members' tokens (data message + notification channel); inline reply `[optional]`; respect mute/settings/blocks; clean stale tokens |
| Group chats | create, add/remove members, roles (owner/admin), rename, leave, member list |
| Block & report | block hides conversation + prevents new messages (enforced in rules/Function, not just UI); report writes `reports` doc with message snapshot + reason; admin review path documented |
Every button in A6 (call, video, ⋮, mic, emoji, tray tiles) must do its real function; unavailable tiles are removed, not disabled.

### 7.3 Chat UI behaviors
Smooth open/close: shared-element avatar + container transform where available; keyboard handling with `imePadding`; attachment tray replaces keyboard without layout jump; haptic on long-press; link previews `[optional]`; auto-scroll rules; date separators; unread divider.

---

## 8. VOICE ROOM SYSTEM

### 8.1 Audio architecture (critical)
- **Determine current topology (§2.6).** A **mesh** (every participant connects to every other) does not scale to 8 simultaneous speakers + listeners and will degrade quickly; a **simulated** room is not acceptable. For a real room with ~8 speakers and many listeners, use an **SFU** (selective forwarding unit).
- **Recommendation:** **LiveKit** (open-source Apache-2.0 server; managed cloud with a free tier; Android SDK; server APIs for mute/remove participant; token-based roles). Alternatives in §11. Keep the existing `VoiceRoomSessionManager` / `VoiceRoomAudioEngine` / `VoiceRoomForegroundService` **interfaces**; replace internals only if §2 proves they are not an SFU-grade implementation.
- **Token service:** a **Cloud Function (callable)** validates the caller (auth + room membership + not blocked + password check + capacity) and returns a short-lived LiveKit token with grants: speakers `canPublish=true`, listeners `canPublish=false`, admins `roomAdmin`. **API secret never ships in the app.**
- **Reconnection:** SDK auto-reconnect; UI states: Connecting → Connected → Reconnecting → Disconnected(retry); network quality indicator from SDK stats; resume mic state.

### 8.2 Roles & permissions
Owner > Admin(≤ N, e.g., 4, owner's choice) > Speaker (on a seat) > Listener. Matrix (enforce in **Functions + rules**, not just UI):
| Action | Owner | Admin | Speaker | Listener |
|---|---|---|---|---|
| Edit settings, delete/close room | ✓ | – | – | – |
| Add/remove admins | ✓ | – | – | – |
| Invite to seat / lift down / mute others / remove / block | ✓ | ✓ | – | – |
| Take open seat (if allowed) / request seat | ✓ | ✓ | ✓ | request |
| Mute self, leave seat, chat (unless banned) | ✓ | ✓ | ✓ | chat |

### 8.3 Seat & speaker flows (from references)
1. **Room card tap → enter directly** (no Join button): validate password/capacity/block → fetch token → connect as listener → write `rooms/{rid}/members/{uid}`.
2. **Take seat:** tap empty seat → if `micRequest` disabled: admins/allowed users sit immediately (mic permission prompt on first use); else create request.
3. **Request to speak / hand-raise:** writes `rooms/{rid}/requests/{uid}`; admins see a **waiting list sheet** ("Waiting (n)") with Accept/Reject; accept → Function updates seat + token grant (`canPublish`).
4. **Invite to speak:** admin picks user + seat (sheet with seats 1–8 and Confirm, disabled until selection) → writes `invites/{uid}` → target sees dialog "You are invited by Admin to sit" with **Reject (countdown)** / **Agree**; timeout auto-rejects; sender sees "Invitation sent" toast then result.
5. **Seat actions (admin):** Sit, Close seat (lock), Mute, Invite, Cancel. Locked seat shows lock; seat count/capacity validated server-side.
6. **Leave seat/Leave room:** frees seat, updates presence; owner exit rule (close room vs transfer) — owner's choice `DECISION-PENDING`, default: room persists while admins present, closes when empty.
7. **Room closing:** owner action; broadcast closing event; clients show "Room closed" and exit; Function revokes tokens/ends the session.
8. **Kicked:** target receives a realtime event → blocking dialog "You were kicked out" with single **Got it** button; cannot rejoin until lifted (blocklist/timeout).

### 8.4 Moderation & audit
Admins list (n/max), Select Admin sheet (multi-pick, Confirm), Blocklist (search + Unblock), **Operation Record** (tabs Kicked / Mute-Lift Mute / Lifted; row = avatar, name, action, operator, timestamp, search by user ID). Backed by `rooms/{rid}/auditLog/{id}` written **only by Functions** (immutable to clients). Report room/user → `reports`. Text/photo chat bans, password (4-digit PIN: **store only a salted hash server-side**, verify in the token Function; never compare client-side), room tag, background (original gradient set), title/cover/announcement editing with validation and moderation of text.
**Excluded:** membership fees, High-quality mode (unless it maps to an audio bitrate setting supported by the SDK — then label it "High audio quality"), Manage event, partner seats, PK, lottery, music.

### 8.5 Realtime room state
`rooms/{rid}` (title, coverUrl, announcement, tag, mode, bg, ownerId, adminIds[], seatCount, seats{n:{uid|null, locked, muted}}, passwordHash?, flags{textBan,photoBan,micRequest}, memberCount, status, createdAt); `members`, `requests`, `invites`, `messages` subcollections; listener count maintained by Function (avoid client counters contention); presence via RTDB or heartbeat + Function sweep for stale members.

### 8.6 Mini-player & lifecycle
Back from room → minimized pill (room avatar, name, speaking ring, power button → confirm leave) shown above bottom bar on all screens; tapping returns to room. Foreground service (type `microphone`) with ongoing notification (mute / leave actions) while connected; handle audio focus, Bluetooth routes, phone-call interruption, app kill (leave cleanly), and Android 14 foreground-service permissions.

---

## 9. STORIES AND SOCIAL FEED

### 9.1 Stories
- **Create:** camera (CameraX) or Photo Picker; image or video (≤ 30s, size cap); optional text overlay/emoji `[optional]`; privacy: *Everyone / Contacts / Close list `[optional]` / Hide from…*; upload to `stories/{uid}/{sid}`; thumbnail.
- **Model:** `stories/{sid}`: ownerId, mediaUrl, type, createdAt, expiresAt (= +24h), privacy, viewers subcollection, reactions, replies → conversation messages.
- **Expiration:** clients filter `expiresAt > now`; a scheduled Cloud Function deletes expired docs/media (or Firestore TTL policy on `expiresAt`) `[VERIFY availability]`.
- **Viewer:** full-screen immersive, segmented progress bars (auto-advance: image 5s, video = duration), **tap right/left = next/previous, swipe down = dismiss (finger-following), swipe left/right = next/previous user** (page transition with finger-following cube/slide), hold = pause, reply field (sends a chat message with story reference), quick reactions, viewer list for own stories, mute for video, preload next item.
- **Chat-list ring:** unseen = gradient ring; seen = gray ring; own with "+".

### 9.2 Feed
- Post: text + up to N images/videos (carousel with "1/16" indicator), created via Composer (permissions on demand), stored `posts/{pid}` + media in Storage.
- Interactions: **like** (idempotent per user; `likes/{uid}`; count via Function/aggregation), **comment** (subcollection, pagination, delete own, report), **repost** (creates a repost entity referencing original; counts), **share** (system share of deep link; "send to chat" in-app), **save** (private `users/{uid}/saved`), **follow/unfollow** (`follows`), profile open, ⋮ (report, hide, delete own, copy link).
- Counts: use Firestore **count aggregation** or Function-maintained counters; never display fabricated numbers; show abbreviated format.
- Feed query: following posts sorted by time with cursor pagination (fan-out-on-read for small scale; document the scaling limit); explore feed optional.

---

## 10. FIREBASE IMPLEMENTATION

1. **Preserve** the existing project, `google-services.json`, auth providers, collections and users. Inspect first (§2.5). No data deletion/migration without a documented, reversible plan.
2. **Auth:** keep Google Sign-In; add App Check (Play Integrity) `[recommended]` to reduce abuse; handle account deletion (delete user data + Auth user).
3. **Firestore:** structure per §7.1/§8.5/§9; composite indexes committed in `firestore.indexes.json`; enable offline persistence; use batched writes/transactions for counters and seat changes.
4. **Rules (illustrative; adapt and test with the Emulator Suite):**
```
// Only members read/write a conversation; sender writes own messages; no spoofed senderId
match /conversations/{cid} {
  allow read: if request.auth != null && request.auth.uid in resource.data.members;
  match /messages/{mid} {
    allow read: if isMember(cid);
    allow create: if isMember(cid) && request.resource.data.senderId == request.auth.uid
                  && request.resource.data.createdAt == request.time
                  && !isBlockedBetween(cid);          // implement via members' block maps
    allow update: if isMember(cid) && (
        (resource.data.senderId == request.auth.uid && onlyFields(['text','editedAt','deletedForAll']))
        || onlyFields(['deliveredTo','readBy','reactions','deletedFor']));  // field-scoped, own keys only
    allow delete: if false;
  }
}
// Room audit logs and moderation state: client read-only; writes only via Admin SDK (Functions)
match /rooms/{rid}/auditLog/{id} { allow read: if isRoomAdmin(rid); allow write: if false; }
```
Validate field types/lengths, sizes, enums; deny wildcard reads. Write **rules unit tests** (emulator) for every collection: allowed/denied matrix.
5. **Storage rules:** auth required; path-scoped writes (`chat/{cid}/…` only members; `avatars/{uid}` owner only); content-type allowlist (`image/*`, `video/*`, `audio/*`, safe documents), max size per path; no public listing.
6. **Cloud Functions (Node/TS):** `getRoomToken`, `onMessageCreate` (FCM + unread), `onRoomEvent` (kick/mute/ invite → LiveKit server API + audit log), `expireStories`, `onUserDelete`, counters. Secrets via Functions secrets/Secret Manager — **never** in the client or repo.
7. **FCM:** token registration on login/refresh (`users/{uid}.fcmTokens`), channels: Messages, Calls, Voice invites, Stories; high-priority data messages for calls/invites; Android 13 `POST_NOTIFICATIONS` runtime request in context; remove tokens on logout.
8. **Billing reality (verify):** Cloud Functions require the Blaze (pay-as-you-go) plan, and Cloud Storage for Firebase requires Blaze for default-bucket access (enforced since Feb 3, 2026) while still offering no-cost usage allowances. Set **budget alerts** and quotas. Tell the owner this plainly.
9. **Offline:** Firestore persistence; queued sends show clock icon; media uploads resume via `WorkManager`.
10. **Error handling:** typed error mapping (permission-denied, unavailable, resource-exhausted, not-found), user-friendly messages, retry with backoff, no silent failures; log to Crashlytics without personal content.

---

## 11. FREE / LOW-COST TECHNOLOGY OPTIONS (RE-VERIFY BEFORE USE)

| Need | Recommended | Free? / limits (as reported mid/late 2026; verify) | Hosting | Scalability | Alternatives |
|---|---|---|---|---|---|
| Real-time voice (SFU) | **LiveKit** (OSS server or Cloud) | Cloud "Build" plan: free, no card; ~5,000 WebRTC participant-minutes/month, 50 GB egress; paid tiers start at $50/mo (Ship) with 150k minutes; server is Apache-2.0 and self-hostable | Cloud: none; self-host: your VM + TURN + ops | High (SFU, multi-region on Cloud) | **Agora** (≈10k free min/mo reported), **100ms**, **Daily**, **Zego/TRTC** (≈10k free min/mo reported); self-hosted **mediasoup/Janus** (more engineering) |
| Push | **FCM** | No-cost (Firebase lists FCM without charge); needs a server (Functions) to send to other users | Firebase | Very high | OneSignal free tier |
| Auth/DB | Firebase Auth + Firestore | Spark/Blaze no-cost quotas (daily limits on reads/writes); Phone Auth costs apply | Firebase | High; watch read costs with listeners | Supabase (self-host) |
| File storage | Cloud Storage for Firebase | Requires Blaze; no-cost usage still available (Firebase pricing page lists limits such as ~5 GB stored, 100 GB/month download, 5K uploads / 50K downloads ops on the no-cost tier — verify exact current figures) | Firebase | High | Cloudflare R2 (free egress), Backblaze B2 |
| Image/video processing | Android native (`Bitmap`/`ImageDecoder`, `MediaCodec`/**Media3 Transformer**) for client compression; Coil for loading | Free/OSS | Client | Device-bound | Cloudinary free tier, FFmpegKit (check maintenance status/licensing) |
| Audio recording | `MediaRecorder` / Media3 | Free | Client | – | – |
| Search | Firestore prefix queries + local Room FTS | Free | – | Limited (no full-text) | **Typesense/Meilisearch** (OSS, self-host), Algolia free tier (limits apply) |
| Moderation (text/images) | Firebase Extensions / Perspective-style APIs `[optional]` | Varies; check quotas | – | – | Manual reports + admin tools |
| AI features | **Not required.** Do not add unless the owner requests. | – | – | – | – |
**Rule:** do not assume free tiers are unlimited; implement usage metrics and budget alerts; document the cap at which each service starts charging.

---

## 12. PERMISSIONS (REQUEST IN CONTEXT; NEVER BYPASS)

| Permission | When requested | Pre-prompt rationale text (YUKI copy) | Fallback if denied |
|---|---|---|---|
| `RECORD_AUDIO` | first time: take a mic seat, record voice message, start a call | "YUKI needs your microphone so others can hear you." | Listener mode / disable record; "Open Settings" if permanently denied |
| `CAMERA` | Camera tile, video call, story camera | "…to take photos and make video calls." | Offer gallery; video call audio-only |
| Photos/Videos | Prefer **Android Photo Picker (no permission)**; only use `READ_MEDIA_IMAGES/VIDEO` if a custom gallery is unavoidable | – | – |
| `POST_NOTIFICATIONS` (API 33+) | after first sign-in value moment (e.g., after first message/follow), not at launch | "Get notified about messages, calls and room invites." | In-app badges only |
| `BLUETOOTH_CONNECT` (API 31+) | when routing audio to headsets in calls/rooms | "Use your Bluetooth headset." | Speaker/earpiece |
| Foreground service `microphone` type + `FOREGROUND_SERVICE_MICROPHONE` | declared in manifest; started only while in a room/call | – | – |
| Files | use `ActivityResultContracts.OpenDocument` (no broad storage permission) | – | – |
Declare exactly what is used; remove unused permissions; test denial and "don't ask again" paths.

---

## 13. PERFORMANCE REQUIREMENTS
- **Startup:** cold start < 2s on mid-range; Baseline Profiles + startup profile; defer SDK init (Analytics, etc.) off main thread; no blocking I/O before first frame.
- **Compose:** stable/immutable UI models, `key=` on lazy items, `derivedStateOf`, hoist state, avoid allocations in `LazyColumn` items, use `Modifier.drawBehind`/`graphicsLayer` for animations, `collectAsStateWithLifecycle`. Verify with Layout Inspector recomposition counts and Macrobenchmark jank stats.
- **Lists:** paging (30 items); thumbnails sized to view; Coil memory/disk cache, crossfade; video: single ExoPlayer instance pooled, release off-screen.
- **Firestore:** limit listeners (one per visible list), detach in `onCleared/onStop`, avoid N+1 (denormalize author name/avatar into posts/messages preview), composite indexes, cache-first loads.
- **Memory/battery:** no leaking listeners/players; WorkManager for uploads; stop presence heartbeats in background; audio engine released on leave.
- **Animations:** target 60 fps (90/120 where supported); use `Choreographer` metrics in benchmarks; test on a low-end device.
- **Budgets to report:** startup ms, jank %, memory after 5 min chat/room, battery drain in 30 min room.

---

## 14. BACKEND REQUIREMENTS (SUMMARY)
Firestore + RTDB(presence) + Storage + FCM + Cloud Functions + LiveKit (or chosen SFU) + (optional) search service. Environments: `dev` and `prod` Firebase projects if the owner can afford it; otherwise guard with emulators for testing. CI: `firebase emulators:exec` rule tests. Document every collection/index/function in `docs/backend.md`.

## 15. SECURITY REQUIREMENTS
1. Never expose Admin credentials, LiveKit secrets, or private API keys in the client or repo (client Firebase config is not secret but must be restricted by SHA-1/package and App Check).
2. Enforce permissions in rules/Functions, not UI. Server-assigned timestamps; validate sender identity; rate-limit via Functions/App Check; abuse controls (message flood, join flood).
3. Passwords for rooms hashed + salted; PIN brute-force limits (attempt counters).
4. Media: validate MIME/size server-side (Storage rules + Function scan if needed), strip EXIF location from uploaded photos.
5. Privacy: block lists enforced server-side; hide last seen option; data deletion on account delete; Privacy Policy and Terms links functional (A1 footer).
6. **Age:** the 18+ gate is a self-declaration; do not market it as verification. Reference voice rooms mention minors — YUKI must state its 18+ policy in Terms and add report/ban tools.
7. **UGC compliance (verify current Google Play policy):** in-app reporting, blocking, content moderation process, and account deletion path.
8. Transport security (HTTPS only), `android:allowBackup` reviewed, R8 on release, no sensitive logging, certificate pinning optional.
9. Third-party content: no copying of other products' branding/art; no real user data from the screenshots in the repo, tests or fixtures.

---

## 16. ANIMATIONS AND GESTURES (OWNER PRIORITY #1)

| Interaction | Requirement | Compose approach |
|---|---|---|
| Tab switching | Horizontal swipe moves pages **with the finger**; on release, settle to nearest page with spring; bottom-bar indicator tracks scroll offset | `HorizontalPager` + `PagerState`, `currentPageOffsetFraction` drives nav indicator; keep pages composed lazily (`beyondViewportPageCount` ≤ 1) |
| Screen transitions | Fast (≤ 300ms), interruptible, back-gesture preview (predictive back) | Navigation-Compose transitions; `PredictiveBackHandler`; enable `android:enableOnBackInvokedCallback` |
| Chat open/close | Avatar/container shared-element expand; no flash | `SharedTransitionLayout` / `sharedBounds` `[VERIFY compose version]`, else crossfade+slide |
| Room open | Slide-up + fade, seats stagger in (40ms steps) | `AnimatedContent`/`animateFloatAsState`, `LaunchedEffect` stagger |
| Stories | Tap zones, swipe down dismiss with scale/translate following finger, user-to-user page swipe | `Modifier.pointerInput` + `Animatable`; `HorizontalPager` for users |
| Swipe-to-reply | Drag bubble ≤ 64dp, reply icon scales in, haptic at threshold, snap back | `Modifier.draggable`/`anchoredDraggable` |
| Pull-to-refresh | Material3 `PullToRefreshBox` | – |
| Buttons | Press scale 0.97, ripple, success micro-animation | `Modifier.clickable` + `animateFloatAsState` |
| Loading | Skeleton shimmer matching real layout | shimmer brush |
| Reduce motion | Respect system animator scale 0 / "remove animations": use fades | check `Settings.Global.ANIMATOR_DURATION_SCALE` |
Rules: no sudden jumps, no delayed taps, animations on the compositor thread (graphicsLayer), measure with Macrobenchmark. **Every gesture must have a tested action** (list in §18).

---

## 17. FAKE-DATA REMOVAL PROTOCOL
1. Search the repo: `rg -n -i "mock|dummy|fake|sample|placeholder|lorem|hardcode|TODO|Random\(|delay\(|simulate|stub"` and inspect hits; also look for static lists of users/rooms/messages, hard-coded counts ("99+", "12.5K"), `Thread.sleep/delay` used to fake loading, always-online flags, `onClick = {}` / `{ /* TODO */ }`.
2. Produce `fake_data_report.md`: file:line, what it fakes, replacement plan.
3. Replace with real repository calls; **do not delete real user data**; keep debug fixtures only under `debug/`/`androidTest` source sets.
4. Dead buttons: implement real action or remove; never disable-as-decoration.
5. A feature is "done" only if it works end-to-end against Firebase **and** is covered by a test or a recorded manual test (§18).

---

## 18. TESTING REQUIREMENTS
- **Unit:** ViewModels/use-cases (send message state machine, unread logic, seat/request logic, count formatting, validators).
- **Rules tests:** Firebase Emulator; matrix of allowed/denied for users/conversations/messages/rooms/stories/posts/storage.
- **Functions tests:** emulator + unit (token grants by role, kick/mute, FCM payload builder, audit log write).
- **UI (Compose):** Sign In, Complete Profile validation, Chats list states, Conversation (send/reply/reaction), Attachment tray, Room seat interactions, Settings toggles, bottom-nav (5 tabs).
- **Integration (two devices/accounts):** chat both directions (text/image/voice/file), read receipts, typing, presence, block, push (app killed/background), room: join, take seat, mute, request/accept, invite/accept/reject/timeout, kick, close, reconnection (toggle airplane mode 10s), mini-player + foreground service, calls (audio↔video upgrade).
- **Gesture checklist:** tab swipe, back swipe, story tap/swipe/hold, swipe-to-reply, pull-to-refresh, dismiss sheets, mini-player drag/tap.
- **Devices:** small (360dp), large, foldable/tablet, API 26+ (per minSdk) through latest, low-RAM device, gesture & 3-button nav, light/dark, font scale 1.3, slow network (throttled), offline.
- **Performance:** Macrobenchmark startup + scroll; record results.
- **Security:** attempt forbidden writes from the Emulator client; check logs for secrets.
- **Regression:** all pre-existing features/tests still pass; list failures honestly.

---

## 19. FEATURE ACCEPTANCE CRITERIA
A feature is accepted only when all apply: (1) matches its screen spec within tolerance (±2dp, ±1sp, exact tokens), (2) works on real Firebase with two accounts, (3) loading/empty/error/offline/permission-denied states exist, (4) security rules + tests exist, (5) no fake data, (6) animations/gestures meet §16 at 60 fps on a mid-range device, (7) no regression, (8) documented in `docs/`.
**Global acceptance:** one consistent violet design system; five tabs (or reconciled set); Sign-In → Complete-Profile → Home flow; chats with read/typing/presence/media/voice/reply/edit/delete/forward/reactions/search/groups/block/report/push; stories create/view/expire/reply/react/privacy; feed like/comment/repost/share/save/follow; voice rooms with real SFU audio, seat/speaker/request/invite/moderation/audit/reconnect/mini-player; settings/notifications; permissions in context; no excluded features; release build succeeds; unit + rules + UI tests pass or failures are documented.

---

## 20. AI BUILDER EXECUTION INSTRUCTIONS

**Process (strict order):**
1. Run §2; write `yuki_reference_analysis/` files: `repository_inspection.md`, `image_inventory.md`, `screen_mapping.md` (spec screen → code), `design_tokens.md`, `interaction_observations.md`, `fake_data_report.md`. **Stop and show the owner** the working/broken/missing matrix and the §1.3 decisions; wait for confirmation if the repo contradicts any default.
2. Create a feature branch; commit in small steps; never force-push; never delete files without listing them first.
3. Order of work: (a) design system + theme, (b) auth/onboarding (A1–A2), (c) navigation shell + tab pager, (d) chat core + rules + Functions, (e) media/voice messages, (f) push, (g) stories, (h) feed, (i) voice-room audio migration to SFU (behind a feature flag until verified on two devices), (j) room features/moderation, (k) calls restyle, (l) settings/notifications, (m) performance pass, (n) tests, (o) fake-data cleanup verification.
4. Preserve: existing Firebase project/config, auth, user data, working screens, dark mode, existing call stack (`CallsScreen`, `CallOverlay`) unless proven broken.
5. Do not: add gifts/coins/games/etc.; copy third-party assets/branding/user data; change the logo; ship secrets; claim completion without building and running tests.
6. Build/verify commands (adapt to project): `./gradlew clean assembleDebug lintDebug testDebugUnitTest`, `./gradlew connectedDebugAndroidTest` (if device), `firebase emulators:exec "<rules/functions tests>"`, release build check.
7. **Final report must state truthfully:** done / partial / not done; every file changed; new dependencies; new Firebase resources (collections, indexes, Functions, rules) and cost implications (Blaze); decisions taken for D1–D6; every `[VERIFY]` outcome; test results with real output; known gaps.

---

## APPENDIX A — QUESTIONS THE OWNER STILL NEEDS TO ANSWER
1. Confirm D1 (violet) — or revert to cyan #00CBF8 and keep the earlier master prompt's palette.
2. Confirm D2 (all currency/game/gift/rank systems excluded) — if any are wanted, each needs a real backend design first.
3. Confirm D3 tab set vs the existing app's tabs.
4. Confirm you own or license the cat icon (A3). If not, a replacement logo brief is needed.
5. Confirm D5 (original YUKI voice-room art rather than the neon/gold look).
6. SFU choice and willingness to move the Firebase project to Blaze (needed for Functions and Storage).
7. Policy values: message edit window, max video size, admin cap, room capacity, story length.
8. Does YUKI have email/password auth, Visitors, Hidden chats, App lock, Nearby? (Decides which optional screens exist.)

## APPENDIX B — RELATION TO EARLIER DELIVERABLE
`YUKI_COMPLETE_AI_APP_BUILDER_MASTER_PROMPT.md` (cyan palette, 53 voice-room/chat/profile/settings references) remains useful for **screen structure and interaction mapping** (Voice Rooms S-VR1…S-VR12, Chats, Contacts, QR, Settings). Where it conflicts with this document on **color, tab set or typography**, this document governs unless the owner overrules decision D1.

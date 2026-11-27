# COMPLETE APP UI REDESIGN — MASTER PROMPT

**For:** the AI Builder redesigning the existing Android app.
**Your task:** rebuild the UI to match reference images R01–R12 while keeping the existing app working.

---

## 0. Read this first

### 0.1 Order of authority
1. Safety, security, payment integrity and platform policy (§8, §15).
2. Existing working functionality, APIs and data.
3. The reference images, which are the visual truth. **Attach all 12 to the build session.** If this text and an image disagree on appearance, follow the image, except for the listed deviations (§0.4).
4. The measurements in this document.
5. Items tagged **[PROPOSED]**.

### 0.2 Evidence tags
| Tag | Meaning |
|---|---|
| **[OBS]** | Visible in a reference |
| **[EST]** | Measured or judged from a compressed screenshot. Expect about ±2 dp and slight colour drift. Fonts and weights are judgements |
| **[INF]** | Behaviour inferred from a still image. Unconfirmed |
| **[PROPOSED]** | Not shown in any reference. Designed to fit the system |

Untagged geometry and colours in §2–§4 and §9 are **[EST]**. Untagged behaviour rules are requirements or **[PROPOSED]**, never observed fact.

### 0.3 Units
Baseline canvas is **393 dp wide** [EST]; the real device density is unknown. `dp = source px ÷ (source width ÷ 393)`.

| Source width | Images | px per dp |
|---|---|---|
| 612 | R01–R03, R06, R07, R09, R10 | 1.557 |
| 968 (cropped) | R05 | 2.463 |
| 742 | R11 | 1.888 |
| 719 | R12 | 1.830 |
| 568 (zoomed crop) | R04 | unknown; use proportions |
| 1600 (artwork sheet) | R08 | unknown; use proportions |

`y` is measured from the physical top of the screenshot, status bar included. In code, anchor to the safe area: assume a reference top inset of about **34 dp** [EST], so `y_in_content = y − 34`.

### 0.4 Deliberate deviations from the references
| # | Reference shows | Build instead | Reason |
|---|---|---|---|
| D1 | "WePlay" name, "WEPLAY CLUB" neon sign, WePlay system text | The app's own name, original decoration and own wording | Third-party brand and artwork |
| D2 | Demon Slayer logo, anime and personal photos, "SNIPER" art | Real user uploads or licensed or original placeholders | Third-party and personal images |
| D3 | WePlay's icons and coin, gift and chest art | Original or licensed assets with matching size, weight, colour role and style | Same visual language without copied artwork |
| D4 | R12 "14 Answers Gold / Get premium access with Gold" | Selected package's Gold, bonus and price | Looks like mockup placeholder text |
| D5 | R11 coin has a four-point star; R12 coin has "$" | One original Gold coin everywhere, with no "$" | Consistency; prices are in ₹ |
| D6 | R12 "OR" divider | Same divider reading **"AFTER PAYING"** | Upload follows payment; it is not an alternative to it |
| D7 | Very small targets and pale text | Same visual size, with hit areas of at least 48 dp where space allows; contrast fixes in §13 | Usability |

Layout, proportions, spacing, colour roles and component styling are still to be matched closely.

### 0.5 Ignore these screenshot artefacts
Do not build the OS clock, status icons or battery; the black capsule over the status bar (R01, R09); the green status dot; the bottom gesture bar; or the translucent grey tab on the right edge at about y 77–130 dp (it appears to be an OS overlay [INF]).

---

## 1. Project overview

The references show a social voice-room and gaming app with:
- a **light** theme for profile, menus, shop, payment and the room information sheet;
- a **dark** theme for voice rooms, in plain charcoal and neon night variants;
- cyan as the main action colour, thin gold seat rings, and orange-to-pink commerce surfaces.

**Scope:** Voice Room, room information sheet, owner and admin display, minimised-room chip, floating chat bubble, Ranking/Tasks/Friends, Me screen, bottom navigation, Gold Shop, QR payment and payment states.

**Before writing code:**
1. Inspect the repository: framework, navigation, state management, real-time and voice SDK, auth, backend, database schema, payment code, notifications.
2. List every existing screen and feature and map each to a section here.
3. Report conflicts and missing backend support before changing behaviour.
4. Use the existing stack. Do not migrate frameworks.

Screens that exist in the app but have no reference get the tokens and components in §9–§11. Do not remove features because a reference lacks them.

---

## 2. Reference image analysis

### 2.1 Image index
| ID | Original file | Content |
|---|---|---|
| R01 | WhatsApp Image 2026-11-26 at 10.17.23 PM (1).jpeg | Room info sheet: details and announcement, "Joined" |
| R02 | …10.17.23 PM (2).jpeg | Room info sheet: Owner/Admin row, Online and Members cards |
| R03 | …10.17.23 PM.jpeg | Room info sheet for a non-member: Follow and Join |
| R04 | …10.06.39 PM (1).jpeg | Floating minimised-room pill |
| R05 | …10.06.39 PM (2).jpeg | Neon voice room, 10 seats (cropped; no bottom bar) |
| R06 | …10.06.38 PM.jpeg | Plain voice room, 9 seats, bottom bar |
| R07 | …10.06.39 PM.jpeg | Plain room after "Owner's Intimacy Seat" is enabled, 10 seats |
| R08 | c160c94b-b30f-4212-aaaf-ec605e5daaab.jpg | Ranking, Tasks, Friends artwork |
| R09 | 6aaa8ab9-4a91-4b8b-9fc0-8d2b0e939917.jpg | Me screen, scrolled |
| R10 | 733103c6-0720-4648-8421-24e19fc99d9a.jpg | Me screen, top |
| R11 | dd49bd3f-42b4-4b3e-843a-0d5b13e778b5.jpg | Gold Shop |
| R12 | 978db575-c861-487d-ba79-93d5eed287ff.jpg | Gold Purchase with QR |

Uploaded copies may use underscores in place of spaces and punctuation.

### 2.2 How the screens connect
- R05 → R01/R02/R03: the sheet overlays a live room. Tapping the room title capsule opens it [INF].
- R06 → R07: enabling the Intimacy Seat moves the owner seat left, adds a partner seat on the right with a waveform link, and posts a system message [OBS across the pair; trigger INF].
- R05 → R04: minimising a room leaves a floating pill over other screens [INF]. R04's background text matches the R09 menu ("Invite Friends", "Badge") [OBS].
- R10 → R09: the same Me screen, scrolled [OBS].
- R11 → R12: tapping a price opens payment [INF]. The mockups do not fully agree: R12's ₹99 matches an R11 package, but its title does not (D4).

### 2.3 Image-by-image notes

**R01.** Dark neon room behind a white sheet. Square-rounded room artwork overlaps the sheet's top-left. Circular gear and share buttons top-right. Title in small capitals with sword-like Unicode ornaments. Chips "Friends" (pink), "Advanced Room" (grey), then "ID: I301772" with copy icon. Level-4 cyan diamond with "Exp Today 0" and a progress track on a pale panel flush to the right edge. Rows Fans 1166 and Region India. "Announcement" label, then multiline user text with Unicode art and emoji. Full-width pale disabled-looking "Joined". No admin row or stat cards in this capture; the likeliest reason is that they had not loaded or are conditional [INF]. Build R01 and R02 as **one sheet**, ordered as in R02 with the announcement text below its label.

**R02.** As R01, with a horizontally scrolling role row: Sanemi (Owner, amber chip), then Admins (blue chips). The sixth item is clipped, which shows it scrolls. Names mix small caps, blackletter, bold italic and symbols. Green "Online 1" and amber "Members 932" cards with chevrons.

**R03.** Same structure on a royal-blue dotted room. No gear; share only. Chips "Chats" (green), "Advanced Room". Exp Today 25, level 3. Four people: one Owner, three Admins, left-aligned (not stretched). Online 4, Members 511, Fans 968, India. Bottom: outlined **Follow** and filled **+ Join**. The header has a cyan heart pill and a "The even.." event chip. The missing gear is likely permission-based [INF].

**R04.** White capsule with soft shadow: circular room art, grey truncated room name, cyan circle with a white power glyph.

**R05.** Navy background, faint square grid, star specks, pink and blue neon sign and balloons. Header: back chevron, translucent title capsule (level diamond, truncated name, "Friends ID: I301772"), green shield badge, "–" pill, count "1", three dots. "Group" chip below. Two large top seats: left holds an avatar under a dark scrim reading **"Leave"**, name "Sanemi" below; right is empty. A waveform glyph joins them. Two rows of four empty gold-ringed seats, with waveforms inside each left pair and each right pair. Announcement text fades out at its upper edge; a yellow bell "system:" message follows.

**R06.** Flat charcoal. Header: back, title capsule ("snn", "ID: I232656"), count "1", three dots. One centred host seat with avatar and gold ring, name below. Two rows of four empty seats with **no** waveforms. Dark rounded system card with a muted rules link. Bottom bar: speaker, muted mic, "Type…" field, emoji, gift, chest, four-circle menu.

**R07.** R06 plus two top seats linked by a waveform, and a second compact system bubble: "Owner enabled Owner's Intimacy Seat".

**R08.** White strip with three evenly spaced items. *Ranking:* image inside an irregular violet blob with layered translucent edges, gold crown tilted top-left, violet sparkle right. *Tasks:* blue blob, white clipboard, blue clip, three grey bullet lines, red tick, red notification dot top-right. *Friends:* image inside a teal blob, teal sparkle right. Navy rounded-sans labels centred below.

**R09.** Me menu scrolled up; shortcut row passes under a translucent status area. Rows: Moments, Stats, Visitors ("12 New Visitors", orange), divider, Invite Friends, Badge, Contributions, divider, Language ("English", grey), Parental control mode, Help Center, Security Center, Settings ("Low account security", orange). Floating "LUCKY BAG" promotion with countdown "2 d 20 h" and pager dots. Bottom nav: WePlay, Voice Room, Chats (12), Discover (dot), Me (active, dot).

**R10.** Me header: blurred wash of the avatar fading to white; large rounded-square avatar; name; level "Lv.11" with orange bar "150/160"; chevron. Shortcuts: VIP Center, Shop, PLAY Show ("Free" pink badge), My Home. The promotion art differs from R09, consistent with a carousel [INF].

**R11.** White. Back chevron, centred "Gold Shop", "Balance:" left, coin and "50" right. Six gradient cards in 3×2, each with cream bonus tag, coin stack art, Gold quantity and white price pill. The sixth has a "Gift Broadcast" label and chest. Three numbered notes. **No selected-card state is shown.**

**R12.** Back, "Gold Purchase", coin 50. Gradient summary banner with coins, divider, title, subtitle and white price pill. White card holding a peach "Scan QR Code to Pay" shield pill, a large blue/green QR with centre wordmark "Yuki", an "OR" divider and a gradient upload button. Peach instructions card with three orange numbered circles.

### 2.4 Not shown anywhere (do not claim these are replicated)
Speaking animation; per-seat mic badges; avatar online dots; occupied non-host seats; locked seats; room settings; member list; gift panel; emoji panel; overflow menu; chat from ordinary users; keyboard-open state; floating **chat** bubble; owner-departure notice; selected Gold package; upload preview; pending, approved, rejected and failed payment screens; internal Ranking, Tasks and Friends pages; top tab bars. All specs for these are [PROPOSED] unless an existing app screen already defines them.

---

## 3. Screen specifications

## 3A. Me / Profile (R10, R09)

| Element | Specification (dp) |
|---|---|
| Header backdrop | Heavily blurred avatar, about 0–225, white gradient fade to #FFFFFF; extends behind status bar |
| Avatar | x 15, y 57; 85×85; radius 22 |
| Name | x 116; centre y 80; 21 sp, 700; #1B1D33; one line, ellipsis |
| Level label | x 116; centre y 120; 12 sp, 700 |
| XP bar | x 150–256; h 5; fully rounded; fill #FDAA5B; light track. "150/160" at x 262, 10 sp |
| Header chevron | centre x 372, y 99; about 18; dark |
| Shortcuts | 4 equal columns; centres x 49, 147, 246, 344; icon box about 36, centre y 184; label centre y 213, 12 sp |
| "Free" badge | Over PLAY Show top-right; h 17; radius full; pink-magenta gradient (about #FD91EE); white 10 sp |
| Menu row | h 62; icon about 20 at x 16–36; label x 45, 15–16 sp, 400, #21212C |
| Trailing | Chevron about 9×15, #B0B0B0, right edge 18; value text 8 before it |
| Alerts | Orange about #F59A2E; normal value grey #9999A3 |
| Dividers | 1 px, very pale #F1F1F3; inset 10; sit in a 22 gap between groups |

Icons: 2 dp navy outline with cyan accent detail. Badge is a gold hexagon with a star.

**Scrolling:** header and shortcuts scroll with the list. Bottom nav is fixed. Add bottom padding so the last row clears the nav.

**Promotion widget:** keep only if the app already has a promotion. Right aligned, about 56 wide, above content, with title, countdown chip and pager dots. Never show a countdown or badge not backed by real data.

## 3B. Bottom navigation (R09, R10)
- White; content height about 62 plus system inset. No heavy shadow.
- Five equal items: Home or the app's brand tab, Voice Room, Chats, Discover, Me. **Keep the existing app's real destinations.**
- Icon box 30, centre about 22 from nav top; label 10 sp, centre about 45.
- Inactive: light grey outline icon, label #A7A8AF. Active: filled cyan icon, label #21212E, 700.
- Count badge: #FC5253, h about 17, min width 17, white 11 sp, upper-right of icon. Dot: 9.
- Badges come from real unread state; show "99+" above 99.

## 3C. Room information sheet (R01–R03)

**Container:** white; top edge y **302**; extends to bottom; top radius **20**. The room stays visible above with no strong dim. On short screens, cap the sheet at `screen − status − header`, scroll its body and pin the footer. Dismiss by swipe down, tap on the room area or system Back.

| Element | Position and style (dp) |
|---|---|
| Room artwork | x 19–96, y 274–351 (77×77); radius full for circular art (R01), about 22 for a square upload (R03); overlaps sheet by about 28 |
| Gear | circle 34; centre (310, 333); #FAFAFB; shown only with edit permission |
| Share | circle 34; centre (364, 333) |
| Room title | x 19; centre y 384; 20 sp, 500; #1B1A29; ellipsis before the level panel |
| Chip line | centre y 408; chips h 17, radius full, horizontal padding 4–6; 11 sp |
| Category chip | Friends: bg #FEF0EF, text #E8767C. Chats: bg #E1FEF0, text #45B986 |
| Type chip / ID | grey chip bg #F8F9F9, text #A6A7AE; ID same text colour; 12 copy icon |
| Level panel | x 289–393, y 374–413; pale #F7FAFB; diamond about 34, centre x 309; "Exp Today" 10–11 sp; value cyan-blue; track about 40×2 |
| Role row | see §6 |
| Online card | x 19–189, y 566–620; radius 8; bg #F1FBF0; 1 dp border pale green; label 13 sp and value 15 sp 700 in #2EA874; chevron right |
| Members card | x 204–374, same size; bg #FFF6ED; pale amber border; text #D9812F |
| Fans / Region rows | centres y 654 and 708; label x 19, 13 sp, #9F9FA8; value right-aligned to x 374, 13–14 sp, #2E2D36; no dividers |
| Announcement label | centre y 771; muted |
| Announcement body | 13 sp / 17 line height, #2E2D36; preserve line breaks, Unicode and emoji |
| Footer | h 39; y 812–851; keep at least 8 above the gesture inset |
| Follow | x 15–189; white; 1.5 dp cyan border; cyan heart and bold label |
| + Join | x 204–378; fill #00CCF9; white bold label |
| Joined | x 15–378; bg #F6F7FA; grey #66666F 15 sp bold; not tappable as "join". Keep any existing leave-membership action in a menu |

Footer states: non-member → Follow + Join; following → "Following" with the same unfollow behaviour as today; member → Joined. While a request runs, disable the button and show a spinner. Revert on failure.

**Following a room and joining its membership are different from entering or leaving the live session.** Preserve the existing definitions.

## 3D. Minimised-room pill (R04)
[OBS proportions; absolute size EST]
- Capsule **200×56 dp**, white, full radius; shadow y 4, blur 16, black 12%.
- Room art: 40 circle, inset 8.
- Name: x about 58; grey #848484; 15 sp; one line, ellipsis.
- Exit: 30 cyan #01CCF9 circle with white power glyph, right inset 12; hit area 48.
- Tap body → return to the room without rejoining or restarting audio. Tap power → leave the live session; if this user is Owner, run §5.4 (confirm first).
- Draggable with the rules in §6B.4. Audio continues according to the current mic and speaker state. If the mic is live, show a 10 mic dot on the artwork [PROPOSED].

---

## 4. VOICE ROOM — exact replication (R05, R06, R07)

**Highest priority. Do not substitute a generic audio-room layout.** No card behind seats, no oversized host hero, no listener grid, no gradient control dock, no tabs, no extra floating action buttons.

### 4.1 Layers, back to front
1. Background theme.
2. Optional original decoration (non-interactive).
3. Header.
4. Seat stage.
5. Message feed.
6. Bottom control bar.
7. Sheets, banners, popups.

### 4.2 Themes
| Theme | Source | Construction |
|---|---|---|
| Charcoal | R06, R07 | Flat **#2A2B30**. No gradient, grid or art |
| Neon night | R05 | Base **#040420**; grid lines white 4–5%, cell about **34**; sparse 1–2 dp white specks at 20–50%; original neon sign behind the top-left seat area, about x 18–196, y 170–253; original neon decoration lower right about y 490–620; both dimmed so text stays readable |
| Blue night | R03 | Vertical gradient #002657 → #00367C; sparse cyan-blue dots and a few large faint circles |

Theme is room data. Seat geometry and controls do not change with theme.

### 4.3 Header

| Element | Spec (dp) |
|---|---|
| Back | white chevron, about 8×14; centre (21, 56); 48 hit area |
| Title capsule | starts x 35, y 41; h 32; radius full; fill #212227 on charcoal, black 15–25% on art. Plain room: width wraps, about 70 (x 35–106). Badged room: about 120, then the badge |
| Level diamond | about 18, cyan, white number; centre (56, 50). Only if the room has a level |
| Line 1 | room name; 13 sp bold; white; centre y 50; ellipsis |
| Line 2 | "Category ID: xxxx"; 9–10 sp; centre y 68; category white, ID white 55–60% |
| Badge | green shield about 22, centre (173, 56) (R05). Cyan follow pill about 30×22 with white heart in R03 |
| Minimise "–" | translucent 26 circle, centre about (306, 56); function [INF] |
| Online count | translucent pill/circle about 27, centre (339, 56); white 9–10 sp; opens member list. Matches the sheet's Online value in R01/R02 and R03 [OBS] |
| Overflow | three white dots, centre (368, 56) |
| Secondary chip | "Group" (R05) or event chip (R03); h 20; translucent dark; icon 12 + 10–11 sp; x about 40, centre y 88 |

Back = minimise and keep the session [PROPOSED; keep existing behaviour if different]. Leaving must always be an explicit action.

### 4.4 Seat stage

Use these centre points on the 393 width. Express x as a fraction of width so it scales.

**Seat sizes:** host/top seats **65 diameter**; standard seats **52 diameter**. Ring **1.3 dp**, gold **#DDBE8A** (antialiased in screenshots). Empty fill is black at about 6–8% over the background. Plus glyph: two 1.5 dp strokes, grey-white #A9AAB0; arm length about 21 on top seats, 17 on standard.

| Column | Centre x (dp) | Fraction |
|---|---|---|
| C1 | 47 | .120 |
| C2 | 141.5 | .360 |
| C3 | 251 | .639 |
| C4 | 346 | .880 |
| Top single | 196.5 | .500 |
| Top pair left | 140 | .356 |
| Top pair right | 252 | .641 |

| Row (centre y) | Without secondary chip (R06, R07) | With secondary chip (R05, R03) |
|---|---|---|
| Top seats | **140** | **160** |
| Top name | **202** | **221** |
| Standard row 1 | **271** | **290** |
| Standard row 2 | **358** | **378** |

Spacing at baseline:
- Standard row pitch: **87–88**; empty vertical gap about **35**.
- Edge margin outside C1 and C4: about **21**.
- Edge gap C1↔C2 and C3↔C4: about **42–43**.
- Middle gap C2↔C3: about **57**.
- Top pair: centre distance **112**, edge gap about **47**.
- The wider middle gap is intentional. Do not use equal spacing.

**Seat counts:**
- Intimacy seat off: 1 + 4 + 4 = **9** (R06).
- Intimacy seat on: 2 + 4 + 4 = **10** (R07, R05).
- If the existing app supports other capacities, keep them with the same seat style and report the layout for approval.

**Waveform connector:** thin 1.3 dp polyline in a heartbeat shape (short flat, small peaks, one tall spike, flat tail); grey-white 55–65% with a faint glow. Width about 34, height about 22, centred between a pair.
- R07 style: top pair only.
- R05/R03 style: top pair **and** pairs C1–C2 and C3–C4 on each standard row (lower rows confirmed in R05; R03 shows the upper standard row only). Never between C2 and C3.
- It is decorative or a pair link [INF]. **It is not a confirmed speaking indicator.** Keep it static.

**Name label:** centred under its seat; white; 11–12 sp, 600; max width about 90; ellipsis. Preserve user Unicode.
- Standard-seat names [PROPOSED]: 11 sp, max width 76, centre 36 below the seat centre; fits in the 35 gap without moving rows.

### 4.5 Seat states
| State | Appearance | Source |
|---|---|---|
| Empty | gold ring, plus | OBS |
| Occupied | avatar centre-cropped in circle, gold ring, name | OBS |
| Away ("Leave") | avatar under black 60% scrim; centred white "Leave", 13 sp; name stays | OBS. Meaning INF |
| Self muted | 18 dark badge with white mic-slash, lower-right | PROPOSED |
| Muted by moderator | same badge in red #FC5253 | PROPOSED |
| Speaking | 2 dp cyan ring outside the gold ring, pulsing scale 1.00→1.10, opacity .8→0, 900 ms; driven by real SDK audio level with about 300 ms release; static ring if reduced motion | PROPOSED |
| Locked | gold ring at 50%, lock replaces plus | PROPOSED |
| Reconnecting | 50% scrim with spinner | PROPOSED |

**About "Leave":** in R03 the viewer is a non-member (Follow/Join shown), yet the Owner's seat carries "Leave". So it is probably a **status of the seat holder (away)**, not the viewer's leave button [INF]. Verify against the existing app. Do not make this word a destructive button.

**Online indicators:** none are visible on seats. Show presence through the header count. A green 9 dot may be used in the member list [PROPOSED].

**Seat taps [PROPOSED unless existing]:** empty → "Take seat / Invite / Lock" according to permission; occupied → profile card with Send gift, Message, Follow, and permitted moderation actions; own seat → Mute, Leave seat. Seat claims are server-authoritative, so two users cannot hold one seat.

### 4.6 Message feed
- Begins below the stage: card top about **y 440** (R06). Ends 10 above the bottom bar. It scrolls independently; the stage stays fixed.
- System card: x **15–378** (R06 height about 159 for the long notice); radius **9**; fill **#212227**; padding about 10; use 20–30% black on art themes.
- Prefix: yellow bell (about 13) + "system:" in **#F5CF3D**. Body white 13 sp, line height about 19. Rules link in grey #75767B and tappable.
- Short messages wrap their content (R07: about x 15–318, h 28). Gap between messages **10**.
- On neon (R05), announcement and system text sit **without a visible card**; the topmost line fades out as it scrolls.
- System copy (original): "Welcome to {AppName} Voice Room. Sexual content, abuse and illegal content are not allowed. Protect your privacy and report violations. Read the Voice Room Rules." Keep existing legal copy if the app has it.
- User messages [PROPOSED]: same bubble, 28 avatar optional, sender name 11 sp muted with role chip, body 13 sp. Auto-scroll only when already at the bottom; otherwise show a "New messages" chip.

### 4.7 Bottom control bar (R06, R07)
Centre line **y 833** on an 873-high canvas: about **40 above the physical bottom**. In code: bar height 48, placed directly above the bottom inset. No bar background.

All circles **31 diameter** [EST], fill #212227; the two left controls sample lighter at their rim (about #424348), so keep them subtly visible.

| # | Control | x (dp) | Icon | Action |
|---|---|---|---|---|
| 1 | Speaker | centre 27 | white speaker with waves | toggle room audio; off = slash |
| 2 | Mic | centre 64 | grey mic with slash in R06 (muted or unavailable) | toggle mic when seated; unseated = disabled with toast |
| 3 | Input | x 85–235, h 31 | "Type…" #9D9EA3, 13 sp, left padding 12 | open keyboard |
| 4 | Emoji | centre 256 | white smiley outline about 18 | emoji panel |
| 5 | Gift | centre 293 | full-colour gift box about 22 (pink/orange) | gift panel |
| 6 | Chest/rewards | centre 330 | full-colour original chest about 22 (blue/gold) | existing reward or game feature; hide if none |
| 7 | More | centre 366 | four outlined circles in 2×2 | room tools sheet |

Centre pitch for 4–7 is about **36.6**. Make hit areas 36×48 here, as 48 wide would overlap. Below 360 width, shrink the input first (minimum 96); then move control 6 into More.

Mic on: white mic, no slash, plus the seat speaking ring when talking [PROPOSED]. Request microphone permission only when the user first takes a seat or unmutes. If denied, stay muted and offer a settings link.

**Keyboard open:** lift the input row above the keyboard; expand the input; replace gift, chest and More with a cyan Send; keep the stage in place and shrink the feed. On very short screens the keyboard may cover the lower seats; do not squash circles.

### 4.8 Panels not shown [PROPOSED]
Shared dark sheet: bg #212227, top radius 20, handle 36×4, title 16 sp bold, rows h 52, icons 22, dividers white 8%.

- **Room tools / overflow:** share, theme, announcement edit, seat count or Intimacy Seat toggle, lock seats, manage admins, report, minimise, leave room, end room (Owner only). Hide items without permission.
- **Room settings:** name, artwork, category, theme, announcement, entry rules, as currently supported.
- **Member list:** tabs "Online (n)" and "Members (n)"; Owner first, then Admins, then others; row h 60, avatar 44, name, role chip, trailing overflow; search; paginate.
- **Gift panel:** up to about 55% height; recipient avatar strip; 4-column gift grid with name and Gold price; selected = 1.5 cyan border; footer with balance, quantity, Send, and "Top up" → Gold Shop. Server validates balance and debits atomically; no duplicate sends on double tap.
- **Emoji panel:** replaces keyboard area.

### 4.9 Voice Room acceptance test
Render at 393×873 with a 34 top inset and overlay on R06 and R07 at 50% opacity. Seat centres, diameters, header and bottom controls should be within **±3 dp**. Do the same for R05 above its crop line. Fix drift before adding animation.

---

## 5. Owner and Administrator behaviour

### 5.1 Roles
- **Owner:** the room's original creator. Exactly one. Stored as `ownerId`. Does not change when the Owner leaves.
- **Administrator:** appointed by the Owner; role plus a permission set. Never becomes Owner automatically.
- **Member:** has joined the room's membership. **Visitor:** is present but has not joined.

Identify roles by server data, never by name, avatar, seat position or sender-supplied fields. An Admin sitting in the large top seat is still an Admin.

### 5.2 Permissions [PROPOSED defaults; map to any existing model]
| Action | Owner | Admin |
|---|---|---|
| Appoint, remove, edit admins | Yes | No |
| Mute or unmute-lock a member | Yes | `moderate_audio` |
| Remove from seat; lock seat | Yes | `manage_seats` |
| Kick or ban from room | Yes | `remove_users` (never the Owner or another Admin) |
| Delete chat messages | Yes | `moderate_chat` |
| Edit announcement | Yes | `edit_announcement` |
| Edit room name, art, theme | Yes | `edit_room` (off by default) |
| Keep room running without Owner | — | `host_room` (on by default) |
| Delete room, transfer ownership | Yes (only if supported) | No |

"Mute lock" must never switch a person's microphone **on** remotely.

An **authorised administrator** is a current Admin, connected to the live session, not banned, holding `host_room`.

**Manage Admins screen:** Owner opens from More or a member profile → pick member → permission switches → Confirm. Removal needs confirmation and takes effect immediately. Check every permission on the server, including calls to the voice provider. Hiding a button is not security.

### 5.3 Visual indicators
Use §6 chips in the role row, member list, profile card and chat sender line. The references show **no** role badge on a seat; keep R05–R07 seats clean. Acting-host status appears in the banner, not as a new Owner badge.

### 5.4 Owner departure
Separate these events: **minimise** (still present; nothing happens), **explicit leave**, **connection lost**, **end room**.

State machine (server-authoritative):
1. `LIVE_OWNER_PRESENT`.
2. Owner taps Leave. Dialog: "Leave room? Your admins can keep it running." If no authorised Admin: "No admin is here. The room will close in 60 seconds unless you or an admin return." Actions: **Leave**, **Cancel**; separate **End room for everyone** (destructive, second confirmation).
3. Connection lost: seat shows reconnecting; wait **30 s** before treating the Owner as gone.
4. Owner gone **and** at least one authorised Admin present → `LIVE_ADMIN_HOSTING`. **Do not end the room.** Audio, seats, chat and gifts continue. Release the Owner's seat, unless the existing product reserves it with the "Leave" state.
5. No authorised Admin → `CLOSING` for **60 s** with a visible countdown to everyone. An Owner or authorised Admin joining cancels it.
6. Countdown expires → `ENDED`: disconnect audio, disable controls, show "This room has ended" with **Back to rooms**. This ends the **live session only**; it does not delete the room, members, admins or history.

If several Admins are present, all keep their own permissions. For the banner, name the one with the earliest current-session join time. When that Admin leaves, select the next and update. When the **last** authorised Admin leaves, or loses `host_room`, while the Owner is away, apply the same 30 s disconnect grace where relevant, then step 5. An Admin's authority is not increased while hosting.

When the Owner returns, go to `LIVE_OWNER_PRESENT`, restore Owner controls and post "The Owner is back."

Run timers on the server. Make transitions idempotent and broadcast them with a version number. Late joiners receive the current state. If the existing app intentionally keeps empty or ownerless rooms open, report the conflict and ask before replacing steps 5–6.

### 5.5 Notification
- **Banner:** below header (about y 104), x 15–378, radius 10, #212227 at 95%, 1 dp gold border at 40%, yellow bell, white 13 sp, two lines max. It overlays the stage briefly; auto-dismiss after **6 s**.
- **Copy:** "The Owner has left. {AdminName} (Admin) is now managing the room."
- Also add a permanent **system message** in the feed.
- While hosting, keep a compact chip "Admin managing" in the secondary-chip slot without moving seats.
- Closing: "No admin is available. Room closes in 0:60." Use a persistent amber banner.
- Announce banners to screen readers. Send once per transition.

---

## 6. Administrator presentation (R02, R03)

It is a **flat horizontal avatar strip**. Do **not** wrap people in cards, borders or coloured panels.

| Property | Spec (dp) |
|---|---|
| Container | horizontal scroll, no scrollbar, directly on white |
| First centre | x 49 |
| Item pitch | **68–69**; item width about 66 |
| Avatar | **46** circle, centre-cropped, no ring or role overlay; centre y **465** |
| Name | centred, centre y **504**, 11–12 sp, 500, #21212C, one line, ellipsis |
| Name style | show user-chosen Unicode styles and colour (R03 shows an orange name, only if the app supports name colour) |
| Role chip | centred, centre y **520**, h about 13–15, radius full, padding 4; icon 10 + 2 gap; text 10–11 sp |
| Owner chip | bg **#FFF6DC**, text/icon amber **#E8A93A**, person-with-key/gear glyph, "Owner" |
| Admin chip | bg **#E5F8FF**, text/icon blue **#2F9BD6**, person-with-gear glyph, "Admin" |
| Gap to stat cards | cards start at y 566 |

Order: Owner first, then Admins in the existing or appointment order. Few items stay left aligned (R03). Overflow clips at the right edge to signal scrolling (R02). Tap → profile card. Show the roster even if people are offline; offline styling is not defined by the reference, so leave it unchanged. Loading: five skeleton circles. No Admins: show Owner only.

---

## 6B. Floating chat bubble [PROPOSED]

**No reference shows a chat bubble.** This design borrows R04's white capsule shadow and cyan accent, and R09's red badge. It is a different component from the minimised-room pill.

### 6B.1 Appearance
- **52** circle, white, shadow y 4, blur 14, black 14%.
- Centre: original 26 cyan #01CCF9 speech-bubble icon with two white lines. Optional: newest sender's 44 avatar with a 16 cyan chat mini-badge.
- Unread badge: #FC5253, 18 high, min 18, white 11 sp bold, 2 dp white border, top-right; "99+".
- Hit area at least 56. No text panel, bot face or expanding menu.

### 6B.2 Visibility
- Appears when the user is **outside a Voice Room screen** and has an unread chat or relevant message notification. A minimised room still counts as outside.
- Stays across Home, Voice Room list, Chats child screens other than the open conversation, Discover, Me, Ranking, Tasks and Friends.
- Hidden on: auth and onboarding, full Voice Room (use the existing room-chat entry there), Gold payment and upload screens, camera, picker, active call or game full-screen, dialogs, and while the keyboard is open.
- Hide when unread becomes zero.

### 6B.3 Tap
One unread conversation → open it. Several → open the chat inbox. A non-chat notification → its existing destination. Mark read only when the content is actually viewed.

### 6B.4 Drag
- Default: right edge, 12 inset, vertical about 65%.
- Tap versus drag threshold 8. While dragging: scale 1.06, stronger shadow, follow the finger anywhere inside safe bounds.
- Free placement anywhere in the allowed area; **no forced edge snapping**. Do not allow resting over reserved zones.
- Reserved: status/cutout, app bar, bottom nav and gesture inset, sticky buttons, input bars, minimised-room pill, promotion widget. If dropped there, animate (180 ms) to the nearest free point.
- Persist position as normalised x/y, shared across supported screens. Re-clamp after rotation, resize, insets or route change. Auto-position to avoid a screen's primary controls.
- A close target is optional: if built, drag-to-bottom dismisses until the next new message.
- Provide accessibility actions "Open chat", "Move to left or right", "Dismiss". Label: "Chat, {n} unread messages".
- No message preview text by default.

States: default, pressed (scale .96), dragging, unread, incoming (one 250 ms pop, no endless pulse), offline (keep last count).

### 6B.5 Implementation
- Mount **once** in the app's root overlay above navigation but below system dialogs and modals. Not one copy per screen. It needs **no** overlay permission.
- If "outside the room" must later include **outside the app**, use normal Android notifications and, where appropriate, the platform Bubbles API ([Android docs](https://developer.android.com/develop/ui/compose/notifications/bubbles)). The system controls availability and position, and users can disable bubbles, so keep notification fallback. Do not request "Display over other apps" without explicit product approval and policy review.
- Reuse existing push, socket and unread sources. No second chat backend.

---

## 7. Ranking, Tasks and Friends (R08)

### 7.1 Decision
R08 is **one coherent set**, not three competing styles. Use it for the three entry points. Do not repeat blobs throughout the inner pages; those use R09/R10 list styling, §6 avatars and R02 soft tinted cards.

| Source element | Use | Do not use for |
|---|---|---|
| R08 blob illustrations | the three entry points | list rows, backgrounds |
| R10 shortcut row | spacing and flat layout | — |
| R09 menu rows | tasks and friends lists | podium |
| R02 tinted stat cards | summaries | every row |
| R11 gradient | Gold reward amounts only if needed | tabs, page background |

### 7.2 Entry row
- White, no outer card or borders; height about 112; three equal columns, centred.
- Artwork box **68×64**; label 8 below, **15 sp**, 600, navy #2F334B, rounded sans; one line.
- **Ranking:** organic three-layer violet blob (#9049F8 with lighter translucent layers), inner masked image, gold crown #FDC22B tilted about −15° overlapping top-left, one violet four-point sparkle.
- **Tasks:** blue blob (#4A86F0–#7BB3FC), small offset circle left, white clipboard, blue clip, three grey dot-and-line rows, bold red tick #FA2934. The **red dot** #FC2C37 (about 12) is a **separate live layer**, shown only when a claimable or new task exists. Do not bake it into the image.
- **Friends:** teal blob (#25CDCE with translucent layers), inner masked image, teal sparkle.
- Inner images in R08 are examples: use licensed or original art, or a real user image only if that matches existing behaviour and privacy rules.
- Press: scale .96, 100 ms. Whole column is tappable.
- Under 340 width: art 60×56, label 13 sp.

### 7.3 Shared inner-page frame [PROPOSED]
- App bar 56: back, centred title 18 sp bold, white.
- Segmented tabs when switching among these three: x inset 16, h 40, track #F6F7FA, radius full; equal segments; selected white pill, navy 14 sp bold, soft shadow, 18×3 section accent underline; inactive #8A8C99. Accents: violet, blue, teal. Otherwise open each as its own page.
- Page white; horizontal margin 16; rows 64 min; avatar 46; primary 15 sp 600; secondary 12 sp muted; 1 px dividers inset to text.
- Only the existing data and filters appear. Examples below are optional if unsupported.

### 7.4 Ranking
- Existing period or type filters as small chips (h 30).
- Top three: order 2, 1, 3; avatars 56, 72, 56; thin silver, gold, bronze ring; one small crown on first; name and score. No large pedestals.
- Rank 4+: fixed rank column 28, avatar 46, name, score right-aligned with tabular numbers.
- Pinned "My rank" row at bottom in a pale violet surface #F6F1FD.
- Fewer than three entries: do not invent placeholders.

### 7.5 Tasks
- Optional summary tint card in pale blue #EEF5FF: completed/total and progress bar.
- Groups from existing data.
- Row card: white, radius 12, 1 dp #EEF0F4, padding 12, gap 10; 40 icon in pale blue circle; title; reward with coin; 4 dp progress.
- Button 76×32 pill: **Go** (blue outline), **Claim** (cyan fill), **Claimed** (grey, disabled), **Loading** spinner.
- Rewards are claimed once, server-verified.

### 7.6 Friends
- Search field h 40, #F6F7FA, full radius.
- Existing categories (e.g. Friends, Requests, Following) as underline tabs with teal indicator.
- Row: avatar 46, presence dot 10 only with real presence data, name, status; trailing Message or Add pill, h 30.
- Requests: Accept filled teal, Decline neutral.
- Block, remove and report stay in overflow with confirmation.

Every page needs loading skeleton, empty state with one action, error with Retry, offline state and pagination.

---

## 8. Gold Shop and QR payment (R11, R12)

> ### 8.0 RELEASE BLOCKER: app store billing policy
> Google's [Payments policy](https://support.google.com/googleplay/android-developer/answer/10281818?hl=en) says virtual currency sold in a Play-distributed app generally must use **Google Play Billing**. India allows an [alternative billing system **alongside** Play Billing](https://support.google.com/googleplay/android-developer/answer/13306652?hl=en), with Play Console enrolment, user choice through Google's APIs or UX rules, PCI DSS compliance certification, transaction reporting and a service fee (checked 26 November 2026).
> **A standalone "scan this QR and upload a screenshot" purchase must not be shipped in a Google Play build on the assumption that it is allowed.**
> Before enabling it: (1) ask the product owner how the app is distributed; (2) for Google Play, keep Play Billing and add the QR route only if it is approved under the alternative billing programme's requirements; this document does not establish that a manual QR flow qualifies; (3) put the QR flow behind a **server-controlled feature flag, default OFF**; (4) re-check current policy at release. Other app stores have their own rules. Preserve existing payment integrations.

### 8.1 Gold Shop layout (R11)
| Element | Spec (dp) |
|---|---|
| Page | white #FEFEFE |
| Back | grey #6C6B71 chevron about 10×18; centre x 22, y 31 in the R11 canvas |
| Title | "Gold Shop", centred, 19 sp bold, #0A0911, same line |
| Balance | label x 16, centre y 72, 15 sp; coin 22 and number right, inset 11 |
| Grid | 3 columns; x ranges 10–127, 141–256, 269–384; width about **116**; column gap **13** |
| Cards | row 1 y 121–280, row 2 y 293–449; height **156–159**; radius **11** |
| Card fill | diagonal: amber #F9C039 top-left → orange #FF822E → coral #FE6943 → pink #FC577F bottom-right; soft pink shadow |
| Bonus tag | top 6, left flush with small inset; h 23; cream #FEEB97–#FDF59E; radius mostly rounded on right; orange-red #D55310 12 sp |
| Art | original coin stacks growing by tier, sparkles; zone about 50 high |
| Quantity | white 15 sp bold; centre about 97 from card top |
| Price pill | inset 9; h **38**; full radius; white; orange #F06E09 17 sp bold; centre about 132 from top |
| Special card | cream "Gift Broadcast" label left and chest art right, only if the package includes that benefit |
| Notes | start about y 485; x 15; 11–12 sp / 16; #6B6974; paragraph gap 7 |

R11 packages, **visual examples only**:
| Gold | "Extra Gold" tag | Price |
|---|---|---|
| 300 | 60 | ₹49 |
| 600 | 120 | ₹99 |
| 1800 | 360 | ₹299 |
| 3000 | 600 | ₹499 |
| 10000 | 2000 | ₹1299 |
| 50000 | 10000 | ₹5999 |

IDs, prices, quantities, bonuses and benefits come from the existing configuration. The images do not say whether "Extra" is included in the quantity or added to it. **Use the server's `totalGold` and show it on the payment screen; do not calculate it on the client.**

Notes copy (adapt to real policy): (1) If Gold does not arrive, contact customer support. (2) Private Gold trading and unofficial recharge are prohibited and may lead to account action. (3) Under 18? Get consent from a parent or legal guardian and spend responsibly. This notice does not replace any age or consent controls that the app or law requires.

**Selected state [PROPOSED]:** whole card is tappable; on press scale .97; selected for about 150 ms with a 2.5 white inner border, 2 cyan outer ring and check badge 20. Then create the order and open payment. Disable double taps. Show a skeleton, and error with Retry if packages or balance fail to load; never show a fake zero.

With long prices or font scale above 1.15, use 2 columns.

### 8.2 Payment screen layout (R12)
| Element | Spec (dp) |
|---|---|
| App bar | back x 23, "Gold Purchase" centred 18 sp bold #191D25, coin + balance right; centre y 28 in R12 canvas |
| Summary banner | x 10–383, y 62–139 (373×77), radius 13; gradient #FF9422 → #FF8235 → #FE3BA4 left to right |
| Banner contents | coin art about 62 left; 1 dp white 50% divider at x about 105; title "{base} Gold" 18 sp bold white; subtitle "+{bonus} bonus · {totalGold} total" using server wording; white price pill about 68×40, "₹{amount}" orange-red 20 sp bold |
| Main card | x 12–381, starts y 154; white, radius 14, soft shadow |
| Scan pill | x 52–341, y 168–209; bg #FEE9CA→#FFE0C8; orange shield-check 26; "Scan QR Code to Pay" #D54F20 15 sp bold |
| QR plate | **257×257**, x 68–325, y 222–479; centred; white surround and quiet zone |
| Divider | centre y 516; thin peach lines; 34 peach circle, widened into a pill for "AFTER PAYING" |
| Upload button | x 21–372, y 541–595 (h **54**), radius 15; gradient #FEAA27 → #FE5B58 → #FF4983; image icon, bold white "Upload Payment Screenshot", chevron |
| Instructions card | x 12–381, starts y 618; bg #FEF3EF; peach 1 dp border; radius 15; info icon, orange 15 sp bold heading; three 19 numbered circles #FC4604; text 13 sp #3D3F47 |

**Required addition [PROPOSED]:** between scan pill and QR, centred: **"Amount to Pay: ₹{amount}"**, 20 sp, 800, #D94F1B. Shift following content down about 34 and let the page scroll. Keep the banner price too.

Mismatch warning directly under the QR (static mode):
> **Enter exactly ₹{amount} in your UPI app.** This QR does not set or lock the amount. Check the amount and payee name before paying. A different amount will not be credited automatically.

Also show the verified **payee name**, order reference, "Copy amount", and a link to payment help. If the user backs out and picks another package, show "You selected ₹{new}. If you already paid for ₹{old}, submit proof to that order. Do not pay again."

R12 instructions, revised: (1) Scan the QR in any UPI app **that accepts it**, check the payee name, and enter exactly ₹{amount} if blank. (2) Complete payment; save a screenshot showing amount, date, status and UTR. (3) Return, upload it and enter the UTR. Gold is added only after verification.

**Same-phone problem:** most people cannot camera-scan their own screen. Offer **Save QR** (so they can import it in a UPI app that supports gallery scanning) and **Copy amount**. Persist the order so it survives app switching and process death.

### 8.3 QR asset
- The product owner supplies `payment_qr.png` separately. Use it **unchanged**: no redraw, recolour, crop, AI upscaling, filter or added logo. Scale uniformly without lossy recompression; keep its quiet zone. Do not extract a QR from R12.
- If it is missing, show "Payment unavailable". Never ship a sample QR.
- **Finding about the R12 mockup:** its QR decodes as a UPI link containing a payee address and payee name and **no amount (`am`) parameter**. It therefore does not pre-set an amount. It decoded in the analysis test only after colour inversion (light modules on a darker field), using one decoder. That does not prove UPI apps will fail, but compatibility must be tested.
- This says nothing certain about the separately supplied file. **Decode that file, confirm the payee with the owner, and test it with the main UPI apps** (e.g. Google Pay, PhonePe, Paytm, BHIM) by camera and gallery import. If it fails, ask the owner for a new official dark-on-light QR.

### 8.4 Static versus dynamic
The [UPI linking specification](https://www.labnol.org/files/linking.pdf) (a third-party-hosted copy of an older version; confirm against current NPCI and provider documents) says the amount is **editable when `am` is absent**. `mam` can permit amounts above a minimum.

| | A. Static QR | B. Provider-generated dynamic QR |
|---|---|---|
| Source | supplied image | PSP or payment gateway order API |
| Amount | typed by user; not enforced | order amount in payload; confirm lock behaviour with provider |
| Order matching | UTR + reconciliation | provider order/transaction reference |
| Confirmation | manual or bank reconciliation | signed webhook or server status query |
| Screenshot | supporting evidence only | normally unnecessary |

- Showing "₹49" above a static image **does not change or enforce** the QR amount.
- A static QR that contains `am` is fixed to one intended amount: show it only for that exact package, or reject the configuration. Do not assume every UPI app locks the field.
- Do **not** create "dynamic" payments by editing the supplied QR or appending `am` to a personal or unapproved UPI ID. Use B only through the existing or an approved merchant integration. Adding `am` alone does not prove payment.

### 8.5 Flow
1. User picks a package. Client sends only `packageId` plus an idempotency key.
2. Server creates an order with an immutable snapshot: amount, currency, base Gold, bonus, total Gold, QR mode and version, expiry.
3. Screen shows the snapshot. The user pays outside the app and returns.
4. Upload sheet: pick image through the system photo picker (no broad storage permission) → preview with Replace/Remove → **UTR / transaction ID** field (follow the provider's format; commonly 12 digits for UPI) → paid amount and date → checkbox "I paid this order" → **Submit for verification**.
5. Server stores proof privately and marks the order pending.
6. Verification against **actual bank or provider records**, not the image.
7. Approval credits Gold once, in one database transaction.

Order states:

`CREATED → AWAITING_PAYMENT → SUBMITTED → PENDING → APPROVED | REJECTED`

Also: `NEEDS_INFO ↔ PENDING`, `EXPIRED`, `CANCELLED`, `REFUNDED/REVERSED`. "Upload failed" and "submit failed" are transport errors and **not** payment rejection. Expiry must not discard a genuine late payment: let the user submit it for review.

| State | Screen (icon, title, body, actions) |
|---|---|
| Uploading | progress; "Uploading proof"; keep form data; Cancel |
| Submit failed | red alert; "Couldn't submit"; "This does not tell whether your payment succeeded. Don't pay again." Retry |
| Submitted/Pending | amber clock; "Verification pending"; amount, order ID, masked UTR, time; View status, Support |
| Needs info | amber alert; reason; Re-upload |
| Approved | green check; "Payment approved"; "{totalGold} Gold added"; new server balance; Done |
| Rejected | red cross; "Payment not approved"; specific safe reason; Fix and resubmit, Support. If money was debited, say not to pay again and to contact support |
| Expired | grey clock; "Order expired"; Submit proof if already paid, or new order |

Status layout: centred 72 icon, title 20 sp bold, body 14 sp, details card #F6F7FA radius 12, full-width 48 button. Include purchase history so status is reachable after restart. Push or in-app notification on decision; always refetch before showing success.

### 8.6 Data and security
Adapt to existing schema. Do not drop or rename existing fields.

`gold_orders(id, userId, packageId, amountPaise, totalGold, status, qrMode, qrVersion, utr, proofKey, proofHash, reviewReason, reviewedBy, verificationRef, createdAt, submittedAt, decidedAt, creditedLedgerId)`

Endpoints (illustrative): create order; get own order/history; upload proof; submit; admin queue; approve; reject; request information.

Required:
- Integers for money (paise) and Gold. Never trust client price, Gold, user ID or status.
- Clients cannot write balances, ledger or approval status. Enforce with server authorisation and database rules.
- One credit per order: unique ledger constraint on order ID, transactional status change.
- Unique normalised UTR per payment rail among accepted transactions, enforced atomically. A resubmission may reuse its own UTR. Route conflicts to review; a stranger's earlier claim must not permanently block the real payer.
- Flag repeated image hashes. A different hash is not proof of authenticity.
- Match **received** amount, payee, reference and time against the statement or provider. Wrong amount → no automatic credit; use support or refund process.
- Validate file type by content; accept JPG, PNG, WebP; limit size (suggest 8 MB); strip metadata; private storage; short-lived signed URLs; retention policy.
- Rate limits; reviewer roles separate from room admins; audit every decision.
- Room Owners and Admins have **no** payment approval rights.
- If no reviewer or reconciliation tool exists, build a protected review queue or leave the feature disabled. Never auto-approve. OCR may assist a reviewer but cannot approve.

---

## 9. Design system

### 9.1 Colour tokens [EST]
| Token | Hex | Use |
|---|---|---|
| primary | #00CCF9 | primary action, room accent |
| nav-active | #39EDF3 | filled active nav icon |
| gold-ring | #DDBE8A | seats |
| system-yellow | #F5CF3D | system prefix |
| commerce-amber | #F9C039 | shop gradient |
| commerce-orange | #FF822E | shop and banner |
| commerce-coral | #FE6943 | card middle |
| commerce-pink | #FC577F | card end |
| banner-magenta | #FE3BA4 | R12 banner end |
| price | #F06E09 | shop price |
| payment-text | #D94F1B | amount and headings |
| bg-light | #FFFFFF | light pages |
| surface-subtle | #F6F7FA | inactive surface |
| surface-round | #FAFAFB | circular buttons |
| surface-peach | #FEF3EF | instructions |
| bg-room | #2A2B30 | charcoal room |
| surface-room | #212227 | room cards |
| surface-room-raised | #424348 | control rim |
| bg-neon | #040420 | neon room |
| text-primary | #1B1A29 | titles |
| text-body | #21212C | rows |
| text-muted | #9F9FA8 | labels |
| text-on-dark | #FFFFFF | room |
| text-dark-muted | #9D9EA3 | room placeholder |
| border | #F1F1F3 | dividers |
| online fg / bg | #2EA874 / #F1FBF0 | |
| members fg / bg | #D9812F / #FFF6ED | |
| owner fg / bg | #E8A93A / #FFF6DC | |
| admin fg / bg | #2F9BD6 / #E5F8FF | |
| error/badge | #FC5253 | |
| success | #2EA874 | |
| pending | #F59A2E | |
| violet / task-blue / teal | #9049F8 / #4A86F0 / #25CDCE | R08 only and matching accents |

Small anti-aliased text sampled from JPEGs reads muddy, so foreground tokens are cleaned estimates. Compare visually.

### 9.2 Gradients
- Shop card: 150–160°, #F9C039 0%, #FF822E 30%, #FE6943 65%, #FC577F 100%.
- Payment banner: 90°, #FF9422, #FF8235 50%, #FE3BA4.
- Upload: 90°, #FEAA27, #FE5B58 50%, #FF4983.

### 9.3 Spacing, shape, elevation
- Spacing: 4, 8, 10, 12, 16, 20, 24. Where §3, §4 or §8 give positions, they override the scale.
- Radius: progress/pills full; stat card 8; room system card 9; shop card 11; task card 12; banner 13; main/instruction card 14–15; upload 15; sheet 20; avatar circle (Me avatar 22).
- Elevation: E0 flat (lists, role strip); E1 y2 blur8 black 6% (cards); E2 y4 blur16 black 12% (floating); sheets y−4 blur20 black 12%.
- Glass: translucent dark capsules only. The references do not show clear backdrop blur, except the blurred Me header image. Do not add glassmorphism.
- Borders: 1 dp surfaces; 1.3 seat ring; 1.5 outlined button.
- Opacity: disabled 40–50%; dim for new modal sheets black 40%.

---

## 10. Typography and icons

### 10.1 Font
The exact family **cannot be identified reliably** from these images. UI text looks like a clean humanist sans; R08 labels look more rounded. If the app has a licensed similar font, keep it. Otherwise try **Figtree** for UI and **Nunito** for R08 labels [EST], with Android system fallback. Compare against references before adopting.

User names use Unicode small caps, blackletter, maths italic and symbols (R01–R03, R10). These are characters typed by users, not an app font. Keep Noto/system fallbacks, never strip them, truncate by grapheme, and sanitise bidi control abuse. Give screen readers a sensible name.

| Style | sp / line | Weight | Tracking |
|---|---|---|---|
| Profile name | 21 / 26 | 700 | 0 |
| Room sheet title | 20 / 26 | 500 | 0 |
| Page title | 19 / 24 | 700 | 0 |
| Section/banner title | 18 / 23 | 700 | 0 |
| Price | 17 / 22 (banner 20 / 25) | 700 | 0 |
| Menu/body large | 15–16 / 21 | 400 | 0 |
| Body | 13 / 18 | 400 | 0 |
| Primary button | 15 / 20 | 700 | 0 |
| Shortcut label | 12 / 16 | 500 | 0 |
| Seat/role name | 11–12 / 15 | 500–600 | 0 |
| Chip, nav, caption | 10–11 / 14 | 400–600 | 0 |
| Room header ID | 9–10 / 12 | 400 | 0 |

Use sp. At large font scales, allow wrapping and scrolling; fixed-size badges and header may cap scaling only if full text remains accessible elsewhere.

### 10.2 Icons
- Utility icons: original SVG or Android vectors, 24 viewbox, rounded caps and joins, about 1.8–2 stroke. White in rooms, navy in lists.
- Me list icons: navy outline plus cyan accent.
- Reward, commerce and entry art: soft glossy or layered colour illustration.
- Do not mix several icon libraries or use emoji as UI icons. Emoji in user text stays.

---

## 11. Component specifications

| Component | Variants and size | States |
|---|---|---|
| PrimaryButton | cyan pill, h 39–48 | default, pressed (8% darker), loading, disabled |
| OutlineButton | white, 1.5 cyan | same; Following |
| GradientButton | h 54, r 15 | uploading, disabled |
| CircleButton | 31 room, 34 sheet | default, pressed, toggled, disabled |
| Chip / RoleChip | h 13–20, full | category, type, owner, admin |
| Avatar | 28, 40, 46, 52 seat, 65 host, 72 podium, 85 profile | loading, fallback initial, away |
| Seat | host/standard | §4.5 |
| SystemMessage | wraps to content; full max width | card/plain by theme |
| StatCard | 170×54 | online, members, loading |
| ListRow | 62 Me; 64 Friends | default, pressed, value, alert |
| GoldPackageCard | about 116×158 | default, pressed, selected, loading, unavailable |
| SegmentedTabs | h 40 | selected, unselected, badge |
| BottomNavigation | 62 + inset | active, inactive, count, dot |
| BottomSheet | light/dark, r 20 | open, drag, loading, error |
| Dialog | width min(320, screen−48), r 16, padding 20 | confirm, destructive; actions 48 high |
| InputField | room 31 visual; forms 48, r 12 | empty, focused (cyan border), error with text, disabled |
| Toast/Banner | r 10 | info, success, warning, error |
| FloatingChatBubble | 52 | §6B |
| MinimisedRoomPill | 200×56 | live, muted, reconnecting |
| EmptyState / ErrorState / Skeleton | shared | all data pages |

---

## 12. Navigation and interactions

| Trigger | Result |
|---|---|
| Bottom tab | existing destination; preserve each tab's stack and scroll |
| Me header | edit/profile detail |
| VIP, Shop, PLAY Show, My Home, menu rows | existing destinations; keep Shop distinct from Gold Shop if they differ today |
| Ranking / Tasks / Friends | respective page |
| Room list item | existing enter flow |
| Room title capsule | info sheet |
| Online count / Online card | member list, Online tab |
| Members card | member list, Members tab |
| Header badge / heart / secondary chip | existing family, follow, group or event feature |
| Gear | room settings (permitted only) |
| Share | system share sheet with existing deep link |
| ID copy icon | copy + toast |
| Rules link | rules page; return without leaving room |
| Minimise / Back in room | minimised pill |
| Chat bubble | §6B.3 |
| Gold balance or gift Top up | Gold Shop |
| Package → payment → status | §8 |

System Back order: close keyboard → close dialog or panel → close sheet → minimise room or go back. During proof upload, confirm before leaving.

Motion: press 100 ms; sheet 220–260 ms ease-out; seat-layout change 200 ms; banner fade 180 ms. Respect reduced motion.

**No dead controls.** Every visible control must work, show a clear disabled reason, or be hidden.

---

## 13. Responsive and accessibility requirements

- Test widths **320, 360, 393, 412, 430** and short and tall heights, in densities hdpi to xxxhdpi.
- Edge-to-edge with real status, cutout, navigation and keyboard insets. Never hard-code the reference status bar.
- Room: x positions use the fractions in §4.4. Scale seats by `min(width/393, 1.10)`. At 320 keep standard seats at least 44. If height is under 700, scale stage vertical spacing down to no less than 0.88 and shrink the feed; do not overlap names or controls.
- Wide screens, foldables and landscape: centre a phone-width stage with max 480; fill background to edges. In short landscape, place stage and chat side by side if the app supports landscape.
- Sheets, payment and shop scroll. Shop: 2 columns below 340 or at large font. QR: `min(257, width−72)`, never distorted; if it drops below 220, offer full-screen zoom.
- Touch targets: 48 where room allows (exception: bottom-bar cluster, §4.7).
- Contrast: aim for 4.5:1 normal text. Several reference combinations are weak: white on cyan, grey labels, tiny chip text, white on amber. Keep hues, darken **text** such as muted labels to about #6F7180, and on cyan or amber use bold large text with a subtle darker shade where contrast still fails. List these changes for the owner to approve.
- TalkBack: label every icon; seat label includes number, occupant, role, mute and speaking state; announce payment and room state changes. Never use colour alone for status.

---

## 14. Assets and mapping

| Asset | File [suggested] | Type | Refs | Source |
|---|---|---|---|---|
| UPI QR | payment_qr.png | original raster, unchanged | R12 position | **supplied separately by owner** |
| App logo/name | brand_logo.svg | vector | R05, R09 | owner |
| Neon sign, balloons/decor | room_neon_sign.webp, room_decor.webp | transparent raster or vector | R05 | original |
| Grid and specks | — | code-drawn, fixed seed | R05, R03 | build |
| Seat ring, plus, scrim | — | native shapes | R05–R07 | build |
| Waveform | ic_seat_wave.svg | SVG | R05, R07 | recreate generic line |
| Level diamond, shield badge | ic_level.svg, ic_room_badge.svg | SVG | R05 | original |
| Header and room icons | back, minimise, more, group, event, heart, speaker, mic/off, emoji, grid, bell | SVG/vector | R03, R05–R07 | original/licensed |
| Gift, reward chest | ic_gift_color, ic_reward_chest | SVG or 3× WebP | R06 | original |
| Sheet icons | settings, share, copy, role_owner, role_admin, chevron, heart, plus, power | SVG | R01–R04 | original/licensed |
| Me shortcuts | vip, shop, play_show, my_home | 3× WebP or SVG | R10 | original |
| Me menu icons | moments, stats, visitors, invite, badge, contributions, language, parental, help, security, settings | SVG | R09 | original/licensed |
| Nav icons | five, with active/inactive | SVG | R09 | original/licensed |
| R08 entry art | entry_ranking, entry_tasks, entry_friends | transparent 3× WebP/PNG, ≥204×192 | R08 | owner-supplied licensed art or original recreation of composition; dot excluded |
| Gold coin | ic_gold.svg | SVG | R11, R12 | one original design |
| Coin stacks, chest, sparkles | gold_tier_1…6 | transparent 3× WebP | R11, R12 | original |
| Shield, image, info icons | payment vectors | SVG | R12 | original/licensed |
| Avatars, room art, name text | runtime | user content | R01–R10 | existing storage |
| Promotion art | runtime | campaign content | R09, R10 | existing campaign |

Native UI, not images: all text, prices, buttons, cards, gradients, tabs, chips, nav, sheets, progress bars, badges and floating containers. **Never ship screenshots as backgrounds** or crop assets from R01–R12.

If final art is unavailable, use a clearly marked placeholder in development and list it as a release gap. Do not substitute random icons.

Unchanged assets: supplied QR, owner's logo, user uploads (apart from display cropping and standard resizing).

---

## 15. Preserve existing functionality

Must keep: authentication and sessions; user IDs; profiles; voice transport and audio routing; seats and room membership; chat; gifts and balances; friends, tasks and ranking logic; notifications; deep links; analytics; existing payments; localisation; moderation, blocking, reporting, parental controls and security settings.

Rules:
- Presentation changes first. Change business logic only for §5, §6B, §8 or a documented necessity.
- No destructive migration. Database changes are additive and reversible, with backup and rollback.
- No mock data, fake counts, fake online users or fake success in production.
- Do not change API contracts without backward compatibility.
- Keep secrets server-side.
- Put room redesign, owner continuation and QR payments behind separate flags.
- If a requirement needs missing backend support, say so. Do not fake it in the UI.

---

## 16. Technical implementation order

1. **Audit:** screen map, feature map, risks, baseline screenshots and tests. Report before large edits.
2. **Tokens and primitives:** §9–§11 in one theme module. No scattered hex values.
3. **Voice Room static layout:** one reusable `SeatStage` driven by `layoutConfig`, `theme`, `intimacyEnabled`. Pass the §4.9 overlay test.
4. **Connect room data:** reuse existing session service; never reconnect audio because the UI re-rendered, minimised or opened a sheet.
5. **Sheet, role strip, panels.**
6. **Role permissions and owner state machine** on server, then UI. Suggested snapshot: `{roomId, sessionId, state, ownerId, ownerPresence, hostingAdminId, closingAt, version}`. Events: role changed, presence changed, room state changed. Clients ignore stale versions and resync after reconnect.
7. **Minimised pill and chat bubble:** root overlay with a shared reserved-zone registry.
8. **Me, nav, Ranking/Tasks/Friends.**
9. **Gold Shop.** Then payment states, ledger and review. Keep QR flag off until §8.0 and §8.3 are cleared.
10. **QA and staged release.**

For each phase report files changed, behaviour preserved, tests run, results and open questions.

### 16.1 Open decisions for the product owner
| Decision | Safe default until answered |
|---|---|
| Distribution and approved payment route | QR flag OFF |
| Official QR and payee name | payment unavailable |
| Who verifies against bank/provider records | no credit; QR flag OFF |
| Does "Extra Gold" add to the quantity | use existing server value |
| App name and original art | placeholders; not releasable |
| Disconnect grace and closing countdown | 30 s / 60 s, server-configurable |
| Meaning of "Leave" and "–" | away status / minimise, after checking existing behaviour |
| Chat bubble outside the app | in-app only |

---

## 17. Testing and QA

### 17.1 Visual
Compare screenshots with R01–R12 at matched width, applying §0.4. Room and structural positions ±3 dp; other major elements ±4 dp. Check every theme, long and Unicode names, 0/1/many admins, 0/99+/very large counts, long announcements, missing images.

### 17.2 Voice Room
9 and 10 seats; toggle while occupied (never silently remove the partner: ask the Owner and move them to audience); simultaneous seat claim; mic permission allow/deny/revoke; speaker; Bluetooth and headset switch; phone call interruption; background and restore; network loss; keyboard; every control.

### 17.3 Owner/Admin
| Case | Expected |
|---|---|
| Owner minimises | no departure |
| Owner leaves, authorised Admin present | room continues; one banner and system message |
| Admin lacks `host_room` | does not keep room open |
| Owner drops, returns within 30 s | no departure notice |
| Two Admins; displayed host leaves | next one shown; room continues |
| Last authorised Admin leaves, Owner away | 60 s countdown |
| Admin or Owner returns in countdown | countdown cancels |
| Countdown expires | session ends for all; room record remains |
| Admin tries Owner-only API directly | refused |
| Admin removed or permission revoked live | immediate effect |
| Simultaneous departures; stale events; server restart | one consistent state |

### 17.4 Overlays
Drag, tap threshold, persistence, rotation, keyboard, insets, route changes, overlap with sticky buttons, promo and room pill, multiple unread, zero unread, logout (clear badge and position data tied to the account), blocked sender, notification permission denied.

### 17.5 Payments
Every package shows its own amount; changed config; double taps; app killed while in UPI app; invalid, huge or wrong file; failed upload and retry; duplicate UTR; reused screenshot; wrong amount; screenshot of a failed payment; forged screenshot; approve twice or concurrently (one credit); reject; late payment; refund; another user's order ID or proof URL (refused); client-tampered amount or status (refused); offline; feature flag off. **No path credits Gold from upload alone.** Test the QR with real UPI apps; any live-money test needs the owner's explicit approval, payee confirmation and a small agreed amount.

### 17.6 General
Regression test everything in §15; unit tests for state machines and ledger; integration tests for permissions; low-end Android; Android versions the app currently supports; TalkBack; font 130% and 200%; reduced motion; scrolling and animation performance.

---

## 18. Final checklist

**References and design**
- [ ] All 12 images attached and checked
- [ ] §0.4 deviations applied; no third-party or screenshot assets shipped
- [ ] Tokens, type, icons and components consistent

**Voice Room**
- [ ] Overlay test passes for R05–R07
- [ ] 65/52 seats, unequal column gaps, correct rows
- [ ] 9/10-seat variants and correct waveform placement
- [ ] Header and seven bottom controls aligned and working
- [ ] Speaking indicator driven by real audio
- [ ] Minimise keeps one session

**Roles**
- [ ] Flat role strip matches R02/R03
- [ ] Owner and Admin distinct; permissions enforced on server
- [ ] Continuation, notification and no-admin ending tested

**Other screens**
- [ ] Me screen and bottom nav
- [ ] Room info sheet states
- [ ] Ranking, Tasks, Friends consistent with R08
- [ ] Chat bubble draggable, compact, clear of key controls

**Gold**
- [ ] Billing policy and distribution cleared in writing; otherwise QR flag OFF
- [ ] Official QR unchanged, payee confirmed, apps tested
- [ ] Exact amount and static-QR warning visible
- [ ] All payment states built
- [ ] Verification against bank/provider records; single ledger credit

**Release**
- [ ] No dead buttons; responsive and accessibility tests pass
- [ ] Existing features pass regression
- [ ] Unverified assumptions and unfinished items reported

---

### Instruction to the AI Builder
Start with the §16 audit. Treat [OBS] as visible fact, [EST] as measurements to tune against the images, and [INF] and [PROPOSED] as assumptions to check against the existing app. Do not replace the reference layout with your own design. Do not report a feature complete until its real behaviour has been tested.

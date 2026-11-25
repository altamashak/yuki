# APP_COMPLETE_BUILD_MASTER_PROMPT

**Audience:** an AI App Builder with file-system, shell, package-install, app-run and (ideally) image-generation access.
**Input you receive:** this file, the owner's existing project (ZIP or folder), and a separate **Icons PDF** containing the actual icon artwork for the app (see §6A).
**Your job:** BUILD. Modify the project, generate the assets, implement every screen and interaction, run the app, test, compare, and fix. A plan, report or list of recommendations is a failed result.
**You will not receive the original screenshots and must not ask for them** (if reference screenshots happen to be present inside the project folder, use them as an additional check, never as a reason to stop). Everything needed is written below. Where a detail was not clearly identifiable, it carries a confidence tag:

- **[H]** high: clearly visible and consistent
- **[M]** medium: visible but estimated (colours, sizes)
- **[L]** low: inferred or not shown; use the stated best interpretation and mark the code `// INFERRED`

Do not ask the owner basic design questions. Choose the stated interpretation, mark it, and continue.

---

## 0. SKILL-REPOSITORY STATUS (what was actually read)

| Repository | Status |
|---|---|
| `ceorkm/mobile-app-ui-design` | `SKILL.md` **read in full** (via a CDN mirror of the repo's main branch). Its `references/industry-conventions.md` was **not** read. Guidelines are integrated in §10.1. |
| `JaimeJunr/claude-code-frontend-skills` | **Not read.** GitHub blocked automated access and no mirror of its files could be retrieved. Only the skill names were seen: `design-taste-frontend`, `emil-design-eng`, `animate`, `find-animation-opportunities`, `prototype`, `verify`. Public descriptions of similarly named "taste" skills from other repositories were seen, but they are **not** confirmed to match this repository, so none of their content is presented as this repo's. §10.2 contains your obligations. |
| Additional skill files | None were attached to the request. |
| Icons PDF | **Not seen by the author of this prompt.** Its contents, page layout and whether it is vector or raster are unknown. §6A tells you how to inspect it, extract the real assets and match them to the UI. |

**You must:** clone/read both repositories yourself (`git clone` or the platform's skill-install mechanism), open every `SKILL.md` and reference file, and follow them within the precedence rule in §10.3. If you cannot access either, state it in your final report and continue with the rest of this document. Never claim to have used a skill you did not read.

---

## 1. APPLICATION OVERVIEW

A mobile social + live voice-room app. Brand text on screen: **"WePlay"** (feed tab label, voice-room system notice) and **"Yuki"** (profile-setup screen heading and note) [M]. Use each string exactly where specified; do not unify.

Modules with reference designs: social feed, onboarding profile setup, chats list + stories, 1:1 chat with attachment tray, video call, voice-room list, create room, in-room (dark), room info sheet, room settings, admins list, select-admin sheet, user profile popup.

**Out of scope: Login / Sign-in / Authentication.** Do not design, restyle, rebuild, replace or add any login, sign-in, OTP or authentication UI. The login process and functionality that already exist in the project stay exactly as they are. Treat the existing login flow as a black box that hands off to the first in-scope screen.

Modules **without** reference designs (Discover, Me, user profile and linked destinations) are specified in §7.4. First check whether the existing project already contains them; if so, keep their structure and logic and restyle them with this document's tokens, components and the Icons PDF. Build from the §7.4 inference only what is missing [L].

Primary language of UI strings: English. User content includes Bengali, Kannada, Japanese, emoji and Unicode "fancy text"; all must render.

Currency/units: coin balance (gold coin icon), one promo priced "₹ 49".

---

## 2. SCREEN INVENTORY (17 designs)

| ID | Screen | Theme |
|---|---|---|
| S1 | WePlay home feed | Light |
| S2 | Complete Your Profile ("Yuki") | Light, purple accent |
| S3 | Video call | Full-bleed video + dark translucent controls |
| S4 | Chats list + stories | Light |
| S5 | Chat conversation (+ attachment tray open) | Light |
| S6 | Voice Room list: Related > Recents | Light, cyan |
| S7 | Voice Room list: Related > Following | Light, cyan |
| S8 | Voice Room list: All (banner + category chips) | Light, cyan |
| S9 | Create Voice Room (keyboard closed; same screen with keyboard open) | Light, cyan |
| S10 | In-room, empty (owner) | Dark |
| S11 | Room info bottom sheet over S10 | Dark + white sheet |
| S12 | Room Settings (two scroll positions) | Light |
| S13 | Admins (4/4) | Light |
| S14 | Select Admin bottom sheet over S13 | Light + scrim |
| S15 | In-room, active, with user profile popup | Dark |

The app has **no global dark-mode switch** evidenced. Only the in-room screens (S10, S11 top, S15) are dark. Do not build a theme toggler.

---

## 3. DESIGN TOKENS

### 3.0 Measurement conventions
Reference captures were 720 px wide (S1–S5, S12–S15) or 612 px wide (S6–S11) screenshots of phones. All sizes below are **dp at a 390 dp-wide baseline**, converted by ×0.54 (720-px captures) or ×0.64 (612-px captures) and rounded. Accuracy is about ±10% **[M]**. Build with flexible layout and verify proportions (as % of screen width) rather than hard-coding every number.

### 3.1 Colour tokens [M unless stated]

| Token | Hex | Use |
|---|---|---|
| `cyan` | `#00CCF5` | Voice-room module primary: Confirm button, "+" circle, toggles ON, selected mode/tag borders, active nav icon (WePlay, Voice Room), badge-underline blob |
| `cyanSoft` | `#E6F9FE` | Selected room-mode card fill, Follow pill gradient base |
| `purple` | `#7B3FE4` | Profile-setup: Continue, selected gender border/check, avatar ring, "Change Photo" text/icon |
| `purpleSoft` | `#EDE7FB` | Change Photo pill fill, paw decorations, field borders (`#CFC7EE`–`#D7D0F0`) |
| `verified` | `#6C3FD6` | Verified badge |
| `navy` | `#1B1A4A` | Titles, primary text, active Chats nav label/icon |
| `slate` | `#6B6F8D` | Secondary text, inactive nav labels, timestamps |
| `lavGrey` | `#8A8DB0` | Placeholders, subtitles, inactive header tabs |
| `iconMuted` | `#4A4F7A` | Filled icons in attachment tray |
| `bg` | `#FFFFFF` (very faint lavender tint in S1) | Screen background |
| `bubbleSent` | `#E3EEFD` | Sent chat bubbles |
| `bubbleRecv` | `#EEF0FA` | Received bubbles, date chip, system chip |
| `red` | `#FF3B3B` | Unread counts, dots |
| `endCall` | `#FF2D55` | End-call button |
| `heart` | `#F0344C` | Like heart |
| `online` | `#22C55E` | Online dot, mic-active pill |
| `gold` | `#F5B50A` (coin), `#C9A24B` (seat rings), `#D9A22B` (advanced-room link) | |
| `roomBg` | `#26272D` | Dark room background; message bubbles `#31323A`–`#33343B`; room pill `#37383F` |
| `fieldFill` | `#F4F5F8` | Room-name field, search field fill |
| `settingsGap` | `#F4F5F8` | Gaps between settings groups |
| Tag chips | Music `#3B82F6` on `#E8F1FF`; Friends `#F0586A` on `#FFEAEC`; Chats `#22A559` on `#E6F7EC`; Official/Beast Wars white on `#2DD4BF` | |
| Online card | `#EEF9F1` bg, `#1F9D55` text | |
| Owner tag | `#FFF1DC` bg, `#E8913A` text [L] | |

Accent split (cyan in voice-room/feed nav, purple in profile setup) is **intentional as shown** [M]. Do not harmonise.

### 3.2 Typography
- Family: rounded geometric sans. Use **Nunito** for S2 and large titles; **Poppins** (or a closely matching neutral sans) for list/settings text [L]. Bundle fonts locally. Never fall back to a serif for UI text.
- Weights: 400, 500, 600, 700, 800.
- Unicode fallbacks: Noto Sans (Latin/emoji), Noto Sans Bengali, Noto Sans Kannada, Noto Sans JP, Noto Color Emoji / system emoji, and a font with Mathematical Alphanumeric Symbols (e.g., Noto Sans Math). User "fancy names" must display as given.

| Role (dp) | Size / weight |
|---|---|
| Tab page title (S4 "Chats") | 24 / 800 |
| Voice-room top tabs: active "Related/All" | 24 / 800; inactive 20 / 700, `lavGrey` |
| Onboarding heading | 22 / 800 |
| Onboarding subheading | 14 / 500, `lavGrey` |
| Nav bar title (Settings, Create Voice Room, Admins) | 15–16 / 600–700 |
| List title (chat name, room name, settings row) | 14–15 / 400–600 |
| Chat bubble text | 15 / 400–500 |
| Secondary / preview | 12–13 / 400 |
| Timestamps, chips, nav labels | 10–12 / 500 |
| Badge counts | 10 / 700 |
| Primary button label | 14–15 / 700 |

### 3.3 Radii, spacing, effects
- Screen side padding: 12–16 dp; forms 16 dp. Feed card margin 11 dp.
- Radii: feed card 16, feed media 16, banners 18, room cover 15, mode cards 8, chips 10, buttons/pills fully rounded, bottom sheets 16 top corners, popup 12.
- Shadows: feed card `0 2 14 rgba(120,110,200,0.10)` + 1 dp `#EEF0FA` border. Cards in S9 and tray tiles: 1 dp border `#E6E8F2`, no shadow. Tint shadows to the background.
- Video-call controls: `rgba(20,20,40,0.55)` fill, 8 dp backdrop blur, 0.5 dp light border.
- Sheet scrim: `rgba(0,0,0,0.5)`; grabber 22×3 dp `#D5D7DE` [M].
- Tap targets ≥ 44×44 dp (extend hit slop even where visuals are smaller).

### 3.4 Iconography
**The Icons PDF (§6A) is the source of truth for all icon artwork.** The text below defines icon *style and placement* and is a fallback only for icons the PDF does not contain.

Utility icons: rounded caps/joins, ~1.5 dp stroke outline, `navy` or `slate`. Bottom-nav active icons: **filled, two-tone** in `cyan` (or navy for Chats). Attachment tray: **filled** `iconMuted` glyphs. Colourful 3-D style glyphs for gift, treasure chest, mode icons, medals, coin. Fallbacks only, when the Icons PDF lacks the icon (and flagged `// ICON-FALLBACK`): draw exact SVGs for custom glyphs; Lucide may be used only for plain utility icons (chevron-left/right/down, search, ellipsis, x, plus, camera, mic, mic-off, phone, video, send, bookmark, check, info, copy, settings).

---

## 4. NAVIGATION

Bottom tab bar (S1, S4, S6–S8). Height ≈ 52 dp + safe-area. White, faint top hairline/shadow.

| Tab | Inactive | Active | Badge |
|---|---|---|---|
| WePlay | outline gamepad | filled `cyan` gamepad, bold label | none |
| Voice Room | outline house with equaliser bars | filled `cyan` house+bars, bold navy label | none |
| Chats | outline speech bubble with 3 dots | filled `navy` bubble with 3 white dots, bold label; the badge becomes a red pill with "…" | red number (e.g. 3, 6) |
| Discover | outline compass | [L] filled `cyan` compass | red number (9) in S6–S8, red dot in S1/S4 |
| Me | outline person with halo/plus | [L] filled `cyan` person | red dot |

Badges overlap the icon's top-right (≈ 14 dp circle, white 10 dp bold digits). Tab bar hidden on S2, S3, S5, S9–S15.

**Routes / flow**
- Existing login/authentication flow (unchanged, not part of this work) → (first run) S2 → WePlay. Never alter, restyle or replace the login flow.
- WePlay: avatar → Me; coin pill → Wallet [L]; "Mystery Society" → Mystery Society [L]; "Events" → Events [L]; Ranking/Tasks/Friends → inferred screens [L]; feed items → detail/profile [L].
- Voice Room: "+" or Create banner → S9 → Confirm → S10 → room header pill or cover → S11 → gear → S12 → Admin → S13 → ADD → S14.
- In-room: tap a seat avatar → S15 popup.
- Chats: row → S5; phone icon → voice call [L]; video icon → S3.
- S5 composer: X toggles the attachment tray.

---

## 5. SCREEN SPECIFICATIONS

All geometry in dp@390 (see §3.0). Always include the platform status bar and safe areas; do **not** draw fake status bars.

### 5.1 S1: WePlay Home Feed

**Top bar [M]**
- Left: circular avatar 46 dp (anime illustration), 12 dp from left edge.
- Coin pill: starts ~8 dp after avatar, height ~32 dp, fully rounded, fill `#F4F5FA`; gold coin 20 dp; "75" 15 dp/700 `navy`; orange `#F59E0B` "+" 16 dp.
- Right: two tiles with label under icon (11 dp, `slate`): **"Mystery Society"** (square dark-art thumbnail ~38 dp, radius 3; label wraps to 2 lines) and **"Events"** (cyan 4-point star with sparkles, ~28 dp).

**Shortcut row [M]** Three equal columns, icons ~50 dp, labels 11 dp `navy`/400:
- **Ranking**: hexagon-like rounded badge with purple→magenta gradient ring, avatar inside, small gold crown overlapping its top-left.
- **Tasks**: blue hexagon, white clipboard with red check mark; 8 dp red dot at top-right.
- **Friends**: teal-ringed hexagon, black-and-white manga avatar.

**Post card #1 [H layout / M sizes]**
- White card, radius 16, side margin 11 dp, 1 dp `#EEF0FA` border, soft lavender shadow.
- Header (height ~44): avatar 38 dp; **"Anime_Lover"** 13 dp/600 `navy`; verified badge 14 dp (`verified` circle, white check); right: **Follow** pill 56×24 dp (cyan-tint horizontal gradient `#CFF3FB`→`#E6F9FE`, label 12 dp/600 `navy`); kebab (vertical, `lavGrey`).
- Media: nearly square, **aspect ≈ 1.04 : 1 (w:h)** [M], radius 16, inset 4 dp inside the card. Top-right dark pill `rgba(20,25,50,0.75)` "1/16", 12 dp/600 white, height 22, radius full, 10 dp from top/right.
- Overlay action row at bottom of media (white, drop shadow for legibility): filled red heart + "12.5K"; outline comment bubble + "842"; custom "face-with-sparkle" reaction icon + "398"; paper-plane outline; far right bookmark outline. Icons ~22 dp; counts 12 dp/500.
- Below media: overlapped three avatars (20 dp each, −6 dp overlap, 1.5 dp white ring) + "12.5K Liked" 12 dp `slate`; caption **"Good Vibes Only 💙✨"** 14 dp/600 `navy`; **"2h ago"** 11 dp `slate`.

**Post card #2:** same structure; avatar (white-haired masked character), **"Gojo_Fan"** with verified badge, kebab, **no Follow pill** (already followed). Media cropped by the tab bar while scrolling.

Behaviour: vertical scroll; carousel swipe updates "n/16"; heart/bookmark toggle; Follow toggles; kebab opens an action sheet [L].

### 5.2 S2: Complete Your Profile

All centred, 16–20 dp side padding. Background white with faint lavender tint.
- Back chevron (navy, ~2 dp stroke) at top-left.
- Decorations: lavender paw prints `purpleSoft` at top-right (cropped, ~44 dp) and left-middle (cropped, ~48 dp); small purple dash accent right of the mascot [M].
- Mascot tile 70 dp, radius 14, purple gradient, yellow cat head with pink paw; below, "**Yuki**" in a heavy rounded display style, 24–26 dp/800, `navy`.
- Heading "**Complete Your Profile**" 22/800 `navy`. Sub "**Just a few details to get started!**" 14/500 `lavGrey`.
- Avatar: 132 dp circle, 2 dp `purple` ring with soft purple glow; **camera badge** 37 dp white circle with 1.5 dp `purple` ring and navy camera icon at bottom-right.
- **Change Photo** pill: 144×36, `purpleSoft` fill, gallery icon + "Change Photo" 13/600 `purple`.
- **Name field** (height 45, radius 12, 1 dp border `#CFC7EE`): floating label "Your Name" (11 dp `lavGrey`) sitting in the top border on white; left user icon 20 dp `#8A86B8`; value "Altamash" 15/500 `navy`.
- **Gender** label row: ⚥-style icon + "Gender" 14/600 `navy`. Three cards (each ≈ 115×93, radius 11, gap 6): illustrated avatar (~44 dp), label 13/500 below. **Selected (Male):** 1.5 dp `purple` border, `#F3EFFD` fill, 16 dp `purple` circle with white check at top-right. **Unselected:** 1 dp `#E6E3F3` border, white, empty 14 dp circle top-right.
- **Age**: calendar icon + "Age" 14/600; select field height 40, radius 11, 1 dp `#D7D0F0`; "18+" 14/500 left, chevron-down right. Note: info-circle icon (grey-lavender filled) + "**You must be 18 or older to use Yuki**" 12/400 `lavGrey`.
- **Continue**: full width (side 16), height 48, fully rounded `purple`, label "Continue" 15/700 white + arrow-right icon 18 dp.

Behaviour: Continue enabled when name non-empty and age chosen. Age options: "18+" plus an under-18 option that blocks continuing with the same note.

### 5.3 S3: Video Call
- Full-bleed remote video (placeholder: generated anime portrait), gradient scrims top and bottom.
- Top-left: fullscreen-collapse icon (white, 22 dp). Top-centre: filled video-camera glyph + "**00:12**" (13/500 white; counts up).
- Under it left: avatar 46 dp with 10 dp `online` dot at bottom-right; name "**⚜ DANGER ⚜**" 14/600 white; "Online" 11 `rgba(255,255,255,0.75)`.
- **Self-view PiP**: top-right, 117×181 dp, radius 15, 1 dp white border, 12 dp from edges.
- **Control row** (centred, bottom ≈ 56 dp above the edge): four buttons ≈ 60 dp circles (End ≈ 62), spacing even; labels 11/500 white under each:
  Mute (mic) · Switch (camera-flip) · **End** (`endCall` fill, white handset glyph rotated down) · Speaker (speaker with waves).
  Non-End: translucent dark circle with 0.5 dp light border.
- States: mute → mic slashed + label "Unmute" [L]; speaker toggles waves.

### 5.4 S4: Chats List + Stories
- Title row: "**Chats**" 24/800 `navy` + paintbrush icon (navy, 20 dp, rotated) ; right: search and "…" as outlined pill-circles 45×35, 1 dp `#E6E8F2`.
- **Stories row** (horizontal scroll, top ≈ 70 dp below title): avatars 60 dp; gradient ring 2 dp (cyan, magenta/orange, blue variants) + 2 dp white gap; labels 12 dp `navy`. First is "**Your Story**" with white circular "+" badge (16 dp) at bottom-right. Items: Your Story, Kasim, Danger, Zain, Sharma ji, a sixth partly cut off.
- **Chat rows** pitch ≈ 70 dp: avatar 52 dp; unread badge (red, 17 dp, white count) overlapping avatar top-right; name 14/500 (user-styled), preview 12 `slate` single line ellipsis; time right-aligned 11 `slate` ("16:12", "22:50 yesterday"). Preview prefixes allowed: red flag emoji, "[Voice Room]", "[Games]".
- Special: group row with 4-image collage avatar; "**Official**" cyan-outlined pill (11 dp `#00B8E0` text, 1 dp border) after "Sharma ji"; one name in orange-red `#F0502E` with small-caps look ("999+NITESH_x!!").
- Seed rows: DANGER (54 unread), Zo.EKANS, Support & Gift Pk invite (48), 999+NITESH_x!! (1), Sameer (1), Sharlet (1), Shinobu, IV, Sharma ji (Official).
- Tab bar: Chats active.

### 5.5 S5: Chat Conversation
- Header (height 56): back chevron; avatar 45; name "**⚜ DANGER ⚜**" 14/700 `navy`; below: 6 dp `online` dot + "Online" 11 `slate`; right: phone (outline, 24), video (rounded-rect camera outline, 24), kebab vertical.
- Date chip centred: "**Today, 9:24 PM**" `bubbleRecv`, 12 dp `slate`, radius full.
- System chip: friends-add icon + "**You are now friends. Say hello! 💙**" 12 dp `navy`/500 on `bubbleRecv`, radius 18, wide (~ 215 dp).
- **Sent** (right-aligned, `bubbleSent`, radius 20 with 4 dp radius on the bottom-right [M]), avatar 41 dp at right of the bubble. Text 15 dp `navy`. Meta (11 dp `slate`) bottom-right: time + double-check icon in `#2F6FEB`. Messages: "Hey! What's up? 👋" 9:25 PM, "I'm good! Let's join a voice room 🔥" 9:27 PM.
- **Received** (left, `bubbleRecv`): avatar 44 left; "Hello bro! How are you? ❤️" 9:26 PM; "Nice! 😍" 9:30 PM (time inline right).
- **Voice message** (received): 34 dp `#1C5DF0` circle with white play triangle; waveform of ~30 bars (played portion `#1C5DF0`, rest `#B9BEDF`), "0:12" 12 dp `slate`; time below "9:28 PM".
- **Image message** (sent): ~220×105 dp, radius 15; download icon in 24 dp translucent circle top-right; "9:29 PM" + double check overlaid bottom-right in white; tiny blue tail at bottom-right.
- **Composer**: mic outline icon (22) left; input pill (height 36, `#F4F5FA`, placeholder "Type a message…" `lavGrey` 13 dp) with emoji icon inside right; multicolour gift icon (26); a 22 dp `navy` filled circle with white X (closes tray).
- **Attachment tray** (below composer, 4-column grid, column pitch ≈ 90 dp, row pitch ≈ 90): tiles 58×58, radius 15, fill `#F1F2FA`, 28 dp filled `iconMuted` glyphs; labels 12/500 `navy`. Row 1: **Album** (picture), **Camera**, **Private Photos** (masquerade mask), **Games** (gamepad). Row 2: **Red Packet** (envelope), **Contact Card** (person with badge), **Voice Chat** (phone).
- Behaviour: send on Enter/Send; mic = hold-to-record [L]; tray toggled by the X; tapping the video icon opens S3.

### 5.6 S6–S8: Voice Room List

Header (top padding below status bar ≈ 20 dp):
- Tabs "**Related** / **All** / **Popular**": active 24/800 `navy`; inactive 20/700 `lavGrey`; spacing ≈ 14 dp. Right: search icon (navy outline, 22) and a **24 dp `cyan` circle** with white "+" [M].

**Banner (Related)**: height 102, radius 18, horizontal gradient `#E3F8FD` → `#F4FBFF` → pale yellow `#FFF7DE`. Left: 54 dp rounded avatar tile (radius 12); "**Create Voice Room**" 15/500 `navy`; "Have a party with friends" 11 `lavGrey`. Right: waving cyan robot mascot (~100 dp wide) with white sparkle, controller outline and mic outline decorations; chevron-right (navy, 16) at far right.
**Banner (All)**: same height/radius; promotional image (game ad "Beast Wars", rendered as a generic fantasy-beast banner) with 5–6 pager dots lower-left, active dot white.

**Sub-tabs (Related):** "Recents / I joined / Following": 17/700; active `navy` with a **cyan blob underline** (≈ 20×8 dp ellipse, `#7DD8F5`, partly behind the text baseline); inactive `lavGrey`.
**Category chips (All):** "All, Friends, PK, Music, Video, Game, Chat…" horizontal scroll; same active/inactive style; last chip clipped by the edge.

**Room row** (pitch ≈ 80 dp, no dividers):
- Cover 61 dp, radius 15; **admin strip** (cyan translucent bar, white 10 dp "Admin", bottom 18 dp of cover) when user is admin.
- Title 14/400 `navy` (user-styled; may be italic or Unicode fancy) one line.
- Meta row below title: tag chip (height 18, radius 6, 11 dp/500, colours §3.1); person icon 12 dp `#C8CBDD` + count 11 `slate` **or** "Offline"; robot icon + "PK" 11 `slate` when a PK battle is active.
- Right: up to 3 hexagon medals, 20 dp each, spacing 4 dp, vertically centred on the row [M].
- Seed rooms: S6: NIKHIL VILLA (Music, 4, PK; 3 gold-red medals), DARK ROOM ✝ (Friends, Offline), ☠UNDRWLD (Friends, Offline), Cozyvintage🍂 (Music, Offline), 𝔇ARKSIDE (Chats, 3), newbie (Chats, Offline), 11:11💌❤️. S7: আমি শুধু চেয়েছি তোমায় (Friends, 5), NIKHIL VILLA, ಕನ್ನಡಿಗ💛❤️ (Friends, 2), ╫モしし (Friends, 1), ⚔DEMON SLAYER⚔ (Friends, Offline, Admin), ☠UNDRWLD (Admin), 👑 THE LEGEND IS BACK 💜. S8: Beast Wars (Beast Wars chip, 198), PK ROOM (Official, 30, PK), Fortune Official Game (Official, 66, PK), "." (Chats, 53, blank cover), ᪥♛ Sartaj Empire ♛ (Music, 3), 🎀me_you_baby💞 (Music, 1), ∞🫶❤️.
- **Floating promo widget** (bottom-right above tab bar, over the list): S6/S7 gold gift box labelled "**Gift Pack**" (≈ 42 dp) + dark pill timer "**03:05:56**" (11 dp white on `rgba(60,60,60,0.7)`, counts down) + 7 pager dots (4 dp, active darker). S8: blue-white gift with "**₹ 49**" and timer "**8 d 3 h**".
- Tab bar: Voice Room active.

### 5.7 S9: Create Voice Room
- Nav: close X (left, navy 22), centred title "**Create Voice Room**" 15/700 `navy`.
- Room-name field: height 45, radius 12, `fieldFill`, italic 15 dp text (example "snn"), 18 dp grey circle clear-button (white ×) at right.
- **Password** row: label 14 `navy`, toggle 47×29 (off: track `#E1E3E8`, white knob; on: `cyan`).
- "**Room mode**" label 12 `lavGrey`. 3-column grid, gap 6 dp; cards 112×54, radius 8, 1 dp `#EAEAF0` border, label top-left 14/400 `navy`, 3-D icon bottom-right (~30 dp):
  **Normal** (selected: 1 dp `cyan` border, `cyanSoft` fill, label `cyan`) · **Acquaint** · **Auction** · **Video** · **Games** (with pink `#FF4D8D` "NEW" ribbon, white 9 dp/700, top-right).
- "**Select Room Tag**" label; pills (height 29, radius full, 1 dp `#E8E9F0`): **Friends** (selected: `cyan` border/text), **Music**, **Game**, **Chats**; 14 dp/400.
- Link "**Create Advanced Voice Room >**" centred, 12 dp `#D9A22B`.
- **Confirm**: bottom-pinned (16 dp side, 12 dp above safe area), height 46, full radius, `cyan`, "Confirm" 15/700 white.
- With the system keyboard open the layout shifts; do not draw a keyboard.

### 5.8 S10 and S15: In-Room (dark)
Background `roomBg`.

**S10 (empty, owner)**
- Header: back chevron (white); room pill (`#37383F`, radius full, height 34): italic "**snn**" 13 white + "ID: I783105" 10 `#A0A3AE`; right: dark circle (22) with "1" and a "…" icon.
- Host seat: 73 dp avatar with gold laurel-wing frame (~105 dp overall) centred; below "**ᶻ®Crocodile**" (italic serif style as user text, 12 dp, white).
- **8 seats**, 2 rows × 4, circles 51 dp, 1 dp `#C9A24B` outline, grey `#8C8F99` "+" glyph; row gap ≈ 33 dp; column positions at ≈ 12%, 36%, 64%, 88% of width.
- **System notice** card: `#31323A`, radius 8, padding 10: yellow bell + "system:" `#F5C518`/600; body 14 dp white; final phrase "Regulations Of The Voice Room" `#8C8F99`. Text: "Welcome to WePlay Voice Room. Erotic, cursing and illegal contents are strictly forbidden in the voice room. We advocate healthy gaming and internet police officers will be cruising 24/7. Minors should only use this feature with parental or guardian knowledge and take care to protect personal privacy. Please report whenever you find any violations and abide by Regulations Of The Voice Room".
- Floating widgets, right edge: "NEW PK Fun Clash Mode" gold glossy badge (~52 dp) with 12 dp grey × button; below a glassy teal tower with gold coins (~52 dp) with 7 dp red dot.
- **Bottom bar** (height ≈ 48 incl. padding): speaker (31 dp dark circle `#34353C`, outline speaker); mic-off (slashed mic, same); "Type…" pill (148×29, `#34353C`, placeholder `#8C8F99`); emoji (yellow smiley in dark circle); gift (pink-red `#FF5A7A`); treasure chest (blue/gold); 4-square grid (white outline).
- Status: when the mic is live, a green `online` pill with white mic sits at the top-right of the status area [M].

**S15 (active)**
- Header: green diamond level badge "2" + "**☠UNDRWLD**" (bold white serif-ish user text) + "Friends ID: I760606" 11 `#A0A3AE`; gold rounded "…" button (≈ 26 dp, `#F2A93B`) at the end of the pill; right: three tiny overlapping avatars with count capsules (134 / 20 / 2), counter "2", and "…". Below: "Group" pill with chat icon.
- Two large speaker seats (~66 dp) with audio-wave line between; gold ring on the active speaker; name captions under; "No Songs" music chip (disc icon) at right.
- **Profile popup** (centred modal over scrim): width ≈ 300 dp, radius 12.
  - Top zone: 3-D cartoon avatar over lavender-to-blue gradient (`#E6E3FA`→`#C9D3F5`), 28 dp translucent grey "…" at top-right.
  - White body: avatar 64 dp; name "**ᶻ®Crocodile**" italic serif 19 dp `navy`; blue ♂; green hexagon-shield badge; second line: gold star + "**FAMILY**" ribbon (brown-red gradient with crest, white 11 dp/700); "ID:599229233" 11 `lavGrey` + copy icon; silver medal in a cream tab at top-right.
  - Two 55 dp round buttons: `#2F9BFF` (chat/emoji glyph) and `#FF5C84` (gift glyph).
  - Bottom strip (height 51, `#F6F7FB`) with hairline separators: "**Mute**", "**Lift Up**", "**Change User**" 13 dp `slate`.
- **Chat feed** below popup: each row = avatar 26 dp, then icon strip (yellow-orange admin-person icon, name e.g. "ᶻ®☠HYDRA▲", grey "V1" shield, star "3", FAMILY ribbon, small medals) and the message bubble (`#33343B`, radius 8, text 14 dp `#D0D2DA`); one row carries an image thumbnail (~40×78 dp, portrait).
- Floating: navy "envelope" promo (~56 dp) with × and pager dots; teal tower widget with red dot. Bottom bar as S10 with outline mic and white-outline chest.

### 5.9 S11: Room Info Sheet
White sheet (top radius 16) over S10; top ~30% of S10 remains visible.
- Cover 76 dp, radius 13, overlapping the sheet's top-left by ~25 dp.
- Right: gear and export/share icons in 32 dp `#F4F5F8` circles.
- Name "**snn**" italic 18/500 `navy`; "ID: I783105" 12 `lavGrey` + copy icon.
- Owner: gold-framed avatar 52 dp; name; tag "**Owner**" (person-gear icon, 11 dp text, pale orange pill).
- **Online** card: height 54, radius 8, `#EEF9F1` + 0.5 dp `#CFEBD8` border; "Online" 14 `#1F9D55`, "1" 18/600 `#1F9D55`, chevron-right.
- "**Announcement**" 14 `lavGrey` header; body empty.

### 5.10 S12: Room Settings
White; groups separated by 12 dp `settingsGap`. Rows height 55 dp, horizontal padding 16 dp; title 15 `navy`; value 13 `lavGrey`; chevron-right (`#A8ABC0`, 14).
Header: back, "**Settings**" 16/600 centred.
Group 1: Title (value "☠UNDRWLD" bold user-styled), Cover (32 dp circular thumbnail), Announcement (value: decorative line frame with a withered-rose emoji, truncated "…"), Room Mode "Normal", Room Tag "Friends", Room Background "Brief".
Group 2: Partner Seat "Enable All".
Group 3 (toggles 49×29; on = `cyan` track, white knob with cyan outline): High Quality Mode (off), Ban Text Chatting (**on**), Ban Red Packet (off).
Group 4: Password (off).
Group 5: Manage event (**on**) + description 12 dp `lavGrey`: "With this enabled, room admins can create events for your room in the Event Center and delete events they have created".
Group 6: Membership Fees (gold coin + "30" + chevron), Admin, Blocklist, Operation Record.
Group 7: Associated Groups.
Group 8: Room ID (value "ID: I760606").

### 5.11 S13 and S14: Admins
**S13:** header back, "**Admins(4/4)**" 16/700 centred, "**ADD**" right (15 dp `slate`, uppercase). Rows pitch 64 dp: avatar 40 dp (some with gold frame) — line 1: pale-blue (`#E8F1FD`) 22 dp rounded tag with person-gear icon; name (user-styled); gender glyph ♂ `#3B82F6` / ♀ `#F472B6`; green hex level badge (16). Line 2: gold star with number (16 dp), 1 dp vertical divider, up to three 16 dp medals. Right: vertical kebab. Seed: `~"`, ᶻ®Crocodile, ☠BISHAL🍀, xhori🍼.
**S14:** scrim + sheet (top radius 16, grabber). Row: "**Cancel**" (`navy`) · "**Select Admin**" 16/700 · "**Confirm**" (disabled `#9FE6F7`; enabled `cyan`). Search field "Search Nickname or ID" (height 40, `#F5F6FA`, magnifier). List rows pitch ≈ 64: empty 22 dp radio circle (1 dp `#D5D7DE`), avatar 42 dp, badge rows (diamond-level with number, "V2" shield, medals). Seed: Mysterious, ⓧRyker 🔥OM, \ROCKY/ ☠, NEXXER, Lamaoo 🇳🇵Baje, Mashaaaa 🌸🌻🐬, ❀にゃあ❀.

---

## 6. COMPONENT CATALOGUE (build before screens)

Create each as a reusable component with props and a gallery/preview screen used for testing:
`BottomTabBar`, `TabBadge`, `CoinPill`, `HexShortcut`, `PostCard`, `CarouselCounter`, `PostActionBar`, `FollowPill`, `VerifiedBadge`, `StoryAvatar`, `ChatRow`, `UnreadBadge`, `OfficialTag`, `DateChip`, `SystemChip`, `ChatBubble` (sent | received | voice | image), `Composer`, `AttachmentTray`, `AttachmentTile`, `CallControlButton`, `PipVideo`, `HeaderTabs` (with cyan blob underline), `CategoryChips`, `RoomRow`, `RoomTag`, `MedalRow`, `PromoWidget`, `ModeCard`, `TagPill`, `PrimaryButton` (cyan | purple), `Toggle`, `SettingsRow`, `SettingsGroup`, `BottomSheet`, `Modal`, `SeatCircle`, `HostSeat`, `SystemNotice`, `RoomChatMessage`, `LevelBadge`, `FloatingWidget`, `FloatingLabelField`, `GenderCard`, `SelectField`, `UserPopup`, `EmptyState`, `Skeleton`.

---

## 6A. ICONS PDF: SOURCE OF TRUTH FOR ALL ICON ARTWORK (MANDATORY)

The owner supplies a separate PDF containing the actual icons for this app. **Do not just look at it. Extract the real assets from it and use them in the app.** Do not approximate or redraw an icon by eye when the original asset can be extracted.

**Step 1: Locate and inspect.** Find the PDF (project root, `assets/`, `docs/`, or the supplied path). Record: page count, page size, whether icons are vector or embedded raster, any text labels beside icons (these are the icon names), layers/groups. Useful tools: `pdfimages -list`, `pdffonts`, `pdfinfo`, `mutool info`, PyMuPDF (`fitz`).

**Step 2: Extract the actual assets** (in this order of preference):
1. **Vector PDF:** export SVG per page (`pdftocairo -svg`, `mutool draw -F svg`, PyMuPDF `page.get_svg_image()`, or `inkscape`). Split into one SVG per icon using each icon's bounding box. Remove page background, set a tight `viewBox`, keep original paths, stroke widths, caps/joins and gradients. Convert fills to `currentColor` **only** for single-colour monochrome icons the app tints; keep multi-colour icons untouched.
2. **Embedded raster images:** extract at original resolution with alpha/SMask intact (`pdfimages -png -all`).
3. **Flattened page only:** rasterise at ≥ 600 dpi with transparency (`pdftoppm -r 600 -png`, or PyMuPDF with alpha), isolate each icon (connected-component or bounding-box crop), remove the page background cleanly (no halo or white fringe, check on both light `#FFFFFF` and dark `#26272D` backgrounds), trim consistently, and export transparent PNGs at ≥ 3× display size (e.g. 192 px for a 64 dp icon) with @1x/@2x/@3x variants.
4. Only if extraction is genuinely impossible for a specific icon may you recreate it by hand; list each such exception with the reason in the final report.

**Step 3: Organise.** Save to `assets/icons/<group>/<name>.svg|png` (groups: `nav`, `feed`, `onboarding`, `chat`, `call`, `voice`, `room`, `settings`, `badges`, `common`). Write `assets/icons/icons.manifest.json` with: `name`, `sourcePage`, `bbox`, `format`, `tintable`, `usedIn` (screen and element). Build one `AppIcon` component (`name`, `size`, `color`, `variant`: outline | filled | active | inactive) that is the **only** way screens render icons.

**Step 4: Match every icon to the right screen and element.** Read the labels/appearance in the PDF and map them using this table (names are descriptions, not file names). If the PDF has several variants (outline/filled, active/inactive, light/dark), pick the one that fits the usage.

| Group | Elements to supply from the PDF |
|---|---|
| Bottom nav (S1, S4, S6–S8) | WePlay (gamepad), Voice Room (house + equaliser), Chats (bubble + dots), Discover (compass), Me (person + halo): inactive and active versions; red badge shapes are native |
| Home S1 | coin, orange plus, Events star, Ranking/Tasks/Friends hexagon badges, crown, verified badge, kebab, heart, comment, reaction (face + sparkle), send, bookmark |
| Onboarding S2 | back chevron, paw prints, camera badge, gallery, user, gender symbol, calendar, chevron-down, info, check-in-circle, arrow-right |
| Chats S4 | paintbrush, search, more (horizontal dots), story "+", Official tag if iconised |
| Chat S5 | back, phone, video, kebab, friends-add, double-check, mic, emoji, gift, close-X-circle, play, download-in-circle; tray: Album, Camera, Private Photos (mask), Games, Red Packet, Contact Card, Voice Chat |
| Call S3 | fullscreen-collapse, video glyph, Mute, Switch (camera flip), End (handset), Speaker |
| Voice list S6–S8 | search, plus-circle, chevron-right, person-count, PK robot glyph, hexagon medals, Gift Pack, ₹49 gift |
| Create room S9 | close X, clear-circle, mode icons (Normal, Acquaint, Auction, Video, Games), NEW ribbon, chevron |
| In-room S10/S15 | back, more, seat plus, system bell, speaker, mic-off, mic, emoji, gift, treasure chest, 4-grid, close ×, PK Fun Clash badge, tower widget, envelope promo, music disc |
| Sheets/Settings S11–S12 | gear, share/export, copy, chevron-right, coin |
| Admins S13–S14 | admin tag (person-gear), ♂ / ♀ glyphs, level badges, star-number, diamond, medals, kebab, radio, search |
| Popup S15 | more, chat/emoji action glyph, gift action glyph, FAMILY ribbon, gender, level badges |
| Inferred screens (§7.4) | Whatever matching icons the PDF contains; otherwise fallbacks flagged `// ICON-FALLBACK` |

An icon described in this document but absent from the PDF uses the §3.4 fallback and is listed in the report. Icons present in the PDF but not tied to any specified element are extracted and catalogued but not added to the UI unless an inferred screen (§7.4) needs them.

**Step 5: Replace what exists.** Search the whole codebase for placeholder or generic icons and replace them with `AppIcon` and the PDF assets:
- emoji used as icons, Unicode symbols used as icons (e.g. ⚥ ♂ ♀ ✓ ✕ › ▶ ⚙ 🎁 🔍),
- icon-font or library icons (Lucide, Material, FontAwesome, Ionicons, Expo vector icons, etc.),
- existing placeholder PNG/SVG icons.
Delete now-unused imports and files. **Exception:** characters inside user-generated or content text (usernames like "⚜ DANGER ⚜", chat messages such as "Hey! What's up? 👋", captions such as "Good Vibes Only 💙✨", room names, system-chip text) are text and stay text.

**Step 6: Fidelity and consistency.** Keep each icon's original shape, aspect ratio (`viewBox`), stroke width, corner style, proportions and colours. Never stretch non-uniformly. Tint only monochrome icons. All screens use the same icon family and style; do not mix PDF icons with other icon sets except flagged fallbacks.

**Step 7: Verify.** Render a contact sheet of every integrated icon on a light and a dark background; run a code search proving no placeholder icons remain; confirm every `usedIn` entry exists in the UI; list in the final report: mapping table, any fallbacks, and any hand-recreated exceptions.

---

## 7. ASSETS TO GENERATE OR BUILD

### 7.1 Rules
- Generate original assets with your image-generation capability. If none exists, draw them as SVG/CSS illustrations or procedural art. **Never** use stock photos or unrelated icon packs for identifiable elements. **UI icons come from the Icons PDF first (§6A);** generate or draw an icon only if the PDF does not contain it.
- The references use well-known copyrighted characters (anime protagonists). **Do not reproduce them.** Create original characters in the same style, pose, palette and composition.
- Style: anime/illustrated portraits; glossy 3-D-style emoji icons; soft gradients; palette of §3.1; lighting from top-left. Save assets to `assets/images`, `assets/icons`, and prompts to `assets/_prompts/*.txt`.
- Native UI vs image: tab bar, chips, toggles, buttons, bubbles, cards, seats, badges' text = **native components**. Illustrations, avatars, medals, glossy icons, banners, mascots = **generated assets**.

### 7.2 Asset list

| # | Asset | Size / ratio | Description | Use |
|---|---|---|---|---|
| A1 | Yuki mascot tile | 512², 1:1 | Rounded-square purple gradient (`#A855F7`→`#7B3FE4`), yellow cartoon cat head, big round eyes, small pink paw, whiskers | S2 |
| A2 | Gender avatars ×3 | 256², 1:1 | Chibi heads: black-haired boy (smiling); long dark hair girl with wink and pink hairclip; short dark hair neutral; light backdrop | S2 |
| A3 | Sample user avatar | 512², 1:1 | Smiling anime character in straw hat, red shirt (original design) | S2 |
| A4 | Robot mascot (cyan) | 800×400 transparent | Rounded cyan robot, black visor face with two white eyes, waving arm; white sparkle, controller outline, mic outline | S6–S7 banner |
| A5 | Room-mode icons ×5 | 128², transparent | Glossy 3-D: blue house with yellow chat dot (Normal), two pink hearts (Acquaint), purple gavel (Auction), orange TV with play (Video), blue gamepad (Games) | S9 |
| A6 | NEW ribbon | SVG | Pink `#FF4D8D` rounded tag, white "NEW" | S9 |
| A7 | Hex medals ×8 | 96², transparent | Hexagon badges in gold, blue, bronze-red, silver, each with mic/house/crown glyph | S6–S8, S13–S14 |
| A8 | Level badges | 96², transparent | Green hexagon shield with number; grey hex shield; blue diamond with number; gold star with number; grey "V1/V2" shield; FAMILY ribbon (brown→red gradient, crest, white text) | S13–S15 |
| A9 | Feed shortcut hexagons ×3 | 192² | Ranking (purple-magenta ring, avatar, gold crown), Tasks (blue hex, clipboard, red check), Friends (teal ring, monochrome manga avatar) | S1 |
| A10 | Coin | 96² | Gold coin with square-in-circle emboss | S1, S12 |
| A11 | Events star | 96² | Cyan 4-point star with sparkles | S1 |
| A12 | Mystery Society thumb | 256² | Dark moody art of a man in a coat, title text "Mystery Society" painted in grey | S1 |
| A13 | Gift Pack | 192² | Gold gift box, ribbon label "Gift Pack" | S6–S7 |
| A14 | ₹49 gift | 192² | Blue-white glossy gift box, small "₹ 49" tag | S8 |
| A15 | PK Fun Clash badge | 192² | Glossy gold "PK" lettering, red-orange glow, "NEW" tag, caption "PK Fun Clash Mode" | S10, S15 |
| A16 | Tower widget | 192² | Glassy teal skyscraper with gold coins around | S10, S15 |
| A17 | Envelope promo | 192² | Navy envelope with red wax seal | S15 |
| A18 | Gold wing/laurel frame | 600² transparent | Ring frame with wings on top, ornament bottom; plus a flame-orange variant | S10–S15 |
| A19 | Demo avatars ×14 | 256² | Original anime portraits: dark hair, white hair, masked, red-flame logo, black-white manga, pink-hair, glowing-eyes, etc. | all |
| A20 | Feed images ×2 | 1080×1040 | (1) young woman with long dark hair resting cheek on hand, winking, white sweater, blue sky and city background (original illustration); (2) white-haired character with blue sunglasses | S1 |
| A21 | Chat image | 1080×520 | Anime boy, white hair, black mask, blue lightning | S5 |
| A22 | Call background | 1170×2532 | Anime girl with neon cat-ear headphones, purple LED-lit room, black hoodie | S3 |
| A23 | Self-view image | 600×930 | Anime boy in black mask and hoodie with crown logo, blue sky background | S3 PiP |
| A24 | Room covers ×10 | 512² | Dark poster-style: neon circle logo (NIKHIL VILLA), gothic cross and rosary, red-gold crest (UNDERWORLD), sepia vintage (Cozy Vintage), dark portrait, newbie, etc. | S6–S8, S12 |
| A25 | Banner art | 1080×312 | Game-ad banner with fantasy beasts and shield emblem (generic, no trademarks) | S8 |
| A26 | 3-D cartoon avatar | 600×400 | Cartoon boy, white tee, peace sign, lavender gradient | S15 popup |
| A27 | Paw prints | SVG | Lavender paw, 3 sizes | S2 |
| A28 | Custom icons (**only those missing from the Icons PDF; PDF first, §6A**) | SVG | Reaction face-with-sparkle, masquerade mask, red-packet envelope, treasure chest, multicolour gift, robot "PK" glyph, camera-flip, fullscreen-collapse, handset-down, equaliser house, gamepad, compass, person-halo, equaliser bars | various |

---

## 7.3 Unicode and content handling
Render user-name strings verbatim (see seeds). Use `Text` with full font fallback; ellipsise at one line. Provide `lineHeight` large enough for diacritic-heavy glyphs. Test Bengali, Kannada, Japanese, mathematical alphanumerics and emoji in every list.

## 7.4 Screens without reference designs [L, INFERRED]

Build them so every nav destination works, **but only after checking the existing project for an existing implementation (then restyle, don't replace its logic).** Use only existing tokens/components and Icons-PDF icons; keep header patterns identical to S12/S13 (back chevron, centred 16 dp/700 title); mark each file `// INFERRED (low confidence)`.

| Screen | Content |
|---|---|
| **Discover** tab | Title "Discover" 24/800 in the S4 header style; search pill; horizontal chips; grid of room/post cards reusing `RoomRow`/`PostCard` styles |
| **Me** tab | Header avatar (frame optional), name, ID with copy, coin balance (`CoinPill`), follower/following counts, `SettingsGroup` list (Wallet, Level, Family, Settings, Help) using S12 rows |
| **Wallet** | Coin balance large, "Recharge" `PrimaryButton` (cyan), history list |
| **Ranking** | `HeaderTabs` (Daily/Weekly) + ranked list with medals |
| **Tasks** | List of task rows with progress and "Go"/"Claim" pills |
| **Friends** | Search + list in `ChatRow` style |
| **Events** | Event cards with cover image, title, time, "Join" pill |
| **Mystery Society** | Dark-theme landing page with the A12 art and a CTA |
| **Story viewer** | Full-bleed image, progress segments, reply bar |
| **Voice call** | S3 layout minus video, with large avatar |
| **Red Packet, Private Photos, Games, Advanced Voice Room** | Bottom sheets/pages in S9/S12 style |
| **User profile (other user)** | Cover/avatar with gold frame, name, ID with copy, gender glyph, level/medal badges, Follow pill, posts grid; reuse S15 popup and S1 card styling |

---

## 8. INTERACTION AND ANIMATION

- Tab switch: icon outline→filled cross-fade 150–200 ms; badges persistent.
- Header tabs: cyan blob underline slides to the new tab, 250 ms ease-out; inactive→active weight/colour tween.
- Feed: heart fills red with 1.0→1.2→1.0 scale (150 ms); carousel swipe with counter update; bookmark fills navy; Follow toggles to grey "Following" [L].
- Gender cards: border + check fade 150 ms.
- Toggles: knob slides 200 ms; track colour tween.
- Sheets: slide-up 280 ms ease-out; scrim fade; drag-down to dismiss (S14, S11).
- Popup (S15): scale 0.95→1 + fade, 180 ms.
- Voice note: play/pause toggle; waveform progress fills left→right.
- Call: timer ticks per second; End navigates back; Mute/Speaker icons swap to off variants.
- Promo timers tick per second; pager dots auto-advance every 4 s [L].
- Seats: tapping an empty seat opens a "Take seat" confirm [L]; tapping an occupied seat opens S15.
- Skeleton shimmer for loading lists; pull-to-refresh on lists [L].
- Respect reduced-motion settings.

---

## 9. IMPLEMENTATION PROCEDURE (MANDATORY ORDER)

1. **Inspect the existing project first:** read the root files (`package.json`/`pubspec.yaml`/`build.gradle`, config, router, state management, theme files), list screens/components, find how it runs and builds. Write a short internal summary of framework, routing, styling system, state and entry points.
2. **Preserve:** architecture, existing working features, naming conventions, and existing backend/API calls. Add new UI beside or on top of existing screens, wiring in existing data where it exists; use typed mock data otherwise. Do not delete working functionality; where a reference screen replaces an existing screen, keep its logic and swap its presentation.
3. **Install dependencies** needed (fonts, SVG support, gesture/animation libraries, safe-area, bottom-sheet, image carousel). Prefer packages compatible with the project's stack and versions.
4. **Create tokens** (§3) in the project's theme system; no hard-coded hex in components.
5. **Extract and integrate the Icons PDF (§6A)** before building screens: inspect the PDF, extract the real SVG/PNG assets, write the manifest, build `AppIcon`, and replace placeholder, Unicode, emoji (non-content) and generic icons across the project.
6. **Generate remaining assets** (§7) that are not icons or are missing from the PDF, and register them in the project's asset system.
7. **Build components** (§6), then screens (§5, §7.4), then navigation (§4). Make buttons, tabs, navigation, sheets, popups, toggles and every interaction in §8 actually work. Do not touch the login flow.
8. **Run the app** (dev server, emulator, simulator or browser). Fix every build and runtime error and any warning that affects behaviour. Confirm that existing working functionality still works.
9. **Test every screen** at 360, 390 and 430 dp widths and one short-height (≈ 640 dp) viewport. Capture screenshots of each screen.
10. **Compare** each screenshot to this document's specification, element by element (checklist in §11), and to any reference screenshots present in the project. Fix visual mismatches and re-run until everything passes.
11. **Final output:** the modified project plus a short report: what was built, skills actually read, icon mapping/fallbacks, deviations, `INFERRED` items, and how to run it.

Do not stop after a plan, report or recommendations: make real code changes and finish the implementation. Do not ask the owner to resend screenshots, the PDF or basic styling decisions.

---

## 10. MANDATORY UI SKILL INSTRUCTIONS

### 10.1 `ceorkm/mobile-app-ui-design` (read in full) — requirements for this build

Apply these actual guidelines from its `SKILL.md`, subject to §10.3:

1. **Thumb zone:** primary actions in the bottom third. Already true for Continue, Confirm, composer, call controls, tab bar. Keep them there.
2. **Typography discipline:** one font family (two max); limited sizes/weights; use opacity or colour (not bold everywhere) for hierarchy. *Here the references use more weights/sizes than the skill's maximum; follow the references, but keep to the families in §3.2 and reuse tokens rather than inventing new sizes.*
3. **Colour 60/30/10:** neutral base dominant, dark text, accent (cyan/purple) only for CTAs, indicators, selected states. Use text opacity tiers (100/80/60–70%) for hierarchy; use accent at ~5% for soft fills (matches `cyanSoft`, `purpleSoft`).
4. **Spacing:** values on a 4/8 grid where the references allow; relationship-based spacing (related items closer than unrelated; group gap ≈ 2× inner gap).
5. **Shadows:** soft, tinted to the background (lavender for light screens); no pure grey/black shadows on tinted backgrounds.
6. **Visual cues:** avatars/photos over initials over generic icons for people; consistent illustration style; no random stock photo mix.
7. **States:** design empty, loading, error and success states for every list/screen (empty seats, empty announcement, empty chat list, failed upload, skeleton loaders). Empty states should guide (illustration + CTA); use the mascots A1/A4.
8. **Polish:** subtle inner white highlight on primary buttons (≤ 8% white), 5%-opacity accent borders on secondary elements, micro-animations for state changes, tap targets ≥ 44×44, contrast checks.
9. **Search:** never show a blank search screen (recents, trending, suggestions).
10. **Selection over input:** use tappable options (as already done for gender, room mode, tags).
11. **Peak-end:** reward moments (room created, task claimed, gift sent) with brief celebratory feedback, only where it does not alter the reference screens.
12. **Anti-patterns to avoid:** random spacing, same visual weight for everything, CTAs outside the thumb zone, labels emphasised over values, generic empty states, overusing gradients/blur.
13. **Implementation notes from the skill:** CSS variables/theme tokens for colours; mobile-first at 375 dp baseline; large radii; `backdrop-blur` only where the reference shows translucency (video-call controls).
14. Read `references/industry-conventions.md` in that repo and apply anything non-conflicting (social and communication apps sections).

### 10.2 `JaimeJunr/claude-code-frontend-skills` (not read) — your obligations

1. Read every skill folder: `design-taste-frontend`, `emil-design-eng`, `animate`, `find-animation-opportunities`, `prototype`, `verify`, and any others.
2. Use `emil-design-eng`, `animate`, `find-animation-opportunities` **only** to polish timing/easing/feedback of the interactions in §8; they must not change any reference layout, colour, icon or component.
3. Use `design-taste-frontend` for code-level quality (token usage, component structure, spacing rhythm), but **ignore any rule that would restyle the reference design** (e.g. "avoid purple", "avoid glassmorphism", font substitutions, layout-variance dials). Set any "variance/density/motion" dials to the lowest-deviation setting.
4. Use `verify` (or its closest equivalent) as the verification procedure in §11, alongside the screenshot comparison.
5. Use `prototype` only if you need a quick scaffold; the end result must be integrated into the owner's project.
6. In your final report list each skill and what you actually applied. If a skill could not be accessed, say so.

### 10.3 Precedence rule
**This document's visual specification overrides every skill.** Skills govern how well you build, not what the UI looks like. When a skill conflicts with a specification here, follow this document and note the conflict in the report.

---

## 11. FIDELITY RULES, TESTING AND VERIFICATION

### 11.1 Fidelity rules
1. Reproduce exactly what is specified. No redesign, modernisation or simplification.
2. Keep the colour palette, icon styles, navigation, and component set as specified.
3. Omit nothing visible (badges, dots, counters, floating widgets, decorative paws, gold frames, pager dots).
4. No substitute icons for identifiable glyphs; draw the custom ones.
5. No generic placeholder screens: the §7.4 screens must be functional and consistent.
6. Do not draw device chrome (status bar, Dynamic Island, home indicator, system keyboard, third-party keyboard themes).
6a. Do not touch, redesign or replace the existing login/authentication flow.
6b. Icon artwork comes from the Icons PDF (§6A); no placeholder, Unicode, emoji or generic UI icons may remain.
7. Known intentional inconsistencies to preserve: brand text "WePlay" vs "Yuki"; cyan vs purple accent by area; active-nav colour cyan (WePlay/Voice Room) vs navy (Chats); font feel differing between S2 and list screens.

### 11.2 Screenshot comparison procedure
For each screen S1–S15 (and S9 with keyboard open):
1. Render at 390×844 dp and capture a screenshot.
2. Check the layout against the numbers in §5. Tolerance: ±4 dp positions, ±2 dp sizes, ±6 ΔE colour on tokens.
3. Check proportions: e.g. feed media aspect ≈ 1.04:1; shortcut row has 3 equal columns; seat grid is 4 columns × 2 rows; tray is 4 columns; bottom nav has 5 equal slots.
4. Tick every element listed in the screen's section. Anything missing = failure.
5. Fix and recapture until all pass.

### 11.3 Automated/functional checks
- Icons: every UI icon renders via `AppIcon` from extracted PDF assets; no emoji/Unicode/library placeholder icons remain (content text excepted); icons are crisp at 1×/2×/3× with transparent backgrounds and no fringes on light and dark.
- Login flow behaves exactly as before the changes.
- App builds and launches with zero uncaught runtime errors.
- Every navigation edge in §4 works, including back behaviour.
- Toggles, tabs, chips, carousels, sheets, popups, timers behave as in §8.
- Text scaling at 130%: no clipped essential text; single-line rows ellipsise.
- Safe areas respected on notch/gesture devices.
- Unicode test: every seed name in §5 renders (Bengali, Kannada, Japanese, math alphanumerics, emoji).
- Accessibility: labels on all icon-only buttons; tap targets ≥ 44 dp; report contrast issues rather than changing colours.
- Performance: feed and lists scroll smoothly (virtualised lists, lazy images).

---

## 12. FINAL ACCEPTANCE CRITERIA

- [ ] Existing project inspected; architecture and working features preserved.
- [ ] Dependencies installed; app builds and runs; no blocking errors.
- [ ] S1–S15 implemented and matching §5 within tolerance (screenshots captured and compared).
- [ ] 5-tab bar identical to §4, badges and active states included.
- [ ] All tokens from §3 in the theme system; no stray hard-coded colours.
- [ ] Every asset in §7.2 generated or implemented and wired in; prompts saved; no copyrighted characters reproduced.
- [ ] Inferred screens in §7.4 built, functional and marked `INFERRED`.
- [ ] Interactions in §8 implemented.
- [ ] Icons PDF inspected; real assets extracted; manifest written; `AppIcon` used everywhere; placeholder/Unicode/emoji/generic icons replaced; fallbacks and exceptions listed.
- [ ] Login/authentication flow untouched and still working; no login UI design added.
- [ ] Existing working functionality verified after changes.
- [ ] Both skill repositories read (or the inability clearly reported) and applied per §10.
- [ ] Final report delivered: built items, skill usage, deviations, INFERRED list, run instructions.

# YUKI UI Specification and Implementation Checklist

Source of truth: reference screenshots IMG-01 to IMG-04 (4 received). Status of everything below: **NOT IMPLEMENTED** unless stated. Nothing here has been built or tested.

Rules for the implementer (Claude Code):
- Work inside the existing YUKI repo. Before editing: `git status`, create a branch, record the current build result.
- Keep package name, Firebase config, auth, backend and the YUKI logo unchanged.
- Do not substitute Material icons where a distinct icon is shown. Recreate as vector drawables.
- Do not use fake data. Bind to the existing backend.
- Colors below are visual estimates from screenshots, not sampled pixel values. Sample them from the original image files and correct before finalizing.
- Fonts are NOT identified. Pick one clean geometric sans (candidates to compare against the screenshots: Plus Jakarta Sans, Poppins, Nunito Sans), use it app-wide, and report which was chosen.

---

## 0. Image inventory

| ID | Screen | Notes |
|----|--------|-------|
| IMG-01 | Chats list (Chats tab) | Reference design render |
| IMG-02 | Home / WePlay tab (feed) | Reference design render, iOS-style status bar |
| IMG-03 | Individual chat + attachment grid | Reference design render |
| IMG-04 | Voice room ("Demon Slayer", WEPLAY CLUB) | Real Android capture of another app's room; seat roles unconfirmed |

Not yet received (no spec possible): Coins, Tasks, Friends, Ranking, chat three-dot menu, Music, room discovery (Join/Following), Partner Seat, login, Search, Profile, Settings, Stories viewer, Voice Room list, Discover, Notifications.

---

## 1. Design tokens (estimated)

| Token | Value (est.) | Use |
|-------|--------------|-----|
| background | #FFFFFF to very light lavender (#F7F8FF) | Screen bg |
| textPrimary | deep navy ~#1B1F5E | Titles, names, nav selected label |
| textSecondary | gray-blue ~#8A8FB0 | Previews, timestamps, unselected nav |
| surfaceBubbleReceived | pale lavender ~#EEF0FA | Received chat bubbles, chips |
| surfaceBubbleSent | light blue ~#E3EEFF | Sent bubbles |
| surfaceIconTile | very light lavender ~#F1F2FB | Attachment grid tiles |
| accentCyan | light cyan ~#BDEFF5 | Follow pill fill |
| accentBlue | bright blue ~#1F5FFF | Voice-note play button, ticks, verified/official outline |
| badgeRed | ~#FF4B4B | Unread badges, nav dots |
| onlineGreen | ~#22C55E | Online dot |
| navSelected | teal-cyan gradient (WePlay icon) / navy (Chats icon) | See IMG-01/02 |
| voiceGold | ~#E8C88A | Seat rings, announcement heading |
| voiceBg | dark navy/purple neon scene | Room background |

Shape: large radii. Cards about 24dp, bubbles about 20dp, tiles about 20dp, pills fully rounded. Very soft shadows on feed cards.

---

## 2. Bottom navigation (IMG-01, IMG-02)

Five items, in order: **WePlay, Voice Room, Chats, Discover, Me**.
- Outline icons; selected item is filled (WePlay = filled gamepad with cyan gradient; Chats = filled navy chat bubble).
- Icon about 24dp, label about 11sp, small gap between them. Compact height; sits above the gesture bar with bottom inset.
- Badges: Chats shows a red count (IMG-02: "3") or a red bubble with "..." (IMG-01 selected state). Discover and Me show a small red dot. Badge is top-right of icon.
- Unselected labels and icons are gray-blue; selected label is bold navy (Chats) or bold dark (WePlay).
- [ ] Vector icons: gamepad, house-with-bars (voice room), chat bubble, compass, person with plus
- [ ] Badge component (count and dot)
- [ ] Selected and unselected states
- [ ] Insets handled, no oversized height

---

## 3. IMG-01: Chats list

Header:
- "Chats" large title, navy, with a small brush icon after it.
- Right: two outlined circular buttons (about 40dp): Search, three-dot horizontal.

Stories row (horizontal scroll):
- Circular avatars about 56 to 60dp with colored gradient rings.
- First: "Your Story" with a small white circle "+" badge at the bottom-right. Then: Kasim, Danger, Zain, Sharma ji, more partially visible at the right edge.
- Name under each, about 13sp, navy.

Conversation rows (avatar about 56dp, name, preview, right time):
1. Avatar with red badge **54**. Name "☠︎ᴅᴀɴɢᴇʀ☠︎☠︎" (decorative). Preview "🚩KASIM ♦ : [Voice Room]🌺 🌸Lovebite 🌸". Time 16:12.
2. Name "ᶻᵒ.EKANS 🍷". Preview "pass kya hai". Time 15:27.
3. Collage avatar (4 tiles) with badge **48**. Name "Support & Gift Pk invite". Preview "Isha : [Games]Oh My Card". Time 15:16.
4. Badge **1**. Name "999+Nitesh_x!!" in orange-red small-caps style. Preview "[Voice Room]newbie". Time 13:45.
5. Badge **1**. Name "☠︎Sameer💋" red italic. Preview "[Voice Room]SINGH ji IS BACK 💀". Time "22:50 yesterday".
6. Badge **1**. Name "Sharlet" with decorative glyphs and 🍷. Preview "1111". Time "22:28 yesterday".
7. Name "*✧Shinobu*✧" italic script. Preview "Hi, thank you for adding me as a friend!". Time "22:26 yesterday".
8. Name "ᶻᵒIV 🖤". Preview "Hi, how you doing?". Time "21:58 yesterday".
9. Name "Sharma ji" plus blue outlined "Official" pill. Preview "The ᴡᴀꜱʜ ⁹⁰³ you are following invited you to a vo…". Time "07:28 yesterday".

Rules: preserve decorative Unicode names exactly; names and previews single-line with ellipsis; time right-aligned secondary color; badge overlaps avatar top-right.
- [ ] Header, stories row, row component, badge, Official pill, ellipsis rules, nav
- [ ] Data from existing chat backend (no mock rows)

---

## 4. IMG-02: Home / WePlay

Top bar (below status bar): round avatar (left); coin pill with gold coin icon, "75" and orange "+" (tap "+" opens Coins, spec pending); right: "Mystery Society" tile (small framed image with 2-line label) and "Events" (blue-cyan star icon with label).

Shortcut row (three hexagon-badge icons with labels, evenly spaced): **Ranking** (purple hexagon, gold crown), **Tasks** (blue hexagon with clipboard/checkmark, red dot), **Friends** (teal hexagon). Each opens its own screen (specs pending).

Feed card (about 24dp corners, soft shadow, white):
- Header: avatar, username "Anime_Lover" with purple verified check, light-cyan "Follow" pill, vertical three-dot menu.
- Image with large radius, counter pill "1/16" top-right (dark translucent).
- Overlay action row on image: red heart + "12.5K", comment bubble + "842", a repost/face-sparkle style icon + "398", paper-plane send icon, bookmark at far right.
- Below: stacked 3 small avatars + "12.5K Liked", caption "Good Vibes Only 💙✨", "2h ago" secondary.
- Next card begins: "Gojo_Fan" verified.
- [ ] Top bar, shortcut row, feed card, overlay row (custom icons), counters, pagination pill, follow state
- [ ] Interactions: coin "+" opens Coins; Ranking, Tasks, Friends open their screens; Follow, like, comment, share, bookmark, three-dot

---

## 5. IMG-03: Individual chat

Header: back chevron (navy), avatar (about 48dp), name "⚜ DANGER ⚜" bold navy, green dot + "Online"; right: phone icon, video-camera icon (outline, navy), vertical three-dot menu (menu content NOT provided).

Message area:
- Center date chip "Today, 9:24 PM" (lavender pill).
- System chip with add-friend icon: "You are now friends. Say hello! 💙".
- Sent (right, light blue, avatar on right): "Hey! What's up? 👋" 9:25 PM + double tick; "I'm good! Let's join a voice room 🔥" 9:27 PM + double tick.
- Received (left, lavender, avatar left): "Hello bro! How are you? ❤️" 9:26 PM; voice note (blue circular play button, waveform, "0:12", 9:28 PM); "Nice! 😍" 9:30 PM.
- Sent image message (anime image, large radius, download icon top-right in circle, "9:29 PM" + ticks bottom-right).

Input bar: mic icon (left), rounded field "Type a message…", emoji icon inside field right, gift icon (colorful), circular dark X button (toggles attachment panel).

Attachment grid (4 + 3), rounded light tiles with dark slate-blue icons and labels beneath: **Album, Camera, Private Photos (mask icon), Games (gamepad), Red Packet, Contact Card, Voice Chat (phone)**.
- [ ] Header, bubbles (sent/received), chips, voice-note player, image message, input bar, attachment grid with 7 actions
- [ ] Functionality: real send/receive via existing backend; each attachment opens its real function or is reported as unsupported
- [ ] Three-dot menu: BLOCKED until its screenshot is provided

---

## 6. IMG-04: Voice room

Header: back arrow; level badge (blue diamond "4"); room name "𝕯emon Slay…" (truncated, decorative); "Friends ID: I301772"; "Group" tag with icon; green shield badge; right controls: minimize "–", listener count "1", three-dot.

Seats:
- Top row: two circular seats joined by a heartbeat/pulse-line connector. Left shows a "Leave" overlay on avatar, name "SANEMI" (small caps); right shows avatar, name "ᶻᵒCrocodile" (italic). **Roles (Owner/Partner) NOT CONFIRMED.**
- Below: two rows, each with two pairs of empty seats (gold ring, "+" inside), pairs joined by the same pulse-line connector. Total 8 empty seats plus the top 2.
- Seat diameter about 80 to 90dp at a 612px-wide capture; derive sizes as fractions of screen width, not fixed dp.

Background: dark navy/purple neon scene: grid, "WEPLAY CLUB" neon sign (note: another app's branding, replace per product decision), neon balloons, glowing waveform at the bottom. Asset must be supplied or recreated.

Announcement panel (translucent dark): speaker icon + "Announcement" in gold; body text with decorative lines, emoji, "Our Golden Rules" list (Respect everyone 💫, Stay friendly & positive 😊, Support each other like a true squad 💛, No hate, only good vibes ✨), footer "Welcome to the Demon Slayer Family 💛 / 𝔇𝔖 on top..".

Floating widgets: envelope event card (bottom-right, with close "x" and 3 page dots); treasure/gift building icon with red dot.

Bottom bar: speaker icon, muted-mic icon, "Type…" field, emoji, gift (colorful), treasure chest, 2x2 grid menu.
- [ ] Header, seat grid, connectors, empty/occupied seat states, announcement, floating widgets, bottom bar
- [ ] Owner auto-seat on room creation (see section 8)
- [ ] BLOCKED: Partner seat (needs screenshot and lock rule), Music UI, seat menus, room menu, settings

---

## 7. Behavior and permissions needing answers

- IMG-04: which top seat is Owner, which is Partner?
- Partner seat default: locked or unlocked? Who may unlock?
- Meaning/trigger of the "Leave" overlay on a seat.
- Are the "WEPLAY CLUB" background and branding to be reused or replaced?
- Fonts: is a specific font known? Otherwise one is chosen and reported.

---

## 8. Owner-seat bug: investigation checklist

1. Find the room-creation function (ViewModel/repository) and the Firestore (or backend) write.
2. Find where seats are modeled (seat index, occupant uid, locked flag).
3. On create, write the room doc and the owner seat in one **transaction/batch**: `hostId = uid`, `seats[ownerIndex].uid = uid`.
4. Guard against duplicates: a seat transaction must verify the seat is empty and the user is not already seated.
5. On room open, read seat state from the backend; do not rely on a client tap to sit.
6. Verify: create room, owner is seated with their real avatar; reopen the room, owner persists.

---

## 9. Voice-room discovery swipe

Page order and tab set (Join, Following, others) are NOT provided. Implement with `HorizontalPager` plus tab indicator synced to pager state. Do not use delayed page changes. Blocked on the discovery screenshot.

---

## 10. Responsiveness

- Use window insets (status bar, navigation bar, IME) with edge-to-edge.
- Sizes as fractions or `dp` with `weight`, avatars via `aspectRatio`; no fixed pixel-derived layouts.
- Test at small (360dp), medium (411dp) and large widths, and at font scale 1.3x.

---

## 11. Final report template (per screen)

Reference ID | Files modified | UI status | Functionality status | Build/test | Screenshot comparison | Remaining differences | Blocked

Statuses: VERIFIED, IMPLEMENTED BUT NOT VERIFIED, BLOCKED, NOT IMPLEMENTED.

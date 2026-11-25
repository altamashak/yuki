# YUKI Voice Room — Complete Implementation Master Prompt (v2)

Nov 21, 2026 · @Wh

## 1. Role, Rules and Mandatory Pre-Work

You are a senior mobile and backend engineer working inside my EXISTING YUKI (雪 YUKI) application. Implement a complete, real-time Voice Room feature directly in this project, using four reference screenshots for layout and behaviour and YUKI's existing design system for appearance.

**Hard rules**

- Modify the existing project. Do not create a separate app, demo, prototype or throwaway UI.
- Keep every existing feature and navigation item (Calls, Chats, Moments, Profile and others) working.
- No fake data: no invented rooms, users, participant counts, speaking indicators or audio animations.
- No non-functional buttons. If a control cannot be completed, say so and wire it to a clearly labelled, honest state.
- Do not stop after producing a plan. Implement, run and test.
- Never claim a feature works (especially background audio) unless you actually tested it on a real device or emulator, and state which.
- Request only the permissions the feature needs, and do not bypass operating-system restrictions.

**Mandatory pre-work before editing any file**

1. Inspect the whole project: stack, folder structure, build system, package manager.
2. Map the current navigation structure and bottom navigation component.
3. Identify existing authentication, user profile, chat and messaging systems.
4. Identify the backend (API, database, realtime layer) and any existing WebRTC or audio service. Reuse it where appropriate.
5. Identify existing permission handling, app lifecycle handling and foreground-service usage.
6. Identify the design tokens: colours, typography, spacing, radii, icons, glass components.
7. Write a short findings summary (max 15 lines), then proceed to implementation without waiting.

## 2. Reference Images

Four screenshots define layout and interaction. Analyse each one carefully before building. Colours, fonts and component styling always come from YUKI's existing design system, never from the screenshots.

| Image | Screen | Defines |
| --- | --- | --- |
| 1 | Voice Room Discover Page | Tabs (Related / All / Popular), category chips, room list rows, search, create (+) button, "Create Your Voice Room" bar |
| 2 | Inside Voice Room | Header, host avatar, 4×2 seat grid, system messages, bottom control bar (mic, speaker, chat, emoji, gift) |
| 3 | Room Info panel (bottom sheet) | Room cover, title, room ID with copy, settings and share icons, owner row, Online count, Announcement |
| 4 | Room Settings screen | Owner-only settings list: Title, Announcement, Room Mode, Room Tag, Room Background, Partner Seat, chat bans, Password |

**Notes on the references**

- Image 3 and Image 4 come from a different app with a light theme. Reproduce their structure and functions only. Restyle them to YUKI (dark glass panels in the room, matching YUKI settings screens elsewhere).
- Names, avatars, badges and counts visible in the screenshots are sample content. Never hard-code them.

## 3. Navigation and Discover Page (Image 1)

**Bottom navigation**

- Add Voice Room as an additional destination in the existing YUKI bottom navigation, using the existing nav component, icon style and active-state treatment.
- Do not remove, rename or reorder existing items. If the bar is crowded, follow the existing overflow pattern and explain the choice.
- Tapping Voice Room opens the Discover Page. Verify navigation from and to every other tab still works.

**Discover Page layout**

- Header: YUKI wordmark, search icon, and a create (+) button.
- Primary tabs: Related, All, Popular. Default is All.
- Category chips (horizontally scrollable): All, Friends, PK, Music, Video, Game, Chat.
- Room row: cover image, room name, category label, live participant count, optional mode label (for example Group PK), optional badges, and a Join button.
- Pinned bottom bar: "Create Your Voice Room" with chevron, opening the create flow. Hide or replace it with the mini-player when the user is already in a room (see section 6).
- Smooth scrolling, pull-to-refresh, pagination or infinite scroll, and skeleton loading states.

**Data and behaviour**

- Rooms come only from the backend. Participant counts come from live presence data, not stored guesses.
- Related = rooms matching the user's friends, follows and past rooms. Popular = ranked by real live participant count. All = every public room. Define these rules explicitly in the backend.
- Category chips filter server-side. Search matches room name and room ID.
- Badges (crown, verified, red packet and similar) appear only if the existing backend supports them. Otherwise omit them.
- Private or password rooms show a lock indicator and prompt for the password on Join.
- Empty state in YUKI style when no rooms exist, with a clear Create Room action. Also handle error and offline states with retry.
- Tapping a row or Join opens Inside Voice Room, after server-side access validation.

## 4. Inside Voice Room (Image 2)

**Layout, top to bottom**

1. Header: back arrow, YUKI mark, room name, "Voice Room" label, participant count, three-dot menu. Tapping the room name or header opens the Room Info panel (section 5). The three-dot menu opens room actions (share, report, settings for owner, leave).
2. Host area: large circular host avatar with a ring, crown badge, username, and a Host label. Show the real owner profile. Tapping the host opens their profile card.
3. Seat grid: eight seats in a 4×2 layout, close to Image 2's proportions. Empty seats show a plus icon.
4. System messages: a welcome message with the community rules and event messages such as background changes, joins and seat changes, generated by real events only.
5. Chat message list: real room messages, scrolling above the control bar.
6. Bottom control bar: microphone toggle, speaker/mute-room-audio toggle, chat input, emoji, gifts.

**Seat behaviour**

- Tapping an empty seat: request microphone permission if needed, then claim the seat atomically on the server. Two users must never hold the same seat; the loser of a race gets a clear message.
- An occupied seat shows the real avatar, username and microphone state (muted, unmuted, speaking).
- Speaking indicators are driven by real audio levels from the audio engine, never by animation alone.
- If microphone permission is denied, explain why it is needed and offer Retry and Open Settings.
- Users can leave a seat without leaving the room. Seat changes update all participants in real time.
- Owner and admin controls on a seat: lock or unlock seat, mute a speaker, invite to seat, move to listener, remove from seat, kick or ban from room. Permission checks happen on the server.

**Audio**

- Use real-time audio (WebRTC or the project's existing audio service). Listeners receive audio; only seated users with the mic enabled transmit.
- Handle audio focus, Bluetooth and headset routing, speaker/earpiece switching, and mic permission revoked mid-session.
- Reconnect automatically after network loss and restore seat and mic state if the seat was not reassigned. Show a clear reconnecting state.

## 5. Room Info Panel (Image 3) and Room Settings (Image 4)

These two screens are now fully specified. Build them as separate modules (RoomInfoSheet, RoomSettingsScreen) that plug into the room header and menu, so the room screen itself is not rewritten.

**5.1 Room Info panel**

Opens as a bottom sheet when the user taps the room name or header. It overlays the room, which stays connected underneath.

- Room cover image (rounded square), room title and room ID with a copy-to-clipboard button.
- Settings (gear) icon: visible to the owner and permitted admins only, opens Room Settings.
- Share icon: shares a room invite link or room ID through the system share sheet, plus an in-app share to chats.
- Owner row: owner avatar, username and an Owner label.
- Online row: real live count with a chevron, opening the online users list (avatar, name, role, seat status). Owner and admins can manage users from that list; everyone else can view profiles.
- Announcement section: shows the current announcement, or a quiet empty state. Update live when the owner edits it.
- Dismiss by swipe down or tapping outside.

**5.2 Room Settings screen (owner and permitted admins)**

| Setting | Control | Behaviour |
| --- | --- | --- |
| Title | Text field screen | Rename the room. Validate length and moderation rules. Updates the Discover listing and room header live. |
| Announcement | Multi-line editor | Saved on the backend, shown in the Info panel and optionally posted as a system message. |
| Room Mode | Picker, default Normal | Define the available modes (for example Normal, Group PK, Music) from what the backend supports. Do not offer modes that are not implemented. |
| Room Tag | Picker, default unselected | Category tag used for Discover filtering (Friends, PK, Music, Video, Game, Chat). Changing it moves the room between Discover filters. |
| Room Background | Picker with preview | Preset YUKI backgrounds, default Brief. Optional custom upload if storage exists. Posts the system message "Owner changed the background" to everyone. |
| Partner Seat | Picker, default Disabled | Optional paired-seat mode. If you cannot implement it fully, keep it clearly marked as unavailable rather than faking it. |
| Ban Text Chatting | Toggle | Server-enforced. Blocks text messages from non-admin users and shows a notice in the chat bar. |
| Ban Photo Chatting | Toggle | Server-enforced. Blocks image messages from non-admin users. |
| Ban Red Packet | Toggle | Only if red packets or gifts of this type exist in YUKI. Otherwise hide the row. |
| Password | Toggle plus password entry | Hash the password on the server. Joining a password room requires the password. Disabling removes it. |

**Rules for settings**

- Every change is saved through the backend, validated on the server, and broadcast in real time to everyone in the room.
- Only the owner, and admins the owner has granted permission, can open or change settings. Enforce this on the server, not only in the UI.
- Back returns to the room without disconnecting the user.

## 6. Persistent Draggable Mini-Player (Most Important Requirement)

A user can minimise an active room, move around YUKI, and return to the same live room without losing the connection.

**Architecture requirement**

- The room session (audio connection, realtime socket, seat, mic state, message stream) must live in an app-level service or store that is independent of any screen. Screens only render and control it. Navigating away must never dispose it.
- Only one active room session at a time. Joining another room asks the user to confirm leaving the current one.

**Back versus Leave**

| Action | Result |
| --- | --- |
| Back arrow, system back, swipe back, navigating to another tab | Minimise. Return to the previous screen, keep the connection, show the mini-player. |
| Leave Room (menu option or mini-player close, after confirmation) | Disconnect, release the seat, stop mic transmission, remove the mini-player, notify the room. |

Never leave the room as a side effect of navigating back.

**Mini-player**

- Compact glass pill in YUKI style: room icon, room name, Live indicator, mic state, and a close (leave) button. Example: room icon, Anime Discussion, Live, close.
- Draggable anywhere on screen, snapping to the nearest edge on release, remembering its position, and kept within safe areas.
- Visible on all main screens (Chats, Moments, Profile, Calls, Discover) and not covering primary controls. Move it automatically if it would overlap the bottom navigation or keyboard.
- Tap returns to the same room in its previous state (same seat, mic state, chat scroll position).
- Close icon asks for confirmation ("Leave Anime Discussion?") before disconnecting.
- While a room is active, replace the large "Create Your Voice Room" bar on the Discover Page with the compact indicator.

**Mic rules while minimised**

- Keep receiving room audio. Transmit microphone audio only if the user explicitly enabled the mic and holds a seat.
- Show a clear mic-on indicator on the mini-player and, on Android, in the persistent notification.

**App lifecycle and platform handling**

- Android: use a foreground service of the correct microphone and media-playback types with a persistent notification, only for the duration of an active room. Declare only the permissions required (microphone, foreground service types, notifications, Bluetooth connect if routing needs it).
- iOS (if applicable): configure the audio session category and enable the audio background mode only if needed.
- Handle screen lock, app backgrounding, incoming phone or other calls, audio focus loss and regain, Bluetooth and headset connect or disconnect, network changes, automatic reconnection, and microphone permission being revoked while in a room.
- On app kill or session timeout, the server releases the seat after a defined grace period.
- Do not claim background audio works until tested on a real supported device with the screen locked. Report exactly what was tested.

## 7. Create Room, Backend, Realtime and Security

**Create Room flow**

- Opened from the (+) button or the Create Your Voice Room bar.
- Fields: room name, description, category (Friends, PK, Music, Video, Game, Chat), cover image (upload and crop), visibility (public or private), password (optional), entry permissions, seat permissions (who may take a seat: anyone, approval required, invited only), and host controls.
- Validate inputs, show progress, handle upload and network errors.
- Persist through the backend. On success, enter the new room automatically as owner, and list it on Discover by visibility and category.
- One user may own a limited number of active rooms; define and enforce the limit on the server.

**Backend capabilities**

- Room creation, update and deletion or closing; room discovery with search, filters, paging and ranking.
- Join, leave and presence tracking with heartbeats and a timeout, so counts reflect real live users.
- Seat occupancy with atomic claim and release (database transaction or equivalent lock). Eight seats per room.
- Roles: owner, admin, member, listener, with permissions enforced server-side.
- Microphone and mute state, speaking state from real audio signals.
- Room messages (text, emoji, gifts and, if allowed, images), system messages, moderation bans and kicks, reports.
- Room settings from section 5 (announcement, mode, tag, background, partner seat, chat bans, password).
- Reconnection with state resync, and real-time broadcast of participant, seat, setting and message changes.

**Suggested data entities (adapt to the existing schema)**

| Entity | Key fields |
| --- | --- |
| Room | id, public room ID, ownerId, title, description, coverUrl, category, mode, tag, backgroundId, visibility, passwordHash, announcement, banText, banPhoto, banRedPacket, partnerSeatMode, status, createdAt |
| RoomMember | roomId, userId, role, joinedAt, lastSeenAt, banned, mutedUntil |
| Seat | roomId, index (0-7), userId, locked, micEnabled, updatedAt |
| RoomMessage | id, roomId, userId or system, type, body, createdAt |
| RoomReport | id, roomId, reporterId, targetId, reason, createdAt |

**Audio and realtime architecture**

- Inspect first, then reuse any existing WebRTC, SFU or realtime service. If none exists, choose a suitable, maintained option (for example a hosted SFU such as LiveKit, or an existing WebRTC stack) and explain the choice, cost and limits.
- Issue short-lived audio tokens from the backend only after validating authentication, room access, bans and password.
- Use a realtime channel (WebSocket or the project's existing mechanism) for presence, seats, settings and chat.

**Security**

- Authenticate every request. Validate room access, role and permissions on the server for every action, including settings, seat moves, kicks and mutes.
- Rate-limit joins, messages and seat claims. Sanitise all text. Never trust client-reported roles or counts.
- Do not expose passwords, tokens or private room data to unauthorised users.

## 8. YUKI Design Rules, Testing and Deliverables

**Design system (priority order)**

1. YUKI's existing design system first.
2. The reference images second, for layout and function only.

- Reuse existing colours, typography, font weights, icon style, spacing, corner radii, buttons, navigation style and glass components.
- Use transparency and blur sparingly, only where they help legibility. Avoid oversized controls, heavy gradients, glow effects and decoration.
- The Room Info sheet and Settings screen follow YUKI's own settings and sheet patterns, not the light theme of the references.
- Support dark and light modes if YUKI does, plus accessibility basics: touch targets, contrast, labels for screen readers.
- The result must look like a native part of YUKI.

**Modularity**

Keep room header actions, the host profile card and the online user list as separate modules with clear navigation hooks, so later reference screens (for example the host profile popup) can be added without rewriting the room.

**Test plan (run on real devices or emulators where possible, and use two or more accounts)**

1. Open YUKI and tap Voice Room in the bottom navigation. Existing tabs still work.
2. Browse rooms, switch Related, All and Popular, use category chips, and search.
3. Open a room and confirm the info sheet opens from the header.
4. Join a seat. Confirm the microphone permission prompt, denial path and retry.
5. Verify real audio between two devices, and that the speaking indicator matches real transmission.
6. Two users tap the same seat at once. Only one wins.
7. Press Back. Confirm the room stays connected and the mini-player appears.
8. Go to Chats, Moments, Profile and Calls. Mini-player stays visible, draggable, and not covering controls.
9. Tap the mini-player and return to the same room, seat and mic state.
10. Lock the screen, background the app, switch network, toggle Bluetooth, and take a phone call. Record the result for each.
11. Owner changes title, announcement, background, tag, chat bans and password. Verify every participant sees the update live and the server rejects non-owner attempts.
12. Leave the room explicitly. Audio stops, seat is released, mini-player disappears, counts update.
13. Create a new room and confirm it appears on Discover in the right category and visibility.

Fix every defect found and retest.

**Final report must include**

- Files changed and added.
- Features implemented, and any section left incomplete with the reason.
- Backend changes, including schema and endpoints.
- Permissions added and why each is needed.
- Tests performed, on which devices, with pass or fail.
- Working features versus remaining limitations, stated honestly.

**Final instruction**

Implement the complete YUKI Voice Room feature directly in the existing project. Images 1 and 2 define discovery and the room, Images 3 and 4 define the room info panel and owner settings, and YUKI's design system defines how everything looks. The most important outcome is that users can minimise a room, navigate anywhere in YUKI, and return to the same live room through a small draggable mini-player without losing their connection.

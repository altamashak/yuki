# 雪 YUKI — Feature Status

> **Policy Note:** No fake metrics, balances, or mock participants are injected. Every control shown in the UI maps to a real action or is intentionally excluded per **D2**.

---

## 1. Feature Implementation Matrix

| Feature Area | Persistence / Backend | Runtime Dependencies | Current Status | Details & Known Limitations |
|---|---|---|---|---|
| **Google Sign-In & Auth** | Firebase Auth + Firestore `users/{uid}` | Jetpack `CredentialManager`, `GoogleIdOption`, Play Services | **Implemented** | Real Google Sign-In flow, onboarding check (`isOnboardingComplete`), Sign Out & Delete Account cleanup in `MainActivity.kt` / `GoogleSignInHelper.kt`. Requires valid OAuth client SHA-1 / web client ID in Firebase console for physical device builds. |
| **Profile & Settings** | Firestore `users/{uid}` + `SharedPreferences` (`yuki_app_prefs`) | `PhotoPicker` (`PickVisualMedia`) | **Implemented** | Edit Profile (`name`, `username`, `bio`, `avatar`), Yuki ID mask/unmask (`YK-••••`), QR profile token & reset, Appearance (`System`/`Light`/`Dark` + chat backgrounds), Notification prefs, App Lock 4-digit PIN. |
| **Voice Rooms (Discover & Live)** | Firestore (`voice_rooms`, `seats`, `members`, `messages`, `signals`, `bans`, `secrets/lock`, `voice_history`, `voice_room_reports`) | `RECORD_AUDIO`, `POST_NOTIFICATIONS`, `BLUETOOTH_CONNECT`, WebRTC (`stream-webrtc-android`), `VoiceRoomForegroundService` | **Implemented (Full Firestore + WebRTC)** | Real-time discovery (`Related \| All \| Popular`), room code lookup, salted SHA-256 4-digit password lock, atomic 8-seat Firestore transactions, **owner auto-seated on Seat 1 (`seatIndex = 0`) on room creation**, single-seat duplicate eviction inside `claimSeat`, mic/speaker mute, audio route switching, host moderation (lock/mute/kick/ban/admin/close), draggable mini-player (`VoiceRoomMiniPlayer`). |
| **Home Feed** | Reads live Firestore Voice Rooms + session Moments/Stories/Chats/Calls | `PullToRefreshBox`, `PhotoPicker` | **Implemented** | Top bar (`Friends` pill, Calls, Search, Notifications sheet), Stories horizontal strip, Live Voice Rooms horizontal cards (shown when real rooms exist), `3:4` Moment cards with Like / Comment jump / Save / Share `Intent` / Follow (`users/{uid}/following`). |
| **1:1 & Group Chats** | Session state in `YukiRepository` | `PickVisualMedia`, `OpenDocument` | **Implemented (Session / In-Memory)** | Conversation list with swipe Mute/Hide/Delete, Hidden Chats lock gate, `ConversationScreen` with reply strip, voice note UI bar, image & document attachments, disappearing TTL selector. *Not yet synced to Firestore messaging collections or Firebase Storage.* |
| **Stories & Moments** | Session state in `YukiRepository` | `PickVisualMedia` | **Implemented (Session / In-Memory)** | 24h TTL Story publishing & viewer (`StoryViewerScreen`), Moment composer, `For You \| Following` feed, Comments bottom sheet, Save/Unsave, Report, Hide, Delete own Moment. *Media URIs are local content URIs without Firebase Storage upload yet.* |
| **Voice & Video Calls** | Session call log in `YukiRepository.calls` | `CallOverlay.kt` | **Partial (Local Overlay + Call Log)** | Accessible from Home Quick Call icon, Chats overflow menu, Profile Quick Access, Conversation header, and Contact Profile. Renders active call timer, mute/speaker/camera controls, and saves `CallRecord` entries; **1:1 direct call WebRTC peer signaling is not wired** (WebRTC is implemented in `VoiceRoomAudioEngine` for Voice Rooms). |
| **Contacts, Groups & Communities** | Firestore user lookup (`lookupYukiUserRemote`) + session lists | `QrCodeCanvas`, `QrScannerScreen` | **Implemented** | Real Firestore YUKI ID / username search (`MemberPreviewScreen`), QR token encode/lookup, alphabetical contact grouping (`groupContactsAlphabetically`), New Group / New Community creation. |

---

## 2. Intentionally Excluded Features (Decision D2)

Per finalized decision **D2**, the following items from third-party references (`WePlay`) and draft screenshots are **strictly omitted** from code and UI:
- Coins / Gold wallet balances & top-up flows
- Daily tasks / check-in reward ladders
- Leaderboards / wealth / charm rankings
- Virtual gift chests, red packets, and paid gift sending triggers
- VIP membership badges or upsell gates
- `Partner Seat` mode in Voice Room creation and `RoomSettingsScreen` (`partnerSeatMode` stays `"DISABLED"` in Firestore rules & model)
- Embedded mini-games or game-room promo cards on Home
- Any `"WePlay"` branding, mascots, or copy

# 雪 YUKI — Project Audit

> **Status:** Post-Redesign Audit (Actual On-Disk State)  
> **App Identity:** `雪 YUKI` (`applicationId = com.aistudio.yuki.chat`, `namespace = com.example`)  
> **Build Toolchain:** AGP `9.1.1`, Kotlin `2.2.10`, Compose BOM `2024.09.00`, `compileSdk = 36`, `minSdk = 24`, `targetSdk = 36`

---

## 1. Existing Architecture & Module Structure

YUKI is a single-module Android Jetpack Compose application (`:app`) using Kotlin Coroutines, `StateFlow` (`collectAsStateWithLifecycle`), Firebase Firestore, Firebase Authentication (Google Sign-In via Jetpack Credential Manager), Firebase App Check (`debug` / `recaptcha`), and Stream WebRTC (`io.getstream:stream-webrtc-android:1.3.10`).

### 1.1 Gradle & Dependency Inventory
Verified in `gradle/libs.versions.toml` and `app/build.gradle.kts`:
- **UI & Compose:** `androidx.compose.material3`, `androidx.compose.ui`, `material-icons-core`, `material-icons-extended`, `activity-compose` (`1.10.1`), `navigation-compose` (`2.8.9`), `coil-compose` (`2.7.0`)
- **Lifecycle & State:** `lifecycle-runtime-ktx` / `viewmodel-compose` / `runtime-compose` (`2.8.7`), `kotlinx-coroutines-android` / `core` (`1.10.2`)
- **Backend & Auth:** `firebase-bom` (`34.17.0`), `firebase-firestore`, `firebase-auth`, `firebase-appcheck-recaptcha`, `firebase-appcheck-debug`, `firebase-ai`, `androidx.credentials` (`1.5.0`), `googleid` (`1.1.1`)
- **Real-Time Audio & Networking:** `stream-webrtc-android` (`1.3.10`), `retrofit` (`2.12.0`), `converter-moshi` (`2.12.0`), `moshi-kotlin` (`1.15.2`), `okhttp` (`4.10.0`), `androidx.room.*` (`2.7.0`, declared in dependencies, not actively driving UI flows), `androidx.datastore:datastore-preferences` (`1.1.7`)
- **Testing:** `junit` (`4.13.2`), `robolectric` (`4.16.1`), `androidx.compose.ui:ui-test-junit4`, `kotlinx-coroutines-test` (`1.10.2`)
- **Pre-commented Unused Libraries:** `accompanist-permissions`, `camera-*`, `play-services-location` (intentionally commented out to preserve zero-permission Photo Picker compliance and keep APK slim).

### 1.2 Source Tree Overview (`app/src/main/java/com/example/`)
- **Entry & Application:**
  - `MainActivity.kt` — Single-activity host (`enableEdgeToEdge()`), Firebase Auth gate, `HorizontalPager` 5-tab container, `AnimatedContent` `SubScreen` routing, global Voice Room mini-player overlay, switch/leave/password dialogs.
  - `YukiApplication.kt` — App-level initialization of Firebase, App Check, `YukiRepository`, `VoiceRoomRepository`, `VoiceRoomAudioEngine`, `VoiceRoomSessionManager`.
- **Data & Models:**
  - `data/YukiRepository.kt` — Auth/user profile Firestore sync (`users/{uid}`, `users/{uid}/following`, `users/{uid}/settings`), user lookup, `SharedPreferences` (`theme_mode`, `chat_background`, `notif_*`), and session/in-memory stores for chats, contacts, stories, moments, calls, blocked users, communities, visitors, reports.
  - `data/VoiceRoomRepository.kt` — Live Firestore CRUD + snapshot observers for `voice_rooms`, `seats`, `members`, `messages`, `signals`, `bans`, `secrets/lock`, `voice_history`, `voice_room_reports`.
  - `data/FirestoreErrorHandler.kt`, `data/GoogleSignInHelper.kt`, `data/LegalContent.kt`
  - `model/Models.kt`, `model/VoiceRoomModels.kt`
  - `util/PasswordHasher.kt` (room-salted SHA-256), `util/ShakeDetector.kt`
- **Voice Room Audio & Service (`voiceroom/`):**
  - `VoiceRoomAudioEngine.kt` — WebRTC peer connection & audio routing (`SPEAKER`, `EARPIECE`, `BLUETOOTH`) via `signals` subcollection.
  - `VoiceRoomDiscoverViewModel.kt` — Room discovery streams (`Related` [Recents / I joined / Following], `All`, `Popular`), tag filters, search/lookup, pagination.
  - `VoiceRoomForegroundService.kt` — Persistent microphone + media playback foreground service notification.
  - `VoiceRoomSessionManager.kt` — Single-room active session manager, seat/mic state machine, heartbeat loop (20s), permission revocation & network reconnect handling, mini-player state.
- **Design System & Reusable Components:**
  - `ui/theme/`: `Color.kt`, `Theme.kt`, `Type.kt`, `Dimens.kt`, `Shape.kt`
  - `ui/components/`: `YukiComponents.kt`, `YukiCommonPrimitives.kt`, `CommonComponents.kt`, `ChatComponents.kt`, `CallOverlay.kt`, `VoiceRoomMiniPlayer.kt`, `QrCodeCanvas.kt`
- **Screens (`ui/screens/` & `ui/screens/voiceroom/`):**
  - 30 top-level screen files + 7 Voice Room screen/helper files (catalogued in full in `YUKI_SCREEN_INVENTORY.md`).

### 1.3 Resources & Assets (`app/src/main/res/`)
- **Font:** `res/font/nunito.ttf` (bundled local Nunito font family supporting Regular, Medium, SemiBold, Bold weights).
- **Custom Drawables (`res/drawable/`):**
  - Brand & Wallpaper: `yuki_cat_logo.png`, `yuki_icon_fg_1790809825895.jpg`, `yuki_wallpaper_1790809814702.jpg`
  - Adaptive Launcher Icon XMLs: `ic_launcher_background.xml`, `ic_launcher_foreground.xml`, `mipmap-anydpi-v26/ic_launcher*.xml`, `mipmap-*/` densities
  - Custom Vector Icons: `ic_nav_home.xml`, `ic_nav_home_filled.xml`, `ic_nav_voice_room.xml`, `ic_nav_voice_room_filled.xml`, `ic_nav_chats.xml`, `ic_nav_chats_filled.xml`, `ic_nav_moments.xml`, `ic_nav_moments_filled.xml`, `ic_nav_profile.xml`, `ic_nav_profile_filled.xml`, `ic_yuki_wave.xml`
- **Firebase & Config:** `app/google-services.json`, `res/values/firebase_applet_config.xml`, `firebase.json`, `firebase-blueprint.json`, `firestore.rules`, `firestore.test.js`.

---

## 2. Key Audit Findings & Fixes Applied

### 2.1 Confirmed Product Decisions (Reconciling Spec Revisions)
Earlier specification `YUKI_UI_SPEC.md` (`IMG-02`, `IMG-04`) included gift chests, coin/Gold balances, daily tasks, rankings, games, and a cyan accent draft. The finalized master decision set (**D1–D5**) takes precedence:
1. **D1 Palette:** Violet + White + Navy (`#7B4FE8` primary, `#6B3FE0` links, `#F1ECFF` container, `#1B1A4B` navy text, `#DCD6F5` outlines, `#FAFAFF` canvas; dark/voice room tokens `#0F0B1F` / `#1A1630` / `#B79CFF`).
2. **D2 Exclusions Enforced:** Zero coins/Gold, tasks, rankings, gifts, games, red packets, VIP badges, Partner Seat, or `"WePlay"` copy anywhere in UI.
3. **D3 Navigation:** Exact 5-tab `HorizontalPager`: `Home | Voice Rooms | Chats | Moments | Profile`. Calls moved out of the bottom bar into header entry points on Home, Chats, and Profile.
4. **D4 App Identity & Icon:** Kept `雪 YUKI`, `com.aistudio.yuki.chat`, and supplied `yuki_cat_logo.png` + custom adaptive launcher icon.

### 2.2 Voice Room Owner Auto-Seat & Atomic Single-Seat Bug (Spec §8) — Fixed
- **Root Cause Found:** `VoiceRoomRepository.createVoiceRoom` initialized all 8 seat documents (`0..7`) with `"occupantId" to ""`, so the room creator entered their own room unseated (`currentUserSeatIndex = null`, `micEnabled = false`) and `toggleSelfMic()` blocked them from speaking until manually tapping an empty seat. Additionally, `claimSeat` only checked the single client-reported `previousSeatIndex` rather than verifying all 8 seats in the transaction.
- **Fixes Applied:**
  - Added `VoiceRoomSeat.initialSeatsForOwner(...)` and `VoiceRoomSeat.vacatedSeatIndicesForUser(...)` in `VoiceRoomModels.kt`.
  - Updated `VoiceRoomRepository.createVoiceRoom` so seat `0` is created occupied by the owner (`occupantId = uid`, `micEnabled = false`, `locked = false`), complying with `firestore.rules` (`roomRef.set` completes before the batch so `isRoomAdmin(roomId)` succeeds).
  - Updated `VoiceRoomRepository.claimSeat` to read all 8 seat docs upfront inside `db.runTransaction` and atomically vacate any other seat occupied by `uid` before claiming the target seat.
  - Fixed `VoiceRoomSessionManager.leaveActiveRoomSuspend` to capture live member count before resetting `_members.value` to empty.

### 2.3 Manifest, Play Policy & Lint Findings — Fixed
- **ChromeOS Camera Feature:** Added `<uses-feature android:name="android.hardware.camera" android:required="false" />` alongside `CAMERA` permission in `AndroidManifest.xml`, eliminating Android Lint error `PermissionImpliesUnsupportedChromeOsHardware`.
- **Media Picking:** Uses zero-permission `ActivityResultContracts.PickVisualMedia` and `OpenDocument` rather than broad `READ_EXTERNAL_STORAGE` / `READ_MEDIA_*` permissions.
- **Navigation Back Handling:** Secondary screens use `BackHandler` inside `AnimatedContent` sub-screens and `VoiceRoomScreen` minimises rather than disconnecting.

### 2.4 Legacy & Unimplemented Backend Gaps (Honest Inventory)
- `YukiRepository.kt` persists user profile, following links, and local theme/notification preferences; however **direct 1:1 chats, messages, stories, moments, call logs, groups, communities, and blocked users currently operate in-memory per authenticated session** (no Firebase Storage bucket upload or Firestore messaging collections yet).
- **1:1 Call Signaling:** `CallOverlay.kt` implements the live call UI, timer, mute/speaker/camera controls, and records call logs in `YukiRepository`, whereas multi-user WebRTC media/signaling is implemented specifically for **Voice Rooms** (`VoiceRoomAudioEngine` + `voice_rooms/{roomId}/signals`), not 1:1 direct calls.
- **Google Sign-In Client ID:** Uses `google_web_client_id` from `firebase_applet_config.xml` / `R.string.default_web_client_id`; requires valid Firebase OAuth client configuration at runtime.

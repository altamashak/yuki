# Repository Inspection Report — 雪 YUKI Android

## 1. Tech Stack & Build Configuration
- **Language:** Kotlin 2.x (AGP built-in Kotlin support), Compose Compiler plugin
- **UI Framework:** Jetpack Compose + Material 3 (`material3` + `material-icons-extended`) + Coil (`coil-compose`)
- **Architecture:** MVVM + Repository (`YukiApplication`, `YukiRepository`, `VoiceRoomRepository`, `VoiceRoomSessionManager`, `VoiceRoomDiscoverViewModel`), StateFlow + `collectAsStateWithLifecycle()`
- **Navigation:** Custom root `SubScreen` enum + 5-tab `YukiNavTab` (`HOME`, `VOICE_ROOMS`, `CHATS`, `MOMENTS`, `PROFILE`) managed in `MainActivity.kt` (upgrading to `HorizontalPager` + `AnimatedContent` + `BackHandler` / Predictive Back)
- **Testing:** JUnit4 + Robolectric 4.x + Compose UI Test (`app/src/test/java/com/example/VoiceRoomRobolectricTest.kt`)

## 2. Entry, Theme & Assets
- **Entry:** `com.example.YukiApplication`, `com.example.MainActivity` (`enableEdgeToEdge()`, dark mode persisted in `SharedPreferences` `yuki_app_prefs`).
- **Theme (Pre-migration):** `Color.kt`, `Theme.kt`, `Type.kt`, `Dimens.kt`, `Shape.kt` used Cyan `#00CBF8`, DeepBlue `#0D1420`, Charcoal `#282830`, `FontFamily.Default`.
- **Fonts Installed:** `app/src/main/res/font/nunito.ttf` (`R.font.nunito`, variable/static Nunito via `font-util`).
- **Launcher Icon / Logo:** `app/src/main/res/drawable/yuki_cat_logo.png`, `ic_launcher_foreground.xml`, `ic_launcher_background.xml`, and `mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher*.png` derived from `/public/assets/aistudio/image_6065c7f5.png`.

## 3. Firebase & Backend Reality
- **`app/google-services.json`:** Present; Firestore named database ID `ai-studio-android-yuki-27d8f311-1996-43b6-b048-36e559306c83` configured in `strings.xml`.
- **Auth:** Firebase Authentication via Credential Manager Google Sign-In (`GoogleSignInHelper.kt`). Anonymous auth is unprovisioned/prohibited.
- **Firestore Collections Permitted by `firestore.rules`:**
  - `users/{uid}` (strict field allowlist: `uid`, `name`, `yukiId`, `username`, `bio`, `avatarUrl`, `email`, `createdAt`, `updatedAt`)
  - `users/{uid}/settings/{docId}` (e.g., `privacy`, `profile`)
  - `users/{uid}/voice_history/{roomId}`
  - `users/{uid}/following/{targetUid}`
  - `voice_rooms/{roomId}` (+ subcollections: `secrets`, `seats` 0..7, `members`, `messages`, `signals`, `bans`)
  - `voice_room_reports/{reportId}`
- **Important Constraint:** Because `firestore.rules` strictly enforces `keys().hasOnly(...)` on `users/{uid}`, A2 onboarding fields (`gender`, `ageRange`, `onboardingCompleted`) must be persisted in `users/{uid}/settings/profile` + `SharedPreferences` unless `firestore.rules` is separately amended and deployed.
- **Provisioning Gaps vs Ideal Spec (§7–§14):**
  - **Cloud Storage / RTDB / FCM (`firebase-messaging`) / Cloud Functions (Blaze) / LiveKit SFU:** Not provisioned in the current Gradle/Firebase configuration.
  - **Voice Room Audio Topology:** `VoiceRoomAudioEngine.kt` + `VoiceRoomSessionManager.kt` currently use **`stream-webrtc-android:1.3.10`** P2P mesh signaled over Firestore `voice_rooms/{roomId}/signals` (NOT LiveKit SFU). Preserved intact as requested (`android.permission.FOREGROUND_SERVICE_MICROPHONE`, `VoiceRoomForegroundService`).
  - **Chats / Moments / Stories / 1:1 Calls:** Local reactive `StateFlow` in `YukiRepository` + best-effort message writes to `conversations/{cid}/messages/{mid}` (requires Firestore rules update for cross-device multi-user chat sync, RTDB presence, Storage media upload, and FCM push).

## 4. Permissions & Manifest
- Declared in `AndroidManifest.xml`: `INTERNET`, `ACCESS_NETWORK_STATE`, `VIBRATE`, `RECORD_AUDIO`, `CAMERA`, `MODIFY_AUDIO_SETTINGS`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MICROPHONE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `POST_NOTIFICATIONS`, `BLUETOOTH_CONNECT`. Zero broad storage permissions (`READ_MEDIA_*` / `READ_EXTERNAL_STORAGE` not requested; Android Photo Picker + SAF `OpenDocument` used instead).

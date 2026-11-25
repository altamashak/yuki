# 雪 YUKI — Build and Test Report

> **Verified Against:** Final project state on disk after Home & Chat UI rebuild (`HomeFeedScreen`, `ConversationScreen`, `ChatComponents`, `MainActivity` comment wiring), `YUKI_Navigation_Icon_Pack.zip`, and `HomeAndChatRobolectricTest.kt`.

---

## 1. Build, Lint & APK Generation Results

| Check / Task | Command / Tool | Result | Output / Notes |
|---|---|---|---|
| **Applet Compilation** | `compile_applet` | **PASS** | `Build succeeded - the applet is compiled` |
| **Unit & Robolectric Test Suite** | `gradle :app:testDebugUnitTest` | **PASS** | `28` tests executed, `28` passed, `0` failed, `0` skipped, `0` errors |
| **Android Lint** | `gradle :app:lintDebug` | **PASS** | `0` errors, `79` warnings (`app/build/reports/lint-results-debug.html`) |
| **Debug APK Assembly** | `gradle :app:assembleDebug` | **PASS** | `app/build/outputs/apk/debug/app-debug.apk` (`73M`) |
| **Icon Pack Archive** | `YUKI_Navigation_Icon_Pack.zip` | **PASS** | `12` entries (`README.md` + 11 custom vector XMLs, `5.5K`) |

Combined Gradle verification command (`gradle :app:testDebugUnitTest :app:lintDebug :app:assembleDebug --console=plain`) completed with **`BUILD SUCCESSFUL in 38s`** (`58 actionable tasks: 6 executed, 52 up-to-date`).

---

## 2. Test Suite Breakdown (`app/build/test-results/testDebugUnitTest/`)

| Test Suite | File | Tests | Passed | Failed | Skipped | Duration |
|---|---|---|---|---|---|---|
| `com.example.ExampleUnitTest` | `app/src/test/java/com/example/ExampleUnitTest.kt` | 6 | 6 | 0 | 0 | `0.006s` |
| `com.example.ExampleRobolectricTest` | `app/src/test/java/com/example/ExampleRobolectricTest.kt` | 1 | 1 | 0 | 0 | `0.049s` |
| `com.example.HomeAndChatRobolectricTest` | `app/src/test/java/com/example/HomeAndChatRobolectricTest.kt` | 3 | 3 | 0 | 0 | `15.848s` |
| `com.example.VoiceRoomUnitTest` | `app/src/test/java/com/example/VoiceRoomUnitTest.kt` | 5 | 5 | 0 | 0 | `0.029s` |
| `com.example.VoiceRoomRobolectricTest` | `app/src/test/java/com/example/VoiceRoomRobolectricTest.kt` | 13 | 13 | 0 | 0 | `3.065s` |
| **Total** | | **28** | **28** | **0** | **0** | **~19.00s** |

### Verified Coverage Highlights
- **`ExampleUnitTest` (6):** YUKI ID format validation, masked ID formatting (`YK-81••••71`), 24h cleanup cutoff, disappearing message TTL, 24h story TTL, relationship state distinctness.
- **`ExampleRobolectricTest` (1):** Application context `R.string.app_name` (`雪 YUKI`).
- **`HomeAndChatRobolectricTest` (3):**
  1. `HomeFeedScreen` header (`Yuki`, `Friends` pill), Stories strip, Live Voice Rooms strip, `3:4` post card (`1/1`), Follow/Like toggles, and inline Comments bottom sheet input + submit.
  2. `HomeFeedScreen` skeleton loading state (`home_feed_skeleton`) when `isLoading = true`.
  3. `ConversationScreen` top bar online status & Voice/Video call actions, chronological multi-day Date Separators (`Yesterday` + `Today, ...`), image message circular Download control, voice note play button, rich File (`proposal.pdf`) & Contact Card (`Kenji Sato`) rendering, 2-row 6-tile Attachment Tray toggle, and mutually exclusive interactive Emoji Picker panel insertion + Send.
- **`VoiceRoomUnitTest` (5):** Room-salted SHA-256 `PasswordHasher`, `VoiceRoom` role & safe enum parsing, member heartbeat staleness cutoff, seat occupancy/mini-player state, owner auto-seat initialization (`seatIndex = 0`) & single-seat eviction.
- **`VoiceRoomRobolectricTest` (13):** `firestore_database_id` resource, Voice Room model defaults, alphabetical contact grouping (`A–Z`, `#`), 5-tab `YukiBottomNavBar` custom vector drawables & switching, `YukiPinBoxes`, `CreateVoiceRoomScreen` validation, `VoiceRoomDiscoverScreen`, `VoiceRoomMiniPlayer`, `RoomSettingsScreen`, listener permission gate, `NotificationSettingsScreen`, `AuthScreen`, and `CompleteProfileScreen`.

---

## 3. Environment & Runtime Verification Caveats

- **No ADB / Live Emulator Access in Container:** Neither `adb` nor instrumented `androidTest/` execution is available inside this cloud build container; Compose UI rendering, scrolling, and interactions were verified via **Robolectric (`SDK 36`)** alongside Android Lint and Debug APK assembly.
- **Live Device Flows Requiring Runtime Session:** Live Google Sign-In credential sheets, Firestore network writes, `MediaStore` file writes on physical storage, and WebRTC physical microphone/camera capture should be smoke-tested on the Streaming Android Emulator or a physical device.

# YUKI — Complete Project Audit & Architecture Report

**Audit Date:** 2026-11-24  
**Package / App Identity:** `namespace = "com.example"`, `applicationId = "com.aistudio.yuki.chat"`, `minSdk = 24`, `compileSdk = 36`, `targetSdk = 36`  
**Workspace VCS Status:** Not a `.git` repository in this build container (`git status` exited with code 128); surgical edits preserve all unrelated files in place.

---

## 1. Missing Reference & Environment Disclosures (Honest Reporting)

1. **Missing Home & Chat PNG Reference Screenshots:**
   - Inspected `/public/assets/aistudio/` completely. It contains only **two PNG files** (`image_4327f9b8.png` — Sign-in / Auth screen; `image_6065c7f5.png` — Yuki cat launcher/brand logo) and **four text/markdown prompt & specification files** (`YUKI_UI_SPEC_ee166df6.md`, `YUKI_COMPLETE_MASTER_IMPLEMENTATION_SPECIFICATION_8c9fcddc.md`, `YUKI_COMPLETE_AI_APP_BUILDER_MASTER_PROMPT_3c65b8ef.md`, `Paste_November_22__2026_-_3_44PM_552ead18`, plus `YUKI_Voice_Room___Complete_Implementation_Master_Prompt__v2__17acbf44.md`).
   - **No separate Home Page PNG (`IMG-02` / `A5`) or Chat Interface PNG (`IMG-01`/`IMG-03` / `A4`/`A6`) exists anywhere in the repository or attachments.** Visual structure for Home (`A5`) and Chat (`A4`/`A6`) is therefore derived directly from the detailed visual breakdown in `YUKI_UI_SPEC_ee166df6.md`, `YUKI_COMPLETE_MASTER_IMPLEMENTATION_SPECIFICATION_8c9fcddc.md`, and `yuki_reference_analysis/`.
2. **Palette Resolution:**
   - `YUKI_COMPLETE_MASTER_IMPLEMENTATION_SPECIFICATION_8c9fcddc.md` (Decision **D1**, overriding the older Cyan `#00CBF8` master prompt) and the current `Color.kt` / `colors.xml` establish the **YUKI Violet + White + Navy** system (`#7B4FE8`, `#FFFFFF`/`#FAFAFF`, `#F3F2FA`, `#1B1A4B`, `#0F0B1F`/`#1A1630`) with `YukiBubbleOut = #E6F0FF`, `YukiReadBlue = #1E5BFF`, `YukiOnlineGreen = #22C55E`, `YukiBadgeRed = #FF4D4F`.
3. **Excluded Non-Backed Features (D2 & Phase 7 Honesty Rule):**
   - Coin balances, top-ups, gifts, lucky packs, tasks, leaderboards/rankings, and verified badges are **intentionally omitted** because there is no wallet, currency, gift economy, or verification backend in YUKI, and fabricated balances/badges are prohibited.
4. **Headless Container Constraint:**
   - No Android Emulator or `adb` exists in this cloud environment. Instrumented tests (`androidTest`) and live emulator screenshots cannot be captured directly; Compose UI verification uses **Robolectric JVM Compose UI tests (`@RunWith(RobolectricTestRunner::class)`)**.

---

## 2. Project Architecture & File Inventory

### 2.1 Core Entry, State & Navigation
| File | Responsibility |
|---|---|
| `app/src/main/java/com/example/YukiApplication.kt` | Initializes Firebase App Check (`DebugAppCheckProviderFactory` in debug / `PlayIntegrityAppCheckProviderFactory` in release — wait, `AppCheck` configured in `build.gradle.kts`) and application singletons (`YukiRepository`, `VoiceRoomRepository`, `VoiceRoomSessionManager`). |
| `app/src/main/java/com/example/MainActivity.kt` (1,616 lines) | Enables edge-to-edge (`enableEdgeToEdge()`), hosts 5-tab `HorizontalPager` (**Home \| Voice Rooms \| Chats \| Moments \| Profile**) synchronized with `YukiBottomNavBar`, `VoiceRoomMiniPlayer` floating overlay, `CallOverlay`, and `SubScreen` state navigation with `BackHandler`. |
| `app/src/main/java/com/example/model/Models.kt` (227 lines) | Immutable domain models: `User`, `Contact`, `Conversation`, `Message` (`MessageType`: `TEXT`, `IMAGE`, `VOICE`, `LOCATION`, `SYSTEM`; `MessageStatus`: `SENDING`, `SENT`, `DELIVERED`, `READ`), `Story`, `Moment`, `MomentComment`, `CallRecord`, `Community`, `VoiceRoom`, `VoiceRoomMember`, `VoiceRoomSeat`, `VoiceRoomMessage`. |

### 2.2 Theme, Typography & Shared Components
| File | Responsibility |
|---|---|
| `app/src/main/java/com/example/ui/theme/Color.kt` | Centralized Violet/White/Navy light & dark `YukiColorPalette` (`LightYukiColors`, `DarkYukiColors`), semantic chat tokens (`bubbleOut = #E6F0FF`, `bubbleIn = #F3F2FA`, `readBlue = #1E5BFF`, `onlineGreen = #22C55E`), and story gradient brushes. |
| `app/src/main/java/com/example/ui/theme/Type.kt` & `res/font/nunito.ttf` | Bundled `NunitoFontFamily` scale (`title24`, `title20`, `heading17`, `body16`, `body14`, `support12`, `meta11`). |
| `app/src/main/java/com/example/ui/theme/Dimens.kt`, `Shape.kt`, `Theme.kt` | Standard spacing/dimensions (`appBarHeight`, `chatRowPitch`, `chatAvatarSize`, `bottomNavHeight`, `screenMargin`), pill/card shapes, `YukiTheme`. |
| `app/src/main/java/com/example/ui/components/YukiComponents.kt` | `YukiTabTopBar`, `YukiPushedTopBar`, `YukiSearchTopBar`, `YukiBottomNavBar` (5 tabs, pager-offset sliding lavender pill indicator, unread badges/dots), buttons, chips, text fields, settings rows, dialogs, bottom sheets, `YukiPinBoxes`, `VoiceRoomMiniPlayer`. |
| `app/src/main/java/com/example/ui/components/YukiCommonPrimitives.kt` | `YukiAvatar` (with optional online green dot and gradient ring), `YukiCoverImage`, `YukiBadge`, `YukiDot`, `YukiListRow`, `YukiTabRow`, `YukiEmptyState`, `YukiErrorState`, `YukiLoading`, `YukiShimmerList`, `YukiSnackbar`, `YukiOfflineBanner`, `YukiSystemMessage`. |
| `app/src/main/java/com/example/ui/components/ChatComponents.kt` (877 lines) | `ChatRowItem` (84dp pitch, swipe-left actions for Mute/Hide/Delete, pin & mute icons, unread badge/dot), `MessageBubble` (22dp/6dp tails, swipe-to-reply, `MediaPlayer` voice-note playback, reply quote), `ChatComposer` (reply bar, recording bar, text pill, attach/send). |
| `app/src/main/java/com/example/ui/components/CommonComponents.kt` & `CallOverlay.kt` | Shared call UI and WebRTC overlay. |

### 2.3 Screens (30 files + `voiceroom/`)
- **Home (`HomeFeedScreen.kt`, 949 lines):** Top bar (user avatar, `"Yuki"`, `"Friends"` pill, Calls, Search, Notifications sheet), horizontal Stories strip, Live Voice Rooms strip, Social Feed `3:4` post cards with `"1/1"` badge, bottom gradient overlay action bar, Follow pill, overflow menu, Pull-to-refresh.
- **Chats Tab (`HomeScreen.kt`, 547 lines):** Chats list (`Title20` `"Chats"`, Hidden Chats lock trigger, Search, Calls, Contacts, `+` popup menu for Add Contact / Search Group / New Group / New Community / Scan QR), Stories strip, Communities quick chips, `ChatRowItem` list with context menu.
- **Conversation (`ConversationScreen.kt`, 807 lines):** Top bar (Back, 46dp avatar w/ online dot, title/Online subtitle, Voice Call, Video Call, overflow menu for Profile / Disappearing Messages / Hide / Clear / Delete), chat background wallpaper support, `LazyColumn` of `MessageBubble`s, `ChatComposer` + 2-row Attachment Tray (`Album` via `PickVisualMedia`, `Camera` via `TakePicturePreview` + runtime `CAMERA`, `File` via `OpenDocument`, `Contact Card` picker, `Voice Call`, `Video Call`), `MediaRecorder` `.m4a` voice notes.
- **Voice Rooms (`ui/screens/voiceroom/*` + `voiceroom/*`):** Complete real-time Firestore + WebRTC + ForegroundService stack (`VoiceRoomDiscoverScreen`, `CreateVoiceRoomScreen`, `VoiceRoomActiveScreen`, `RoomSettingsScreen`, `RoomInfoSheet`, `OnlineMembersSheet`).
- **Other Preserved Screens:** `AuthScreen`, `CompleteProfileScreen`, `MomentsFeedScreen`, `MomentComposerScreen`, `CameraMomentsScreen`, `SavedMomentsScreen`, `ProfileScreen`, `UserProfileScreen`, `EditProfileScreen`, `ContactsListScreen`, `AddContactScreen`, `SelectFriendsScreen`, `NewGroupScreen`, `NewCommunityScreen`, `CallsScreen`, `StoryScreens`, `QrProfileScreen`, `QrScannerScreen`, `VisitorsScreen`, `HiddenChatsScreen`, `AppLockScreen`, `SettingsScreen`, `PrivacySecurityHubScreen`, `PrivacyOptionsScreens`, `OtherSettingsScreens`, `LegalDocumentScreen`, `MemberPreviewScreen`.

### 2.4 Drawables & Media Assets (`app/src/main/res/drawable/`)
- Custom 24dp navigation vectors (outline + filled pairs):
  - `ic_nav_home.xml` / `ic_nav_home_filled.xml`
  - `ic_nav_voice_room.xml` / `ic_nav_voice_room_filled.xml`
  - `ic_nav_chats.xml` / `ic_nav_chats_filled.xml`
  - `ic_nav_moments.xml` / `ic_nav_moments_filled.xml`
  - `ic_nav_profile.xml` / `ic_nav_profile_filled.xml`
- Voice wave vector: `ic_yuki_wave.xml`
- Launcher & brand icons: `yuki_cat_logo.png`, `yuki_icon_fg_1790809825895.jpg`, `yuki_wallpaper_1790809814702.jpg`, adaptive launcher XMLs (`ic_launcher_foreground.xml`, `ic_launcher_background.xml`).

---

## 3. Existing Functionality vs. Backend Reality

| Domain | Storage / Engine | Status & Findings |
|---|---|---|
| Auth & Profile | Firebase Auth + Google Sign-In (`CredentialManager`) + Firestore `users/{uid}` | Real & permitted in `firestore.rules`. |
| Voice Rooms | Firestore `voice_rooms/*` + `VoiceRoomAudioEngine` + `VoiceRoomForegroundService` | Real Firestore listeners, atomic seat transactions, moderation, and rules coverage (`firestore.test.js`). |
| Home Feed / Moments / Stories / Contacts / Chats | `YukiRepository.kt` `StateFlow`s | Clean empty baseline on launch (no fake fixtures in runtime!). **Important gap:** `sendMessage()` attempts a best-effort write to `conversations/{cid}/messages/{mid}`, which `firestore.rules` does **not** currently define/allow; therefore Chats, Stories, Moments, Contacts, and Calls persist in memory for the active session. Documented honestly without altering backend schemas. |
| Voice Recording & Playback | `MediaRecorder` (`.m4a` AAC in `cacheDir/voice_notes`) + `MediaPlayer` | Real device capture and playback, gated by `RECORD_AUDIO` runtime permission. |
| Media Pickers | `PickVisualMedia` (Album), `TakePicturePreview` (Camera + `CAMERA`), `OpenDocument` (File) | Zero broad storage permissions (`READ_MEDIA_IMAGES` / `READ_EXTERNAL_STORAGE` NOT requested — Play-compliant). |

---

## 4. Specific UI & Functional Problems Discovered (To Fix Now)

1. **Emoji Picker Stub in `ChatComposer` (`ChatComponents.kt:830-837`):**
   - Tapping the emoji icon currently executes `onTextChange(text + "😊")` instead of opening a real interactive Emoji Picker panel.
2. **Missing Image Download / Save Control & Full-Screen Viewer (`ChatComponents.kt:483-494`):**
   - Image message bubbles display `AsyncImage` without the required circular top-right **Download / Save** button or tap-to-zoom full-screen image viewer dialog.
3. **Static Single Date Chip (`ConversationScreen.kt:591-633`):**
   - Renders only one `"Today, h:mm a"` pill in the header item rather than real per-day Date Separators (`Today`, `Yesterday`, formatted calendar date) computed across chronological messages.
4. **Plain-Text Contact Card & File Message Rendering (`ConversationScreen.kt:210-214, 667-674`):**
   - Contact Card (`👤 Contact Card: ...`) and File (`📎 ...`) messages render as raw text strings instead of styled attachment cards with actionable tap handling (`Intent.ACTION_VIEW` for files when `mediaUrl` exists).
5. **Voice Note Waveform Playback Polish (`ChatComponents.kt:560-578`):**
   - Waveform bars statically change tint when `isPlaying` is true rather than animating active bars/progress smoothly.
6. **Home Feed Missing Loading Skeleton & Inline Comment Sheet (`HomeFeedScreen.kt`):**
   - No `isLoading` feed skeleton (`HomeFeedSkeleton`) for initial/refresh states.
   - Tapping Comment on a Home post jumps away to the Moments tab instead of opening an inline Comments bottom sheet (matching `MomentsFeedScreen`) when comments/callback are provided.
7. **Missing `YUKI_Navigation_Icon_Pack.zip` Deliverable:**
   - Needs packaging of the custom `ic_nav_*.xml` + `ic_yuki_wave.xml` drawables, animation behavior spec, `README.md`, and attribution/license notice into workspace root ZIP.
8. **Missing Dedicated Home & Chat Robolectric Compose UI Tests:**
   - Existing `VoiceRoomRobolectricTest.kt` tests bottom nav, PIN boxes, and Voice Room discovery, but lacks dedicated Compose UI tests verifying `HomeFeedScreen` and `ConversationScreen` (Emoji Picker, Attachment Tray, Date Separators, Image Download button, Message send).

---

## 5. Dependencies & Build Baseline

- **Dependencies (`app/build.gradle.kts`):** Jetpack Compose BOM, Material 3, Material Icons Extended, Navigation Compose, Lifecycle `collectAsStateWithLifecycle`, Coil Compose, Firebase BOM (Auth, Firestore, App Check, AI), Credential Manager + Google ID, Stream WebRTC Android, Retrofit/OkHttp/Moshi, Room/KSP, Robolectric + Compose UI Test JUnit4.
- **Permissions (`AndroidManifest.xml`):** `INTERNET`, `ACCESS_NETWORK_STATE`, `VIBRATE`, `RECORD_AUDIO`, `CAMERA` (`required="false"`), `MODIFY_AUDIO_SETTINGS`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MICROPHONE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `POST_NOTIFICATIONS`, `BLUETOOTH_CONNECT`. No prohibited storage permissions.
- **Plan for Next Steps:** Upgrade `HomeFeedScreen.kt`, `ChatComponents.kt`, `ConversationScreen.kt`, and `MainActivity.kt` wiring directly; create `YUKI_Navigation_Icon_Pack.zip`; add Robolectric tests for Home & Chat; build & test (`compile_applet`, `testDebugUnitTest`, `lintDebug`, `assembleDebug`); update implementation & test reports.

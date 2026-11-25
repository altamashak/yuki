# 雪 YUKI — Screen Inventory

> **Navigation Architecture:** Single-activity Compose (`MainActivity.kt`) with Auth & Onboarding gates, `HorizontalPager` 5-tab bar (`Home | Voice Rooms | Chats | Moments | Profile`), `AnimatedContent` `SubScreen` router, and global `VoiceRoomMiniPlayer` / `CallOverlay`.

---

## 1. Auth, Onboarding & Security Gates

| Screen / Composable | Route / Trigger | Source File | Owner / Category | UI Redesign Status | Functional Status | Verification Status |
|---|---|---|---|---|---|---|
| `AuthScreen` | `firebaseUser == null` | `ui/screens/AuthScreen.kt` | Root Auth Gate | Complete (Violet/White/Navy, `yuki_cat_logo.png`, Help link, Google pill CTA, legal links) | Real Firebase Auth + Jetpack `CredentialManager` Google Sign-In | Compiled; Robolectric Compose UI test passing (`AuthScreen` test) |
| `CompleteProfileScreen` | `isOnboardingComplete == false` | `ui/screens/CompleteProfileScreen.kt` | Root Onboarding Gate | Complete (2-step header, name field, gender pills, age chip, pill CTA) | Updates Firestore `users/{uid}` and unlocks main tabs | Compiled; Robolectric Compose UI test passing (validation + Continue click) |
| `AppLockScreen` | `privacySettings.appLockEnabled && !isAppUnlocked` | `ui/screens/AppLockScreen.kt` | Root Security Gate | Complete (`YukiPinBoxes`, clean Navy/Violet lock layout) | Unlocks via configured 4-digit PIN | Compiled; PIN component verified in Robolectric (`YukiPinBoxes` test) |

---

## 2. Main 5-Tab Bottom Navigation (`YukiNavTab` in `HorizontalPager`)

| Tab Order | Route Key | Screen Composable | Source File | Custom Nav Icon Asset | UI Redesign Status |
|---|---|---|---|---|---|
| 1 | `HOME` | `HomeFeedScreen` | `ui/screens/HomeFeedScreen.kt` | `ic_nav_home` / `ic_nav_home_filled` | Complete (Avatar, `Yuki`, `Friends` pill, Calls/Search/Bell, Stories row, Live Voice Rooms strip, `3:4` Feed cards) |
| 2 | `VOICE_ROOMS` | `VoiceRoomDiscoverScreen` | `ui/screens/voiceroom/VoiceRoomDiscoverScreen.kt` | `ic_nav_voice_room` / `ic_nav_voice_room_filled` | Complete (`Related \| All \| Popular` tabs, Search, `+` create button, Create Room gradient banner, category chips, room rows) |
| 3 | `CHATS` | `HomeScreen` | `ui/screens/HomeScreen.kt` | `ic_nav_chats` / `ic_nav_chats_filled` | Complete (`Chats` header, compose & lock icons, Stories strip, pinned/muted/unread conversation rows, swipe actions) |
| 4 | `MOMENTS` | `MomentsFeedScreen` | `ui/screens/MomentsFeedScreen.kt` | `ic_nav_moments` / `ic_nav_moments_filled` | Complete (`Moments` header, activity badge, camera action, `For You \| Following` tabs, comment & report sheets) |
| 5 | `PROFILE` | `ProfileScreen` | `ui/screens/ProfileScreen.kt` | `ic_nav_profile` / `ic_nav_profile_filled` | Complete (Avatar w/ `22.dp` radius, Yuki ID mask toggle, `Edit`/`My QR`/`Friends` pills, 4-tile grid, grouped Settings rows) |

---

## 3. Sub-Screens & Overlays (`SubScreen` Enum + Global Overlays)

| Route / Key | Screen / Overlay | Source File | Parent Entry Points | UI Redesign Status | Notes |
|---|---|---|---|---|---|
| `CALLS` | `CallsScreen` | `ui/screens/CallsScreen.kt` | Home Quick Call icon, Chats menu, Profile Quick Access | Complete | Lists session call history & quick contact call triggers (`Voice` / `Video`) |
| `CallOverlay` | `CallOverlay` (full-screen overlay) | `ui/components/CallOverlay.kt` | `CallsScreen`, `ConversationScreen`, `UserProfileScreen` | Complete | Live audio/video call UI, timer, mute/speaker/camera controls; records call history on end |
| `CONVERSATION` | `ConversationScreen` | `ui/screens/ConversationScreen.kt` (+ `ChatComponents.kt`) | `HomeScreen`, `HomeFeedScreen`, `UserProfileScreen`, `NewGroupScreen` | Complete | Message bubbles (`#E6F0FF`/`#F3F2FA`), voice notes, Photo Picker, file attachment, reply bar, disappearing TTL, mute/hide/delete |
| `HIDDEN_CHATS` | `HiddenChatsScreen` | `ui/screens/HiddenChatsScreen.kt` | Chats top bar lock icon, Profile, Privacy & Security Hub | Complete | Lists hidden chats; unhide / open / lock actions |
| `CREATE_VOICE_ROOM` | `CreateVoiceRoomScreen` | `ui/screens/voiceroom/CreateVoiceRoomScreen.kt` | Discover `+` button / banner, Home quick action | Complete | Title/cover/tag/mode/visibility/4-digit password/seat permission setup; auto-seats creator on Seat 1 (`seatIndex = 0`) |
| `VOICE_ROOM_ACTIVE` | `VoiceRoomScreen` (+ `RoomInfoSheet`, `VoiceRoomSeatAndBarComponents`, `VoiceRoomThemeHelpers`) | `ui/screens/voiceroom/VoiceRoomScreen.kt` | Joining room from Discover/Home or expanding Mini-Player | Complete | Dark `#0F0B1F` / themed backdrop, 2x4 seats, live chat stream, mic/route/emoji/photo/share/menu controls, D2 exclusions enforced |
| `VOICE_ROOM_SETTINGS` | `RoomSettingsScreen` | `ui/screens/voiceroom/RoomSettingsScreen.kt` | `VoiceRoomScreen` top settings / more menu | Complete | Host/admin editing of title, announcement, mode, tag, background, text/photo bans, password, Close Room (`Partner Seat` omitted) |
| `INVITE_FRIENDS_TO_ROOM` | `SelectFriendsScreen` | `ui/screens/SelectFriendsScreen.kt` | `VoiceRoomScreen` invite action | Complete | Multi-select contacts to send room ID invitation messages |
| `VoiceRoomMiniPlayer` | `VoiceRoomMiniPlayer` (draggable pill) | `ui/components/VoiceRoomMiniPlayer.kt` | Minimising `VoiceRoomScreen` / `BackHandler` | Complete | Floating draggable pill with `ic_yuki_wave` / cover avatar, live mic indicator, tap-to-expand, close/leave confirmation |
| `USER_PROFILE` | `UserProfileScreen` | `ui/screens/UserProfileScreen.kt` | Avatar/author taps across Home, Chats, Moments, Calls, Contacts, Voice Room | Complete | Displays contact bio, Moments, active Voice Room banner, Message/Voice/Video/Block/Report actions |
| `EDIT_PROFILE` | `EditProfileScreen` | `ui/screens/EditProfileScreen.kt` | `ProfileScreen` Edit button | Complete | Updates name, username, bio, avatar URL (Photo Picker supported) synced to Firestore `users/{uid}` |
| `CONTACTS_LIST` | `ContactsListScreen` | `ui/screens/ContactsListScreen.kt` | Home `Friends` pill, Profile, Chats menu | Complete | Alphabetical grouped friend list (`A–Z`, `#`), groups, communities |
| `ADD_CONTACT` | `AddContactScreen` | `ui/screens/AddContactScreen.kt` | Chats compose icon, Profile, Contacts | Complete | YUKI ID / username Firestore search, QR scanner shortcut, New Group/Community |
| `MEMBER_PREVIEW` | `MemberPreviewScreen` | `ui/screens/MemberPreviewScreen.kt` | `AddContactScreen`, `QrScannerScreen`, Discover user search | Complete | Preview found user; add contact, message, block, report |
| `QR_PROFILE` | `QrProfileScreen` | `ui/screens/QrProfileScreen.kt` (+ `QrCodeCanvas.kt`) | `ProfileScreen` QR button, `AddContactScreen` | Complete | Renders QR code for `yuki://user/...` token, reset token action |
| `QR_SCANNER` | `QrScannerScreen` | `ui/screens/QrScannerScreen.kt` | `HomeFeedScreen`, `Chats`, `AddContactScreen`, `QrProfileScreen` | Complete | QR code lookup / manual ID fallback |
| `NEW_GROUP` | `NewGroupScreen` | `ui/screens/NewGroupScreen.kt` | `AddContactScreen`, Chats overflow menu | Complete | Select members + create group chat |
| `NEW_COMMUNITY` | `NewCommunityScreen` | `ui/screens/NewCommunityScreen.kt` | `AddContactScreen`, Chats overflow menu | Complete | Create community space |
| `SEARCH_GROUPS` | `SearchGroupScreen` | `ui/screens/NewGroupScreen.kt` | Chats overflow menu | Complete | Filter existing group chats and communities |
| `CREATE_STORY` | `CreateStoryFlowScreen` | `ui/screens/CameraMomentsScreen.kt` | Stories `+ Your Story` tile, Moment Composer camera action | Complete | Photo Picker media selection + caption + publish story (24h TTL) |
| `STORY_VIEWER` | `StoryViewerScreen` | `ui/screens/StoryScreens.kt` | Tapping any story ring on Home or Chats | Complete | Full-screen timed story viewer, author profile jump, delete own story |
| `MOMENT_COMPOSER` | `MomentComposerScreen` | `ui/screens/MomentComposerScreen.kt` | Home `Post` button, Moments camera button | Complete | Compose caption + PickVisualMedia photo + publish to feed |
| `SAVED_MOMENTS` | `SavedMomentsScreen` | `ui/screens/SavedMomentsScreen.kt` | `ProfileScreen` Quick Access `Saved` | Complete | View/unsave bookmarked Moments |
| `VISITORS_LIST` | `VisitorsScreen` | `ui/screens/VisitorsScreen.kt` | `ProfileScreen` Quick Access `Visitors` | Complete | Profile visitors list + `Appear in visitors` toggle |
| `PRIVACY_SECURITY_HUB` | `PrivacySecurityHubScreen` | `ui/screens/PrivacySecurityHubScreen.kt` | `ProfileScreen`, `SettingsHubScreen` | Complete | Hub linking all 10 privacy/security sub-screens |
| `PRIVACY_*` & `SECURITY_*` | 9 Privacy & Security screens | `ui/screens/PrivacyOptionsScreens.kt` | `PrivacySecurityHubScreen`, `CreateStoryFlowScreen` | Complete | Profile visibility, Last Seen, Who Can Contact, Story/Moments privacy, Disappearing default, Blocked Users, App Lock PIN, Active Sessions, Login Info |
| `SETTINGS_HUB` | `SettingsHubScreen` | `ui/screens/SettingsScreen.kt` | `ProfileScreen` Settings row | Complete | Account, Privacy, Notifications, Appearance, Storage, Help, Legal, About, Sign Out, Delete Account |
| `SETTINGS_NOTIFICATIONS` | `NotificationSettingsScreen` | `ui/screens/OtherSettingsScreens.kt` | `SettingsHubScreen`, `ProfileScreen` | Complete | Persisted Message, Sound, and Vibration toggles |
| `SETTINGS_APPEARANCE` | `AppearanceSettingsScreen` | `ui/screens/OtherSettingsScreens.kt` | `SettingsHubScreen`, `ProfileScreen` | Complete | Persisted Theme (`System` / `Light` / `Dark`) & Chat Background selection |
| `SETTINGS_STORAGE` | `StorageSettingsScreen` | `ui/screens/OtherSettingsScreens.kt` | `SettingsHubScreen`, `ProfileScreen` | Complete | Cache & storage breakdown display |
| `SETTINGS_HELP` | `HelpSupportScreen` | `ui/screens/OtherSettingsScreens.kt` | `SettingsHubScreen`, `ProfileScreen` | Complete | FAQ accordion backed by `strings.xml` resources |
| `SETTINGS_ABOUT` | `AboutYukiScreen` | `ui/screens/OtherSettingsScreens.kt` | `SettingsHubScreen`, `ProfileScreen` | Complete | `yuki_cat_logo.png`, version info, Terms/Privacy links |
| `LEGAL_DOCUMENT` | `LegalDocumentScreen` | `ui/screens/LegalDocumentScreen.kt` | `AuthScreen`, `SettingsHubScreen`, `AboutYukiScreen` | Complete | Renders Terms, Privacy Policy, Community Guidelines, Safety Info, Open-Source Licenses |

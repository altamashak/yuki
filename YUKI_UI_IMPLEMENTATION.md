# 雪 YUKI — UI Implementation Guide

> **Design System Authority:** Violet + White + Navy Token System (Master Spec D1–D5, reconciled with `YUKI_UI_SPEC.md`)  
> **Primary Theme Package:** `com.example.ui.theme` & `com.example.ui.components`

---

## 1. Visual Design System & Tokens

### 1.1 Color Palette (`app/src/main/java/com/example/ui/theme/Color.kt`)
All composables consume colors via `YukiThemeTokens.colors` or `MaterialTheme.colorScheme` (never random un-themed hex literals inside UI rows):

| Token | Light Hex | Dark / Voice Room Hex | Role |
|---|---|---|---|
| `primary` (`YukiViolet`) | `#7B4FE8` | `#7B4FE8` | Primary CTAs, active borders, selected tab icons, room mic badge |
| `primaryPressed` (`YukiVioletPressed`) | `#6B3FE0` | `#B79CFF` | Pressed CTA state, legal hyperlinks |
| `primaryContainer` (`YukiLavenderContainer`) | `#F1ECFF` | `#282048` | Soft pills (`Friends`, `Follow`), bottom-nav sliding indicator, selected option cards |
| `surface` (`YukiWhite`) | `#FFFFFF` | `#1A1630` | Cards, navigation bar, top bars, sheets, dialogs |
| `canvas` (`YukiBackground`) | `#FAFAFF` | `#0F0B1F` | Screen canvas background |
| `shell` (`YukiShell`) | `#F3F2FA` | `#231E3E` | Incoming chat bubbles, inactive pills, soft button fill |
| `textPrimary` (`YukiNavy`) | `#1B1A4B` | `#F4F2FF` | Headings, primary copy, active tab labels, icons |
| `textSecondary` (`YukiTextMuted`) | `#6E6C9A` | `#B5B1D6` | Subtitles, previews, timestamps, unselected tab icons |
| `outline` / `divider` (`YukiOutline`) | `#DCD6F5` | `#312A52` | Field borders, card outlines, hairline dividers |
| `bubbleOut` (`YukiBubbleOut`) | `#E6F0FF` | `#2C2558` | Outgoing chat message bubbles |
| `bubbleIn` (`YukiBubbleIn`) | `#F3F2FA` | `#221D3D` | Incoming chat message bubbles |
| `onlineGreen` | `#22C55E` | `#22C55E` | Live presence indicator dots |
| `readBlue` | `#1E5BFF` | `#6EA0FF` | Read double-ticks and voice note playback button |
| `callGlowBlue` | `#3B6BFF` | `#3B6BFF` | Call overlay aura ring and waveform accents |
| `callEndRed` / `pink` | `#FF2D55` / `#FF4D4F` | Same | Hang-up button, unread count badges, destructive actions |
| `YukiStoryRingStart` → `YukiStoryRingEnd` | `#4DD6F0` → `#7B4FE8` | Same | Unseen Story gradient ring (`YukiStoryRingGradient`) |
| `accentYellow` | `#FFC93C` | `#FFC93C` | Brand cat accent & dark-mode visual highlights |
| `roomSeatRing` (`YukiRoomSeatViolet`) | `#B79CFF` | `#B79CFF` | Active speaker & seat border highlight on `#0F0B1F` |

Light, Dark, and System themes are supported live from `AppearanceSettingsScreen` (`Settings` → `Appearance`) and persisted via `SharedPreferences`.

### 1.2 Typography (`app/src/main/java/com/example/ui/theme/Type.kt`)
- **Font Family:** Local bundled `res/font/nunito.ttf` (`NunitoFontFamily` mapped to Normal, Medium, SemiBold, Bold weights — zero runtime Google Fonts download dependency).
- **Scale (`YukiTypography`):**
  - `display28` (`28sp/34sp`, Bold) — Screen titles (`Chats`, `Voice Rooms`, `Moments`)
  - `title24` (`24sp/30sp`, Bold) — Auth `Yuki` wordmark, `HomeFeedScreen` header
  - `title20` (`20sp/26sp`, Bold) — Top tabs (`Related | All | Popular`), sheet headers
  - `heading17` (`18sp/24sp`, SemiBold) — Section titles, user names, dialogs
  - `button17` (`17sp/22sp`, SemiBold) — Full-width pill primary buttons
  - `body16` (`16sp/22sp`, Medium) — Message text, primary row labels
  - `body14` (`14sp/20sp`, Normal) — Secondary body copy, bio, feed captions
  - `support12` (`12sp/16sp`, Normal) — Timestamps, badges, subtitles
  - `meta11` (`11sp/14sp`, Medium) — Bottom nav labels, `"1/1"` badges, live counters

### 1.3 Dimensions & Shapes (`Dimens.kt`, `Shape.kt`)
- Margins & gutters: `18.dp` screen margin, `18.dp` section gap, `10.dp` grouped card gap, `48.dp` minimum touch targets.
- Bottom bar: `64.dp` height (`YukiBottomNavBar`), sliding lavender pill indicator (`52.dp × 30.dp`) synchronized to `HorizontalPager` offset fraction.
- Radii: Cards `20.dp`, covers/inputs/bubbles `16.dp`, dialogs/sheets `24.dp`, profile avatars `22.dp`, buttons/chips `CircleShape`.

---

## 2. Custom Drawables & Project Assets Implemented

To avoid relying solely on stock Material icons for core navigation and branding, bespoke project drawables were added and wired into Compose:

- **Launcher & Brand Art:**
  - `res/drawable/yuki_cat_logo.png` — Official rounded violet-framed cat logo used in `AuthScreen` and About screens.
  - `res/drawable/ic_launcher_foreground.xml` & `ic_launcher_background.xml` + `mipmap-anydpi-v26/ic_launcher*.xml` — Custom adaptive launcher icon.
- **Custom Vector Drawables (`res/drawable/ic_*.xml`):**
  - `ic_nav_home.xml` / `ic_nav_home_filled.xml` — Home tab outlined & filled
  - `ic_nav_voice_room.xml` / `ic_nav_voice_room_filled.xml` — Voice Rooms 5-bar waveform outlined & filled
  - `ic_nav_chats.xml` / `ic_nav_chats_filled.xml` — Chats speech bubble with dots outlined & filled
  - `ic_nav_moments.xml` / `ic_nav_moments_filled.xml` — Moments compass/sparkle outlined & filled
  - `ic_nav_profile.xml` / `ic_nav_profile_filled.xml` — Profile silhouette outlined & filled
  - `ic_yuki_wave.xml` — Audio waveform badge used in `HomeFeedScreen` Live Voice Rooms strip and `VoiceRoomMiniPlayer` fallback artwork.

---

## 3. Core Component Kit (`YukiComponents.kt`, `YukiCommonPrimitives.kt`, `ChatComponents.kt`)

- **Navigation & Headers:** `YukiBottomNavBar`, `YukiTabTopBar`, `YukiSubTopBar`, `YukiSearchTopBar`, `YukiSearchBar`, `YukiTabRow`, `YukiChoiceChip`.
- **Buttons & Inputs:** `YukiPrimaryButton`, `YukiOutlineButton`, `YukiSoftButton`, `YukiTextAction`, `YukiTextField`, `YukiOutlinedField`, `YukiPinBoxes`.
- **Containers & Lists:** `YukiSettingsGroup`, `YukiSettingsRow`, `YukiSwitch`, `YukiRadioRow`, `YukiAvatar`, `YukiBadge`, `YukiDot`, `YukiDialog`, `YukiBottomSheet`, `YukiEmptyState`.
- **Chat Primitives (`ChatComponents.kt`):** Outgoing (`#E6F0FF`) and incoming (`#F3F2FA`) bubbles with `16.dp` radius, read double-ticks (`#1E5BFF`), inline voice-note waveform bar with circular play button, reply quote strip, date divider pill.

---

## 4. Key Screen Redesign Details

1. **Welcome / Sign-In (`AuthScreen.kt`):** Clean white canvas (`#FFFFFF`), top-right `"Help"` action, centered `88.dp` `yuki_cat_logo.png`, `"Yuki"` + `"Connect • Chat • Have Fun"`, outlined white Google Sign-In pill (`54.dp`), bottom legal links (`Terms of Service`, `Privacy Policy` in `#6B3FE0`).
2. **Profile Setup (`CompleteProfileScreen.kt`):** 2-step progress indicator, editable display name (`maxLength = 30`), selectable `Male` / `Female` / `Other` cards with `#F1ECFF` active fill + `#7B4FE8` border, `18+` default age range, pill `"Continue"` button.
3. **Home Feed (`HomeFeedScreen.kt`):** Avatar + `"Yuki"` + `"Friends"` pill + Calls / Search / Notifications actions; Stories horizontal row with cyan-to-violet gradient rings; Live Voice Rooms horizontal strip; `3:4` Moment photo cards (`r=20dp`, `"1/1"` overlay pill, `"Follow"` pill, like/comment/save overlay).
4. **Voice Rooms Discover & Live Room (`VoiceRoomDiscoverScreen.kt`, `VoiceRoomScreen.kt`, `VoiceRoomSeatAndBarComponents.kt`):** `Related | All | Popular` tabs + search + violet `+` button; Create Room gradient banner; dark `#0F0B1F` / selectable ambient theme canvas inside active room; 2x4 speaker seat grid (`Seat 1` auto-assigned to creator, speaking pulse rings, lock/mute badges); chat stream + Mic / Audio Route / Emoji / Photo / Share / Menu bottom bar; draggable `VoiceRoomMiniPlayer`.
5. **Chats & Calls (`HomeScreen.kt`, `ConversationScreen.kt`, `CallOverlay.kt`):** Header with `"Chats"`, compose & lock icons, search & menu buttons; horizontal Stories bar directly below header; swipe-left Mute/Hide/Delete conversation rows; `ConversationScreen` supporting voice notes, Photo Picker images, document picker, disappearing timer sheet, and Voice/Video call triggers into `CallOverlay`.
6. **Moments & Profile (`MomentsFeedScreen.kt`, `ProfileScreen.kt`, `SettingsScreen.kt`):** `"For You | Following"` Moments tabs with full interactive cards and bottom-sheet comments; rounded `22.dp` avatar `ProfileScreen` with Yuki ID pill + masked toggle (`YK-••••`), action pills (`Edit`, `My QR`, `Friends`), quick grid (`Moments`, `Saved`, `Visitors`, `Chats`), and grouped violet settings rows.

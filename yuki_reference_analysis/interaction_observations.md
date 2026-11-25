# Interaction & Motion Observations (§16 Checklist)

1. **Tab Switching (`MainActivity.kt` + `YukiBottomNavBar`):**
   - Replace static `when (currentTab)` switch with `HorizontalPager(state = pagerState, beyondViewportPageCount = 1)` across the 5 ordered tabs (`Home`, `Voice Rooms`, `Chats`, `Moments`, `Profile`).
   - Drive a smooth bottom-bar active pill / indicator using `pagerState.currentPage` + `pagerState.currentPageOffsetFraction` so finger drags continuously scrub the active tab highlight, settling with Compose spring physics on release.
2. **Predictive Back & Sub-Screen Navigation:**
   - Set `android:enableOnBackInvokedCallback="true"` in `AndroidManifest.xml`.
   - Keep `BackHandler` across all sub-screens; pressing back on a non-Home tab root returns to `Home` before exiting.
3. **Swipe-to-Reply (`ChatComponents.kt` + `ConversationScreen.kt`):**
   - `MessageBubble` supports `pointerInput` / `detectHorizontalDragGestures` (capped <= `64.dp`, `graphicsLayer { translationX = ... }`, haptic tick on crossing threshold `44.dp`, animated reply icon scale-in, snaps back cleanly and attaches `replyTo` draft in composer).
4. **Chats List Row Swipe (`HomeScreen.kt`):**
   - `SwipeToDismissBox` / swipe-left reveals real Mute / Hide / Delete actions without breaking click or long-press sheets.
5. **Story Viewer Gestures (`StoryScreens.kt`):**
   - Left/right tap zones navigate stories; hold gesture pauses timer; vertical drag down (`translationY` + subtle `scale` following finger) dismisses smoothly when threshold passed.
6. **Video Call Draggable PiP (`CallOverlay.kt`):**
   - Local video self-view PiP card (`106x170.dp`, `r=20.dp`) tracks pointer drag and springs to nearest screen corner on release; tap swaps PiP / full-screen focus label.
7. **Reduced Motion Support:**
   - Helper checks `Settings.Global.ANIMATOR_DURATION_SCALE` to shorten/replace scale motion with quick fades when system animations are disabled.

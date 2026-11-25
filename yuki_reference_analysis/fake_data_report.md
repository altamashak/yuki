# Fake Data & Placeholder Scan Report (§17)

| File & Line | What It Fakes / Hardcodes | Replacement Plan |
|---|---|---|
| `ConversationScreen.kt:244` & `449` | `onSendMessage("Voice note", MessageType.VOICE, null, (3..18).random())` and hardcoded `12`s duration | Replace with in-context `RECORD_AUDIO` permission request + real Android `MediaRecorder` (.m4a file in cacheDir) recording overlay/toggle with live elapsed seconds, plus real `MediaPlayer` playback inside `ChatComponents.kt` |
| `CameraMomentsScreen.kt:254` | Hardcoded Unsplash photo URL assigned when tapping the capture shutter | Wire `ActivityResultContracts.TakePicturePreview` / `PickVisualMedia` so the shutter opens the device camera or photo picker and captures a real local file URI |
| `CameraMomentsScreen.kt:380` | `"Simulate Verified Scan"` demo button (`"yuki_token_demo_connect"`) | Replace with Photo Picker QR image scan / `"Enter YUKI ID instead"` real lookup route |
| `StoryScreens.kt:60-77, 326-389` | `sampleGalleryMedia` list of 9 hardcoded Unsplash URLs + fake camera preview/shutter | Replace with real device-picked media via `ActivityResultContracts.PickVisualMedia` and real `TakePicturePreview` camera capture; show clean picker prompt card for adding photos/videos instead of stock Unsplash rows |
| `MainActivity.kt:854-866` | QR scanner fabricates a fake `"YUKI Member"` `Contact` if `lookupYukiUserRemote(clean)` returns `null` | Show honest `"No YUKI account matches that QR code"` Toast instead of inventing a fake contact |
| `YukiRepository.kt:322-421` | `loadDevSampleFixtures()` with Unsplash sample data | Never invoked automatically in production startup (startup calls `initCleanSession()` with empty lists); wrap/mark clearly as debug-only fixture helper or keep gated behind `BuildConfig.DEBUG` |
| `CallOverlay.kt:49-56` | `delay(2500)` transitions 1:1 call UI to `"00:00"` timer locally without a remote WebRTC peer | Document honestly in report (no 1:1 signaling collection provisioned in `firestore.rules`); clearly indicate local call state / ringing vs active local media preview without fabricating fake remote video claims |
| `VoiceRoomDiscoverViewModel.kt:78` | `delay(450L)` pull-to-refresh minimum spinner hold | Keep brief visual settle or tie directly to Firestore fetch completion (`VoiceRoomRepository`) |

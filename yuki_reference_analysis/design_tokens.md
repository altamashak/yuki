# Design Tokens Specification (Violet Redesign + Nunito)

## 1. Color Palette (Decision D1 — Supersedes Cyan `#00CBF8`)
| Semantic Token | Light Hex | Dark Hex | Usage |
|---|---|---|---|
| `Primary` | `#7B4FE8` | `#9B6BFF` (or `#7B4FE8` fill w/ `#FFFFFF` content) | Primary CTAs, active borders, links, selected nav icon |
| `PrimaryPressed` | `#6B3FE0` | `#7B4FE8` | Pressed state, links (`Link`) |
| `PrimaryContainer` | `#F1ECFF` | `#2A2148` | Soft pills (`"Change Photo"`), selected cards, secondary dialog buttons |
| `Navy` (`textPrimary`) | `#1B1A4B` | `#F4F2FF` | Headings, body copy, dark UI icons |
| `TextMuted` (`textSecondary`) | `#6E6C9A` | `#B5B1D6` | Subtitles, previews, timestamps |
| `Outline` (`divider`) | `#DCD6F5` | `#2E284B` | Outlined field/card strokes, dividers |
| `Surface` | `#FFFFFF` | `#1A1630` | Cards, app bars, bottom sheets, bottom bar |
| `Background` (`canvas`) | `#FAFAFF` | `#0F0B1F` | Screen canvas (cool faint lavender tint) |
| `BubbleOut` | `#E6F0FF` | `#2B2552` | Outgoing message bubble fill |
| `BubbleIn` | `#F3F2FA` | `#1F1A38` | Incoming message bubble fill |
| `Accent` (`yukiAccentYellow`) | `#FFC93C` | `#FFC93C` | Brand moments & paw highlights |
| `Badge` | `#FF4D4F` | `#FF4D4F` | Unread counts, destructive actions, End alerts |
| `Online` | `#22C55E` | `#22C55E` | Online green status indicator |
| `Read` | `#1E5BFF` | `#6EA0FF` | Read double-ticks, voice note play button |
| `CallEnd` | `#FF2D55` | `#FF2D55` | End call circle |
| `CallGlow` | `#3B6BFF` | `#3B6BFF` | Audio call pulse ring & waves |
| `StoryRing` | `#4DD6F0 -> #7B4FE8` | `#4DD6F0 -> #7B4FE8` | Unseen story gradient border |
| `DarkRoomBase` | `#0F0B1F` | `#0F0B1F` | Voice room & video call base |
| `DarkRoomSurface` | `#1A1630` | `#1A1630` | Voice room sheets & overlay base |
| `RoomSeatRing` | `#B79CFF` | `#B79CFF` | Voice room active/speaking seat accent |

## 2. Typography (`R.font.nunito`)
- **Display (28sp Bold / 34sp LH):** Tab headers (`"Chats"`, `"Home"`)
- **Title (24sp Bold / 30sp LH):** Screen titles (`"Complete Your Profile"`)
- **Section / Heading (18sp SemiBold / 24sp LH):** App bar titles & card headers
- **Body (16sp Medium / 22sp LH & 14sp Regular / 20sp LH):** Chat bubbles, rows, captions
- **Button (17sp SemiBold):** Pill CTA labels
- **Caption / Support (12sp Regular / 16sp LH) & Meta (11sp Medium):** Timestamps & nav labels

## 3. Geometry & Spacing
- Screen horizontal margin: `16.dp`–`20.dp`; section gap: `16.dp`–`20.dp`
- Radii: Logo tile `22.dp`, Feed/UI cards `20.dp`, Inputs `16.dp`, Dialog `24.dp`, Bubbles `22.dp` (tail corner `6.dp`), Sheets `24.dp` top, Pills `CircleShape`
- Heights: Primary CTA `52.dp`–`54.dp`, Fields `52.dp`, Bottom bar `64.dp` + navigation bar inset

# YUKI HOME PAGE: MASTER EXECUTION PROMPT

You are modifying my EXISTING YUKI Android app (Kotlin + Jetpack Compose). Edit the real project files. Do not create a demo app or a second Home screen, and do not stop at a plan.

Match the reference's layout, spacing, hierarchy and light style. Use YUKI's own name, logo, icons and images. Do not copy the reference app's brand, custom icons, artwork, characters, photos or usernames.

---

## 1. Screenshots and their roles

Attach all four with these names.

| ID | What it shows | Role |
|---|---|---|
| A | YUKI: search header, Your Story, Live Voice Rooms, empty-feed card, Add Friend and Start Room. No bottom bar visible | Current implementation |
| B | Same YUKI screen with bottom bar (Home, Voice Rooms, Chats, Moments, Profile) | Current implementation |
| C | Crop: YUKI avatar, coin pill, Yuki Rooms, Events, Ranking, Tasks, Friends | Looks like a partial YUKI redesign attempt (unconfirmed) |
| D | Full screen of another app: header, shortcuts, post feed, bottom bar | Layout and style reference |

Authority:
- D decides the layout and style of the header, shortcuts, posts and bottom bar.
- C shows YUKI-specific content for the top area. Where C and D differ in layout or style, follow D with YUKI assets.
- A and B show what exists now. Their features must not be lost.
- Do not build status bars, the notch or the home indicator. Ignore C's clipped green "69" badge and the grey shape at its right edge.

## 2. Open decisions

Ask me these in ONE message before changing the affected parts. Continue with all unaffected work. If I don't answer, use the default and report it.

1. **Search, Call, Notifications, Post:** D and C don't show them. Default: use the D-style header. Keep all four working in a compact secondary row below the shortcuts: search field, call button, notification button, Post pill.
2. **Your Story and Live Voice Rooms:** not visible in D. Default: keep both as feed header items between the secondary row and the first post. They scroll with the feed.
3. **Add Friend and Start Room:** in A they sit outside the empty card's border, so they look separate from it. Confirm this in code. Default: keep both as one compact row after Live Voice Rooms, whether or not posts exist.
4. **Bottom bar labels:** default: keep Home, Voice Rooms, Chats, Moments, Profile and their destinations. Apply D's style only.
5. **Third action on posts:** D has an icon with count 398 whose function is not clear. Default: show it only if YUKI already has a matching feature (for example repost). Tell me what you found.

## 3. Inspect before editing

Find and list:
- Home screen composables, ViewModels, UI state and post models
- Feed data source (Firebase queries or listeners) and the empty-state condition
- Theme, colors, Typography and files in `res/font`
- Bottom bar composable and every screen that uses it
- Post action icons and every place they are chosen
- All working actions on the current Home screen

## 4. Visual audit: current vs intended (highest priority first)

| # | Area | Current (A, B) | Intended |
|---|---|---|---|
| 1 | Feed | No post visible; large bordered empty card | Post cards as in section 8 |
| 2 | Top header | Search, call, bell, Post | Avatar, coin pill, YUKI Rooms, Events |
| 3 | Shortcuts | None | Ranking, Tasks, Friends |
| 4 | Bottom bar | Purple home icon on a lilac pill; dark labels | Cyan selected icon, no pill, pale unselected items |
| 5 | Vertical space | Story, rooms and empty card fill the screen | Compact top area; first post starts high when decision 2 allows |
| 6 | Cards | Visible grey drop shadow | Very soft light-blue border and shadow |
| 7 | Typography | Possibly mixed families | One consistent family |

With the section 2 defaults, the first post will appear much lower than in D. Report this after building.

### C compared with D

| Element | C | Required change |
|---|---|---|
| Coin pill | Large; plus inside an orange circle | Compact pill; plain orange plus |
| Events | Star inside a pale cyan tile; navy label | Cyan star without tile; grey label |
| YUKI Rooms | Rounded cat thumbnail; navy label | Keep YUKI art; 40x36dp, grey two-line label |
| Ranking | Outline hexagon, trophy, medal badge | Purple gradient border, YUKI image or icon, small gold crown at top-left |
| Tasks | Blue hexagon, white tile, red tick; no dot | YUKI clipboard-style icon; red dot only for real pending tasks |
| Friends | Teal outline, people icon | Cyan-to-teal gradient border, YUKI image or icon |
| Spacing | Large gap between icons and labels | About 12dp |

## 5. Layout order and measurements

All values are estimates from screenshots, based on a 393dp-wide screen. Use dp and sp. Adapt to other widths without stretching.

Order, using the defaults:
1. Header
2. Shortcut row
3. Secondary action row
4. Your Story
5. Live Voice Rooms
6. Add Friend and Start Room
7. Posts
8. Bottom bar (fixed)

Items 1 to 7 belong to one `LazyColumn`. Do not nest vertical scrolling. Apply `WindowInsets` and Scaffold padding once.

## 6. Header and shortcuts

Header, 16dp side padding:
- 46dp circular avatar of the signed-in user. Keep the initial-letter fallback.
- Coin pill about 32dp high, `#F5F6F8`: YUKI "Y" coin, real balance (16sp Bold), plain orange plus. While loading, don't show 0 as the balance.
- Right: YUKI Rooms thumbnail (40x36dp) with label, then Events star with label. Labels 12sp, grey, centered.

Shortcuts:
- Three equal columns with 50dp rounded hexagons and 12sp Medium labels.
- Styling as in the "C compared with D" table.
- Touch targets at least 48dp. Connect existing destinations. If one is missing, report it.

Secondary row (decision 1):
- 16dp side padding, 8dp gaps, 44dp visual height, 48dp touch targets.
- Search takes the remaining width: `#F5F6F8` pill, hint "Search feed & rooms".
- Call and bell: 44dp circles, same fill, navy icons.
- Post: pale cyan pill, teal icon and "Post".

Retained sections (decisions 2 and 3):
- Your Story: about 58dp avatar with cyan plus badge.
- Live Voice Rooms: keep title, See all and the horizontal list. Cards are currently about 123x159dp. Apply the soft card style.
- A shows two cards with identical title and host. Check room IDs to see whether these are two rooms or a duplicate. Do not remove either by name alone.
- Add Friend and Start Room: 44-48dp pills in two equal columns.

## 7. Empty-feed card

Use explicit feed states. If the project already has a state model, extend it.

| State | Condition | Show |
|---|---|---|
| Loading | First load not finished, no posts yet | Post skeletons |
| Content | At least one post | Posts only |
| Empty | Load succeeded and there are zero posts | Compact message with a Share Moment text button; no large bordered card |
| Error | Load failed, no cached posts | Message and Retry |

- Cached posts stay visible during refresh or after a refresh error.
- Never show posts and the empty state together. Reserve no space for a hidden state.
- In A and B, I cannot tell whether posts exist. Trace the query, mapping, filters and condition. If posts exist but don't appear, fix that cause. Hiding the card is not enough.

## 8. Post card

- White, 10dp side margin, 16dp radius, 1dp `#E8F2FB` border, very soft shadow, 12dp between posts.
- Header about 64dp: 40dp avatar, 16sp Bold username with ellipsis, purple tick only for verified users.
- Follow pill about 58x24dp, `#D2F5FC`, 13sp SemiBold navy. Hide on own posts. Reflect followed state.
- Grey vertical three-dot menu.
- Image: 5dp side inset, 14dp radius, aspect ratio 1.04:1, `ContentScale.Crop`. Opening it shows the full image if that viewer exists.
- Multiple images only: swipeable pager and a "1/N" dark translucent pill at top-right, using real values.
- Over the image bottom: subtle dark gradient; white 22dp like, comment and share icons; bookmark at far right. Add the third action only per decision 5. Counts 12sp SemiBold.
- Liked: the same heart artwork, filled red.
- Below, 12dp padding: three overlapping 18dp liker avatars (only as many as exist) and "N Liked" (12sp grey); caption (16sp Bold, emoji supported); relative time (12sp grey).
- Hide the liked row at zero likes. Text-only posts have no blank image area.
- For text-only posts, place the actions in a row below the caption with dark icons.
- All touch targets at least 48dp. Add content descriptions.

## 9. Icon consistency bug

I report that post action icons change after posting or interacting. No code or screenshot of this bug was supplied, so the cause is UNKNOWN. Reproduce and diagnose it before fixing.

Test: create a post, like and unlike, comment, bookmark, scroll away and back, refresh, restart. Record which icon changes and when.

Inspect:
- Resource and vector drawable mapping, including duplicates in other resource folders
- Icons chosen by list index, post type, random value or remote string
- Persisted or transmitted raw `R.drawable` integers, which are not stable across builds
- Fallback icons and dynamic asset loading
- `remember` and `rememberSaveable` without correct keys
- Item state held by position, and missing or changing `LazyColumn` keys
- New or duplicate IDs after posting, including temporary-to-server ID replacement
- Mutable lists or models that cause wrong state updates
- Shared painter tinting or drawable mutation

Fix:
- Define post action icons in one place. Each action has one artwork family.
- Only the intended selected state changes (outline to filled, or tint).
- Give each post a stable, unique key: `items(posts, key = { it.id })`. Never use index, random values or timestamps created during composition.
- Tie item state to the post ID.
- Do not hide icons. Do not assume that adding keys alone fixed it. State the root cause and show evidence.

## 10. Typography

The exact fonts cannot be identified reliably from screenshots. The navigation labels in B look rounder than the other text in A and B, but verify this in code.

- List the font files and every `FontFamily` in use.
- If the project contains the family I intend to match, use it. If you cannot tell which one that is, ask.
- Default substitute: Inter 400, 500, 600 and 700. State clearly that it is a substitute. If files are missing, ask me to add them.
- Apply one family through Compose Typography. Remove stray `fontFamily` overrides on Home and the bottom bar. No random system-default text.

| Text | Size | Weight |
|---|---|---|
| Coin balance, username, caption | 16sp | 700 |
| Live Voice Rooms title | 18sp | 700 |
| See all, Follow, Post | 13-14sp | 600 |
| Counts, photo counter | 12sp | 600 |
| Shortcut labels | 12sp | 500 |
| Header labels, likes line, time | 12sp | 400 |
| Navigation labels | 11sp | 700 selected, 500 unselected |

Letter spacing 0, line height about 1.25x, existing capitalization. Emoji use the system emoji font. Check large font scaling.

## 11. Bottom navigation

Use D's style, B's YUKI destinations (decision 4). Do not mix in B's lilac selected pill.

- White, about 72dp including the gesture area; adapt to the real inset without adding it twice. Soft top shadow.
- Five equal items: Home, Voice Rooms, Chats, Moments, Profile.
- About 26dp rounded icons from YUKI's set or one consistent licensed set.
- Selected: `#16D5EF` filled icon, `#1C1B4A` bold label.
- Unselected: `#B4B8C7` outline icon and label. Check readability on a device and tell me if contrast is poor.
- Support a red count badge on Chats and red dots on Moments and Profile only when real unread data exists. D's "3" is sample data.
- If other screens share this bar, tell me before changing it globally.

## 12. Colors

| Use | Value (estimate) |
|---|---|
| Background, cards | `#FFFFFF` |
| Main text | `#1C1B4A` |
| Secondary text | `#8E92A6` |
| Accent | `#16D5EF` |
| Follow fill | `#D2F5FC` |
| Teal action text | `#0B8FA3` |
| Verified | `#8B3CF0` |
| Coin | `#FFB400` |
| Plus | `#FF8A1F` |
| Notification red | `#FF4D55` |
| Soft pill | `#F5F6F8` |
| Card border | `#E8F2FB` |

Prefer matching existing theme tokens.

## 13. Preservation

Keep the package name, app identity, Firebase configuration, data schema, security rules, authentication, backend integrations, navigation routes and working features. Do not redesign unrelated screens. Never use D's sample names, counts or photos as app data. List any feature that exists only as UI.

## 14. Build and test

1. Implement in the existing files.
2. Build the app and fix compile errors. Run existing tests.
3. Test the four feed states; zero, one and many posts; text, single-image and multi-image posts.
4. Test every header, shortcut, post and navigation action that exists. Use test accounts; don't create posts on real user accounts.
5. Repeat the icon test from section 9.
6. Check a narrow and a wide screen, large font scale, gesture and three-button navigation.

## 15. Screenshot comparison

If you can run the app, capture the top, a scrolled post, the bottom bar and the empty state. Compare them with D for layout, type, color and spacing, and with A and B for lost features. Fix gaps and capture again. If you cannot run it, say so. Never claim a build, test or comparison you did not do.

## 16. Acceptance criteria

- [ ] Existing Home screen is modified; app identity and backend are intact
- [ ] Header and shortcuts follow D's layout with YUKI assets
- [ ] No lost features; open decisions are answered or defaults reported
- [ ] Large empty card never appears; posts and empty state never show together
- [ ] Real posts render with the specified card layout
- [ ] Icon bug reproduced, root cause stated and fix verified. If not reproduced, report it as unresolved
- [ ] One consistent font family; any substitute is documented
- [ ] Bottom bar follows section 11
- [ ] Content is not hidden behind system bars or navigation
- [ ] Build succeeds, with test results and screenshots reported honestly

## Final report

List changed files, decisions used, icon bug root cause, font used, UI-only features, missing assets, remaining visual differences and anything untested.

Start with the inspection now.

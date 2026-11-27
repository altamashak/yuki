package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ============================================================================
// 雪 YUKI Official Design System Colour Tokens (§3.1)
// ============================================================================

val SpecCyan = Color(0xFF00CCF5)                 // Primary Voice-Room & Active Nav Cyan
val SpecCyanPressed = Color(0xFF00B4DA)
val SpecCyanSoft = Color(0xFFE6F9FE)             // Selected room-mode fill, Follow gradient base
val SpecCyanGradientStart = Color(0xFFCFF3FB)    // Follow pill left stop
val SpecCyanBlob = Color(0xFF7DD8F5)             // Related sub-tab active blob underline

val SpecPurple = Color(0xFF7B3FE4)               // Onboarding S2 primary
val SpecPurplePressed = Color(0xFF6930CE)
val SpecPurpleSoft = Color(0xFFEDE7FB)           // Change Photo pill, paw decorations
val SpecPurpleBorder = Color(0xFFCFC7EE)         // Onboarding field border
val SpecPurpleAgeBorder = Color(0xFFD7D0F0)      // Age dropdown border
val SpecPurpleSelectedBg = Color(0xFFF3EFFD)     // Selected gender card fill
val SpecVerifiedPurple = Color(0xFF6C3FD6)       // Verified badge fill

val SpecNavy = Color(0xFF1B1A4A)                 // Primary titles, primary text, active Chats nav
val SpecSlate = Color(0xFF6B6F8D)                // Secondary text, inactive labels, timestamps
val SpecLavGrey = Color(0xFF8A8DB0)              // Placeholders, subtitles, inactive header tabs
val SpecIconMuted = Color(0xFF4A4F7A)            // Filled attachment tray icons

val SpecBg = Color(0xFFFFFFFF)                   // Pure white screen background & cards
val SpecBgFeed = Color(0xFFFAFAFF)               // Faint lavender tint in S1 / S2
val SpecCardBorder = Color(0xFFEEF0FA)           // Feed card border
val SpecTrayBorder = Color(0xFFE6E8F2)           // S4 header circle buttons, S9/tray tile border
val SpecShadowLavender = Color(0x1A786EC8)       // rgba(120,110,200,0.10) feed shadow

val SpecBubbleSent = Color(0xFFE3EEFD)           // Sent chat bubbles
val SpecBubbleRecv = Color(0xFFEEF0FA)           // Received bubbles, date chip, system chip

val SpecRed = Color(0xFFFF3B3B)                  // Unread counts, dots
val SpecEndCall = Color(0xFFFF2D55)              // End-call button
val SpecHeart = Color(0xFFF0344C)                // Like heart
val SpecNewRibbon = Color(0xFFFF4D8D)            // "NEW" ribbon on Games mode card
val SpecOnline = Color(0xFF22C55E)               // Online dot, mic-active pill

val SpecGoldCoin = Color(0xFFF5B50A)             // Coin gold
val SpecGoldPlus = Color(0xFFF59E0B)             // Orange '+' on coin pill
val SpecGoldSeat = Color(0xFFC9A24B)             // Seat rings
val SpecGoldAdvanced = Color(0xFFD9A22B)         // Advanced Voice Room link
val SpecSystemGold = Color(0xFFF5C518)           // "system:" label in notice card

val SpecRoomBg = Color(0xFF26272D)               // Dark Voice Room canvas
val SpecRoomNoticeBg = Color(0xFF31323A)         // System notice card
val SpecRoomBubbleBg = Color(0xFF33343B)         // Dark chat message bubble
val SpecRoomPillBg = Color(0xFF37383F)           // Dark header room pill
val SpecRoomControlBg = Color(0xFF34353C)        // Dark bottom bar circles & Type pill

val SpecFieldFill = Color(0xFFF4F5F8)            // Room-name field, search fill
val SpecSettingsGap = Color(0xFFF4F5F8)          // Gaps between settings groups
val SpecSearchFill = Color(0xFFF5F6FA)           // S14 sheet search & CoinPill fill

// Tag chips (§3.1)
val TagMusicFg = Color(0xFF3B82F6)
val TagMusicBg = Color(0xFFE8F1FF)
val TagFriendsFg = Color(0xFFF0586A)
val TagFriendsBg = Color(0xFFFFEAEC)
val TagChatsFg = Color(0xFF22A559)
val TagChatsBg = Color(0xFFE6F7EC)
val TagOfficialFg = Color(0xFFFFFFFF)
val TagOfficialBg = Color(0xFF2DD4BF)

// Special S11 / S13 / S15 tokens
val SpecOnlineCardBg = Color(0xFFEEF9F1)
val SpecOnlineCardText = Color(0xFF1F9D55)
val SpecOnlineCardBorder = Color(0xFFCFEBD8)
val SpecOwnerTagBg = Color(0xFFFFF1DC)
val SpecOwnerTagText = Color(0xFFE8913A)
val SpecAdminBadgeBg = Color(0xFFE8F1FD)
val SpecDisabledCyan = Color(0xFF9FE6F7)
val SpecGrabberGrey = Color(0xFFD5D7DE)

// ============================================================================
// Master Redesign Tokens (R01–R12, §9.1–§9.2, §13 Accessibility)
// ============================================================================
val SpecPrimaryCyan = Color(0xFF00CCF9)
val SpecFloatingChatCyan = Color(0xFF01CCF9)
val SpecNavActiveCyan = Color(0xFF39EDF3)
val SpecNavLabelActive = Color(0xFF21212E)
val SpecNavLabelInactive = Color(0xFFA7A8AF)

val SpecGoldRing = Color(0xFFDDBE8A)
val SpecSeatPlusGrey = Color(0xFFA9AAB0)
val SpecSystemYellow = Color(0xFFF5CF3D)

val SpecRoomCharcoal = Color(0xFF2A2B30)
val SpecRoomCardDark = Color(0xFF212227)
val SpecRoomRaisedRim = Color(0xFF424348)
val SpecNeonBg = Color(0xFF040420)
val SpecBlueNightStart = Color(0xFF002657)
val SpecBlueNightEnd = Color(0xFF00367C)

val SpecTextPrimaryDark = Color(0xFF1B1A29)
val SpecProfileNameDark = Color(0xFF1B1D33)
val SpecTextBody = Color(0xFF21212C)
val SpecTextMutedContrast = Color(0xFF6F7180)        // §13 contrast fix over pale grey
val SpecR08NavyLabel = Color(0xFF2F334B)
val SpecHairlineDivider = Color(0xFFF1F1F3)

val SpecOnlineFg = Color(0xFF2EA874)
val SpecOnlineBg = Color(0xFFF1FBF0)
val SpecMembersFg = Color(0xFFD9812F)
val SpecMembersBg = Color(0xFFFFF6ED)
val SpecOwnerFg = Color(0xFFE8A93A)
val SpecOwnerBg = Color(0xFFFFF6DC)
val SpecAdminFg = Color(0xFF2F9BD6)
val SpecAdminBg = Color(0xFFE5F8FF)
val SpecFriendsChipBg = Color(0xFFFEF0EF)
val SpecFriendsChipFg = Color(0xFFE8767C)
val SpecChatsChipBg = Color(0xFFE1FEF0)
val SpecChatsChipFg = Color(0xFF45B986)
val SpecExpPanelBg = Color(0xFFF7FAFB)

val SpecBadgeRed = Color(0xFFFC5253)
val SpecHomeLiveDotRed = Color(0xFFFC2C37)
val SpecAmberPending = Color(0xFFF59A2E)
val SpecXpTrackOrange = Color(0xFFFDAA5B)
val SpecBonusTagBg = Color(0xFFFEEB97)
val SpecGoldPriceText = Color(0xFFF06E09)
val SpecRankingMyCardBg = Color(0xFFF6F1FD)
val SpecTaskProgressBg = Color(0xFFEEF5FF)
val SpecTaskCardBorder = Color(0xFFEEF0F4)

val YukiBlueNightGradient = Brush.verticalGradient(
    colors = listOf(SpecBlueNightStart, SpecBlueNightEnd)
)

val YukiShopCardGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFFF9C039),
        Color(0xFFFF822E),
        Color(0xFFFE6943),
        Color(0xFFFC577F)
    )
)

val YukiPaymentBannerGradient = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFFFF9422),
        Color(0xFFFF8235),
        Color(0xFFFE3BA4)
    )
)

val YukiUploadGradient = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFFFEAA27),
        Color(0xFFFE5B58),
        Color(0xFFFF4983)
    )
)

val YukiFreeBadgeGradient = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFFFD91EE),
        Color(0xFFFF6EC7)
    )
)

val YukiR08RankingPurple = Color(0xFF9049F8)
val YukiR08TasksBlue = Color(0xFF4A86F0)
val YukiR08FriendsTeal = Color(0xFF25CDCE)

// Compatibility aliases preserving existing code (AuthScreen, Privacy screens, etc.)
val YukiViolet = SpecPurple
val YukiVioletPressed = SpecPurplePressed
val YukiLavenderContainer = SpecPurpleSoft
val YukiWhite = SpecBg
val YukiBackground = SpecBgFeed
val YukiShell = SpecBubbleRecv
val YukiNavy = SpecNavy
val YukiTextMuted = SpecSlate
val YukiOutline = SpecCardBorder
val YukiBubbleOut = SpecBubbleSent
val YukiBubbleIn = SpecBubbleRecv

val YukiAccentYellow = SpecGoldCoin
val YukiLogoPurpleStart = Color(0xFFA855F7)
val YukiLogoPurpleEnd = SpecPurple
val YukiBadgeRed = SpecRed
val YukiOnlineGreen = SpecOnline
val YukiReadBlue = Color(0xFF2F6FEB)
val YukiCallEndRed = SpecEndCall
val YukiCallGlowBlue = Color(0xFF1C5DF0)
val YukiStoryRingStart = SpecCyan
val YukiStoryRingCyan = SpecCyan
val YukiStoryRingEnd = SpecPurple

val YukiRoomDarkBase = SpecRoomBg
val YukiRoomDarkSurface = SpecRoomNoticeBg
val YukiRoomSeatViolet = SpecGoldSeat
val YukiWarningAmber = SpecOwnerTagText

val YukiCyan = SpecCyan
val YukiCyanPressed = SpecCyanPressed
val YukiCharcoal = SpecRoomBg
val YukiDeepBlue = SpecRoomBg
val YukiPink = SpecHeart
val YukiOrange = SpecOwnerTagText
val YukiTextPrimary = SpecNavy
val YukiTextSecondary = SpecSlate
val YukiDivider = SpecCardBorder

val VioletTint8 = SpecPurple.copy(alpha = 0.08f)
val VioletTint12 = SpecPurpleSoft
val CyanTint8 = SpecCyan.copy(alpha = 0.08f)
val CyanTint12 = SpecCyanSoft
val BadgeRedTint12 = SpecRed.copy(alpha = 0.12f)
val OrangeTint12 = SpecOwnerTagBg
val OnDarkPrimary = Color(0xFFFFFFFF)
val OnDarkSecondary = Color(0xFFA0A3AE)
val DarkSurfaceOverlay = SpecRoomBubbleBg
val DarkCardOverlay = SpecRoomNoticeBg
val DarkOutline = Color(0xFF454752)
val Scrim = Color(0x80000000)
val SwitchOffTrack = Color(0xFFE1E3E8)

val YukiStoryRingGradient = Brush.linearGradient(
    colors = listOf(SpecCyan, SpecPurple, SpecNewRibbon)
)

val YukiFollowPillGradient = Brush.horizontalGradient(
    colors = listOf(SpecCyanGradientStart, SpecCyanSoft)
)

val YukiRelatedBannerGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFFE3F8FD), Color(0xFFF4FBFF), Color(0xFFFFF7DE))
)

val YukiRingGradient = Brush.linearGradient(
    colors = listOf(SpecPurple, Color(0xFFEC4899))
)

val SpecCreateBannerGradientAlias = YukiRelatedBannerGradient
val YukiCreateBannerGradient = YukiRelatedBannerGradient

val SpecBgAlt = SpecSettingsGap
val SpecDivider = SpecCardBorder
val SpecOrange = SpecOwnerTagText
val SpecAdminAmber = Color(0xFFF59E0B)
val SpecMysteryBg = Color(0xFF1F1D3A)
val SpecRoomSurface = SpecRoomNoticeBg

val SpecOnlineCardGradient = Brush.verticalGradient(
    colors = listOf(SpecOnlineCardBg, Color.White)
)

val YukiCyanCardGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFFD8F6FD), Color(0xFFEBF9FE))
)

val YukiHexRankingGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFA855F7), SpecPurple)
)

val YukiHexTasksGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF38BDF8), Color(0xFF2563EB))
)

val YukiHexFriendsGradient = Brush.linearGradient(
    colors = listOf(SpecCyan, Color(0xFF14B8A6))
)

val YukiSwatchColors = listOf(
    SpecBg,
    SpecNavy,
    SpecCyan,
    SpecPurple,
    SpecRed,
    SpecGoldCoin,
    SpecRoomNoticeBg,
    SpecRoomBg
)

@Immutable
data class YukiColorPalette(
    val isDark: Boolean,
    val primary: Color,
    val primaryPressed: Color,
    val primaryContainer: Color,
    val cyan: Color,
    val cyanSoft: Color,
    val cyanTint8: Color,
    val cyanTint12: Color,
    val purple: Color,
    val purpleSoft: Color,
    val purpleBorder: Color,
    val verifiedPurple: Color,
    val canvas: Color,
    val surface: Color,
    val shell: Color,
    val groupedBackground: Color,
    val fieldFill: Color,
    val charcoal: Color,
    val deepBlue: Color,
    val pink: Color,
    val pinkTint12: Color,
    val orange: Color,
    val orangeTint12: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val lavGrey: Color,
    val iconMuted: Color,
    val divider: Color,
    val cardBorder: Color,
    val onDarkPrimary: Color,
    val onDarkSecondary: Color,
    val darkSurfaceOverlay: Color,
    val darkCardOverlay: Color,
    val darkOutline: Color,
    val scrim: Color,
    val switchOffTrack: Color,
    val bubbleOut: Color,
    val bubbleIn: Color,
    val onlineGreen: Color,
    val readBlue: Color,
    val callEndRed: Color,
    val callGlowBlue: Color,
    val link: Color,
    val roomSeatRing: Color,
    val accentYellow: Color
) {
    val outline: Color get() = divider
}

val LightYukiColors = YukiColorPalette(
    isDark = false,
    primary = SpecCyan,
    primaryPressed = SpecCyanPressed,
    primaryContainer = SpecCyanSoft,
    cyan = SpecCyan,
    cyanSoft = SpecCyanSoft,
    cyanTint8 = CyanTint8,
    cyanTint12 = SpecCyanSoft,
    purple = SpecPurple,
    purpleSoft = SpecPurpleSoft,
    purpleBorder = SpecPurpleBorder,
    verifiedPurple = SpecVerifiedPurple,
    canvas = SpecBg,
    surface = SpecBg,
    shell = SpecBubbleRecv,
    groupedBackground = SpecSettingsGap,
    fieldFill = SpecFieldFill,
    charcoal = SpecRoomBg,
    deepBlue = SpecRoomBg,
    pink = SpecRed,
    pinkTint12 = BadgeRedTint12,
    orange = SpecOwnerTagText,
    orangeTint12 = SpecOwnerTagBg,
    textPrimary = SpecNavy,
    textSecondary = SpecSlate,
    lavGrey = SpecLavGrey,
    iconMuted = SpecIconMuted,
    divider = SpecCardBorder,
    cardBorder = SpecTrayBorder,
    onDarkPrimary = OnDarkPrimary,
    onDarkSecondary = OnDarkSecondary,
    darkSurfaceOverlay = SpecRoomBubbleBg,
    darkCardOverlay = SpecRoomNoticeBg,
    darkOutline = DarkOutline,
    scrim = Scrim,
    switchOffTrack = SwitchOffTrack,
    bubbleOut = SpecBubbleSent,
    bubbleIn = SpecBubbleRecv,
    onlineGreen = SpecOnline,
    readBlue = YukiReadBlue,
    callEndRed = SpecEndCall,
    callGlowBlue = YukiCallGlowBlue,
    link = SpecPurplePressed,
    roomSeatRing = SpecGoldSeat,
    accentYellow = SpecGoldCoin
)

// Kept solely for internal VoiceRoom dark areas (S10/S11 top/S15) and compatibility; no global dark-mode toggle
val DarkYukiColors = YukiColorPalette(
    isDark = true,
    primary = SpecCyan,
    primaryPressed = SpecCyanPressed,
    primaryContainer = SpecRoomNoticeBg,
    cyan = SpecCyan,
    cyanSoft = SpecRoomNoticeBg,
    cyanTint8 = Color(0xFF2E3038),
    cyanTint12 = Color(0xFF333640),
    purple = SpecPurple,
    purpleSoft = Color(0xFF32284E),
    purpleBorder = Color(0xFF4B3D75),
    verifiedPurple = SpecVerifiedPurple,
    canvas = SpecRoomBg,
    surface = SpecRoomNoticeBg,
    shell = SpecRoomPillBg,
    groupedBackground = SpecRoomBg,
    fieldFill = SpecRoomControlBg,
    charcoal = SpecRoomBg,
    deepBlue = SpecRoomBg,
    pink = SpecRed,
    pinkTint12 = BadgeRedTint12,
    orange = SpecOwnerTagText,
    orangeTint12 = SpecOwnerTagBg.copy(alpha = 0.16f),
    textPrimary = OnDarkPrimary,
    textSecondary = OnDarkSecondary,
    lavGrey = Color(0xFF8C8F99),
    iconMuted = OnDarkSecondary,
    divider = DarkOutline,
    cardBorder = DarkOutline,
    onDarkPrimary = OnDarkPrimary,
    onDarkSecondary = OnDarkSecondary,
    darkSurfaceOverlay = SpecRoomBubbleBg,
    darkCardOverlay = SpecRoomNoticeBg,
    darkOutline = DarkOutline,
    scrim = Scrim,
    switchOffTrack = DarkOutline,
    bubbleOut = Color(0xFF28354D),
    bubbleIn = SpecRoomBubbleBg,
    onlineGreen = SpecOnline,
    readBlue = Color(0xFF5CA3FF),
    callEndRed = SpecEndCall,
    callGlowBlue = YukiCallGlowBlue,
    link = SpecCyan,
    roomSeatRing = SpecGoldSeat,
    accentYellow = SpecGoldCoin
)

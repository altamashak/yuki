package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.SpecCyan
import com.example.ui.theme.SpecIconMuted
import com.example.ui.theme.SpecNavy
import com.example.ui.theme.SpecSlate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class IconVariant {
    OUTLINE,
    FILLED,
    ACTIVE,
    INACTIVE
}

/**
 * Single unified icon API (§6A).
 * - All PDF-extracted icons resolve to `R.drawable.ic_pdf_*`.
 * - Missing icons not present in the Icons PDF use crisp procedural Compose Canvas vectors
 *   flagged with `// ICON-FALLBACK` (zero Material Icons or Unicode glyph fallbacks).
 */
enum class YukiIconName {
    // Bottom Navigation (PDF)
    NAV_WEPLAY,
    NAV_VOICE_ROOM,
    NAV_CHATS,
    NAV_CHATS_NAVY,
    NAV_DISCOVER,
    NAV_ME,

    // S1 Home Feed (PDF + Fallbacks)
    FEED_COIN,
    FEED_PLUS_ORANGE,
    FEED_EVENTS_STAR,
    FEED_MYSTERY_SOCIETY,
    FEED_TASKS_HEX,
    FEED_CROWN,
    FEED_VERIFIED,
    FEED_KEBAB,
    FEED_HEART_RED,
    FEED_HEART_OUTLINE,          // ICON-FALLBACK
    FEED_COMMENT,
    FEED_REACTION_SPARKLE,
    FEED_SEND,
    FEED_BOOKMARK,
    FEED_BOOKMARK_FILLED,        // ICON-FALLBACK

    // S4 & S5 Chats (PDF)
    CHAT_PAINTBRUSH,
    CHAT_STORY_PLUS,
    CHAT_PHONE_OUTLINE,
    CHAT_VIDEO_OUTLINE,
    CHAT_FRIENDS_ADD,
    CHAT_DOUBLE_CHECK,
    CHAT_VOICE_PLAY,
    CHAT_VOICE_PAUSE,            // ICON-FALLBACK
    CHAT_DOWNLOAD_CIRCLE,
    CHAT_MIC_OUTLINE,
    CHAT_EMOJI,
    CHAT_GIFT,
    CHAT_CLOSE_X_CIRCLE,
    CHAT_TRAY_ALBUM,
    CHAT_TRAY_CAMERA,
    CHAT_TRAY_PRIVATE_PHOTOS,
    CHAT_TRAY_GAMES,
    CHAT_TRAY_RED_PACKET,
    CHAT_TRAY_CONTACT_CARD,
    CHAT_TRAY_VOICE_CHAT,

    // Voice & Promo (PDF)
    VOICE_PROMO_GIFT_49,
    VOICE_PROMO_GIFT_299,

    // Settings / Profile rows (PDF)
    SETTINGS_VIP_CENTER,
    SETTINGS_SHOP,
    SETTINGS_PLAY_SHOW,
    SETTINGS_MY_HOME,
    SETTINGS_MOMENTS,
    SETTINGS_STATS,
    SETTINGS_VISITORS,
    SETTINGS_INVITE_FRIENDS,
    SETTINGS_BADGE,
    SETTINGS_CONTRIBUTIONS,
    SETTINGS_LANGUAGE,
    SETTINGS_PARENTAL,
    SETTINGS_HELP_CENTER,
    SETTINGS_SECURITY_CENTER,
    SETTINGS_GEAR,

    // Common PDF icons
    BACK_CHEVRON,
    CHEVRON_RIGHT,
    KEBAB_VERT,
    MORE_HORIZ,
    SEARCH,

    // Procedural Canvas Fallbacks (// ICON-FALLBACK — missing from Icons PDF)
    CHEVRON_DOWN,                // ICON-FALLBACK
    CLOSE_X,                     // ICON-FALLBACK
    CLEAR_X_CIRCLE,              // ICON-FALLBACK
    PLUS,                        // ICON-FALLBACK
    ARROW_RIGHT,                 // ICON-FALLBACK
    CHECK,                       // ICON-FALLBACK
    CAMERA_OUTLINE,              // ICON-FALLBACK
    GALLERY_OUTLINE,             // ICON-FALLBACK
    USER_OUTLINE,                // ICON-FALLBACK
    GENDER_SYMBOL,               // ICON-FALLBACK
    GENDER_MALE,                 // ICON-FALLBACK
    GENDER_FEMALE,               // ICON-FALLBACK
    CALENDAR_OUTLINE,            // ICON-FALLBACK
    INFO_CIRCLE,                 // ICON-FALLBACK
    FULLSCREEN_COLLAPSE,         // ICON-FALLBACK
    VIDEO_FILLED,                // ICON-FALLBACK
    MIC_FILLED,                  // ICON-FALLBACK
    MIC_OFF,                     // ICON-FALLBACK
    CAMERA_FLIP,                 // ICON-FALLBACK
    HANDSET_DOWN,                // ICON-FALLBACK
    SPEAKER_WAVES,               // ICON-FALLBACK
    SPEAKER_OFF,                 // ICON-FALLBACK
    SPEAKER_OUTLINE,             // ICON-FALLBACK
    PERSON_COUNT,                // ICON-FALLBACK
    PK_ROBOT,                    // ICON-FALLBACK
    COPY_OUTLINE,                // ICON-FALLBACK
    SEAT_PLUS,                   // ICON-FALLBACK
    SEAT_LOCK,                   // ICON-FALLBACK
    SYSTEM_BELL,                 // ICON-FALLBACK
    TREASURE_CHEST,              // ICON-FALLBACK
    GRID_FOUR,                   // ICON-FALLBACK
    MUSIC_DISC,                  // ICON-FALLBACK
    ADMIN_PERSON_GEAR,           // ICON-FALLBACK
    EXPORT_SHARE,                // ICON-FALLBACK
    PIN_OUTLINE,                 // ICON-FALLBACK
    LOCK_OUTLINE,                // ICON-FALLBACK
    DELETE_OUTLINE,              // ICON-FALLBACK
    REPLY_ARROW,                 // ICON-FALLBACK
    SHIELD_CHECK,                // ICON-FALLBACK
    BELL_OUTLINE,                // ICON-FALLBACK
    QR_CODE,                     // ICON-FALLBACK
    RADIO_UNCHECKED,             // ICON-FALLBACK
    RADIO_CHECKED,               // ICON-FALLBACK
    VISIBILITY_OUTLINE,          // ICON-FALLBACK
    VISIBILITY_OFF,              // ICON-FALLBACK
    PERSON_ADD,                  // ICON-FALLBACK
    PERSON_REMOVE,               // ICON-FALLBACK
    GROUPS,                      // ICON-FALLBACK
    BLOCK_CIRCLE,                // ICON-FALLBACK
    FLAG_OUTLINE,                // ICON-FALLBACK
    FILE_OUTLINE,                // ICON-FALLBACK
    CLOCK_OUTLINE,               // ICON-FALLBACK
    LOCK_OPEN,                   // ICON-FALLBACK
    POWER_OFF,                   // ICON-FALLBACK
    WAVEFORM,                    // ICON-FALLBACK
    SLIDERS_TUNE,                // ICON-FALLBACK
    GLOBE_PUBLIC,                // ICON-FALLBACK
    VIBRATE_PHONE,               // ICON-FALLBACK
    INBOX_EMPTY,                 // ICON-FALLBACK
    GOLD_COIN_SINGLE,            // ICON-FALLBACK
    CHAT_BUBBLE_CYAN,            // ICON-FALLBACK
    OWNER_PERSON_KEY,            // ICON-FALLBACK
    UPLOAD_IMAGE_ICON,           // ICON-FALLBACK
    POWER_GLYPH                  // ICON-FALLBACK
}

private data class PdfAssetSpec(
    @DrawableRes val primaryRes: Int,
    @DrawableRes val altRes: Int? = null,
    val tintableWhenInactive: Boolean = false,
    val alwaysTintable: Boolean = false
)

private fun pdfSpecOrNull(name: YukiIconName, variant: IconVariant): PdfAssetSpec? = when (name) {
    YukiIconName.NAV_WEPLAY -> PdfAssetSpec(
        primaryRes = if (variant == IconVariant.ACTIVE || variant == IconVariant.FILLED) {
            R.drawable.ic_pdf_nav_weplay_active
        } else {
            R.drawable.ic_pdf_nav_weplay_inactive
        },
        tintableWhenInactive = true
    )
    YukiIconName.NAV_VOICE_ROOM -> PdfAssetSpec(
        primaryRes = if (variant == IconVariant.ACTIVE || variant == IconVariant.FILLED) {
            R.drawable.ic_pdf_nav_voice_room_active
        } else {
            R.drawable.ic_pdf_nav_voice_room_inactive
        },
        tintableWhenInactive = true
    )
    YukiIconName.NAV_CHATS -> PdfAssetSpec(
        primaryRes = if (variant == IconVariant.ACTIVE || variant == IconVariant.FILLED) {
            R.drawable.ic_pdf_nav_chats_active_cyan
        } else {
            R.drawable.ic_pdf_nav_chats_inactive
        },
        tintableWhenInactive = true
    )
    YukiIconName.NAV_CHATS_NAVY -> PdfAssetSpec(
        primaryRes = if (variant == IconVariant.ACTIVE || variant == IconVariant.FILLED) {
            R.drawable.ic_pdf_nav_chats_active_navy
        } else {
            R.drawable.ic_pdf_nav_chats_inactive
        },
        tintableWhenInactive = true
    )
    YukiIconName.NAV_DISCOVER -> PdfAssetSpec(
        primaryRes = if (variant == IconVariant.ACTIVE || variant == IconVariant.FILLED) {
            R.drawable.ic_pdf_nav_discover_active
        } else {
            R.drawable.ic_pdf_nav_discover_inactive
        },
        tintableWhenInactive = true
    )
    YukiIconName.NAV_ME -> PdfAssetSpec(
        primaryRes = if (variant == IconVariant.ACTIVE || variant == IconVariant.FILLED) {
            R.drawable.ic_pdf_nav_me_active
        } else {
            R.drawable.ic_pdf_nav_me_inactive
        },
        tintableWhenInactive = true
    )

    YukiIconName.FEED_COIN -> PdfAssetSpec(R.drawable.ic_pdf_feed_coin)
    YukiIconName.FEED_PLUS_ORANGE -> PdfAssetSpec(R.drawable.ic_pdf_feed_plus_orange)
    YukiIconName.FEED_EVENTS_STAR -> PdfAssetSpec(R.drawable.ic_pdf_feed_events_star)
    YukiIconName.FEED_MYSTERY_SOCIETY -> PdfAssetSpec(R.drawable.ic_pdf_feed_mystery_society)
    YukiIconName.FEED_TASKS_HEX -> PdfAssetSpec(R.drawable.ic_pdf_feed_tasks_hex)
    YukiIconName.FEED_CROWN -> PdfAssetSpec(R.drawable.ic_pdf_feed_crown)
    YukiIconName.FEED_VERIFIED -> PdfAssetSpec(R.drawable.ic_pdf_feed_verified)
    YukiIconName.FEED_KEBAB -> PdfAssetSpec(R.drawable.ic_pdf_feed_kebab, alwaysTintable = true)
    YukiIconName.FEED_HEART_RED -> PdfAssetSpec(R.drawable.ic_pdf_feed_heart_red)
    YukiIconName.FEED_COMMENT -> PdfAssetSpec(R.drawable.ic_pdf_feed_comment, alwaysTintable = true)
    YukiIconName.FEED_REACTION_SPARKLE -> PdfAssetSpec(R.drawable.ic_pdf_feed_reaction_sparkle, alwaysTintable = true)
    YukiIconName.FEED_SEND -> PdfAssetSpec(R.drawable.ic_pdf_feed_send, alwaysTintable = true)
    YukiIconName.FEED_BOOKMARK -> PdfAssetSpec(R.drawable.ic_pdf_feed_bookmark, alwaysTintable = true)

    YukiIconName.CHAT_PAINTBRUSH -> PdfAssetSpec(R.drawable.ic_pdf_chat_paintbrush, alwaysTintable = true)
    YukiIconName.CHAT_STORY_PLUS -> PdfAssetSpec(R.drawable.ic_pdf_chat_story_plus)
    YukiIconName.CHAT_PHONE_OUTLINE -> PdfAssetSpec(R.drawable.ic_pdf_chat_phone_outline, alwaysTintable = true)
    YukiIconName.CHAT_VIDEO_OUTLINE -> PdfAssetSpec(R.drawable.ic_pdf_chat_video_outline, alwaysTintable = true)
    YukiIconName.CHAT_FRIENDS_ADD -> PdfAssetSpec(R.drawable.ic_pdf_chat_friends_add, alwaysTintable = true)
    YukiIconName.CHAT_DOUBLE_CHECK -> PdfAssetSpec(R.drawable.ic_pdf_chat_double_check, alwaysTintable = false)
    YukiIconName.CHAT_VOICE_PLAY -> PdfAssetSpec(R.drawable.ic_pdf_chat_voice_play)
    YukiIconName.CHAT_DOWNLOAD_CIRCLE -> PdfAssetSpec(R.drawable.ic_pdf_chat_download_circle)
    YukiIconName.CHAT_MIC_OUTLINE -> PdfAssetSpec(R.drawable.ic_pdf_chat_mic_outline, alwaysTintable = true)
    YukiIconName.CHAT_EMOJI -> PdfAssetSpec(R.drawable.ic_pdf_chat_emoji)
    YukiIconName.CHAT_GIFT -> PdfAssetSpec(R.drawable.ic_pdf_chat_gift)
    YukiIconName.CHAT_CLOSE_X_CIRCLE -> PdfAssetSpec(R.drawable.ic_pdf_chat_close_x_circle)
    YukiIconName.CHAT_TRAY_ALBUM -> PdfAssetSpec(R.drawable.ic_pdf_chat_tray_album, alwaysTintable = true)
    YukiIconName.CHAT_TRAY_CAMERA -> PdfAssetSpec(R.drawable.ic_pdf_chat_tray_camera, alwaysTintable = true)
    YukiIconName.CHAT_TRAY_PRIVATE_PHOTOS -> PdfAssetSpec(R.drawable.ic_pdf_chat_tray_private_photos, alwaysTintable = true)
    YukiIconName.CHAT_TRAY_GAMES -> PdfAssetSpec(R.drawable.ic_pdf_chat_tray_games, alwaysTintable = true)
    YukiIconName.CHAT_TRAY_RED_PACKET -> PdfAssetSpec(R.drawable.ic_pdf_chat_tray_red_packet, alwaysTintable = true)
    YukiIconName.CHAT_TRAY_CONTACT_CARD -> PdfAssetSpec(R.drawable.ic_pdf_chat_tray_contact_card, alwaysTintable = true)
    YukiIconName.CHAT_TRAY_VOICE_CHAT -> PdfAssetSpec(R.drawable.ic_pdf_chat_tray_voice_chat, alwaysTintable = true)

    YukiIconName.VOICE_PROMO_GIFT_49 -> PdfAssetSpec(R.drawable.ic_pdf_voice_promo_gift_49)
    YukiIconName.VOICE_PROMO_GIFT_299 -> PdfAssetSpec(R.drawable.ic_pdf_voice_promo_gift_299)

    YukiIconName.SETTINGS_VIP_CENTER -> PdfAssetSpec(R.drawable.ic_pdf_settings_vip_center)
    YukiIconName.SETTINGS_SHOP -> PdfAssetSpec(R.drawable.ic_pdf_settings_shop)
    YukiIconName.SETTINGS_PLAY_SHOW -> PdfAssetSpec(R.drawable.ic_pdf_settings_play_show)
    YukiIconName.SETTINGS_MY_HOME -> PdfAssetSpec(R.drawable.ic_pdf_settings_my_home)
    YukiIconName.SETTINGS_MOMENTS -> PdfAssetSpec(R.drawable.ic_pdf_settings_moments)
    YukiIconName.SETTINGS_STATS -> PdfAssetSpec(R.drawable.ic_pdf_settings_stats)
    YukiIconName.SETTINGS_VISITORS -> PdfAssetSpec(R.drawable.ic_pdf_settings_visitors)
    YukiIconName.SETTINGS_INVITE_FRIENDS -> PdfAssetSpec(R.drawable.ic_pdf_settings_invite_friends)
    YukiIconName.SETTINGS_BADGE -> PdfAssetSpec(R.drawable.ic_pdf_settings_badge)
    YukiIconName.SETTINGS_CONTRIBUTIONS -> PdfAssetSpec(R.drawable.ic_pdf_settings_contributions)
    YukiIconName.SETTINGS_LANGUAGE -> PdfAssetSpec(R.drawable.ic_pdf_settings_language)
    YukiIconName.SETTINGS_PARENTAL -> PdfAssetSpec(R.drawable.ic_pdf_settings_parental)
    YukiIconName.SETTINGS_HELP_CENTER -> PdfAssetSpec(R.drawable.ic_pdf_settings_help_center)
    YukiIconName.SETTINGS_SECURITY_CENTER -> PdfAssetSpec(R.drawable.ic_pdf_settings_security_center)
    YukiIconName.SETTINGS_GEAR -> PdfAssetSpec(R.drawable.ic_pdf_settings_gear, alwaysTintable = true)

    YukiIconName.BACK_CHEVRON -> PdfAssetSpec(R.drawable.ic_pdf_common_back_chevron, alwaysTintable = true)
    YukiIconName.CHEVRON_RIGHT -> PdfAssetSpec(R.drawable.ic_pdf_common_chevron_right, alwaysTintable = true)
    YukiIconName.KEBAB_VERT -> PdfAssetSpec(R.drawable.ic_pdf_common_kebab_vert, alwaysTintable = true)
    YukiIconName.MORE_HORIZ -> PdfAssetSpec(R.drawable.ic_pdf_common_more_horiz, alwaysTintable = true)
    YukiIconName.SEARCH -> PdfAssetSpec(R.drawable.ic_pdf_common_search, alwaysTintable = true)

    else -> null
}

@Composable
fun AppIcon(
    name: YukiIconName,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color? = null,
    variant: IconVariant = IconVariant.OUTLINE
) {
    val pdfSpec = pdfSpecOrNull(name, variant)
    if (pdfSpec != null) {
        val isActive = variant == IconVariant.ACTIVE || variant == IconVariant.FILLED
        val applyTint = when {
            tint == null -> null
            pdfSpec.alwaysTintable -> ColorFilter.tint(tint)
            pdfSpec.tintableWhenInactive && !isActive -> ColorFilter.tint(tint)
            else -> null
        }
        Box(
            modifier = modifier.size(size),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = pdfSpec.primaryRes),
                contentDescription = contentDescription,
                colorFilter = applyTint,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
    } else {
        // ICON-FALLBACK: Vector Canvas icons cleanly matched to §3.4 outline/filled stroke geometry
        FallbackCanvasIcon(
            name = name,
            tint = tint ?: SpecNavy,
            size = size,
            modifier = modifier
        )
    }
}

@Composable
private fun FallbackCanvasIcon(
    name: YukiIconName,
    tint: Color,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = (w * 0.085f).coerceIn(2.2f, 5.5f)
        val strokeStyle = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (name) {
            YukiIconName.FEED_HEART_OUTLINE -> {
                drawHeartPath(w, h, color = tint, filled = false, stroke = strokeStyle)
            }
            YukiIconName.FEED_BOOKMARK_FILLED -> {
                val p = Path().apply {
                    moveTo(w * 0.24f, h * 0.14f)
                    lineTo(w * 0.76f, h * 0.14f)
                    lineTo(w * 0.76f, h * 0.86f)
                    lineTo(w * 0.50f, h * 0.68f)
                    lineTo(w * 0.24f, h * 0.86f)
                    close()
                }
                drawPath(p, color = tint)
            }
            YukiIconName.CHAT_VOICE_PAUSE -> {
                val barW = w * 0.15f
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.28f, h * 0.25f),
                    size = Size(barW, h * 0.50f),
                    cornerRadius = CornerRadius(barW / 2f)
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.57f, h * 0.25f),
                    size = Size(barW, h * 0.50f),
                    cornerRadius = CornerRadius(barW / 2f)
                )
            }
            YukiIconName.CHEVRON_DOWN -> {
                val p = Path().apply {
                    moveTo(w * 0.24f, h * 0.36f)
                    lineTo(w * 0.50f, h * 0.64f)
                    lineTo(w * 0.76f, h * 0.36f)
                }
                drawPath(p, color = tint, style = strokeStyle)
            }
            YukiIconName.CLOSE_X -> {
                drawLine(tint, Offset(w * 0.22f, h * 0.22f), Offset(w * 0.78f, h * 0.78f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.78f, h * 0.22f), Offset(w * 0.22f, h * 0.78f), stroke, StrokeCap.Round)
            }
            YukiIconName.CLEAR_X_CIRCLE -> {
                drawCircle(color = Color(0xFFB4B7C9), radius = w * 0.46f)
                drawLine(Color.White, Offset(w * 0.34f, h * 0.34f), Offset(w * 0.66f, h * 0.66f), stroke * 0.9f, StrokeCap.Round)
                drawLine(Color.White, Offset(w * 0.66f, h * 0.34f), Offset(w * 0.34f, h * 0.66f), stroke * 0.9f, StrokeCap.Round)
            }
            YukiIconName.PLUS, YukiIconName.SEAT_PLUS -> {
                val pad = if (name == YukiIconName.SEAT_PLUS) 0.28f else 0.22f
                drawLine(tint, Offset(w * 0.50f, h * pad), Offset(w * 0.50f, h * (1f - pad)), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * pad, h * 0.50f), Offset(w * (1f - pad), h * 0.50f), stroke, StrokeCap.Round)
            }
            YukiIconName.ARROW_RIGHT -> {
                drawLine(tint, Offset(w * 0.20f, h * 0.50f), Offset(w * 0.78f, h * 0.50f), stroke, StrokeCap.Round)
                val p = Path().apply {
                    moveTo(w * 0.54f, h * 0.26f)
                    lineTo(w * 0.80f, h * 0.50f)
                    lineTo(w * 0.54f, h * 0.74f)
                }
                drawPath(p, color = tint, style = strokeStyle)
            }
            YukiIconName.CHECK -> {
                val p = Path().apply {
                    moveTo(w * 0.22f, h * 0.52f)
                    lineTo(w * 0.42f, h * 0.72f)
                    lineTo(w * 0.78f, h * 0.30f)
                }
                drawPath(p, color = tint, style = strokeStyle)
            }
            YukiIconName.CAMERA_OUTLINE -> {
                val body = Path().apply {
                    addRoundRect(
                        androidx.compose.ui.geometry.RoundRect(
                            w * 0.14f, h * 0.28f, w * 0.86f, h * 0.80f,
                            CornerRadius(w * 0.12f)
                        )
                    )
                }
                drawPath(body, color = tint, style = strokeStyle)
                val top = Path().apply {
                    moveTo(w * 0.32f, h * 0.28f)
                    lineTo(w * 0.38f, h * 0.18f)
                    lineTo(w * 0.62f, h * 0.18f)
                    lineTo(w * 0.68f, h * 0.28f)
                }
                drawPath(top, color = tint, style = strokeStyle)
                drawCircle(tint, radius = w * 0.15f, center = Offset(w * 0.50f, h * 0.54f), style = strokeStyle)
            }
            YukiIconName.GALLERY_OUTLINE -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.15f, h * 0.18f),
                    size = Size(w * 0.70f, h * 0.64f),
                    cornerRadius = CornerRadius(w * 0.12f),
                    style = strokeStyle
                )
                drawCircle(tint, radius = w * 0.07f, center = Offset(w * 0.35f, h * 0.38f))
                val mtn = Path().apply {
                    moveTo(w * 0.20f, h * 0.74f)
                    lineTo(w * 0.44f, h * 0.52f)
                    lineTo(w * 0.58f, h * 0.64f)
                    lineTo(w * 0.70f, h * 0.54f)
                    lineTo(w * 0.82f, h * 0.74f)
                }
                drawPath(mtn, color = tint, style = strokeStyle)
            }
            YukiIconName.USER_OUTLINE -> {
                drawCircle(tint, radius = w * 0.17f, center = Offset(w * 0.50f, h * 0.32f), style = strokeStyle)
                val arc = Path().apply {
                    moveTo(w * 0.22f, h * 0.80f)
                    quadraticTo(w * 0.50f, h * 0.54f, w * 0.78f, h * 0.80f)
                }
                drawPath(arc, color = tint, style = strokeStyle)
            }
            YukiIconName.GENDER_SYMBOL -> {
                drawCircle(tint, radius = w * 0.18f, center = Offset(w * 0.42f, h * 0.52f), style = strokeStyle)
                drawLine(tint, Offset(w * 0.42f, h * 0.70f), Offset(w * 0.42f, h * 0.88f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.31f, h * 0.80f), Offset(w * 0.53f, h * 0.80f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.55f, h * 0.39f), Offset(w * 0.78f, h * 0.18f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.62f, h * 0.18f), Offset(w * 0.78f, h * 0.18f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.78f, h * 0.18f), Offset(w * 0.78f, h * 0.34f), stroke, StrokeCap.Round)
            }
            YukiIconName.GENDER_MALE -> {
                drawCircle(tint, radius = w * 0.22f, center = Offset(w * 0.40f, h * 0.60f), style = strokeStyle)
                drawLine(tint, Offset(w * 0.56f, h * 0.44f), Offset(w * 0.80f, h * 0.20f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.62f, h * 0.20f), Offset(w * 0.80f, h * 0.20f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.80f, h * 0.20f), Offset(w * 0.80f, h * 0.38f), stroke, StrokeCap.Round)
            }
            YukiIconName.GENDER_FEMALE -> {
                drawCircle(tint, radius = w * 0.22f, center = Offset(w * 0.50f, h * 0.38f), style = strokeStyle)
                drawLine(tint, Offset(w * 0.50f, h * 0.60f), Offset(w * 0.50f, h * 0.86f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.34f, h * 0.74f), Offset(w * 0.66f, h * 0.74f), stroke, StrokeCap.Round)
            }
            YukiIconName.CALENDAR_OUTLINE -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.16f, h * 0.24f),
                    size = Size(w * 0.68f, h * 0.60f),
                    cornerRadius = CornerRadius(w * 0.10f),
                    style = strokeStyle
                )
                drawLine(tint, Offset(w * 0.16f, h * 0.42f), Offset(w * 0.84f, h * 0.42f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.34f, h * 0.15f), Offset(w * 0.34f, h * 0.28f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.66f, h * 0.15f), Offset(w * 0.66f, h * 0.28f), stroke, StrokeCap.Round)
            }
            YukiIconName.INFO_CIRCLE -> {
                drawCircle(color = tint, radius = w * 0.44f)
                drawCircle(color = Color.White, radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.31f))
                drawLine(Color.White, Offset(w * 0.50f, h * 0.45f), Offset(w * 0.50f, h * 0.70f), stroke * 1.05f, StrokeCap.Round)
            }
            YukiIconName.FULLSCREEN_COLLAPSE -> {
                val p = Path().apply {
                    moveTo(w * 0.20f, h * 0.36f); lineTo(w * 0.38f, h * 0.36f); lineTo(w * 0.38f, h * 0.18f)
                    moveTo(w * 0.80f, h * 0.36f); lineTo(w * 0.62f, h * 0.36f); lineTo(w * 0.62f, h * 0.18f)
                    moveTo(w * 0.20f, h * 0.64f); lineTo(w * 0.38f, h * 0.64f); lineTo(w * 0.38f, h * 0.82f)
                    moveTo(w * 0.80f, h * 0.64f); lineTo(w * 0.62f, h * 0.64f); lineTo(w * 0.62f, h * 0.82f)
                }
                drawPath(p, color = tint, style = strokeStyle)
            }
            YukiIconName.VIDEO_FILLED -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.12f, h * 0.26f),
                    size = Size(w * 0.54f, h * 0.48f),
                    cornerRadius = CornerRadius(w * 0.12f)
                )
                val tri = Path().apply {
                    moveTo(w * 0.68f, h * 0.42f)
                    lineTo(w * 0.88f, h * 0.28f)
                    lineTo(w * 0.88f, h * 0.72f)
                    lineTo(w * 0.68f, h * 0.58f)
                    close()
                }
                drawPath(tri, color = tint)
            }
            YukiIconName.MIC_FILLED, YukiIconName.MIC_OFF -> {
                val cap = Path().apply {
                    addRoundRect(
                        androidx.compose.ui.geometry.RoundRect(
                            w * 0.36f, h * 0.14f, w * 0.64f, h * 0.56f,
                            CornerRadius(w * 0.14f)
                        )
                    )
                }
                drawPath(cap, color = tint)
                val u = Path().apply {
                    moveTo(w * 0.26f, h * 0.48f)
                    quadraticTo(w * 0.26f, h * 0.72f, w * 0.50f, h * 0.72f)
                    quadraticTo(w * 0.74f, h * 0.72f, w * 0.74f, h * 0.48f)
                }
                drawPath(u, color = tint, style = strokeStyle)
                drawLine(tint, Offset(w * 0.50f, h * 0.72f), Offset(w * 0.50f, h * 0.86f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.36f, h * 0.86f), Offset(w * 0.64f, h * 0.86f), stroke, StrokeCap.Round)
                if (name == YukiIconName.MIC_OFF) {
                    drawLine(tint, Offset(w * 0.18f, h * 0.18f), Offset(w * 0.82f, h * 0.82f), stroke * 1.15f, StrokeCap.Round)
                }
            }
            YukiIconName.CAMERA_FLIP -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.16f, h * 0.28f),
                    size = Size(w * 0.68f, h * 0.52f),
                    cornerRadius = CornerRadius(w * 0.12f),
                    style = strokeStyle
                )
                val arc = Path().apply {
                    moveTo(w * 0.36f, h * 0.48f)
                    quadraticTo(w * 0.50f, h * 0.34f, w * 0.64f, h * 0.48f)
                    moveTo(w * 0.64f, h * 0.58f)
                    quadraticTo(w * 0.50f, h * 0.72f, w * 0.36f, h * 0.58f)
                }
                drawPath(arc, color = tint, style = strokeStyle)
            }
            YukiIconName.HANDSET_DOWN -> {
                val p = Path().apply {
                    moveTo(w * 0.16f, h * 0.52f)
                    quadraticTo(w * 0.50f, h * 0.30f, w * 0.84f, h * 0.52f)
                    lineTo(w * 0.84f, h * 0.66f)
                    lineTo(w * 0.66f, h * 0.66f)
                    lineTo(w * 0.64f, h * 0.52f)
                    quadraticTo(w * 0.50f, h * 0.46f, w * 0.36f, h * 0.52f)
                    lineTo(w * 0.34f, h * 0.66f)
                    lineTo(w * 0.16f, h * 0.66f)
                    close()
                }
                drawPath(p, color = tint)
            }
            YukiIconName.SPEAKER_WAVES, YukiIconName.SPEAKER_OUTLINE, YukiIconName.SPEAKER_OFF -> {
                val style = if (name == YukiIconName.SPEAKER_OUTLINE) strokeStyle else null
                val body = Path().apply {
                    moveTo(w * 0.16f, h * 0.38f)
                    lineTo(w * 0.32f, h * 0.38f)
                    lineTo(w * 0.54f, h * 0.20f)
                    lineTo(w * 0.54f, h * 0.80f)
                    lineTo(w * 0.32f, h * 0.62f)
                    lineTo(w * 0.16f, h * 0.62f)
                    close()
                }
                if (style != null) {
                    drawPath(body, color = tint, style = style)
                } else {
                    drawPath(body, color = tint)
                }
                if (name != YukiIconName.SPEAKER_OFF) {
                    val w1 = Path().apply {
                        moveTo(w * 0.64f, h * 0.36f)
                        quadraticTo(w * 0.74f, h * 0.50f, w * 0.64f, h * 0.64f)
                    }
                    val w2 = Path().apply {
                        moveTo(w * 0.74f, h * 0.26f)
                        quadraticTo(w * 0.90f, h * 0.50f, w * 0.74f, h * 0.74f)
                    }
                    drawPath(w1, color = tint, style = strokeStyle)
                    drawPath(w2, color = tint, style = strokeStyle)
                } else {
                    drawLine(tint, Offset(w * 0.64f, h * 0.38f), Offset(w * 0.84f, h * 0.62f), stroke, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.84f, h * 0.38f), Offset(w * 0.64f, h * 0.62f), stroke, StrokeCap.Round)
                }
            }
            YukiIconName.PERSON_COUNT -> {
                drawCircle(tint, radius = w * 0.18f, center = Offset(w * 0.50f, h * 0.30f))
                val shoulders = Path().apply {
                    moveTo(w * 0.22f, h * 0.82f)
                    quadraticTo(w * 0.50f, h * 0.50f, w * 0.78f, h * 0.82f)
                    close()
                }
                drawPath(shoulders, color = tint)
            }
            YukiIconName.PK_ROBOT -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.18f, h * 0.26f),
                    size = Size(w * 0.64f, h * 0.52f),
                    cornerRadius = CornerRadius(w * 0.16f)
                )
                drawLine(tint, Offset(w * 0.50f, h * 0.12f), Offset(w * 0.50f, h * 0.26f), stroke, StrokeCap.Round)
                drawCircle(Color.White, radius = w * 0.08f, center = Offset(w * 0.38f, h * 0.50f))
                drawCircle(Color.White, radius = w * 0.08f, center = Offset(w * 0.62f, h * 0.50f))
            }
            YukiIconName.COPY_OUTLINE -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.32f, h * 0.30f),
                    size = Size(w * 0.50f, h * 0.54f),
                    cornerRadius = CornerRadius(w * 0.09f),
                    style = strokeStyle
                )
                val back = Path().apply {
                    moveTo(w * 0.22f, h * 0.66f)
                    lineTo(w * 0.22f, h * 0.18f)
                    lineTo(w * 0.66f, h * 0.18f)
                }
                drawPath(back, color = tint, style = strokeStyle)
            }
            YukiIconName.SEAT_LOCK, YukiIconName.LOCK_OUTLINE -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.22f, h * 0.44f),
                    size = Size(w * 0.56f, h * 0.40f),
                    cornerRadius = CornerRadius(w * 0.10f),
                    style = strokeStyle
                )
                val shackle = Path().apply {
                    moveTo(w * 0.32f, h * 0.44f)
                    lineTo(w * 0.32f, h * 0.30f)
                    quadraticTo(w * 0.50f, h * 0.14f, w * 0.68f, h * 0.30f)
                    lineTo(w * 0.68f, h * 0.44f)
                }
                drawPath(shackle, color = tint, style = strokeStyle)
            }
            YukiIconName.SYSTEM_BELL, YukiIconName.BELL_OUTLINE -> {
                val bell = Path().apply {
                    moveTo(w * 0.24f, h * 0.68f)
                    lineTo(w * 0.28f, h * 0.42f)
                    quadraticTo(w * 0.32f, h * 0.20f, w * 0.50f, h * 0.20f)
                    quadraticTo(w * 0.68f, h * 0.20f, w * 0.72f, h * 0.42f)
                    lineTo(w * 0.76f, h * 0.68f)
                    close()
                }
                if (name == YukiIconName.SYSTEM_BELL) {
                    drawPath(bell, color = Color(0xFFF5C518))
                    drawCircle(Color(0xFFF5C518), radius = w * 0.08f, center = Offset(w * 0.50f, h * 0.78f))
                } else {
                    drawPath(bell, color = tint, style = strokeStyle)
                    drawCircle(tint, radius = w * 0.07f, center = Offset(w * 0.50f, h * 0.78f))
                }
            }
            YukiIconName.TREASURE_CHEST -> {
                drawRoundRect(
                    color = Color(0xFF2B6CB0),
                    topLeft = Offset(w * 0.14f, h * 0.30f),
                    size = Size(w * 0.72f, h * 0.52f),
                    cornerRadius = CornerRadius(w * 0.12f)
                )
                drawRoundRect(
                    color = Color(0xFFF5C518),
                    topLeft = Offset(w * 0.14f, h * 0.26f),
                    size = Size(w * 0.72f, h * 0.22f),
                    cornerRadius = CornerRadius(w * 0.10f)
                )
                drawRect(
                    color = Color(0xFFFFE07D),
                    topLeft = Offset(w * 0.43f, h * 0.42f),
                    size = Size(w * 0.14f, h * 0.16f)
                )
            }
            YukiIconName.GRID_FOUR -> {
                val r = CornerRadius(w * 0.08f)
                val sz = Size(w * 0.26f, h * 0.26f)
                drawRoundRect(tint, Offset(w * 0.18f, h * 0.18f), sz, r, style = strokeStyle)
                drawRoundRect(tint, Offset(w * 0.56f, h * 0.18f), sz, r, style = strokeStyle)
                drawRoundRect(tint, Offset(w * 0.18f, h * 0.56f), sz, r, style = strokeStyle)
                drawRoundRect(tint, Offset(w * 0.56f, h * 0.56f), sz, r, style = strokeStyle)
            }
            YukiIconName.MUSIC_DISC -> {
                drawCircle(tint, radius = w * 0.36f, style = strokeStyle)
                drawCircle(tint, radius = w * 0.12f)
            }
            YukiIconName.ADMIN_PERSON_GEAR -> {
                drawCircle(tint, radius = w * 0.15f, center = Offset(w * 0.42f, h * 0.34f))
                val p = Path().apply {
                    moveTo(w * 0.18f, h * 0.78f)
                    quadraticTo(w * 0.42f, h * 0.54f, w * 0.64f, h * 0.78f)
                    close()
                }
                drawPath(p, color = tint)
                drawCircle(tint, radius = w * 0.12f, center = Offset(w * 0.74f, h * 0.68f), style = Stroke(stroke * 0.9f))
            }
            YukiIconName.EXPORT_SHARE -> {
                drawLine(tint, Offset(w * 0.50f, h * 0.62f), Offset(w * 0.50f, h * 0.18f), stroke, StrokeCap.Round)
                val arr = Path().apply {
                    moveTo(w * 0.34f, h * 0.32f)
                    lineTo(w * 0.50f, h * 0.16f)
                    lineTo(w * 0.66f, h * 0.32f)
                }
                drawPath(arr, color = tint, style = strokeStyle)
                val tray = Path().apply {
                    moveTo(w * 0.22f, h * 0.56f)
                    lineTo(w * 0.22f, h * 0.80f)
                    lineTo(w * 0.78f, h * 0.80f)
                    lineTo(w * 0.78f, h * 0.56f)
                }
                drawPath(tray, color = tint, style = strokeStyle)
            }
            YukiIconName.PIN_OUTLINE -> {
                drawLine(tint, Offset(w * 0.50f, h * 0.56f), Offset(w * 0.50f, h * 0.86f), stroke, StrokeCap.Round)
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.28f, h * 0.18f),
                    size = Size(w * 0.44f, h * 0.38f),
                    cornerRadius = CornerRadius(w * 0.08f),
                    style = strokeStyle
                )
            }
            YukiIconName.DELETE_OUTLINE -> {
                drawLine(tint, Offset(w * 0.20f, h * 0.26f), Offset(w * 0.80f, h * 0.26f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.38f, h * 0.18f), Offset(w * 0.62f, h * 0.18f), stroke, StrokeCap.Round)
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.26f, h * 0.26f),
                    size = Size(w * 0.48f, h * 0.58f),
                    cornerRadius = CornerRadius(w * 0.08f),
                    style = strokeStyle
                )
            }
            YukiIconName.REPLY_ARROW -> {
                val p = Path().apply {
                    moveTo(w * 0.40f, h * 0.24f)
                    lineTo(w * 0.18f, h * 0.46f)
                    lineTo(w * 0.40f, h * 0.68f)
                }
                drawPath(p, color = tint, style = strokeStyle)
                val curve = Path().apply {
                    moveTo(w * 0.20f, h * 0.46f)
                    lineTo(w * 0.62f, h * 0.46f)
                    quadraticTo(w * 0.82f, h * 0.46f, w * 0.82f, h * 0.74f)
                }
                drawPath(curve, color = tint, style = strokeStyle)
            }
            YukiIconName.SHIELD_CHECK -> {
                val s = Path().apply {
                    moveTo(w * 0.50f, h * 0.14f)
                    lineTo(w * 0.80f, h * 0.26f)
                    lineTo(w * 0.80f, h * 0.54f)
                    quadraticTo(w * 0.80f, h * 0.76f, w * 0.50f, h * 0.88f)
                    quadraticTo(w * 0.20f, h * 0.76f, w * 0.20f, h * 0.54f)
                    lineTo(w * 0.20f, h * 0.26f)
                    close()
                }
                drawPath(s, color = tint, style = strokeStyle)
                val ck = Path().apply {
                    moveTo(w * 0.36f, h * 0.50f)
                    lineTo(w * 0.47f, h * 0.62f)
                    lineTo(w * 0.66f, h * 0.40f)
                }
                drawPath(ck, color = tint, style = strokeStyle)
            }
            YukiIconName.QR_CODE -> {
                val s = Size(w * 0.26f, h * 0.26f)
                drawRoundRect(tint, Offset(w * 0.16f, h * 0.16f), s, CornerRadius(3f), style = strokeStyle)
                drawRoundRect(tint, Offset(w * 0.58f, h * 0.16f), s, CornerRadius(3f), style = strokeStyle)
                drawRoundRect(tint, Offset(w * 0.16f, h * 0.58f), s, CornerRadius(3f), style = strokeStyle)
                drawRect(tint, Offset(w * 0.58f, h * 0.58f), Size(w * 0.12f, h * 0.12f))
                drawRect(tint, Offset(w * 0.72f, h * 0.72f), Size(w * 0.12f, h * 0.12f))
            }
            YukiIconName.RADIO_UNCHECKED -> {
                drawCircle(color = tint, radius = w * 0.44f, style = Stroke(stroke))
            }
            YukiIconName.RADIO_CHECKED -> {
                drawCircle(color = SpecCyan, radius = w * 0.44f)
                val ck = Path().apply {
                    moveTo(w * 0.28f, h * 0.52f)
                    lineTo(w * 0.44f, h * 0.68f)
                    lineTo(w * 0.72f, h * 0.34f)
                }
                drawPath(ck, color = Color.White, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            YukiIconName.VISIBILITY_OUTLINE, YukiIconName.VISIBILITY_OFF -> {
                val eye = Path().apply {
                    moveTo(w * 0.14f, h * 0.50f)
                    quadraticTo(w * 0.50f, h * 0.22f, w * 0.86f, h * 0.50f)
                    quadraticTo(w * 0.50f, h * 0.78f, w * 0.14f, h * 0.50f)
                    close()
                }
                drawPath(eye, color = tint, style = strokeStyle)
                drawCircle(tint, radius = w * 0.12f, center = Offset(w * 0.50f, h * 0.50f), style = strokeStyle)
                if (name == YukiIconName.VISIBILITY_OFF) {
                    drawLine(tint, Offset(w * 0.20f, h * 0.80f), Offset(w * 0.80f, h * 0.20f), stroke, StrokeCap.Round)
                }
            }
            YukiIconName.PERSON_ADD, YukiIconName.PERSON_REMOVE -> {
                drawCircle(tint, radius = w * 0.15f, center = Offset(w * 0.38f, h * 0.32f), style = strokeStyle)
                val arc = Path().apply {
                    moveTo(w * 0.16f, h * 0.78f)
                    quadraticTo(w * 0.38f, h * 0.54f, w * 0.60f, h * 0.78f)
                }
                drawPath(arc, color = tint, style = strokeStyle)
                drawLine(tint, Offset(w * 0.68f, h * 0.44f), Offset(w * 0.88f, h * 0.44f), stroke, StrokeCap.Round)
                if (name == YukiIconName.PERSON_ADD) {
                    drawLine(tint, Offset(w * 0.78f, h * 0.34f), Offset(w * 0.78f, h * 0.54f), stroke, StrokeCap.Round)
                }
            }
            YukiIconName.GROUPS -> {
                drawCircle(tint, radius = w * 0.13f, center = Offset(w * 0.38f, h * 0.34f), style = strokeStyle)
                drawCircle(tint, radius = w * 0.10f, center = Offset(w * 0.68f, h * 0.38f), style = strokeStyle)
                val p1 = Path().apply {
                    moveTo(w * 0.16f, h * 0.76f)
                    quadraticTo(w * 0.38f, h * 0.54f, w * 0.60f, h * 0.76f)
                }
                val p2 = Path().apply {
                    moveTo(w * 0.58f, h * 0.74f)
                    quadraticTo(w * 0.72f, h * 0.58f, w * 0.86f, h * 0.74f)
                }
                drawPath(p1, color = tint, style = strokeStyle)
                drawPath(p2, color = tint, style = strokeStyle)
            }
            YukiIconName.BLOCK_CIRCLE -> {
                drawCircle(tint, radius = w * 0.36f, style = strokeStyle)
                drawLine(tint, Offset(w * 0.25f, h * 0.25f), Offset(w * 0.75f, h * 0.75f), stroke, StrokeCap.Round)
            }
            YukiIconName.FLAG_OUTLINE -> {
                drawLine(tint, Offset(w * 0.24f, h * 0.18f), Offset(w * 0.24f, h * 0.84f), stroke, StrokeCap.Round)
                val flag = Path().apply {
                    moveTo(w * 0.24f, h * 0.22f)
                    lineTo(w * 0.78f, h * 0.22f)
                    lineTo(w * 0.66f, h * 0.38f)
                    lineTo(w * 0.78f, h * 0.54f)
                    lineTo(w * 0.24f, h * 0.54f)
                }
                drawPath(flag, color = tint, style = strokeStyle)
            }
            YukiIconName.FILE_OUTLINE -> {
                val doc = Path().apply {
                    moveTo(w * 0.26f, h * 0.16f)
                    lineTo(w * 0.58f, h * 0.16f)
                    lineTo(w * 0.74f, h * 0.32f)
                    lineTo(w * 0.74f, h * 0.84f)
                    lineTo(w * 0.26f, h * 0.84f)
                    close()
                }
                drawPath(doc, color = tint, style = strokeStyle)
                drawLine(tint, Offset(w * 0.36f, h * 0.52f), Offset(w * 0.64f, h * 0.52f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.36f, h * 0.66f), Offset(w * 0.58f, h * 0.66f), stroke, StrokeCap.Round)
            }
            YukiIconName.CLOCK_OUTLINE -> {
                drawCircle(tint, radius = w * 0.36f, style = strokeStyle)
                drawLine(tint, Offset(w * 0.50f, h * 0.30f), Offset(w * 0.50f, h * 0.52f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.50f, h * 0.52f), Offset(w * 0.64f, h * 0.62f), stroke, StrokeCap.Round)
            }
            YukiIconName.LOCK_OPEN -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.22f, h * 0.44f),
                    size = Size(w * 0.56f, h * 0.40f),
                    cornerRadius = CornerRadius(w * 0.10f),
                    style = strokeStyle
                )
                val shackle = Path().apply {
                    moveTo(w * 0.32f, h * 0.44f)
                    lineTo(w * 0.32f, h * 0.28f)
                    quadraticTo(w * 0.50f, h * 0.12f, w * 0.68f, h * 0.26f)
                }
                drawPath(shackle, color = tint, style = strokeStyle)
            }
            YukiIconName.POWER_OFF -> {
                drawArc(
                    color = tint,
                    startAngle = -55f,
                    sweepAngle = 290f,
                    useCenter = false,
                    topLeft = Offset(w * 0.20f, h * 0.22f),
                    size = Size(w * 0.60f, h * 0.60f),
                    style = strokeStyle
                )
                drawLine(tint, Offset(w * 0.50f, h * 0.16f), Offset(w * 0.50f, h * 0.46f), stroke, StrokeCap.Round)
            }
            YukiIconName.WAVEFORM -> {
                val xs = listOf(0.20f, 0.35f, 0.50f, 0.65f, 0.80f)
                val hs = listOf(0.24f, 0.48f, 0.66f, 0.44f, 0.26f)
                xs.forEachIndexed { idx, xf ->
                    val half = hs[idx] / 2f
                    drawLine(tint, Offset(w * xf, h * (0.50f - half)), Offset(w * xf, h * (0.50f + half)), stroke, StrokeCap.Round)
                }
            }
            YukiIconName.SLIDERS_TUNE -> {
                drawLine(tint, Offset(w * 0.18f, h * 0.32f), Offset(w * 0.82f, h * 0.32f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.18f, h * 0.68f), Offset(w * 0.82f, h * 0.68f), stroke, StrokeCap.Round)
                drawCircle(tint, radius = w * 0.08f, center = Offset(w * 0.38f, h * 0.32f))
                drawCircle(tint, radius = w * 0.08f, center = Offset(w * 0.64f, h * 0.68f))
            }
            YukiIconName.GLOBE_PUBLIC -> {
                drawCircle(tint, radius = w * 0.36f, style = strokeStyle)
                drawLine(tint, Offset(w * 0.14f, h * 0.50f), Offset(w * 0.86f, h * 0.50f), stroke * 0.85f)
                drawOval(
                    color = tint,
                    topLeft = Offset(w * 0.34f, h * 0.14f),
                    size = Size(w * 0.32f, h * 0.72f),
                    style = Stroke(stroke * 0.85f)
                )
            }
            YukiIconName.VIBRATE_PHONE -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.34f, h * 0.18f),
                    size = Size(w * 0.32f, h * 0.64f),
                    cornerRadius = CornerRadius(w * 0.07f),
                    style = strokeStyle
                )
                drawLine(tint, Offset(w * 0.20f, h * 0.34f), Offset(w * 0.20f, h * 0.66f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.80f, h * 0.34f), Offset(w * 0.80f, h * 0.66f), stroke, StrokeCap.Round)
            }
            YukiIconName.INBOX_EMPTY -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.16f, h * 0.24f),
                    size = Size(w * 0.68f, h * 0.52f),
                    cornerRadius = CornerRadius(w * 0.10f),
                    style = strokeStyle
                )
                val tray = Path().apply {
                    moveTo(w * 0.16f, h * 0.56f)
                    lineTo(w * 0.36f, h * 0.56f)
                    lineTo(w * 0.42f, h * 0.64f)
                    lineTo(w * 0.58f, h * 0.64f)
                    lineTo(w * 0.64f, h * 0.56f)
                    lineTo(w * 0.84f, h * 0.56f)
                }
                drawPath(tray, color = tint, style = strokeStyle)
            }
            YukiIconName.GOLD_COIN_SINGLE -> {
                // Consistent original Gold coin with NO "$" (R11, R12, Feed balance)
                val cx = w * 0.50f
                val cy = h * 0.50f
                val outerR = w * 0.44f
                drawCircle(
                    brush = androidx.compose.ui.graphics.Brush.linearGradient(
                        listOf(Color(0xFFFFEB84), Color(0xFFF6A71B))
                    ),
                    radius = outerR,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = Color(0xFFD9840B),
                    radius = outerR * 0.78f,
                    center = Offset(cx, cy),
                    style = Stroke(width = w * 0.06f)
                )
                // Inner 4-point star emblem
                val star = Path().apply {
                    val sr = outerR * 0.42f
                    val ir = sr * 0.36f
                    moveTo(cx, cy - sr)
                    lineTo(cx + ir, cy - ir)
                    lineTo(cx + sr, cy)
                    lineTo(cx + ir, cy + ir)
                    lineTo(cx, cy + sr)
                    lineTo(cx - ir, cy + ir)
                    lineTo(cx - sr, cy)
                    lineTo(cx - ir, cy - ir)
                    close()
                }
                drawPath(star, color = Color(0xFFFFF8D6))
            }
            YukiIconName.CHAT_BUBBLE_CYAN -> {
                // Cyan speech bubble with two white lines (FloatingChatBubble R-spec)
                val bubble = Path().apply {
                    moveTo(w * 0.16f, h * 0.24f)
                    lineTo(w * 0.84f, h * 0.24f)
                    quadraticTo(w * 0.90f, h * 0.24f, w * 0.90f, h * 0.32f)
                    lineTo(w * 0.90f, h * 0.68f)
                    quadraticTo(w * 0.90f, h * 0.76f, w * 0.82f, h * 0.76f)
                    lineTo(w * 0.42f, h * 0.76f)
                    lineTo(w * 0.24f, h * 0.88f)
                    lineTo(w * 0.28f, h * 0.76f)
                    lineTo(w * 0.18f, h * 0.76f)
                    quadraticTo(w * 0.10f, h * 0.76f, w * 0.10f, h * 0.68f)
                    lineTo(w * 0.10f, h * 0.32f)
                    quadraticTo(w * 0.10f, h * 0.24f, w * 0.16f, h * 0.24f)
                    close()
                }
                drawPath(bubble, color = Color(0xFF01CCF9))
                val lineStroke = (w * 0.085f).coerceAtLeast(2f)
                drawLine(
                    color = Color.White,
                    start = Offset(w * 0.28f, h * 0.44f),
                    end = Offset(w * 0.72f, h * 0.44f),
                    strokeWidth = lineStroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White,
                    start = Offset(w * 0.28f, h * 0.58f),
                    end = Offset(w * 0.56f, h * 0.58f),
                    strokeWidth = lineStroke,
                    cap = StrokeCap.Round
                )
            }
            YukiIconName.OWNER_PERSON_KEY -> {
                drawCircle(tint, radius = w * 0.14f, center = Offset(w * 0.40f, h * 0.32f), style = strokeStyle)
                val arc = Path().apply {
                    moveTo(w * 0.18f, h * 0.78f)
                    quadraticTo(w * 0.40f, h * 0.54f, w * 0.60f, h * 0.78f)
                }
                drawPath(arc, color = tint, style = strokeStyle)
                drawCircle(tint, radius = w * 0.10f, center = Offset(w * 0.74f, h * 0.46f), style = Stroke(stroke * 0.9f))
                drawLine(tint, Offset(w * 0.74f, h * 0.56f), Offset(w * 0.74f, h * 0.78f), stroke * 0.9f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.74f, h * 0.70f), Offset(w * 0.84f, h * 0.70f), stroke * 0.9f, StrokeCap.Round)
            }
            YukiIconName.UPLOAD_IMAGE_ICON -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.16f, h * 0.20f),
                    size = Size(w * 0.68f, h * 0.60f),
                    cornerRadius = CornerRadius(w * 0.10f),
                    style = strokeStyle
                )
                drawCircle(tint, radius = w * 0.06f, center = Offset(w * 0.34f, h * 0.38f))
                val hills = Path().apply {
                    moveTo(w * 0.22f, h * 0.70f)
                    lineTo(w * 0.42f, h * 0.48f)
                    lineTo(w * 0.56f, h * 0.62f)
                    lineTo(w * 0.66f, h * 0.52f)
                    lineTo(w * 0.78f, h * 0.70f)
                }
                drawPath(hills, color = tint, style = strokeStyle)
            }
            YukiIconName.POWER_GLYPH -> {
                drawArc(
                    color = tint,
                    startAngle = -52f,
                    sweepAngle = 284f,
                    useCenter = false,
                    topLeft = Offset(w * 0.22f, h * 0.24f),
                    size = Size(w * 0.56f, h * 0.56f),
                    style = Stroke(width = (w * 0.12f).coerceAtLeast(2.2f), cap = StrokeCap.Round)
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.50f, h * 0.16f),
                    end = Offset(w * 0.50f, h * 0.46f),
                    strokeWidth = (w * 0.12f).coerceAtLeast(2.2f),
                    cap = StrokeCap.Round
                )
            }
            else -> {
                // Should never hit for PDF-backed variants; draw crisp circle outline
                drawCircle(color = tint, radius = w * 0.36f, style = strokeStyle)
            }
        }
    }
}

private fun DrawScope.drawHeartPath(
    w: Float,
    h: Float,
    color: Color,
    filled: Boolean,
    stroke: Stroke
) {
    val p = Path().apply {
        moveTo(w * 0.50f, h * 0.82f)
        cubicTo(w * 0.16f, h * 0.60f, w * 0.12f, h * 0.34f, w * 0.28f, h * 0.22f)
        cubicTo(w * 0.40f, h * 0.14f, w * 0.48f, h * 0.24f, w * 0.50f, h * 0.30f)
        cubicTo(w * 0.52f, h * 0.24f, w * 0.60f, h * 0.14f, w * 0.72f, h * 0.22f)
        cubicTo(w * 0.88f, h * 0.34f, w * 0.84f, h * 0.60f, w * 0.50f, h * 0.82f)
        close()
    }
    if (filled) {
        drawPath(p, color = color)
    } else {
        drawPath(p, color = color, style = stroke)
    }
}

/**
 * Helper to resolve `res://drawable/<id>` URIs created in YukiShowcaseSeeds
 * so bundled drawables load cleanly across Compose UI and Robolectric tests.
 */
fun parseBundledDrawableRes(uri: String?): Int? {
    if (uri.isNullOrBlank()) return null
    val prefix = "res://drawable/"
    return if (uri.startsWith(prefix)) {
        uri.removePrefix(prefix).toIntOrNull()
    } else null
}

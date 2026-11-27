package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.RoomMode
import com.example.model.VoiceRoom
import com.example.model.VoiceRoomMessage
import com.example.model.VoiceRoomSeat
import com.example.ui.theme.*
import kotlinx.coroutines.delay

// ============================================================================
// §6 Reusable Component Catalogue — Voice Rooms, Settings, Sheets & Popups
// ============================================================================

/** §5.6 & §6: HeaderTabs with sliding #7DD8F5 blob underline behind active baseline */
@Composable
fun <T> HeaderTabs(
    tabs: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val tabBounds = remember { mutableStateMapOf<T, Pair<Float, Float>>() }
    val selectedBounds = tabBounds[selected]
    val targetOffsetDp = selectedBounds?.let { with(density) { (it.first + (it.second - 20.dp.toPx()) / 2f).toDp() } } ?: 0.dp
    val animatedOffset by animateDpAsState(
        targetValue = targetOffsetDp,
        animationSpec = tween(durationMillis = 250),
        label = "blob_slide"
    )

    Box(modifier = modifier.fillMaxWidth()) {
        if (selectedBounds != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = animatedOffset, y = (-2).dp)
                    .size(width = 20.dp, height = 8.dp)
                    .clip(CircleShape)
                    .background(SpecCyanBlob)
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            tabs.forEach { (key, label) ->
                val isSelected = key == selected
                Text(
                    text = label,
                    fontFamily = NunitoFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) SpecNavy else SpecLavGrey,
                    modifier = Modifier
                        .onGloballyPositioned { coords ->
                            tabBounds[key] = coords.positionInParent().x to coords.size.width.toFloat()
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelect(key) }
                        .padding(vertical = 4.dp)
                        .testTag("header_subtab_$label")
                )
            }
        }
    }
}

/** §5.6 & §6: CategoryChips (scrollable chips with active cyan blob underline) */
@Composable
fun <T> CategoryChips(
    items: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { (key, label) ->
            val isSelected = key == selected
            Box(
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onSelect(key) }
                    .padding(vertical = 4.dp)
                    .testTag("category_chip_$label"),
                contentAlignment = Alignment.BottomCenter
            ) {
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(width = 20.dp, height = 8.dp)
                            .clip(CircleShape)
                            .background(SpecCyanBlob)
                    )
                }
                Text(
                    text = label,
                    fontFamily = NunitoFontFamily,
                    fontSize = 16.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isSelected) SpecNavy else SpecLavGrey,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
    }
}

/** §3.1 & §6: RoomTag chip (height 18dp, radius 6dp, exact spec foreground/background pairs) */
@Composable
fun RoomTag(
    tag: String,
    modifier: Modifier = Modifier
) {
    val clean = tag.ifBlank { "Chats" }
    val (fg, bg) = when {
        clean.equals("Music", ignoreCase = true) -> TagMusicFg to TagMusicBg
        clean.equals("Friends", ignoreCase = true) -> TagFriendsFg to TagFriendsBg
        clean.equals("Official", ignoreCase = true) ||
            clean.equals("Beast Wars", ignoreCase = true) -> TagOfficialFg to TagOfficialBg
        else -> TagChatsFg to TagChatsBg
    }

    Box(
        modifier = modifier
            .height(18.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = clean,
            fontFamily = PoppinsFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = fg,
            maxLines = 1
        )
    }
}

/** §5.6 & §6: MedalRow (up to 3 20dp hex medals spaced 4dp) */
@Composable
fun MedalRow(
    medals: List<Int>,
    size: Dp = 20.dp,
    modifier: Modifier = Modifier
) {
    if (medals.isEmpty()) return
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        medals.take(3).forEach { variant ->
            HexMedalBadge(variant = variant, size = size)
        }
    }
}

/** §5.6 & §6: RoomRow (80dp pitch, 61dp cover w/ optional cyan Admin strip, Unicode title, meta, medals) */
@Composable
fun RoomRow(
    room: VoiceRoom,
    isAdminUser: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 80.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp)
            .testTag("voice_room_card_${room.publicRoomId.ifBlank { room.id }}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(61.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(SpecFieldFill)
        ) {
            if (room.title.trim() != "." || room.coverUrl.isNotBlank()) {
                YukiCoverImage(
                    imageUrl = room.coverUrl,
                    contentDescription = room.title,
                    size = 61.dp,
                    cornerRadius = 15.dp
                )
            }
            if (isAdminUser) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(18.dp)
                        .background(SpecCyan.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Admin",
                        fontFamily = PoppinsFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = room.title.ifBlank { "Untitled Room" },
                fontFamily = PoppinsFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = SpecNavy,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RoomTag(tag = room.roomTag.ifBlank { room.categoryEnum().displayLabel })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIcon(
                        name = YukiIconName.PERSON_COUNT,
                        contentDescription = null,
                        tint = Color(0xFFC8CBDD),
                        size = 12.dp
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = if (room.isOffline || room.onlineCount <= 0) "Offline" else room.onlineCount.toString(),
                        fontFamily = PoppinsFontFamily,
                        fontSize = 11.sp,
                        color = SpecSlate
                    )
                }
                if (room.hasPk) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AppIcon(
                            name = YukiIconName.PK_ROBOT,
                            contentDescription = "PK active",
                            tint = SpecSlate,
                            size = 12.dp
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "PK",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 11.sp,
                            color = SpecSlate
                        )
                    }
                }
            }
        }

        if (room.medals.isNotEmpty()) {
            Spacer(modifier = Modifier.width(8.dp))
            MedalRow(medals = room.medals)
        }
    }
}

/** §5.6 & §6: PromoWidget (ticks per second & pager dots auto-advance every 4s) */
@Composable
fun PromoWidget(
    is49RupeeVariant: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var secondsLeft by remember(is49RupeeVariant) { mutableIntStateOf(if (is49RupeeVariant) 0 else 3 * 3600 + 5 * 60 + 56) }
    var activeDot by remember { mutableIntStateOf(0) }

    LaunchedEffect(is49RupeeVariant) {
        var tick = 0
        while (true) {
            delay(1000L)
            tick++
            if (!is49RupeeVariant && secondsLeft > 0) {
                secondsLeft--
            }
            if (tick % 4 == 0) {
                activeDot = (activeDot + 1) % 7
            }
        }
    }

    val timerText = if (is49RupeeVariant) {
        "8 d 3 h"
    } else {
        val h = secondsLeft / 3600
        val m = (secondsLeft % 3600) / 60
        val s = secondsLeft % 60
        "%02d:%02d:%02d".format(h, m, s)
    }

    Column(
        modifier = modifier
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppIcon(
            name = if (is49RupeeVariant) YukiIconName.VOICE_PROMO_GIFT_49 else YukiIconName.VOICE_PROMO_GIFT_299,
            contentDescription = if (is49RupeeVariant) "Promo ₹49" else "Gift Pack",
            size = 44.dp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color(0xB33C3C3C))
                .padding(horizontal = 7.dp, vertical = 2.dp)
        ) {
            Text(
                text = timerText,
                fontFamily = PoppinsFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            repeat(7) { idx ->
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(if (idx == activeDot) SpecNavy else Color(0xFFD0D3E0))
                )
            }
        }
    }
}

/** §5.7 & §6: ModeCard (112x54dp, r=8dp, 1dp #EAEAF0 / cyan border, 3D icon, optional NEW ribbon) */
@Composable
fun ModeCard(
    mode: RoomMode,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) SpecCyanSoft else Color.White,
        border = BorderStroke(1.dp, if (selected) SpecCyan else Color(0xFFEAEAF0)),
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag("mode_card_${mode.wireValue.lowercase()}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Text(
                text = mode.wireValue,
                fontFamily = PoppinsFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = if (selected) SpecCyan else SpecNavy,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 10.dp, top = 8.dp)
            )
            RoomModeIllustration(
                mode = mode,
                size = 30.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 6.dp, bottom = 4.dp)
            )
            if (mode.isNew) {
                NewRibbonTag(modifier = Modifier.align(Alignment.TopEnd))
            }
        }
    }
}

/** §5.7 & §6: TagPill (29dp height, full radius, 1dp border) */
@Composable
fun TagPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = if (selected) SpecCyanSoft else Color.White,
        border = BorderStroke(1.dp, if (selected) SpecCyan else Color(0xFFE8E9F0)),
        modifier = modifier
            .height(29.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontFamily = PoppinsFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = if (selected) SpecCyan else SpecNavy,
                maxLines = 1
            )
        }
    }
}

/** §5.10 & §6: SettingsGroup & SettingsRow (55dp row height, 15dp navy title, 13dp lavGrey value, 14dp chevron) */
@Composable
fun SettingsGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White),
        content = content
    )
}

@Composable
fun SettingsRow(
    title: String,
    modifier: Modifier = Modifier,
    valueText: String? = null,
    leadingIcon: YukiIconName? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    showChevron: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 55.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingContent != null) {
            leadingContent()
            Spacer(modifier = Modifier.width(12.dp))
        } else if (leadingIcon != null) {
            AppIcon(
                name = leadingIcon,
                contentDescription = null,
                size = 24.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
        }

        Text(
            text = title,
            fontFamily = PoppinsFontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.Normal,
            color = SpecNavy,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (trailingContent != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailingContent()
        } else {
            if (!valueText.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = valueText,
                    fontFamily = PoppinsFontFamily,
                    fontSize = 13.sp,
                    color = SpecLavGrey,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 170.dp)
                )
            }
            if (showChevron) {
                Spacer(modifier = Modifier.width(6.dp))
                AppIcon(
                    name = YukiIconName.CHEVRON_RIGHT,
                    contentDescription = null,
                    tint = Color(0xFFA8ABC0),
                    size = 14.dp
                )
            }
        }
    }
}

/** §6: SpecBottomSheet (16dp top corners, 22x3dp #D5D7DE grabber) */
@Composable
fun SpecBottomSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Scrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                color = Color.White,
                modifier = modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .clickable(enabled = false) {}
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .size(width = 22.dp, height = 3.dp)
                            .clip(CircleShape)
                            .background(SpecGrabberGrey)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    content()
                }
            }
        }
    }
}

/** §6: Centered SpecModal (scale 0.95->1 + fade 180ms) */
@Composable
fun SpecModal(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.95f,
        animationSpec = tween(180),
        label = "modal_scale"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Scrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                modifier = modifier
                    .width(300.dp)
                    .scale(scale)
                    .clickable(enabled = false) {}
            ) {
                Column(content = content)
            }
        }
    }
}

/** §5.8 & §6: SeatCircle (51dp circle, 1dp #C9A24B gold outline, #8C8F99 '+' or avatar) */
@Composable
fun SeatCircle(
    seat: VoiceRoomSeat,
    isSpeaking: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("voice_seat_${seat.seatIndex}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(51.dp)
                .clip(CircleShape)
                .background(if (seat.isOccupied) SpecRoomNoticeBg else Color.Transparent)
                .border(
                    width = if (isSpeaking) 2.dp else 1.dp,
                    color = if (isSpeaking) SpecOnline else SpecGoldSeat,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (seat.isOccupied) {
                YukiAvatar(
                    imageUrl = seat.occupantAvatar,
                    name = seat.occupantName,
                    size = 49.dp
                )
            } else if (seat.locked) {
                AppIcon(
                    name = YukiIconName.SEAT_LOCK,
                    contentDescription = "Seat locked",
                    tint = Color(0xFF8C8F99),
                    size = 18.dp
                )
            } else {
                AppIcon(
                    name = YukiIconName.SEAT_PLUS,
                    contentDescription = "Take seat",
                    tint = Color(0xFF8C8F99),
                    size = 18.dp
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (seat.isOccupied) seat.occupantName else "${seat.seatIndex + 1}",
            fontFamily = PoppinsFontFamily,
            fontSize = 11.sp,
            color = if (seat.isOccupied) Color.White else Color(0xFF8C8F99),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 64.dp)
        )
    }
}

/** §5.8 & §6: HostSeat (73dp avatar with gold laurel-wing frame + italic-styled host name) */
@Composable
fun HostSeat(
    name: String,
    avatarUrl: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LaurelWingAvatarFrame(
            avatarUrl = avatarUrl,
            name = name,
            avatarSize = 73.dp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = name,
            fontFamily = PoppinsFontFamily,
            fontSize = 12.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** §5.8 & §6: SystemNotice (#31323A, r=8, padding 10dp, yellow bell + "system:" #F5C518 + body) */
@Composable
fun SystemNotice(
    text: String,
    regulationsHighlight: String = "Regulations Of The Voice Room",
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = SpecRoomNoticeBg,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            AppIcon(
                name = YukiIconName.SYSTEM_BELL,
                contentDescription = null,
                size = 15.dp,
                modifier = Modifier.padding(top = 2.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "system: $text",
                    fontFamily = PoppinsFontFamily,
                    fontSize = 13.sp,
                    color = Color.White,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = regulationsHighlight,
                    fontFamily = PoppinsFontFamily,
                    fontSize = 12.sp,
                    color = Color(0xFF8C8F99)
                )
            }
        }
    }
}

/** §5.8 & §6: RoomChatMessage (26dp avatar, admin-person badge, name, V1/star/FAMILY/medals + #33343B bubble) */
@Composable
fun RoomChatMessage(
    message: VoiceRoomMessage,
    isAdminSender: Boolean = false,
    onSenderClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.Top
    ) {
        YukiAvatar(
            imageUrl = message.senderAvatar,
            name = message.senderName,
            size = 26.dp,
            modifier = Modifier.clickable(onClick = onSenderClick)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (isAdminSender) {
                    AppIcon(
                        name = YukiIconName.ADMIN_PERSON_GEAR,
                        contentDescription = "Admin",
                        tint = Color(0xFFF59E0B),
                        size = 13.dp
                    )
                }
                Text(
                    text = message.senderName,
                    fontFamily = PoppinsFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                VipShieldBadge("V1")
                StarLevelBadge(3)
                FamilyRibbonBadge("FAMILY")
                HexMedalBadge(0, size = 14.dp)
            }
            Spacer(modifier = Modifier.height(3.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = SpecRoomBubbleBg
            ) {
                Text(
                    text = message.body,
                    fontFamily = PoppinsFontFamily,
                    fontSize = 14.sp,
                    color = Color(0xFFD0D2DA),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

/** §6: LevelBadge wrapper */
@Composable
fun LevelBadge(
    level: Int,
    starLevel: Int? = null,
    vipTier: String? = null,
    familyName: String? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        HexLevelBadge(level = level)
        if (starLevel != null) StarLevelBadge(star = starLevel)
        if (!vipTier.isNullOrBlank()) VipShieldBadge(tier = vipTier)
        if (!familyName.isNullOrBlank()) FamilyRibbonBadge(familyName = familyName)
    }
}

/** §5.8 & §6: FloatingWidget wrapper (close 'x' pill optional + red dot optional) */
@Composable
fun FloatingWidget(
    onClick: () -> Unit,
    onDismiss: (() -> Unit)? = null,
    showRedDot: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier) {
        Box(
            modifier = Modifier.clickable(onClick = onClick),
            content = content
        )
        if (onDismiss != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(Color(0x9930323A))
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                AppIcon(
                    name = YukiIconName.CLOSE_X,
                    contentDescription = "Dismiss",
                    tint = Color.White,
                    size = 8.dp
                )
            }
        }
        if (showRedDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(SpecRed)
            )
        }
    }
}

/** §5.8 & §6: UserPopup (300dp S15 modal over scrim: lavender-blue 3D banner, badges, Copy ID, 2 action buttons, Mute/Lift Up/Change User) */
@Composable
fun UserPopup(
    name: String,
    userId: String,
    avatarUrl: String,
    isFemale: Boolean = false,
    level: Int = 2,
    familyName: String = "FAMILY",
    onDismiss: () -> Unit,
    onCopyId: () -> Unit,
    onMessageClick: () -> Unit,
    onGiftClick: () -> Unit,
    onMuteClick: () -> Unit,
    onLiftUpClick: () -> Unit,
    onChangeUserClick: () -> Unit,
    onMoreClick: () -> Unit = {}
) {
    SpecModal(onDismiss = onDismiss) {
        Box(modifier = Modifier.fillMaxWidth()) {
            PopupCartoonHeaderArt(avatarUrl = avatarUrl, name = name)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color(0x5526272D))
                    .clickable(onClick = onMoreClick),
                contentAlignment = Alignment.Center
            ) {
                AppIcon(
                    name = YukiIconName.MORE_HORIZ,
                    contentDescription = "More user actions",
                    tint = Color.White,
                    size = 16.dp
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-24).dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .padding(2.dp)
                ) {
                    YukiAvatar(imageUrl = avatarUrl, name = name, size = 60.dp)
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFFF6E5))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    HexMedalBadge(variant = 3, size = 18.dp)
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.offset(y = (-12).dp)
            ) {
                Text(
                    text = name,
                    fontFamily = NunitoFontFamily,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                AppIcon(
                    name = if (isFemale) YukiIconName.GENDER_FEMALE else YukiIconName.GENDER_MALE,
                    contentDescription = if (isFemale) "Female" else "Male",
                    tint = if (isFemale) Color(0xFFF472B6) else Color(0xFF3B82F6),
                    size = 15.dp
                )
                HexLevelBadge(level = level, size = 18.dp)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StarLevelBadge(star = 3)
                FamilyRibbonBadge(familyName = familyName)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable(onClick = onCopyId)
            ) {
                Text(
                    text = "ID:$userId",
                    fontFamily = PoppinsFontFamily,
                    fontSize = 11.sp,
                    color = SpecLavGrey
                )
                Spacer(modifier = Modifier.width(4.dp))
                AppIcon(
                    name = YukiIconName.COPY_OUTLINE,
                    contentDescription = "Copy ID",
                    tint = SpecLavGrey,
                    size = 13.dp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(26.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(55.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2F9BFF))
                        .clickable(onClick = onMessageClick),
                    contentAlignment = Alignment.Center
                ) {
                    AppIcon(
                        name = YukiIconName.FEED_COMMENT,
                        contentDescription = "Message user",
                        tint = Color.White,
                        size = 24.dp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(55.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF5C84))
                        .clickable(onClick = onGiftClick),
                    contentAlignment = Alignment.Center
                ) {
                    AppIcon(
                        name = YukiIconName.CHAT_GIFT,
                        contentDescription = "Send gift",
                        size = 26.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Bottom 51dp strip (#F6F7FB) with Mute | Lift Up | Change User
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(51.dp)
                .background(Color(0xFFF6F7FB)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(onClick = onMuteClick),
                contentAlignment = Alignment.Center
            ) {
                Text("Mute", fontFamily = PoppinsFontFamily, fontSize = 13.sp, color = SpecSlate)
            }
            Box(modifier = Modifier.width(1.dp).height(24.dp).background(SpecCardBorder))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(onClick = onLiftUpClick),
                contentAlignment = Alignment.Center
            ) {
                Text("Lift Up", fontFamily = PoppinsFontFamily, fontSize = 13.sp, color = SpecSlate)
            }
            Box(modifier = Modifier.width(1.dp).height(24.dp).background(SpecCardBorder))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(onClick = onChangeUserClick),
                contentAlignment = Alignment.Center
            ) {
                Text("Change User", fontFamily = PoppinsFontFamily, fontSize = 13.sp, color = SpecSlate)
            }
        }
    }
}

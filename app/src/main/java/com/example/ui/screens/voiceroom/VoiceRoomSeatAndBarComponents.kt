package com.example.ui.screens.voiceroom

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun HostAreaCard(
    room: VoiceRoom,
    speakingLevel: Float,
    onHostClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isSpeaking = speakingLevel > 0.02f

    val infinite = rememberInfiniteTransition(label = "host_pulse")
    val pulseScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800),
            repeatMode = RepeatMode.Restart
        ),
        label = "host_scale"
    )
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.6f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800),
            repeatMode = RepeatMode.Restart
        ),
        label = "host_alpha"
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onHostClick)
            .padding(horizontal = 16.dp, vertical = 2.dp)
            .testTag("voice_room_host_card"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (isSpeaking) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .scale(pulseScale)
                        .alpha(pulseAlpha)
                        .border(2.dp, SpecGoldSeat, CircleShape)
                )
            }
            LaurelWingAvatarFrame(
                avatarUrl = room.ownerAvatar,
                name = room.ownerName,
                avatarSize = 73.dp
            )
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .align(Alignment.BottomEnd)
                    .offset(x = (-10).dp, y = (-10).dp)
                    .background(SpecCyan, CircleShape)
                    .border(1.5.dp, SpecRoomBg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                AppIcon(
                    name = YukiIconName.MIC_FILLED,
                    contentDescription = "Host microphone",
                    tint = Color.White,
                    size = 11.dp
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = Color(0x33FF9500),
                shape = CircleShape
            ) {
                Text(
                    text = "Owner",
                    fontFamily = PoppinsFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SpecGoldSeat,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                )
            }
            Text(
                text = room.ownerName,
                fontFamily = PoppinsFontFamily,
                fontSize = 13.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Medium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun VoiceRoomSeatGrid(
    seats: List<VoiceRoomSeat>,
    speakingLevels: Map<String, Float>,
    currentUserId: String,
    onSeatClick: (VoiceRoomSeat) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeOccupiedCount = seats.count { it.isOccupied }
    val showPairedSpeakerStage = activeOccupiedCount >= 2 && seats.drop(2).none { it.isOccupied }

    if (showPairedSpeakerStage) {
        // S15 active 2-speaker layout with No Songs music indicator & glowing rings
        val leftSeat = seats.getOrNull(0) ?: VoiceRoomSeat(id = "0", seatIndex = 0)
        val rightSeat = seats.getOrNull(1) ?: VoiceRoomSeat(id = "1", seatIndex = 1)
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(leftSeat, rightSeat).forEach { seat ->
                val level = if (seat.isOccupied && seat.micEnabled && !seat.mutedByAdmin) {
                    speakingLevels[seat.occupantId] ?: 0.2f
                } else 0f
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    SeatGridItem(
                        seat = seat,
                        seatSize = 66.dp,
                        isSelf = seat.occupantId == currentUserId,
                        speakingLevel = level,
                        onClick = { onSeatClick(seat) }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = Color(0x40000000),
                        shape = CircleShape
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AppIcon(
                                name = YukiIconName.MUSIC_DISC,
                                contentDescription = null,
                                tint = SpecCyan,
                                size = 11.dp
                            )
                            Text(
                                text = "No Songs",
                                fontFamily = PoppinsFontFamily,
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }
        return
    }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val gap = 12.dp
        val computedSize = ((maxWidth - 32.dp - (gap * 3)) / 4).coerceAtMost(52.dp).coerceAtLeast(44.dp)

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            for (row in 0..1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (col in 0..3) {
                        val index = row * 4 + col
                        val seat = seats.getOrNull(index) ?: VoiceRoomSeat(id = index.toString(), seatIndex = index)
                        val level = if (seat.isOccupied && seat.micEnabled && !seat.mutedByAdmin) {
                            speakingLevels[seat.occupantId] ?: 0f
                        } else 0f
                        SeatGridItem(
                            seat = seat,
                            seatSize = computedSize,
                            isSelf = seat.occupantId == currentUserId,
                            speakingLevel = level,
                            onClick = { onSeatClick(seat) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SeatGridItem(
    seat: VoiceRoomSeat,
    seatSize: Dp,
    isSelf: Boolean,
    speakingLevel: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isSpeaking = speakingLevel > 0.02f

    val pulseTransition = rememberInfiniteTransition(label = "seat_${seat.seatIndex}")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800),
            repeatMode = RepeatMode.Restart
        ),
        label = "seat_scale"
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800),
            repeatMode = RepeatMode.Restart
        ),
        label = "seat_alpha"
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp, horizontal = 2.dp)
            .testTag("voice_room_seat_${seat.seatIndex}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(seatSize),
            contentAlignment = Alignment.Center
        ) {
            if (!seat.isOccupied) {
                if (seat.locked) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(SpecRoomSurface, CircleShape)
                            .border(1.dp, Color(0xFF4A4C58), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        AppIcon(
                            name = YukiIconName.SEAT_LOCK,
                            contentDescription = "Locked seat ${seat.seatIndex + 1}",
                            tint = Color(0xFF8C8F99),
                            size = 18.dp
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x18FFFFFF), CircleShape)
                            .border(1.dp, SpecGoldSeat, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        AppIcon(
                            name = YukiIconName.SEAT_PLUS,
                            contentDescription = "Take seat ${seat.seatIndex + 1}",
                            tint = Color(0xFF8C8F99),
                            size = 18.dp
                        )
                    }
                }
            } else {
                if (isSpeaking) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .scale(pulseScale)
                            .alpha(pulseAlpha)
                            .border(2.dp, SpecOnline, CircleShape)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            when {
                                isSpeaking -> Modifier.border(2.dp, SpecOnline, CircleShape).padding(2.dp)
                                isSelf -> Modifier.border(1.5.dp, SpecGoldSeat, CircleShape).padding(2.dp)
                                else -> Modifier.border(1.dp, SpecGoldSeat, CircleShape).padding(1.dp)
                            }
                        )
                        .clip(CircleShape)
                        .background(SpecRoomSurface),
                    contentAlignment = Alignment.Center
                ) {
                    YukiAvatar(
                        imageUrl = seat.occupantAvatar,
                        name = seat.occupantName,
                        size = seatSize - 4.dp
                    )
                }

                val micActive = seat.micEnabled && !seat.mutedByAdmin
                if (!micActive) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .align(Alignment.BottomEnd)
                            .background(SpecRoomBg, CircleShape)
                            .border(1.dp, Color(0xFF4A4C58), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        AppIcon(
                            name = YukiIconName.MIC_OFF,
                            contentDescription = "Mic muted",
                            tint = Color.White,
                            size = 10.dp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = when {
                seat.isOccupied -> seat.occupantName
                seat.locked -> "Locked"
                else -> "${seat.seatIndex + 1}"
            },
            fontFamily = PoppinsFontFamily,
            fontSize = 11.sp,
            color = if (seat.isOccupied) Color.White else Color(0xFF8C8F99),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 68.dp)
        )
    }
}

@Composable
fun VoiceRoomMessageRow(
    message: VoiceRoomMessage,
    roomOwnerId: String = "",
    adminUids: List<String> = emptyList(),
    onGuidelineClick: (() -> Unit)? = null,
    onSenderClick: () -> Unit = {}
) {
    when (message.typeEnum()) {
        RoomMessageType.SYSTEM -> {
            val isWelcome = message.id == "msg_welcome"
            SystemNotice(
                text = message.body,
                regulationsHighlight = if (isWelcome) "Regulations Of The Voice Room" else "",
                modifier = Modifier.then(
                    if (isWelcome && onGuidelineClick != null) Modifier.clickable(onClick = onGuidelineClick) else Modifier
                )
            )
        }

        RoomMessageType.IMAGE -> {
            Surface(
                color = SpecRoomBubbleBg,
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    YukiAvatar(
                        imageUrl = message.senderAvatar,
                        name = message.senderName,
                        size = 26.dp,
                        modifier = Modifier.clickable(onClick = onSenderClick)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = message.senderName,
                            fontFamily = PoppinsFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        if (!message.mediaUrl.isNullOrBlank()) {
                            val bundledRes = parseBundledDrawableRes(message.mediaUrl)
                            if (bundledRes != null) {
                                AsyncImage(
                                    model = bundledRes,
                                    contentDescription = "Shared photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .widthIn(max = 180.dp)
                                        .height(130.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            } else {
                                AsyncImage(
                                    model = message.mediaUrl,
                                    contentDescription = "Shared photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .widthIn(max = 180.dp)
                                        .height(130.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            }
                        }
                        if (message.body.isNotBlank() && message.body != "Shared a photo") {
                            Text(
                                text = message.body,
                                fontFamily = PoppinsFontFamily,
                                fontSize = 14.sp,
                                color = Color(0xFFD0D2DA)
                            )
                        }
                    }
                }
            }
        }

        RoomMessageType.GIFT -> {
            Surface(
                color = Color(0xFF3E2942),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppIcon(
                        name = YukiIconName.CHAT_GIFT,
                        contentDescription = "Gift",
                        size = 20.dp
                    )
                    Text(
                        text = "${message.senderName} sent ${message.giftName ?: "Gift"} (${message.giftValue ?: 49} coins)",
                        fontFamily = PoppinsFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFFFD86B),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        else -> {
            val isAdminSender = message.senderId == roomOwnerId || message.senderId in adminUids
            RoomChatMessage(
                message = message,
                isAdminSender = isAdminSender,
                onSenderClick = onSenderClick
            )
        }
    }
}

@Composable
fun VoiceRoomBottomControlBar(
    isSeated: Boolean,
    micEnabled: Boolean,
    mutedByAdmin: Boolean,
    speakerMuted: Boolean,
    banTextForMe: Boolean,
    banPhotoForMe: Boolean,
    onToggleMic: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onPickPhoto: () -> Unit,
    onOpenEmojiBar: () -> Unit,
    onSendMessage: (String) -> Unit,
    onOpenGiftSheet: () -> Unit = {},
    onOpenTreasureChest: () -> Unit = {},
    onOpenMoreTools: () -> Unit = {}
) {
    var draftText by remember { mutableStateOf("") }
    val micLive = isSeated && micEnabled && !mutedByAdmin

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // 1. Speaker Toggle (36dp circle, white@10%)
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (speakerMuted) SpecRed.copy(alpha = 0.25f) else Color(0x1EFFFFFF))
                .clickable(onClick = onToggleSpeaker)
                .testTag("voice_room_speaker_button"),
            contentAlignment = Alignment.Center
        ) {
            AppIcon(
                name = if (speakerMuted) YukiIconName.SPEAKER_OFF else YukiIconName.SPEAKER_WAVES,
                contentDescription = if (speakerMuted) "Unmute room audio" else "Mute room audio",
                tint = if (speakerMuted) SpecRed else Color.White,
                size = 18.dp
            )
        }

        // 2. Flexible "Type…" pill input (white@10% fill, height 36dp)
        Row(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 36.dp)
                .clip(CircleShape)
                .background(Color(0x1EFFFFFF))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (banTextForMe) {
                Text(
                    text = "Text chat is off",
                    fontFamily = PoppinsFontFamily,
                    fontSize = 13.sp,
                    color = Color(0xFF8C8F99),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            } else {
                Box(modifier = Modifier.weight(1f)) {
                    if (draftText.isEmpty()) {
                        Text(
                            text = "Type…",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 13.sp,
                            color = Color(0xFF9EA2B3)
                        )
                    }
                    BasicTextField(
                        value = draftText,
                        onValueChange = { if (it.length <= 500) draftText = it },
                        singleLine = true,
                        textStyle = YukiThemeTokens.typography.body14.copy(color = Color.White, fontSize = 13.sp),
                        cursorBrush = SolidColor(SpecCyan),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = {
                            if (draftText.isNotBlank()) {
                                onSendMessage(draftText)
                                draftText = ""
                            }
                        }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_room_chat_input")
                    )
                }

                if (draftText.isNotBlank()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(SpecCyan)
                            .clickable {
                                onSendMessage(draftText)
                                draftText = ""
                            }
                            .testTag("voice_room_send_chat_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        AppIcon(
                            name = YukiIconName.FEED_SEND,
                            contentDescription = "Send message",
                            tint = Color.White,
                            size = 13.dp
                        )
                    }
                }
            }
        }

        // 3. Gift Icon
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color(0x1EFFFFFF))
                .clickable(onClick = onOpenGiftSheet),
            contentAlignment = Alignment.Center
        ) {
            AppIcon(
                name = YukiIconName.CHAT_GIFT,
                contentDescription = "Send room gift",
                size = 19.dp
            )
        }

        // 4. Emoji Icon
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color(0x1EFFFFFF))
                .clickable(onClick = onOpenEmojiBar),
            contentAlignment = Alignment.Center
        ) {
            AppIcon(
                name = YukiIconName.CHAT_EMOJI,
                contentDescription = "Emoji",
                size = 19.dp
            )
        }

        // 5. Treasure Chest Icon
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color(0x1EFFFFFF))
                .clickable(onClick = onOpenTreasureChest),
            contentAlignment = Alignment.Center
        ) {
            AppIcon(
                name = YukiIconName.TREASURE_CHEST,
                contentDescription = "Room rewards chest",
                size = 19.dp
            )
        }

        // 6. 4-grid Menu (Photo / Room tools)
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color(0x1EFFFFFF))
                .clickable(onClick = if (!banPhotoForMe) onPickPhoto else onOpenMoreTools),
            contentAlignment = Alignment.Center
        ) {
            AppIcon(
                name = YukiIconName.GRID_FOUR,
                contentDescription = "Room tools",
                tint = Color.White,
                size = 17.dp
            )
        }

        // 7. Mic button
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (micLive) SpecCyan else Color(0x1EFFFFFF))
                .clickable(onClick = onToggleMic)
                .testTag("voice_room_mic_button"),
            contentAlignment = Alignment.Center
        ) {
            AppIcon(
                name = if (micLive) YukiIconName.MIC_FILLED else YukiIconName.MIC_OFF,
                contentDescription = if (micLive) "Mute microphone" else "Unmute microphone",
                tint = Color.White,
                size = 17.dp
            )
        }
    }
}

/**
 * S-VR5a Emoji Panel: 6-column dark panel with category tabs & system emoji grid
 */
@Composable
fun VoiceRoomEmojiStrip(
    onSelectEmoji: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val categories = remember {
        listOf(
            "All" to YUKI_ROOM_EMOJIS,
            "Faces" to listOf("😊", "😂", "🥰", "😎", "🤩", "🥳", "🤗", "😌", "😉", "🙃", "😭", "😮"),
            "Vibes" to listOf("👏", "🙌", "🔥", "✨", "💙", "🤍", "🎵", "🎶", "🎙️", "🎧", "❄️", "🌸")
        )
    }
    var selectedCat by remember { mutableIntStateOf(0) }

    Surface(
        color = SpecRoomBg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SpecRoomSurface)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    categories.forEachIndexed { idx, (title, _) ->
                        Text(
                            text = title,
                            fontFamily = PoppinsFontFamily,
                            fontSize = 12.sp,
                            fontWeight = if (selectedCat == idx) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selectedCat == idx) SpecCyan else Color(0xFF8C8F99),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { selectedCat = idx }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
                    AppIcon(
                        name = YukiIconName.CLOSE_X,
                        contentDescription = "Close emojis",
                        tint = Color(0xFF8C8F99),
                        size = 16.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val list = categories[selectedCat].second
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                list.chunked(6).forEach { rowEmojis ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowEmojis.forEach { emoji ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x18FFFFFF))
                                    .clickable { onSelectEmoji(emoji) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = emoji, fontSize = 18.sp)
                            }
                        }
                        repeat(6 - rowEmojis.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

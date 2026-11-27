package com.example.ui.screens.voiceroom

import android.animation.ValueAnimator
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlin.math.min

/**
 * Shared 9- or 10-seat Voice Room stage (§4.4–§4.5).
 * - Intimacy Seat OFF: 1 top centre host seat (0.500) + 8 standard 2×4 seats (9 total).
 * - Intimacy Seat ON: 2 top seats (0.356, 0.641) with HeartbeatWaveformConnector + 8 standard seats (10 total).
 * - Exact column fractions on 393dp: C1=0.120, C2=0.360, C3=0.639, C4=0.880 (wider center gap).
 * - Empty seats show ONLY 1.3dp #DDBE8A gold ring, 7% black fill, and grey "+" — NO numbers or role badges.
 */
@Composable
fun VoiceRoomSeatStage(
    room: VoiceRoom,
    seats: List<VoiceRoomSeat>,
    speakingLevels: Map<String, Float>,
    currentUserId: String,
    ownerReconnecting: Boolean,
    ownerLeft: Boolean,
    hasSecondaryChip: Boolean,
    onTopHostClick: () -> Unit,
    onPartnerSeatClick: () -> Unit,
    onSeatClick: (VoiceRoomSeat) -> Unit,
    modifier: Modifier = Modifier
) {
    val intimacyEnabled = room.partnerSeatMode.equals("ENABLED", ignoreCase = true)
    val themeBg = room.backgroundEnum()
    val showPairedWaveforms = themeBg == RoomBackground.MIDNIGHT || themeBg == RoomBackground.SAKURA

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        val stageWidth = maxWidth.coerceAtMost(480.dp)
        val widthScale = min(stageWidth.value / 393f, 1.10f)
        val topSeatSize = (65.dp * widthScale).coerceIn(48.dp, 72.dp)
        val stdSeatSize = (52.dp * widthScale).coerceIn(44.dp, 58.dp)

        // Exact vertical cadence (shorter vertical pitch when secondary header chip is absent)
        val topOffset = if (hasSecondaryChip) 12.dp else 6.dp
        val gridRowGap = if (hasSecondaryChip) 16.dp else 18.dp
        val rowHeight = stdSeatSize + 24.dp
        val topAreaHeight = topSeatSize + 26.dp

        Box(
            modifier = Modifier
                .width(stageWidth)
                .padding(top = topOffset)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // TOP ROW: Single Owner seat OR Intimacy Pair (with HeartbeatWaveformConnector)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(topAreaHeight)
                ) {
                    val ownerSpeaking = (speakingLevels[room.ownerId] ?: 0f) > 0.02f
                    val ownerAway = room.ownerId in room.awayUserIds
                    val ownerDisplayMicMuted = ownerLeft || ownerReconnecting

                    if (!intimacyEnabled) {
                        val centerX = stageWidth * 0.500f - topSeatSize / 2f
                        Box(
                            modifier = Modifier
                                .offset(x = centerX.coerceAtLeast(0.dp))
                                .testTag("voice_room_host_card")
                        ) {
                            SpecSeatItem(
                                occupantId = if (ownerLeft) "" else room.ownerId,
                                occupantName = if (ownerLeft) "" else room.ownerName,
                                occupantAvatar = room.ownerAvatar,
                                seatSize = topSeatSize,
                                plusStrokeSize = 21.dp,
                                isOccupied = !ownerLeft,
                                isLocked = false,
                                isAway = ownerAway,
                                isReconnecting = ownerReconnecting,
                                isSelfMuted = ownerDisplayMicMuted,
                                isAdminMuted = false,
                                isSpeaking = ownerSpeaking && !ownerAway && !ownerLeft,
                                contentDesc = if (ownerLeft) "Empty host seat" else room.ownerName,
                                onClick = onTopHostClick
                            )
                        }
                    } else {
                        val leftCenterX = stageWidth * 0.356f
                        val rightCenterX = stageWidth * 0.641f
                        Box(
                            modifier = Modifier
                                .offset(x = (leftCenterX - topSeatSize / 2f).coerceAtLeast(0.dp))
                                .testTag("voice_room_host_card")
                        ) {
                            SpecSeatItem(
                                occupantId = if (ownerLeft) "" else room.ownerId,
                                occupantName = if (ownerLeft) "" else room.ownerName,
                                occupantAvatar = room.ownerAvatar,
                                seatSize = topSeatSize,
                                plusStrokeSize = 21.dp,
                                isOccupied = !ownerLeft,
                                isLocked = false,
                                isAway = ownerAway,
                                isReconnecting = ownerReconnecting,
                                isSelfMuted = ownerDisplayMicMuted,
                                isAdminMuted = false,
                                isSpeaking = ownerSpeaking && !ownerAway && !ownerLeft,
                                contentDesc = if (ownerLeft) "Empty host seat" else room.ownerName,
                                onClick = onTopHostClick
                            )
                        }

                        // Static 34×22dp HeartbeatWaveformConnector centered between Top Pair
                        HeartbeatWaveformConnector(
                            modifier = Modifier.offset(
                                x = ((leftCenterX + rightCenterX) / 2f) - 17.dp,
                                y = (topSeatSize / 2f) - 11.dp
                            )
                        )

                        val partnerOccupied = room.partnerSeatUserId.isNotBlank()
                        val partnerSpeaking = partnerOccupied && (speakingLevels[room.partnerSeatUserId] ?: 0f) > 0.02f
                        Box(
                            modifier = Modifier
                                .offset(x = (rightCenterX - topSeatSize / 2f).coerceAtLeast(0.dp))
                                .testTag("voice_room_partner_seat")
                        ) {
                            SpecSeatItem(
                                occupantId = room.partnerSeatUserId,
                                occupantName = room.partnerSeatUserName,
                                occupantAvatar = room.partnerSeatUserAvatar,
                                seatSize = topSeatSize,
                                plusStrokeSize = 21.dp,
                                isOccupied = partnerOccupied,
                                isLocked = false,
                                isAway = partnerOccupied && room.partnerSeatUserId in room.awayUserIds,
                                isReconnecting = false,
                                isSelfMuted = partnerOccupied,
                                isAdminMuted = false,
                                isSpeaking = partnerSpeaking,
                                contentDesc = if (partnerOccupied) room.partnerSeatUserName else "Partner seat",
                                onClick = onPartnerSeatClick
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 2 ROWS × 4 COLUMNS (indices 0..7) at exact 0.120, 0.360, 0.639, 0.880 fractions
                val colFractions = listOf(0.120f, 0.360f, 0.639f, 0.880f)
                for (row in 0..1) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(rowHeight)
                    ) {
                        if (showPairedWaveforms) {
                            // Waveform between C1↔C2 and C3↔C4 only (NEVER between C2↔C3!)
                            val pairLeftMid = stageWidth * ((colFractions[0] + colFractions[1]) / 2f)
                            val pairRightMid = stageWidth * ((colFractions[2] + colFractions[3]) / 2f)
                            HeartbeatWaveformConnector(
                                modifier = Modifier.offset(
                                    x = pairLeftMid - 17.dp,
                                    y = (stdSeatSize / 2f) - 11.dp
                                )
                            )
                            HeartbeatWaveformConnector(
                                modifier = Modifier.offset(
                                    x = pairRightMid - 17.dp,
                                    y = (stdSeatSize / 2f) - 11.dp
                                )
                            )
                        }

                        for (col in 0..3) {
                            val idx = row * 4 + col
                            val seat = seats.getOrNull(idx) ?: VoiceRoomSeat(id = idx.toString(), seatIndex = idx)
                            val slotWidth = stdSeatSize + 14.dp
                            val centerX = stageWidth * colFractions[col]
                            val level = if (seat.isOccupied && seat.micEnabled && !seat.mutedByAdmin) {
                                speakingLevels[seat.occupantId] ?: 0f
                            } else 0f
                            val isAway = seat.isOccupied && seat.occupantId in room.awayUserIds

                            Box(
                                modifier = Modifier
                                    .width(slotWidth)
                                    .offset(x = (centerX - slotWidth / 2f).coerceIn(0.dp, stageWidth - slotWidth))
                                    .testTag("voice_room_seat_${seat.seatIndex}"),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                SpecSeatItem(
                                    occupantId = seat.occupantId,
                                    occupantName = seat.occupantName,
                                    occupantAvatar = seat.occupantAvatar,
                                    seatSize = stdSeatSize,
                                    plusStrokeSize = 17.dp,
                                    isOccupied = seat.isOccupied,
                                    isLocked = seat.locked,
                                    isAway = isAway,
                                    isReconnecting = false,
                                    isSelfMuted = seat.isOccupied && !seat.micEnabled && !seat.mutedByAdmin,
                                    isAdminMuted = seat.isOccupied && seat.mutedByAdmin,
                                    isSpeaking = level > 0.02f && !isAway,
                                    contentDesc = when {
                                        seat.isOccupied -> seat.occupantName
                                        seat.locked -> "Locked seat"
                                        else -> "Open seat"
                                    },
                                    onClick = { onSeatClick(seat) }
                                )
                            }
                        }
                    }
                    if (row == 0) {
                        Spacer(modifier = Modifier.height(gridRowGap))
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecSeatItem(
    occupantId: String,
    occupantName: String,
    occupantAvatar: String,
    seatSize: Dp,
    plusStrokeSize: Dp,
    isOccupied: Boolean,
    isLocked: Boolean,
    isAway: Boolean,
    isReconnecting: Boolean,
    isSelfMuted: Boolean,
    isAdminMuted: Boolean,
    isSpeaking: Boolean,
    contentDesc: String,
    onClick: () -> Unit
) {
    val reduceMotion = remember {
        runCatching { !ValueAnimator.areAnimatorsEnabled() }.getOrDefault(false)
    }

    val pulseScale: Float
    val pulseAlpha: Float
    if (isSpeaking && !reduceMotion) {
        val infinite = rememberInfiniteTransition(label = "speak_$occupantId")
        pulseScale = infinite.animateFloat(
            initialValue = 1.00f,
            targetValue = 1.10f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "speak_scale"
        ).value
        pulseAlpha = infinite.animateFloat(
            initialValue = 0.80f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "speak_alpha"
        ).value
    } else {
        pulseScale = 1f
        pulseAlpha = if (isSpeaking) 0.85f else 0f
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .semantics { this.contentDescription = contentDesc }
            .padding(vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier.size(seatSize),
            contentAlignment = Alignment.Center
        ) {
            if (isSpeaking) {
                Box(
                    modifier = Modifier
                        .size(seatSize + 5.dp)
                        .scale(pulseScale)
                        .alpha(pulseAlpha)
                        .border(2.dp, SpecPrimaryCyan, CircleShape)
                )
            }

            if (!isOccupied) {
                // Empty / Locked seat: 1.3dp #DDBE8A ring (50% alpha if locked), 7% black fill
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = if (isLocked) 0.16f else 0.07f))
                        .border(
                            width = 1.3.dp,
                            color = if (isLocked) SpecGoldRing.copy(alpha = 0.50f) else SpecGoldRing,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLocked) {
                        AppIcon(
                            name = YukiIconName.SEAT_LOCK,
                            contentDescription = contentDesc,
                            tint = SpecSeatPlusGrey,
                            size = plusStrokeSize
                        )
                    } else {
                        Canvas(modifier = Modifier.size(plusStrokeSize)) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val stroke = 1.5.dp.toPx()
                            drawLine(
                                color = SpecSeatPlusGrey,
                                start = androidx.compose.ui.geometry.Offset(0f, cy),
                                end = androidx.compose.ui.geometry.Offset(size.width, cy),
                                strokeWidth = stroke,
                                cap = androidx.compose.ui.graphics.StrokeCap.Round
                            )
                            drawLine(
                                color = SpecSeatPlusGrey,
                                start = androidx.compose.ui.geometry.Offset(cx, 0f),
                                end = androidx.compose.ui.geometry.Offset(cx, size.height),
                                strokeWidth = stroke,
                                cap = androidx.compose.ui.graphics.StrokeCap.Round
                            )
                        }
                    }
                }
            } else {
                // Occupied seat: 1.3dp #DDBE8A ring (plus outer 2dp cyan ring when speaking)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (isSpeaking) Modifier.border(2.dp, SpecPrimaryCyan, CircleShape).padding(2.dp)
                            else Modifier
                        )
                        .clip(CircleShape)
                        .border(1.3.dp, SpecGoldRing, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    YukiAvatar(
                        imageUrl = occupantAvatar,
                        name = occupantName,
                        size = seatSize - 2.dp
                    )

                    if (isAway) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.60f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Leave",
                                fontFamily = FigtreeFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    } else if (isReconnecting) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.50f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Mic status badge (18dp lower-right)
                if (isAdminMuted || isSelfMuted) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(if (isAdminMuted) SpecBadgeRed else SpecRoomCardDark)
                            .border(1.dp, SpecRoomRaisedRim, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        AppIcon(
                            name = YukiIconName.MIC_OFF,
                            contentDescription = if (isAdminMuted) "Muted by admin" else "Mic muted",
                            tint = Color.White,
                            size = 10.dp
                        )
                    }
                }
            }
        }

        // Strict §4.4: empty seats show NO labels/numbers below! Only occupied seats show single-line centered name.
        if (isOccupied && occupantName.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = occupantName,
                fontFamily = FigtreeFontFamily,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                color = Color(0xFFD5D6DB),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = seatSize + 14.dp)
            )
        }
    }
}

@Composable
fun VoiceRoomMessageRow(
    message: VoiceRoomMessage,
    roomOwnerId: String = "",
    adminUids: List<String> = emptyList(),
    showCardBackground: Boolean = true,
    onGuidelineClick: (() -> Unit)? = null,
    onSenderClick: () -> Unit = {}
) {
    val cardColor = if (showCardBackground) SpecRoomCardDark else Color.Transparent
    when (message.typeEnum()) {
        RoomMessageType.SYSTEM -> {
            val isWelcome = message.id == "msg_welcome" ||
                message.body.contains("Regulations Of The Voice Room", ignoreCase = true)
            Surface(
                color = cardColor,
                shape = RoundedCornerShape(9.dp)
            ) {
                Row(
                    modifier = Modifier
                        .then(if (isWelcome && onGuidelineClick != null) Modifier.clickable(onClick = onGuidelineClick) else Modifier)
                        .padding(horizontal = if (showCardBackground) 10.dp else 4.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AppIcon(
                        name = YukiIconName.SYSTEM_BELL,
                        contentDescription = null,
                        tint = SpecSystemYellow,
                        size = 14.dp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "system: ${message.body}",
                            fontFamily = FigtreeFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = SpecSystemYellow
                        )
                        if (isWelcome && onGuidelineClick != null) {
                            Text(
                                text = "Regulations Of The Voice Room",
                                fontFamily = FigtreeFontFamily,
                                fontSize = 12.sp,
                                color = Color(0xFF75767B)
                            )
                        }
                    }
                }
            }
        }

        RoomMessageType.IMAGE -> {
            Surface(
                color = cardColor,
                shape = RoundedCornerShape(9.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = if (showCardBackground) 10.dp else 4.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    YukiAvatar(
                        imageUrl = message.senderAvatar,
                        name = message.senderName,
                        size = 24.dp,
                        modifier = Modifier.clickable(onClick = onSenderClick)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = message.senderName,
                            fontFamily = FigtreeFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        if (!message.mediaUrl.isNullOrBlank()) {
                            val bundledRes = parseBundledDrawableRes(message.mediaUrl)
                            AsyncImage(
                                model = bundledRes ?: message.mediaUrl,
                                contentDescription = "Shared photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .widthIn(max = 180.dp)
                                    .height(130.dp)
                                    .clip(RoundedCornerShape(9.dp))
                            )
                        }
                    }
                }
            }
        }

        RoomMessageType.GIFT -> {
            Surface(
                color = if (showCardBackground) SpecRoomCardDark else Color(0x44212227),
                shape = RoundedCornerShape(9.dp)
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
                        size = 18.dp
                    )
                    Text(
                        text = "${message.senderName} sent ${message.giftName ?: "Gift"} (${message.giftValue ?: 49})",
                        fontFamily = FigtreeFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = SpecSystemYellow,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        else -> {
            val isAdminSender = message.senderId == roomOwnerId || message.senderId in adminUids
            Surface(
                color = cardColor,
                shape = RoundedCornerShape(9.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clickable(onClick = onSenderClick)
                        .padding(horizontal = if (showCardBackground) 10.dp else 4.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isAdminSender) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(SpecAdminBg),
                            contentAlignment = Alignment.Center
                        ) {
                            AppIcon(
                                name = YukiIconName.ADMIN_PERSON_GEAR,
                                contentDescription = "Admin",
                                tint = SpecAdminFg,
                                size = 10.dp
                            )
                        }
                    }
                    Text(
                        text = "${message.senderName}: ${message.body}",
                        fontFamily = FigtreeFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

/**
 * §4.7 Voice Room Bottom Control Bar:
 * Order: Speaker | Mic | "Type..." | Emoji | Gift | Chest | More (no bar background).
 * Uses 31dp visuals (#212227 with 1dp #424348 rim on Speaker/Mic/More) and 48dp height.
 */
@Composable
fun VoiceRoomBottomControlBar(
    isSeated: Boolean,
    micEnabled: Boolean,
    mutedByAdmin: Boolean,
    speakerMuted: Boolean,
    banTextForMe: Boolean,
    banPhotoForMe: Boolean,
    enabled: Boolean = true,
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

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 10.dp)
    ) {
        val narrowScreen = maxWidth < 360.dp
        val typingActive = draftText.isNotBlank() && enabled

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // 1. Speaker (31dp raised circle)
            Box(
                modifier = Modifier
                    .size(40.dp, 48.dp)
                    .clickable(enabled = enabled, onClick = onToggleSpeaker)
                    .testTag("voice_room_speaker_button"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(31.dp)
                        .clip(CircleShape)
                        .background(if (speakerMuted) SpecBadgeRed.copy(alpha = 0.25f) else SpecRoomCardDark)
                        .border(1.dp, SpecRoomRaisedRim, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    AppIcon(
                        name = if (speakerMuted) YukiIconName.SPEAKER_OFF else YukiIconName.SPEAKER_WAVES,
                        contentDescription = if (speakerMuted) "Unmute room audio" else "Mute room audio",
                        tint = if (speakerMuted) SpecBadgeRed else Color(0xFFB5B7BE),
                        size = 16.dp
                    )
                }
            }

            // 2. Mic (31dp raised circle)
            Box(
                modifier = Modifier
                    .size(40.dp, 48.dp)
                    .clickable(enabled = enabled, onClick = onToggleMic)
                    .testTag("voice_room_mic_button"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(31.dp)
                        .clip(CircleShape)
                        .background(if (micLive) SpecPrimaryCyan else SpecRoomCardDark)
                        .border(1.dp, if (micLive) SpecPrimaryCyan else SpecRoomRaisedRim, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    AppIcon(
                        name = if (micLive) YukiIconName.MIC_FILLED else YukiIconName.MIC_OFF,
                        contentDescription = if (micLive) "Mute microphone" else "Unmute microphone",
                        tint = Color.White,
                        size = 16.dp
                    )
                }
            }

            // 3. Input pill ("Type...") — min 96dp on narrow devices
            Row(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(min = 96.dp)
                    .height(31.dp)
                    .clip(CircleShape)
                    .background(SpecRoomCardDark)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!enabled || banTextForMe) {
                    Text(
                        text = if (!enabled) "Room ended" else "Text chat is off",
                        fontFamily = FigtreeFontFamily,
                        fontSize = 13.sp,
                        color = Color(0xFF9D9EA3),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (draftText.isEmpty()) {
                            Text(
                                text = "Type…",
                                fontFamily = FigtreeFontFamily,
                                fontSize = 13.sp,
                                color = Color(0xFF9D9EA3)
                            )
                        }
                        BasicTextField(
                            value = draftText,
                            onValueChange = { if (it.length <= 500) draftText = it },
                            singleLine = true,
                            textStyle = YukiThemeTokens.typography.roomBody13.copy(color = Color.White),
                            cursorBrush = SolidColor(SpecPrimaryCyan),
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
                }
            }

            if (typingActive) {
                // Active IME typing swaps Gift/Chest/More for a cyan Send pill
                Surface(
                    color = SpecPrimaryCyan,
                    shape = CircleShape,
                    modifier = Modifier
                        .height(31.dp)
                        .clickable {
                            onSendMessage(draftText)
                            draftText = ""
                        }
                        .testTag("voice_room_send_chat_button")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Send",
                            fontFamily = FigtreeFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            } else {
                // 4. Emoji (36×48 compact hit target per §4.7)
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 48.dp)
                        .clickable(enabled = enabled, onClick = onOpenEmojiBar),
                    contentAlignment = Alignment.Center
                ) {
                    AppIcon(
                        name = YukiIconName.CHAT_EMOJI,
                        contentDescription = "Emoji",
                        size = 24.dp
                    )
                }

                // 5. Gift
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 48.dp)
                        .clickable(enabled = enabled, onClick = onOpenGiftSheet),
                    contentAlignment = Alignment.Center
                ) {
                    AppIcon(
                        name = YukiIconName.CHAT_GIFT,
                        contentDescription = "Send room gift",
                        size = 24.dp
                    )
                }

                // 6. Treasure Chest (hidden on <360dp widths, moved into More tools)
                if (!narrowScreen) {
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 48.dp)
                            .clickable(enabled = enabled, onClick = onOpenTreasureChest),
                        contentAlignment = Alignment.Center
                    ) {
                        AppIcon(
                            name = YukiIconName.TREASURE_CHEST,
                            contentDescription = "Room rewards chest",
                            size = 24.dp
                        )
                    }
                }

                // 7. More (2×2 four outlined circles)
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 48.dp)
                        .clickable(enabled = enabled, onClick = onOpenMoreTools)
                        .testTag("voice_room_more_tools_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(31.dp)
                            .clip(CircleShape)
                            .background(SpecRoomCardDark)
                            .border(1.dp, SpecRoomRaisedRim, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        AppIcon(
                            name = YukiIconName.GRID_FOUR,
                            contentDescription = "Room tools",
                            tint = Color.White,
                            size = 16.dp
                        )
                    }
                }
            }
        }
    }
}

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
        color = SpecRoomCardDark,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SpecRoomCardDark)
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
                            fontFamily = FigtreeFontFamily,
                            fontSize = 12.sp,
                            fontWeight = if (selectedCat == idx) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selectedCat == idx) SpecPrimaryCyan else Color(0xFF9D9EA3),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { selectedCat = idx }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    AppIcon(
                        name = YukiIconName.CLOSE_X,
                        contentDescription = "Close emojis",
                        tint = Color(0xFF9D9EA3),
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

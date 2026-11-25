package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.model.Conversation
import com.example.model.Message
import com.example.model.MessageStatus
import com.example.model.MessageType
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// ============================================================================
// §6 Reusable Component Catalogue — Chats (S4, S5) & Call (S3)
// ============================================================================

/** §5.4 & §6: StoryAvatar (60dp avatar + 2dp gradient ring + 2dp white gap + optional "+" badge) */
@Composable
fun StoryAvatar(
    label: String,
    imageUrl: String,
    ringVariant: Int = 0,
    isOwnWithPlus: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ringBrush = when (ringVariant % 3) {
        0 -> Brush.linearGradient(listOf(SpecCyan, Color(0xFF38BDF8)))
        1 -> Brush.linearGradient(listOf(SpecNewRibbon, Color(0xFFFF8A1F)))
        else -> Brush.linearGradient(listOf(Color(0xFF4F8DF5), SpecPurple))
    }

    Column(
        modifier = modifier
            .width(66.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(62.dp),
            contentAlignment = Alignment.Center
        ) {
            YukiAvatar(
                imageUrl = imageUrl,
                name = label,
                size = 60.dp,
                ringBrush = if (isOwnWithPlus) null else ringBrush,
                ringColor = if (isOwnWithPlus) Color(0xFFE2E6F2) else null,
                ringWidth = 2.dp
            )
            if (isOwnWithPlus) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-1).dp, y = (-1).dp)
                        .size(18.dp)
                        .shadow(2.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, SpecTrayBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    AppIcon(
                        name = YukiIconName.CHAT_STORY_PLUS,
                        contentDescription = "Add story",
                        size = 13.dp
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = label,
            fontFamily = PoppinsFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            color = SpecNavy,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

/** §5.4 & §6: UnreadBadge (17dp red circle with bold white digits) */
@Composable
fun UnreadBadge(
    count: Int,
    modifier: Modifier = Modifier
) {
    if (count <= 0) return
    val text = if (count > 99) "99+" else count.toString()
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 17.dp, minHeight = 17.dp)
            .clip(CircleShape)
            .background(SpecRed)
            .padding(horizontal = if (text.length > 1) 4.dp else 0.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = PoppinsFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1
        )
    }
}

/** §5.4 & §6: OfficialTag (11dp #00B8E0 text, 1dp cyan border, pill) */
@Composable
fun OfficialTag(
    label: String = "Official",
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFF00B8E0)),
        modifier = modifier
    ) {
        Text(
            text = label,
            fontFamily = PoppinsFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF00B8E0),
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
        )
    }
}

/** §5.4 & §6: ChatRow (70dp pitch, 52dp avatar or 4-image mosaic, 17dp red badge, Official tag + optional swipe actions) */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatRow(
    conversation: Conversation,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    onSwipeMute: (() -> Unit)? = null,
    onSwipeHide: (() -> Unit)? = null,
    onSwipeDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val nameColor = conversation.nameHighlightHex?.let { Color(it) } ?: SpecNavy
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val hasSwipeActions = onSwipeMute != null || onSwipeHide != null || onSwipeDelete != null
    val actionRevealWidthPx = with(density) { 166.dp.toPx() }
    val offsetX = remember(conversation.id) { Animatable(0f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 70.dp)
    ) {
        if (hasSwipeActions) {
            Row(
                modifier = Modifier
                    .matchParentSize()
                    .background(SpecBg)
                    .padding(end = 12.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onSwipeMute != null) {
                    Box(
                        modifier = Modifier
                            .size(width = 48.dp, height = 54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SpecCyanSoft)
                            .clickable {
                                scope.launch { offsetX.animateTo(0f, tween(180)) }
                                onSwipeMute()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        AppIcon(
                            name = if (conversation.isMuted) YukiIconName.SYSTEM_BELL else YukiIconName.BELL_OUTLINE,
                            contentDescription = if (conversation.isMuted) "Unmute" else "Mute",
                            tint = SpecCyan,
                            size = 18.dp
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }
                if (onSwipeHide != null) {
                    Box(
                        modifier = Modifier
                            .size(width = 48.dp, height = 54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SpecFieldFill)
                            .clickable {
                                scope.launch { offsetX.animateTo(0f, tween(180)) }
                                onSwipeHide()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        AppIcon(
                            name = YukiIconName.VISIBILITY_OFF,
                            contentDescription = "Hide",
                            tint = SpecNavy,
                            size = 18.dp
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }
                if (onSwipeDelete != null) {
                    Box(
                        modifier = Modifier
                            .size(width = 48.dp, height = 54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SpecRed)
                            .clickable {
                                scope.launch { offsetX.animateTo(0f, tween(180)) }
                                onSwipeDelete()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        AppIcon(
                            name = YukiIconName.DELETE_OUTLINE,
                            contentDescription = "Delete",
                            tint = Color.White,
                            size = 18.dp
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .fillMaxWidth()
                .heightIn(min = 70.dp)
                .background(SpecBg)
                .then(
                    if (hasSwipeActions) {
                        Modifier.pointerInput(conversation.id) {
                            detectHorizontalDragGestures(
                                onDragEnd = {
                                    scope.launch {
                                        val target = if (offsetX.value < -actionRevealWidthPx * 0.45f) {
                                            -actionRevealWidthPx
                                        } else 0f
                                        offsetX.animateTo(target, tween(180))
                                    }
                                },
                                onHorizontalDrag = { _, dragAmount ->
                                    scope.launch {
                                        val next = (offsetX.value + dragAmount).coerceIn(-actionRevealWidthPx, 0f)
                                        offsetX.snapTo(next)
                                    }
                                }
                            )
                        }
                    } else Modifier
                )
                .combinedClickable(
                    onClick = {
                        if (offsetX.value < -10f) {
                            scope.launch { offsetX.animateTo(0f, tween(160)) }
                        } else {
                            onClick()
                        }
                    },
                    onLongClick = onLongClick
                )
                .padding(horizontal = 16.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(52.dp)) {
                if (conversation.isGroup && conversation.groupMosaicAvatars.size >= 2) {
                    GroupMosaicAvatar(
                        avatars = conversation.groupMosaicAvatars,
                        fallbackName = conversation.title,
                        size = 52.dp
                    )
                } else {
                    YukiAvatar(
                        imageUrl = conversation.avatarUrl,
                        name = conversation.title,
                        size = 52.dp,
                        isOnline = conversation.isOnline
                    )
                }
                if (conversation.unreadCount > 0) {
                    UnreadBadge(
                        count = conversation.unreadCount,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 4.dp, y = (-2).dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = conversation.title,
                        fontFamily = PoppinsFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = nameColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (conversation.isOfficial) {
                        Spacer(modifier = Modifier.width(6.dp))
                        OfficialTag()
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = conversation.lastMessageText,
                    fontFamily = PoppinsFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = SpecSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = conversation.lastMessageTime,
                    fontFamily = PoppinsFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = SpecSlate,
                    maxLines = 1
                )
                if (conversation.isMuted || conversation.isPinned) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (conversation.isPinned) {
                            AppIcon(YukiIconName.PIN_OUTLINE, contentDescription = "Pinned", tint = SpecLavGrey, size = 11.dp)
                        }
                        if (conversation.isMuted) {
                            AppIcon(YukiIconName.BELL_OUTLINE, contentDescription = "Muted", tint = SpecLavGrey, size = 11.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GroupMosaicAvatar(
    avatars: List<String>,
    fallbackName: String,
    size: Dp = 52.dp
) {
    val cells = (0 until 4).map { idx -> avatars.getOrElse(idx) { "" } }
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(SpecBubbleRecv)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                YukiAvatar(imageUrl = cells[0], name = fallbackName, size = size / 2)
                YukiAvatar(imageUrl = cells[1], name = fallbackName, size = size / 2)
            }
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                YukiAvatar(imageUrl = cells[2], name = fallbackName, size = size / 2)
                YukiAvatar(imageUrl = cells[3], name = fallbackName, size = size / 2)
            }
        }
    }
}

/** §5.5 & §6: DateChip ("Today, 9:24 PM" pill on #EEF0FA) */
@Composable
fun DateChip(
    text: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = SpecBubbleRecv
        ) {
            Text(
                text = text,
                fontFamily = PoppinsFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = SpecSlate,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}

/** §5.5 & §6: SystemChip (friends-add icon + "You are now friends. Say hello! 💙" on #EEF0FA, r=18) */
@Composable
fun SystemChip(
    text: String,
    showFriendsAddIcon: Boolean = true,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SpecBubbleRecv,
            modifier = Modifier.widthIn(min = 215.dp, max = 310.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (showFriendsAddIcon) {
                    AppIcon(
                        name = YukiIconName.CHAT_FRIENDS_ADD,
                        contentDescription = null,
                        tint = SpecNavy,
                        size = 16.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = text,
                    fontFamily = PoppinsFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = SpecNavy,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

enum class ChatBubbleKind {
    SENT, RECEIVED, VOICE, IMAGE
}

/** §5.5 & §6: ChatBubble (sent | received | voice | image) */
@Composable
fun ChatBubble(
    message: Message,
    kind: ChatBubbleKind,
    peerAvatarUrl: String,
    peerName: String,
    selfAvatarUrl: String,
    selfName: String,
    timeLabel: String,
    isVoicePlaying: Boolean = false,
    voiceProgress: Float = 0f,
    onVoicePlayToggle: () -> Unit = {},
    onImageDownloadClick: () -> Unit = {},
    onImageOpenClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isSelf = message.isSelf || kind == ChatBubbleKind.SENT || kind == ChatBubbleKind.IMAGE
    val context = LocalContext.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = if (isSelf) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isSelf) {
            YukiAvatar(imageUrl = peerAvatarUrl, name = peerName, size = 44.dp)
            Spacer(modifier = Modifier.width(8.dp))
        }

        when (kind) {
            ChatBubbleKind.IMAGE -> {
                val url = message.mediaUrl.orEmpty()
                val resId = parseBundledDrawableRes(url)
                Box(
                    modifier = Modifier
                        .size(width = 220.dp, height = 105.dp)
                        .clip(RoundedCornerShape(topStart = 15.dp, topEnd = 15.dp, bottomStart = 15.dp, bottomEnd = 4.dp))
                        .background(SpecBubbleSent)
                        .clickable(onClick = onImageOpenClick)
                ) {
                    if (resId != null) {
                        Image(
                            painter = painterResource(id = resId),
                            contentDescription = "Chat image",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (url.isNotBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(context).data(url).crossfade(150).build(),
                            contentDescription = "Chat image",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Top-right 24dp translucent download circle
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(0x66000000))
                            .clickable(onClick = onImageDownloadClick)
                            .testTag("message_image_download_${message.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        AppIcon(
                            name = YukiIconName.CHAT_DOWNLOAD_CIRCLE,
                            contentDescription = "Save image",
                            size = 18.dp
                        )
                    }

                    // Bottom-right white time + double check overlay
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = timeLabel,
                            fontFamily = PoppinsFontFamily,
                            fontSize = 11.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        AppIcon(
                            name = YukiIconName.CHAT_DOUBLE_CHECK,
                            contentDescription = "Read",
                            tint = Color.White,
                            size = 13.dp
                        )
                    }
                }
            }
            ChatBubbleKind.VOICE -> {
                val bubbleBg = if (isSelf) SpecBubbleSent else SpecBubbleRecv
                val shape = if (isSelf) {
                    RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 4.dp)
                } else {
                    RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 4.dp, bottomEnd = 20.dp)
                }
                Column(horizontalAlignment = if (isSelf) Alignment.End else Alignment.Start) {
                    Surface(
                        shape = shape,
                        color = bubbleBg,
                        modifier = Modifier.widthIn(min = 195.dp, max = 250.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1C5DF0))
                                    .clickable(onClick = onVoicePlayToggle)
                                    .testTag("voice_play_button_${message.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                AppIcon(
                                    name = if (isVoicePlaying) YukiIconName.CHAT_VOICE_PAUSE else YukiIconName.CHAT_VOICE_PLAY,
                                    contentDescription = if (isVoicePlaying) "Pause" else "Play",
                                    tint = if (isVoicePlaying) Color.White else null,
                                    size = 18.dp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            VoiceWaveform30Bars(
                                progress = voiceProgress,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = formatSeconds(message.voiceDurationSec),
                                fontFamily = PoppinsFontFamily,
                                fontSize = 12.sp,
                                color = SpecSlate
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = timeLabel,
                        fontFamily = PoppinsFontFamily,
                        fontSize = 11.sp,
                        color = SpecSlate,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }
            ChatBubbleKind.SENT, ChatBubbleKind.RECEIVED -> {
                val bubbleBg = if (isSelf) SpecBubbleSent else SpecBubbleRecv
                val shape = if (isSelf) {
                    RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 4.dp)
                } else {
                    RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 4.dp, bottomEnd = 20.dp)
                }
                Surface(
                    shape = shape,
                    color = bubbleBg,
                    modifier = Modifier.widthIn(max = 265.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = message.text,
                            fontFamily = PoppinsFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Normal,
                            color = SpecNavy,
                            lineHeight = 21.sp
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(
                            modifier = Modifier.align(Alignment.End),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = timeLabel,
                                fontFamily = PoppinsFontFamily,
                                fontSize = 11.sp,
                                color = SpecSlate
                            )
                            if (isSelf && message.status != MessageStatus.SENDING) {
                                Spacer(modifier = Modifier.width(4.dp))
                                AppIcon(
                                    name = YukiIconName.CHAT_DOUBLE_CHECK,
                                    contentDescription = "Delivered",
                                    size = 13.dp
                                )
                            }
                        }
                    }
                }
            }
        }

        if (isSelf) {
            Spacer(modifier = Modifier.width(8.dp))
            YukiAvatar(imageUrl = selfAvatarUrl, name = selfName, size = 41.dp)
        }
    }
}

@Composable
private fun VoiceWaveform30Bars(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val heights = remember {
        listOf(
            0.35f, 0.55f, 0.80f, 0.45f, 0.90f, 0.65f, 0.40f, 0.72f, 0.95f, 0.50f,
            0.60f, 0.85f, 0.42f, 0.74f, 0.88f, 0.52f, 0.36f, 0.66f, 0.92f, 0.58f,
            0.44f, 0.78f, 0.62f, 0.38f, 0.70f, 0.84f, 0.48f, 0.64f, 0.50f, 0.34f
        )
    }
    Canvas(modifier = modifier) {
        val count = heights.size
        val step = size.width / count
        val barW = (step * 0.52f).coerceAtLeast(2f)
        val playedIdx = (progress.coerceIn(0f, 1f) * count).toInt()
        heights.forEachIndexed { idx, frac ->
            val h = (size.height * frac).coerceAtLeast(4f)
            val x = idx * step
            val y = (size.height - h) / 2f
            drawRoundRect(
                color = if (idx < playedIdx) Color(0xFF1C5DF0) else Color(0xFFB9BEDF),
                topLeft = Offset(x, y),
                size = Size(barW, h),
                cornerRadius = CornerRadius(barW / 2f)
            )
        }
    }
}

/** §5.5 & §6: Composer (mic outline, 36dp #F4F5FA pill w/ emoji inside, multicolour gift, 22dp navy X/Plus) */
@Composable
fun Composer(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    onMicClick: () -> Unit,
    onEmojiClick: () -> Unit,
    onGiftClick: () -> Unit,
    onToggleTray: () -> Unit,
    trayOpen: Boolean,
    isRecordingVoice: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SpecBg,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onMicClick)
                    .testTag("chat_mic_button"),
                contentAlignment = Alignment.Center
            ) {
                AppIcon(
                    name = YukiIconName.CHAT_MIC_OUTLINE,
                    contentDescription = "Record voice note",
                    tint = if (isRecordingVoice) SpecRed else SpecNavy,
                    size = 22.dp
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(CircleShape)
                    .background(SpecFieldFill)
                    .padding(start = 14.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (text.isEmpty()) {
                        Text(
                            text = if (isRecordingVoice) "Recording… tap mic to send" else "Type a message…",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 13.sp,
                            color = SpecLavGrey,
                            maxLines = 1
                        )
                    }
                    BasicTextField(
                        value = text,
                        onValueChange = onTextChange,
                        singleLine = true,
                        textStyle = YukiThemeTokens.typography.body14.copy(color = SpecNavy),
                        cursorBrush = SolidColor(SpecCyan),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { onSend() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chat_message_input")
                    )
                }
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onEmojiClick)
                        .testTag("chat_emoji_button"),
                    contentAlignment = Alignment.Center
                ) {
                    AppIcon(
                        name = YukiIconName.CHAT_EMOJI,
                        contentDescription = "Emoji picker",
                        size = 20.dp
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            if (text.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SpecCyan)
                        .clickable(onClick = onSend)
                        .testTag("chat_send_button"),
                    contentAlignment = Alignment.Center
                ) {
                    AppIcon(
                        name = YukiIconName.FEED_SEND,
                        contentDescription = "Send",
                        tint = Color.White,
                        size = 18.dp
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onGiftClick)
                        .testTag("chat_gift_button"),
                    contentAlignment = Alignment.Center
                ) {
                    AppIcon(
                        name = YukiIconName.CHAT_GIFT,
                        contentDescription = "Send gift",
                        size = 26.dp
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // 22dp navy circle with white X when open or "+" when closed
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggleTray)
                    .testTag("chat_plus_button"),
                contentAlignment = Alignment.Center
            ) {
                if (trayOpen) {
                    AppIcon(
                        name = YukiIconName.CHAT_CLOSE_X_CIRCLE,
                        contentDescription = "Close tray",
                        size = 22.dp
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(SpecNavy),
                        contentAlignment = Alignment.Center
                    ) {
                        AppIcon(
                            name = YukiIconName.PLUS,
                            contentDescription = "Open tray",
                            tint = Color.White,
                            size = 13.dp
                        )
                    }
                }
            }
        }
    }
}

/** §5.5 & §6: AttachmentTile (58x58dp, radius 15, fill #F1F2FA, 28dp #4A4F7A icon, 12/500 navy label) */
@Composable
fun AttachmentTile(
    label: String,
    iconName: YukiIconName,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(Color(0xFFF1F2FA)),
            contentAlignment = Alignment.Center
        ) {
            AppIcon(
                name = iconName,
                contentDescription = label,
                tint = SpecIconMuted,
                size = 28.dp
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontFamily = PoppinsFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = SpecNavy,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

/** §5.5 & §6: AttachmentTray (4-column grid, 7 items: Album, Camera, Private Photos, Games / Red Packet, Contact Card, Voice Chat) */
@Composable
fun AttachmentTray(
    onAlbum: () -> Unit,
    onCamera: () -> Unit,
    onPrivatePhotos: () -> Unit,
    onGames: () -> Unit,
    onRedPacket: () -> Unit,
    onContactCard: () -> Unit,
    onVoiceChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SpecBg)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("chat_attachment_tray"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AttachmentTile("Album", YukiIconName.CHAT_TRAY_ALBUM, onAlbum, "attachment_album", Modifier.weight(1f))
            AttachmentTile("Camera", YukiIconName.CHAT_TRAY_CAMERA, onCamera, "attachment_camera", Modifier.weight(1f))
            AttachmentTile("Private Photos", YukiIconName.CHAT_TRAY_PRIVATE_PHOTOS, onPrivatePhotos, "attachment_private_photos", Modifier.weight(1f))
            AttachmentTile("Games", YukiIconName.CHAT_TRAY_GAMES, onGames, "attachment_games", Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AttachmentTile("Red Packet", YukiIconName.CHAT_TRAY_RED_PACKET, onRedPacket, "attachment_red_packet", Modifier.weight(1f))
            AttachmentTile("Contact Card", YukiIconName.CHAT_TRAY_CONTACT_CARD, onContactCard, "attachment_contact_card", Modifier.weight(1f))
            AttachmentTile("Voice Chat", YukiIconName.CHAT_TRAY_VOICE_CHAT, onVoiceChat, "attachment_voice_chat", Modifier.weight(1f))
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

/** §5.3 & §6: CallControlButton (60dp frosted dark circle + 11/500 white label; End = 62dp #FF2D55) */
@Composable
fun CallControlButton(
    iconName: YukiIconName,
    label: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false,
    isActiveHighlight: Boolean = false,
    modifier: Modifier = Modifier
) {
    val size = if (isDestructive) 62.dp else 60.dp
    val bgColor = when {
        isDestructive -> SpecEndCall
        isActiveHighlight -> Color(0xAA4A4C66)
        else -> Color(0x8C141428)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(bgColor)
                .then(
                    if (!isDestructive) Modifier.border(0.5.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                    else Modifier
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            AppIcon(
                name = iconName,
                contentDescription = label,
                tint = Color.White,
                size = 26.dp
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontFamily = PoppinsFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White,
            maxLines = 1
        )
    }
}

/** §5.3 & §6: PipVideo (117x181dp, r=15, 1dp white border, draggable) */
@Composable
fun PipVideo(
    imageUrl: String,
    name: String,
    modifier: Modifier = Modifier
) {
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }
    val bundled = parseBundledDrawableRes(imageUrl)

    Box(
        modifier = modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .size(width = 117.dp, height = 181.dp)
            .shadow(10.dp, RoundedCornerShape(15.dp))
            .clip(RoundedCornerShape(15.dp))
            .background(SpecRoomBg)
            .border(1.dp, Color.White, RoundedCornerShape(15.dp))
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    offsetX = (offsetX + dragAmount.x).coerceIn(-220f, 20f)
                    offsetY = (offsetY + dragAmount.y).coerceIn(-30f, 360f)
                }
            }
    ) {
        if (bundled != null) {
            Image(
                painter = painterResource(id = bundled),
                contentDescription = "Self camera preview",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            YukiAvatar(imageUrl = imageUrl, name = name, size = 117.dp, shape = RoundedCornerShape(15.dp))
        }
    }
}

private fun formatSeconds(totalSec: Int): String {
    val mins = (totalSec / 60).coerceAtLeast(0)
    val secs = (totalSec % 60).coerceAtLeast(0)
    return "$mins:${secs.toString().padStart(2, '0')}"
}

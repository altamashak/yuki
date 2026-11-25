package com.example.ui.components

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.model.Conversation
import com.example.model.Message
import com.example.model.MessageStatus
import com.example.model.MessageType
import com.example.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * A4 Chats row item:
 * 84dp pitch, 56dp circular avatar with coral-red unread badge top-right,
 * green online dot bottom-right, muted bell when muted, inset hairline divider,
 * and smooth swipe-left reveal for Mute / Hide / Delete.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatRowItem(
    conversation: Conversation,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    onSwipeMute: (() -> Unit)? = null,
    onSwipeHide: (() -> Unit)? = null,
    onSwipeDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val hasSwipeActions = onSwipeMute != null || onSwipeHide != null || onSwipeDelete != null
    val actionRevealWidthPx = with(density) { 174.dp.toPx() }
    val offsetX = remember(conversation.id) { Animatable(0f) }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = dimens.chatRowPitch)
        ) {
            // Revealed swipe actions background
            if (hasSwipeActions) {
                Row(
                    modifier = Modifier
                        .matchParentSize()
                        .background(colors.canvas)
                        .padding(end = 12.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onSwipeMute != null) {
                        Box(
                            modifier = Modifier
                                .size(width = 52.dp, height = 64.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.primaryContainer)
                                .clickable {
                                    scope.launch { offsetX.animateTo(0f, tween(180)) }
                                    onSwipeMute()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            AppIcon(
                                name = if (conversation.isMuted) YukiIconName.SYSTEM_BELL else YukiIconName.BELL_OUTLINE,
                                contentDescription = if (conversation.isMuted) "Unmute" else "Mute",
                                tint = colors.primary,
                                size = 20.dp
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    if (onSwipeHide != null) {
                        Box(
                            modifier = Modifier
                                .size(width = 52.dp, height = 64.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.shell)
                                .clickable {
                                    scope.launch { offsetX.animateTo(0f, tween(180)) }
                                    onSwipeHide()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            AppIcon(
                                name = YukiIconName.VISIBILITY_OFF,
                                contentDescription = "Hide",
                                tint = colors.textPrimary,
                                size = 20.dp
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    if (onSwipeDelete != null) {
                        Box(
                            modifier = Modifier
                                .size(width = 52.dp, height = 64.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.pink)
                                .clickable {
                                    scope.launch { offsetX.animateTo(0f, tween(180)) }
                                    onSwipeDelete()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            AppIcon(
                                name = YukiIconName.DELETE_OUTLINE,
                                contentDescription = "Delete",
                                tint = YukiWhite,
                                size = 20.dp
                            )
                        }
                    }
                }
            }

            // Foreground conversation row
            Row(
                modifier = Modifier
                    .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                    .fillMaxWidth()
                    .heightIn(min = dimens.chatRowPitch)
                    .background(colors.canvas)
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
                    .padding(horizontal = dimens.screenMargin, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(dimens.chatAvatarSize)) {
                    YukiAvatar(
                        imageUrl = conversation.avatarUrl,
                        name = conversation.title,
                        size = dimens.chatAvatarSize,
                        isOnline = conversation.isOnline
                    )
                    if (conversation.unreadCount > 0) {
                        if (conversation.isMuted) {
                            YukiDot(
                                color = colors.pink,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 2.dp, y = (-2).dp)
                            )
                        } else {
                            YukiBadge(
                                count = conversation.unreadCount,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 4.dp, y = (-3).dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = conversation.title,
                            style = typo.heading17.copy(fontSize = 17.sp, fontWeight = FontWeight.Medium),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = conversation.lastMessageTime,
                            style = typo.body14.copy(fontSize = 13.sp),
                            color = colors.textSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = conversation.lastMessageText,
                            style = typo.body14.copy(fontSize = 15.sp),
                            color = if (conversation.unreadCount > 0) colors.textPrimary else colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (conversation.isPinned) {
                            Spacer(modifier = Modifier.width(6.dp))
                            AppIcon(
                                name = YukiIconName.PIN_OUTLINE,
                                contentDescription = "Pinned",
                                tint = colors.textSecondary,
                                size = 14.dp
                            )
                        }
                        if (conversation.isMuted) {
                            Spacer(modifier = Modifier.width(6.dp))
                            AppIcon(
                                name = YukiIconName.BELL_OUTLINE,
                                contentDescription = "Muted",
                                tint = colors.textSecondary,
                                size = 15.dp
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(
            thickness = 0.5.dp,
            color = colors.outline.copy(alpha = 0.55f),
            modifier = Modifier.padding(start = 84.dp, end = dimens.screenMargin)
        )
    }
}

/**
 * A6 Chat Bubble:
 * - Outgoing = #E6F0FF (light) / #272145 (dark) + Navy primary text + double-check blue #1E5BFF
 * - Incoming = #F3F2FA (light) / #1A1630 (dark) + Navy primary text
 * - Radius 22dp (tail 6dp)
 * - Swipe-right-to-reply gesture (<= 64dp drag + haptic feedback at threshold)
 * - Real MediaPlayer playback for recorded voice notes
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageBubble(
    message: Message,
    showAvatar: Boolean = true,
    avatarUrl: String = "",
    senderName: String = "",
    onSwipeReply: ((Message) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var showBubbleMenu by remember(message.id) { mutableStateOf(false) }
    var showImageViewer by remember(message.id) { mutableStateOf(false) }
    var isDownloadingImage by remember(message.id) { mutableStateOf(false) }

    if (message.type == MessageType.SYSTEM) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = CircleShape,
                color = colors.primaryContainer,
                modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AppIcon(
                        name = YukiIconName.CHAT_FRIENDS_ADD,
                        contentDescription = null,
                        tint = colors.primary,
                        size = 15.dp
                    )
                    Text(
                        text = message.text,
                        style = typo.support12,
                        color = colors.textPrimary
                    )
                }
            }
        }
        return
    }

    val isSelf = message.isSelf
    val bubbleColor = if (isSelf) colors.bubbleOut else colors.bubbleIn
    val textColor = colors.textPrimary
    val metaColor = colors.textSecondary

    val maxDragPx = with(density) { 64.dp.toPx() }
    val triggerDragPx = with(density) { 42.dp.toPx() }
    val dragOffsetX = remember(message.id) { Animatable(0f) }
    var triggeredHaptic by remember(message.id) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onSwipeReply != null) {
                    Modifier.pointerInput(message.id) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                val shouldReply = dragOffsetX.value >= triggerDragPx
                                triggeredHaptic = false
                                scope.launch { dragOffsetX.animateTo(0f, tween(180)) }
                                if (shouldReply) {
                                    onSwipeReply(message)
                                }
                            },
                            onDragCancel = {
                                triggeredHaptic = false
                                scope.launch { dragOffsetX.animateTo(0f, tween(180)) }
                            },
                            onHorizontalDrag = { _, dragAmount ->
                                scope.launch {
                                    val next = (dragOffsetX.value + dragAmount).coerceIn(0f, maxDragPx)
                                    if (!triggeredHaptic && next >= triggerDragPx) {
                                        triggeredHaptic = true
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                    dragOffsetX.snapTo(next)
                                }
                            }
                        )
                    }
                } else Modifier
            )
    ) {
        // Reply hint icon revealed behind bubble when swiping right
        if (dragOffsetX.value > 4f) {
            val fraction = (dragOffsetX.value / triggerDragPx).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 18.dp)
                    .size(32.dp)
                    .scale(0.6f + 0.4f * fraction)
                    .alpha(fraction)
                    .background(colors.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                AppIcon(
                    name = YukiIconName.REPLY_ARROW,
                    contentDescription = "Reply",
                    tint = colors.primary,
                    size = 18.dp
                )
            }
        }

        Row(
            modifier = Modifier
                .offset { IntOffset(dragOffsetX.value.roundToInt(), 0) }
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = if (isSelf) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.Bottom
        ) {
            if (!isSelf && showAvatar) {
                YukiAvatar(
                    imageUrl = avatarUrl,
                    name = senderName,
                    size = 38.dp,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            } else if (!isSelf) {
                Spacer(modifier = Modifier.width(46.dp))
            }

            Box {
                Surface(
                    shape = RoundedCornerShape(
                        topStart = 22.dp,
                        topEnd = 22.dp,
                        bottomStart = if (isSelf) 22.dp else 6.dp,
                        bottomEnd = if (isSelf) 6.dp else 22.dp
                    ),
                    color = bubbleColor,
                    modifier = Modifier
                        .widthIn(max = 288.dp)
                        .combinedClickable(
                            onClick = {
                                if (message.type == MessageType.IMAGE && !message.mediaUrl.isNullOrBlank()) {
                                    showImageViewer = true
                                }
                            },
                            onLongClick = { showBubbleMenu = true }
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                    if (!message.replyToText.isNullOrBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.primaryContainer.copy(alpha = 0.7f))
                                .padding(end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(30.dp)
                                    .background(colors.primary)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = message.replyToText,
                                style = typo.support12,
                                color = colors.textSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(vertical = 6.dp)
                            )
                        }
                    }

                    if (message.type == MessageType.IMAGE && !message.mediaUrl.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .padding(bottom = 6.dp)
                                .widthIn(min = 180.dp, max = 236.dp)
                                .height(204.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { showImageViewer = true }
                        ) {
                            AsyncImage(
                                model = message.mediaUrl,
                                contentDescription = "Shared image",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.56f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .clickable(enabled = !isDownloadingImage) {
                                        val mediaUrl = message.mediaUrl
                                        if (!mediaUrl.isNullOrBlank()) {
                                            isDownloadingImage = true
                                            scope.launch {
                                                saveChatImageToGallery(context, mediaUrl)
                                                isDownloadingImage = false
                                            }
                                        }
                                    }
                                    .testTag("message_image_download_${message.id}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isDownloadingImage) {
                                        CircularProgressIndicator(
                                            color = YukiWhite,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        AppIcon(
                                            name = YukiIconName.CHAT_DOWNLOAD_CIRCLE,
                                            contentDescription = "Save image",
                                            tint = YukiWhite,
                                            size = 18.dp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (message.type == MessageType.VOICE) {
                        var isPlaying by remember(message.id) { mutableStateOf(false) }
                        var activePlayer by remember(message.id) { mutableStateOf<MediaPlayer?>(null) }

                        val waveTransition = rememberInfiniteTransition(label = "voice_wave_${message.id}")
                        val wavePhase by waveTransition.animateFloat(
                            initialValue = 0f,
                            targetValue = (2f * Math.PI).toFloat(),
                            animationSpec = infiniteRepeatable(
                                animation = tween(900, easing = LinearEasing),
                                repeatMode = RepeatMode.Restart
                            ),
                            label = "wave_phase"
                        )

                        DisposableEffect(message.id) {
                            onDispose {
                                runCatching {
                                    activePlayer?.stop()
                                    activePlayer?.release()
                                }
                                activePlayer = null
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    val url = message.mediaUrl
                                    if (url.isNullOrBlank()) {
                                        Toast.makeText(context, "Voice file unavailable", Toast.LENGTH_SHORT).show()
                                        return@IconButton
                                    }
                                    if (isPlaying) {
                                        runCatching {
                                            activePlayer?.stop()
                                            activePlayer?.release()
                                        }
                                        activePlayer = null
                                        isPlaying = false
                                    } else {
                                        runCatching {
                                            val player = MediaPlayer().apply {
                                                setDataSource(context, Uri.parse(url))
                                                setOnCompletionListener {
                                                    isPlaying = false
                                                    release()
                                                    activePlayer = null
                                                }
                                                prepare()
                                                start()
                                            }
                                            activePlayer = player
                                            isPlaying = true
                                        }.onFailure {
                                            isPlaying = false
                                            Toast.makeText(context, "Unable to play voice note", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(colors.readBlue, CircleShape)
                                    .testTag("voice_play_button_${message.id}")
                            ) {
                                AppIcon(
                                    name = if (isPlaying) YukiIconName.CHAT_VOICE_PAUSE else YukiIconName.CHAT_VOICE_PLAY,
                                    contentDescription = if (isPlaying) "Pause voice note" else "Play voice note",
                                    tint = YukiWhite,
                                    size = 20.dp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                val baseHeights = listOf(8, 14, 22, 12, 18, 26, 16, 10, 20, 24, 15, 8)
                                baseHeights.forEachIndexed { index, h ->
                                    val animatedHeight = if (isPlaying) {
                                        val delta = (sin(wavePhase + index * 0.65f) * 6f).toInt()
                                        (h + delta).coerceIn(6, 28)
                                    } else {
                                        h
                                    }
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .height(animatedHeight.dp)
                                            .background(
                                                if (isPlaying) colors.readBlue else colors.primary.copy(alpha = 0.45f),
                                                RoundedCornerShape(2.dp)
                                            )
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            val dur = message.voiceDurationSec.coerceAtLeast(1)
                            Text(
                                text = "%d:%02d".format(dur / 60, dur % 60),
                                style = typo.support12.copy(fontWeight = FontWeight.Medium),
                                color = metaColor
                            )
                        }
                    }

                    val isFileAttachment = message.type == MessageType.TEXT && message.text.startsWith("📎 ")
                    val isContactCard = message.type == MessageType.TEXT && message.text.startsWith("👤 Contact Card:")

                    if (isFileAttachment) {
                        val fileName = message.text.removePrefix("📎 ").trim().ifBlank { "Document" }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.surface.copy(alpha = 0.85f),
                            border = BorderStroke(0.5.dp, colors.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    val url = message.mediaUrl
                                    if (!url.isNullOrBlank()) {
                                        runCatching {
                                            val openIntent = Intent(Intent.ACTION_VIEW).apply {
                                                setDataAndType(Uri.parse(url), "*/*")
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(openIntent)
                                        }.onFailure {
                                            Toast.makeText(context, "No viewer available for $fileName", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(colors.primaryContainer, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AppIcon(
                                        name = YukiIconName.FILE_OUTLINE,
                                        contentDescription = "File attachment",
                                        tint = colors.primary,
                                        size = 20.dp
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = fileName,
                                        style = typo.body14.copy(fontWeight = FontWeight.SemiBold),
                                        color = textColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (!message.mediaUrl.isNullOrBlank()) "Document · Tap to open" else "Document",
                                        style = typo.meta11,
                                        color = metaColor
                                    )
                                }
                            }
                        }
                    } else if (isContactCard) {
                        val cardSummary = message.text.removePrefix("👤 Contact Card:").trim()
                        val contactTitle = cardSummary.substringBefore(" (").trim().ifBlank { "Contact" }
                        val contactId = cardSummary.substringAfter("(", "").substringBefore(")").trim()
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.surface.copy(alpha = 0.85f),
                            border = BorderStroke(0.5.dp, colors.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                YukiAvatar(
                                    imageUrl = "",
                                    name = contactTitle,
                                    size = 38.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = contactTitle,
                                        style = typo.body14.copy(fontWeight = FontWeight.SemiBold),
                                        color = textColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (contactId.isNotBlank()) "ID: $contactId · Contact Card" else "Contact Card",
                                        style = typo.meta11,
                                        color = metaColor
                                    )
                                }
                            }
                        }
                    } else if (message.text.isNotBlank() && message.type != MessageType.VOICE &&
                        !(message.type == MessageType.IMAGE && message.text == "Photo")
                    ) {
                        Text(
                            text = message.text,
                            style = typo.body16,
                            color = textColor
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.align(Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault())
                            .format(Date(message.timestamp))
                        Text(
                            text = timeStr,
                            style = typo.meta11,
                            color = metaColor
                        )

                        if (isSelf) {
                            Spacer(modifier = Modifier.width(4.dp))
                            when (message.status) {
                                MessageStatus.SENDING -> AppIcon(
                                    name = YukiIconName.CLOCK_OUTLINE,
                                    contentDescription = "Sending",
                                    tint = metaColor,
                                    size = 12.dp
                                )
                                MessageStatus.SENT -> AppIcon(
                                    name = YukiIconName.CHECK,
                                    contentDescription = "Sent",
                                    tint = metaColor,
                                    size = 13.dp
                                )
                                MessageStatus.DELIVERED -> AppIcon(
                                    name = YukiIconName.CHAT_DOUBLE_CHECK,
                                    contentDescription = "Delivered",
                                    tint = metaColor,
                                    size = 14.dp
                                )
                                MessageStatus.READ -> AppIcon(
                                    name = YukiIconName.CHAT_DOUBLE_CHECK,
                                    contentDescription = "Read",
                                    tint = colors.readBlue,
                                    size = 14.dp
                                )
                            }
                        }
                    }
                    }
                }

                DropdownMenu(
                    expanded = showBubbleMenu,
                    onDismissRequest = { showBubbleMenu = false },
                    containerColor = colors.surface
                ) {
                    if (onSwipeReply != null) {
                        DropdownMenuItem(
                            text = { Text("Reply", style = typo.body14, color = colors.textPrimary) },
                            leadingIcon = {
                                AppIcon(YukiIconName.REPLY_ARROW, contentDescription = null, tint = colors.primary, size = 18.dp)
                            },
                            onClick = {
                                showBubbleMenu = false
                                onSwipeReply(message)
                            }
                        )
                    }
                    if (message.text.isNotBlank()) {
                        DropdownMenuItem(
                            text = { Text("Copy", style = typo.body14, color = colors.textPrimary) },
                            leadingIcon = {
                                AppIcon(YukiIconName.COPY_OUTLINE, contentDescription = null, tint = colors.textSecondary, size = 18.dp)
                            },
                            onClick = {
                                showBubbleMenu = false
                                clipboard.setText(AnnotatedString(message.text))
                                Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                    if (message.type == MessageType.IMAGE && !message.mediaUrl.isNullOrBlank()) {
                        DropdownMenuItem(
                            text = { Text("Save image", style = typo.body14, color = colors.textPrimary) },
                            leadingIcon = {
                                AppIcon(YukiIconName.CHAT_DOWNLOAD_CIRCLE, contentDescription = null, tint = colors.primary, size = 18.dp)
                            },
                            onClick = {
                                showBubbleMenu = false
                                val url = message.mediaUrl
                                if (!url.isNullOrBlank()) {
                                    scope.launch { saveChatImageToGallery(context, url) }
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showImageViewer && !message.mediaUrl.isNullOrBlank()) {
        Dialog(
            onDismissRequest = { showImageViewer = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(YukiRoomDarkBase)
            ) {
                AsyncImage(
                    model = message.mediaUrl,
                    contentDescription = "Full image preview",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { showImageViewer = false }
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { showImageViewer = false },
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        AppIcon(
                            name = YukiIconName.CLOSE_X,
                            contentDescription = "Close preview",
                            tint = YukiWhite,
                            size = 20.dp
                        )
                    }
                    IconButton(
                        onClick = {
                            val url = message.mediaUrl
                            if (!url.isNullOrBlank()) {
                                scope.launch { saveChatImageToGallery(context, url) }
                            }
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        AppIcon(
                            name = YukiIconName.CHAT_DOWNLOAD_CIRCLE,
                            contentDescription = "Download image",
                            tint = YukiWhite,
                            size = 22.dp
                        )
                    }
                }
            }
        }
    }
}

/**
 * A6 Chat Composer:
 * - Optional reply quote bar above input
 * - Recording mode bar (red pulse dot + elapsed MM:SS timer + Cancel + Send)
 * - Default mode: Mic icon (left) -> pill input "Type a message…" (48dp, emoji inside right) ->
 *   Send (violet circle) when text non-empty, or dark Navy "+" / "×" attachment tray toggle
 */
@Composable
fun ChatComposer(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    onPlusClick: () -> Unit,
    onMicClick: () -> Unit,
    modifier: Modifier = Modifier,
    isAttachmentTrayOpen: Boolean = false,
    isEmojiPickerOpen: Boolean = false,
    onEmojiClick: () -> Unit = {},
    replyTo: Message? = null,
    onCancelReply: () -> Unit = {},
    isRecordingVoice: Boolean = false,
    recordingSeconds: Int = 0,
    onCancelRecording: () -> Unit = {},
    onSendRecording: () -> Unit = {}
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val isBottomPanelOpen = isAttachmentTrayOpen || isEmojiPickerOpen

    Surface(
        color = colors.surface,
        tonalElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(thickness = 0.5.dp, color = colors.outline.copy(alpha = 0.6f))

            AnimatedVisibility(visible = replyTo != null) {
                replyTo?.let { target ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.primaryContainer.copy(alpha = 0.6f))
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(30.dp)
                                .background(colors.primary, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Replying to ${target.senderName}",
                                style = typo.meta11.copy(fontWeight = FontWeight.Bold),
                                color = colors.primary
                            )
                            Text(
                                text = target.text.ifBlank { target.type.name },
                                style = typo.support12,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = onCancelReply, modifier = Modifier.size(32.dp)) {
                            AppIcon(
                                name = YukiIconName.CLOSE_X,
                                contentDescription = "Cancel reply",
                                tint = colors.textSecondary,
                                size = 18.dp
                            )
                        }
                    }
                }
            }

            if (isRecordingVoice) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (!isBottomPanelOpen) Modifier.navigationBarsPadding() else Modifier)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onCancelRecording,
                        modifier = Modifier
                            .size(44.dp)
                            .background(colors.pinkTint12, CircleShape)
                    ) {
                        AppIcon(
                            name = YukiIconName.DELETE_OUTLINE,
                            contentDescription = "Cancel voice recording",
                            tint = colors.pink,
                            size = 20.dp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(CircleShape)
                            .background(colors.bubbleIn)
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(colors.pink, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Recording… %d:%02d".format(recordingSeconds / 60, recordingSeconds % 60),
                            style = typo.body16.copy(fontWeight = FontWeight.Medium),
                            color = colors.textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    IconButton(
                        onClick = onSendRecording,
                        modifier = Modifier
                            .size(44.dp)
                            .background(colors.primary, CircleShape)
                    ) {
                        AppIcon(
                            name = YukiIconName.FEED_SEND,
                            contentDescription = "Send voice note",
                            tint = YukiWhite,
                            size = 20.dp
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (!isBottomPanelOpen) Modifier.navigationBarsPadding() else Modifier)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onMicClick,
                        modifier = Modifier
                            .size(44.dp)
                            .background(colors.bubbleIn, CircleShape)
                            .testTag("chat_mic_button")
                    ) {
                        AppIcon(
                            name = YukiIconName.CHAT_MIC_OUTLINE,
                            contentDescription = "Record voice message",
                            tint = colors.textPrimary,
                            size = 22.dp
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp, max = 112.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(colors.bubbleIn)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            if (text.isEmpty()) {
                                Text(
                                    text = "Type a message…",
                                    style = typo.body16,
                                    color = colors.textSecondary
                                )
                            }
                            BasicTextField(
                                value = text,
                                onValueChange = onTextChange,
                                textStyle = typo.body16.copy(color = colors.textPrimary),
                                cursorBrush = SolidColor(colors.primary),
                                maxLines = 4,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("chat_input_field")
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .clickable { onEmojiClick() }
                                .testTag("chat_emoji_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            AppIcon(
                                name = YukiIconName.CHAT_EMOJI,
                                contentDescription = if (isEmojiPickerOpen) "Close emoji picker" else "Open emoji picker",
                                tint = if (isEmojiPickerOpen) colors.primary else null,
                                size = 22.dp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    val isNotEmpty = text.isNotBlank()
                    if (isNotEmpty) {
                        IconButton(
                            onClick = onSend,
                            modifier = Modifier
                                .size(44.dp)
                                .background(colors.primary, CircleShape)
                                .testTag("chat_send_button")
                        ) {
                            AppIcon(
                                name = YukiIconName.FEED_SEND,
                                contentDescription = "Send",
                                tint = YukiWhite,
                                size = 20.dp
                            )
                        }
                    } else {
                        IconButton(
                            onClick = onPlusClick,
                            modifier = Modifier
                                .size(44.dp)
                                .background(colors.textPrimary, CircleShape)
                                .testTag("chat_plus_button")
                        ) {
                            AppIcon(
                                name = if (isAttachmentTrayOpen) YukiIconName.CLOSE_X else YukiIconName.PLUS,
                                contentDescription = if (isAttachmentTrayOpen) "Close attachments" else "Attachments",
                                tint = colors.surface,
                                size = 22.dp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun YukiEmojiPickerPanel(
    onEmojiSelected: (String) -> Unit,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    var selectedCategory by remember { mutableIntStateOf(0) }

    val categories = remember {
        listOf(
            "Smileys" to listOf(
                "😀", "😄", "😁", "😆", "😅", "🤣", "😂",
                "🙂", "😊", "😇", "🥰", "😍", "🤩", "😘",
                "😋", "😜", "🤪", "🤗", "🤭", "🤔", "😴",
                "🥳", "😎", "🥺", "😢", "😭", "😮", "🤯"
            ),
            "Gestures" to listOf(
                "👍", "👎", "👋", "🙌", "👏", "🤝", "🙏",
                "✌️", "🤞", "🫶", "👌", "🤏", "💪", "☝️",
                "👀", "✨", "🔥", "💯", "🎉", "🎊", "⚡"
            ),
            "Hearts" to listOf(
                "❤️", "💜", "💙", "🩵", "🩷", "💛", "💚",
                "🤍", "🖤", "💖", "💗", "💓", "💞", "💕",
                "💘", "💝", "🌸", "🌷", "🌹", "🦋", "❄️"
            ),
            "Chat" to listOf(
                "🎤", "🎧", "🎵", "🎶", "🎮", "📷", "📸",
                "☕", "🍵", "🍰", "🌙", "⭐", "☀️", "🌈",
                "🏠", "✈️", "💬", "📌", "🔔", "💌", "✅"
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surface)
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("chat_emoji_panel")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEachIndexed { idx, (label, _) ->
                    val selected = selectedCategory == idx
                    Surface(
                        shape = CircleShape,
                        color = if (selected) colors.primaryContainer else colors.shell,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { selectedCategory = idx }
                    ) {
                        Text(
                            text = label,
                            style = typo.support12.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) colors.primary else colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            IconButton(
                onClick = onBackspace,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("emoji_backspace_button")
            ) {
                AppIcon(
                    name = YukiIconName.CLEAR_X_CIRCLE,
                    contentDescription = "Backspace",
                    tint = colors.textSecondary,
                    size = 18.dp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(categories[selectedCategory].second) { emoji ->
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onEmojiSelected(emoji) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, fontSize = 24.sp)
                }
            }
        }
    }
}

private suspend fun saveChatImageToGallery(context: Context, mediaUrl: String) {
    val result = withContext(Dispatchers.IO) {
        runCatching {
            val bytes = openImageBytes(context, mediaUrl)
                ?: error("Unable to read image source")
            val filename = "YUKI_${System.currentTimeMillis()}.jpg"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/YUKI")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val destUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("MediaStore unavailable")
                resolver.openOutputStream(destUri)?.use { out ->
                    out.write(bytes)
                } ?: error("Failed to write image")
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(destUri, values, null, null)
                "Saved to Pictures/YUKI"
            } else {
                val dir = File(context.cacheDir, "saved_images").apply { mkdirs() }
                val outFile = File(dir, filename)
                outFile.writeBytes(bytes)
                "Saved image copy"
            }
        }
    }
    Toast.makeText(
        context,
        result.getOrElse { it.message ?: "Unable to save image" },
        Toast.LENGTH_SHORT
    ).show()
}

private fun openImageBytes(context: Context, mediaUrl: String): ByteArray? {
    val parsed = Uri.parse(mediaUrl)
    return when (parsed.scheme?.lowercase()) {
        "http", "https" -> URL(mediaUrl).openStream().use { it.readBytes() }
        "file" -> parsed.path?.let { File(it).takeIf(File::exists)?.readBytes() }
        else -> context.contentResolver.openInputStream(parsed)?.use { it.readBytes() }
    }
}

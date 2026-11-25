package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.ActiveVoiceRoomSession
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * S-VR12 — Voice Room Mini Player:
 * Floating white pill (r=full, 56dp tall, 6dp shadow, ~280-300dp wide),
 * 40dp cover avatar w/ cyan speaking ring, room name, 36dp cyan circular power button (48dp touch area).
 */
@Composable
fun VoiceRoomMiniPlayer(
    session: ActiveVoiceRoomSession,
    hasBottomBar: Boolean,
    onExpand: () -> Unit,
    onRequestLeave: () -> Unit,
    onPositionChanged: (xFraction: Float, yFraction: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val imeBottomPx = WindowInsets.ime.getBottom(density)
    val navBottomPx = WindowInsets.navigationBars.getBottom(density)
    val statusTopPx = WindowInsets.statusBars.getTop(density)
    val bottomClearancePx = maxOf(
        imeBottomPx,
        navBottomPx + if (hasBottomBar) with(density) { (dimens.bottomNavHeight + 12.dp).roundToPx() }
        else with(density) { 12.dp.roundToPx() }
    )
    val topClearancePx = statusTopPx + with(density) { 10.dp.roundToPx() }
    val edgeMarginPx = with(density) { 12.dp.roundToPx() }

    val anyoneSpeaking = session.speakingLevels.values.any { it > 0.1f } || (session.micEnabled && !session.mutedByAdmin)
    val pulseTransition = rememberInfiniteTransition(label = "mini_player_pulse")
    val ringScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (anyoneSpeaking) 1.15f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800),
            repeatMode = RepeatMode.Restart
        ),
        label = "mini_ring_scale"
    )

    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        val containerWidthPx = constraints.maxWidth.toFloat()
        val containerHeightPx = constraints.maxHeight.toFloat()

        var pillSize by remember { mutableStateOf(IntSize(760, 150)) }

        val minX = edgeMarginPx.toFloat()
        val maxX = (containerWidthPx - pillSize.width - edgeMarginPx).coerceAtLeast(minX)
        val minY = topClearancePx.toFloat()
        val maxY = (containerHeightPx - pillSize.height - bottomClearancePx).coerceAtLeast(minY)

        val defaultX = ((containerWidthPx - pillSize.width) / 2f).coerceIn(minX, maxX)
        val initialX = if (session.miniPlayerXFraction in 0f..1f) {
            (session.miniPlayerXFraction * maxX).coerceIn(minX, maxX)
        } else defaultX
        val initialY = (session.miniPlayerYFraction * maxY).coerceIn(minY, maxY)

        val offsetX = remember { Animatable(initialX) }
        val offsetY = remember { Animatable(initialY) }

        LaunchedEffect(minX, maxX, minY, maxY, pillSize) {
            val clampedX = offsetX.value.coerceIn(minX, maxX)
            val clampedY = offsetY.value.coerceIn(minY, maxY)
            if (clampedX != offsetX.value) offsetX.snapTo(clampedX)
            if (clampedY != offsetY.value) offsetY.snapTo(clampedY)
        }

        Surface(
            shape = YukiThemeTokens.shapes.pill,
            color = colors.surface,
            modifier = Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
                .onSizeChanged { pillSize = it }
                .widthIn(min = 250.dp, max = dimens.miniPlayerWidth)
                .height(dimens.miniPlayerHeight)
                .shadow(6.dp, YukiThemeTokens.shapes.pill)
                .border(0.5.dp, colors.divider, YukiThemeTokens.shapes.pill)
                .pointerInput(maxX, maxY) {
                    detectDragGestures(
                        onDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                offsetX.snapTo((offsetX.value + dragAmount.x).coerceIn(minX, maxX))
                                offsetY.snapTo((offsetY.value + dragAmount.y).coerceIn(minY, maxY))
                            }
                        },
                        onDragEnd = {
                            val clampedX = offsetX.value.coerceIn(minX, maxX)
                            val clampedY = offsetY.value.coerceIn(minY, maxY)
                            val xFrac = if (maxX > 0f) clampedX / maxX else 0.5f
                            val yFrac = if (maxY > 0f) clampedY / maxY else 0.72f
                            onPositionChanged(xFrac, yFrac)
                        }
                    )
                }
                .clickable(onClick = onExpand)
                .testTag("voice_room_mini_player")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (anyoneSpeaking) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .scale(ringScale)
                                .border(1.5.dp, colors.primary.copy(alpha = 0.6f), CircleShape)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(colors.cyanTint12)
                            .border(1.5.dp, colors.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (session.room.coverUrl.isNotBlank()) {
                            AsyncImage(
                                model = session.room.coverUrl,
                                contentDescription = session.room.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            AppIcon(
                                name = YukiIconName.WAVEFORM,
                                contentDescription = null,
                                tint = colors.primary,
                                size = 18.dp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = session.room.title,
                        style = typo.body14.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(colors.primary, CircleShape)
                        )
                        Text(
                            text = "Live",
                            style = typo.meta11.copy(fontWeight = FontWeight.Medium),
                            color = colors.primary
                        )
                        AppIcon(
                            name = if (session.micEnabled && !session.mutedByAdmin) {
                                YukiIconName.MIC_FILLED
                            } else {
                                YukiIconName.MIC_OFF
                            },
                            contentDescription = if (session.micEnabled) "Mic On" else "Mic Muted",
                            tint = if (session.micEnabled && !session.mutedByAdmin) {
                                colors.primary
                            } else {
                                colors.textSecondary
                            },
                            size = 12.dp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(onClick = onRequestLeave)
                        .testTag("mini_player_close_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(colors.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        AppIcon(
                            name = YukiIconName.POWER_OFF,
                            contentDescription = "Leave voice room",
                            tint = YukiWhite,
                            size = 18.dp
                        )
                    }
                }
            }
        }
    }
}

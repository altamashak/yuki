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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.ActiveVoiceRoomSession
import com.example.model.ReservedZoneRect
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * R04 — Voice Room Minimised Floating Pill (§3D):
 * Compact ~200×56dp white pill, 40dp circular room avatar + 10dp green live mic dot,
 * muted #848484 single-line ellipsis title (NO "Live" text), and 30dp #01CCF9 circle
 * with crisp white power glyph inside a 48dp hit target.
 */
@Composable
fun VoiceRoomMiniPlayer(
    session: ActiveVoiceRoomSession,
    hasBottomBar: Boolean,
    onExpand: () -> Unit,
    onRequestLeave: () -> Unit,
    onPositionChanged: (xFraction: Float, yFraction: Float) -> Unit,
    modifier: Modifier = Modifier,
    onBoundsChanged: (ReservedZoneRect) -> Unit = {}
) {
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

    val micOrSpeakingActive = session.speakingLevels.values.any { it > 0.1f } ||
        (session.micEnabled && !session.mutedByAdmin)

    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        val containerWidthPx = constraints.maxWidth.toFloat()
        val containerHeightPx = constraints.maxHeight.toFloat()

        var pillSize by remember { mutableStateOf(IntSize(560, 156)) }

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
            onBoundsChanged(
                ReservedZoneRect(
                    left = clampedX,
                    top = clampedY,
                    right = clampedX + pillSize.width,
                    bottom = clampedY + pillSize.height
                )
            )
        }

        Surface(
            shape = YukiThemeTokens.shapes.pill,
            color = Color.White,
            modifier = Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
                .onSizeChanged { pillSize = it }
                .onGloballyPositioned {
                    val left = offsetX.value
                    val top = offsetY.value
                    onBoundsChanged(
                        ReservedZoneRect(
                            left = left,
                            top = top,
                            right = left + it.size.width,
                            bottom = top + it.size.height
                        )
                    )
                }
                .width(204.dp)
                .height(56.dp)
                .shadow(8.dp, YukiThemeTokens.shapes.pill)
                .border(0.5.dp, Color(0xFFEEEEF3), YukiThemeTokens.shapes.pill)
                .pointerInput(maxX, maxY) {
                    detectDragGestures(
                        onDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                val nx = (offsetX.value + dragAmount.x).coerceIn(minX, maxX)
                                val ny = (offsetY.value + dragAmount.y).coerceIn(minY, maxY)
                                offsetX.snapTo(nx)
                                offsetY.snapTo(ny)
                            }
                        },
                        onDragEnd = {
                            val clampedX = offsetX.value.coerceIn(minX, maxX)
                            val clampedY = offsetY.value.coerceIn(minY, maxY)
                            val xFrac = if (maxX > 0f) clampedX / maxX else 0.5f
                            val yFrac = if (maxY > 0f) clampedY / maxY else 0.72f
                            onPositionChanged(xFrac, yFrac)
                            onBoundsChanged(
                                ReservedZoneRect(
                                    left = clampedX,
                                    top = clampedY,
                                    right = clampedX + pillSize.width,
                                    bottom = clampedY + pillSize.height
                                )
                            )
                        }
                    )
                }
                .clickable(onClick = onExpand)
                .testTag("voice_room_mini_player")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 8.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SpecCyanSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        val bundled = parseBundledDrawableRes(session.room.coverUrl)
                        if (bundled != null) {
                            AsyncImage(
                                model = bundled,
                                contentDescription = session.room.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else if (session.room.coverUrl.isNotBlank()) {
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
                                tint = SpecPrimaryCyan,
                                size = 18.dp
                            )
                        }
                    }

                    // 10dp green live mic dot on active audio
                    if (micOrSpeakingActive) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .align(Alignment.BottomEnd)
                                .background(SpecOnline, CircleShape)
                                .border(1.5.dp, Color.White, CircleShape)
                                .testTag("mini_player_live_dot")
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = session.room.title,
                    fontFamily = FigtreeFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF848484),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(onClick = onRequestLeave)
                        .testTag("mini_player_close_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(SpecFloatingChatCyan),
                        contentAlignment = Alignment.Center
                    ) {
                        AppIcon(
                            name = YukiIconName.POWER_GLYPH,
                            contentDescription = "Leave voice room",
                            tint = Color.White,
                            size = 15.dp
                        )
                    }
                }
            }
        }
    }
}

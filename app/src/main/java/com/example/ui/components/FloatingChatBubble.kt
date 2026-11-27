package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ReservedZoneRect
import com.example.ui.theme.FigtreeFontFamily
import com.example.ui.theme.SpecBadgeRed
import com.example.ui.theme.YukiThemeTokens
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * §6B Floating Chat Bubble:
 * - Mounted once in root overlay above navigation and below dialogs/sheets.
 * - Visible only outside full Voice Room / auth / purchase / IME and when totalUnread > 0.
 * - Free placement (no forced edge snapping), 180ms avoidance away from reserved zones.
 */
@Composable
fun FloatingChatBubble(
    visible: Boolean,
    totalUnread: Int,
    normX: Float,
    normY: Float,
    reservedZones: List<ReservedZoneRect>,
    hasBottomBar: Boolean,
    onPositionChanged: (normX: Float, normY: Float) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onDismissUntilNextMessage: (() -> Unit)? = null
) {
    val density = LocalDensity.current
    val imeBottomPx = WindowInsets.ime.getBottom(density)
    val navBottomPx = WindowInsets.navigationBars.getBottom(density)
    val statusTopPx = WindowInsets.statusBars.getTop(density)

    if (!visible || totalUnread <= 0 || imeBottomPx > navBottomPx + 40) return

    val scope = rememberCoroutineScope()
    val dimens = YukiThemeTokens.dimens
    val bubbleSizePx = with(density) { 56.dp.toPx() }
    val edgeInsetPx = with(density) { 12.dp.toPx() }
    val bottomClearancePx = navBottomPx + if (hasBottomBar) {
        with(density) { (dimens.bottomNavHeight + 12.dp).toPx() }
    } else {
        with(density) { 16.dp.toPx() }
    }
    val topClearancePx = statusTopPx + with(density) { 60.dp.toPx() }

    val popAnim = remember { Animatable(1f) }
    var lastUnread by remember { mutableIntStateOf(totalUnread) }
    LaunchedEffect(totalUnread) {
        if (totalUnread > lastUnread) {
            popAnim.snapTo(1f)
            popAnim.animateTo(1.14f, tween(120))
            popAnim.animateTo(1f, tween(130))
        }
        lastUnread = totalUnread
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()

        val minX = edgeInsetPx
        val maxX = (widthPx - bubbleSizePx - edgeInsetPx).coerceAtLeast(minX)
        val minY = topClearancePx
        val maxY = (heightPx - bubbleSizePx - bottomClearancePx).coerceAtLeast(minY)

        val initialX = (normX.coerceIn(0f, 1f) * maxX).coerceIn(minX, maxX)
        val initialY = (normY.coerceIn(0f, 1f) * maxY).coerceIn(minY, maxY)

        val offsetX = remember { Animatable(initialX) }
        val offsetY = remember { Animatable(initialY) }
        var isDragging by remember { mutableStateOf(false) }

        fun findFreePoint(targetX: Float, targetY: Float): Pair<Float, Float> {
            val clampedX = targetX.coerceIn(minX, maxX)
            val clampedY = targetY.coerceIn(minY, maxY)
            val candidateRect = ReservedZoneRect(
                left = clampedX,
                top = clampedY,
                right = clampedX + bubbleSizePx,
                bottom = clampedY + bubbleSizePx
            )
            val collides = reservedZones.any { it.overlaps(candidateRect, margin = 12f) }
            if (!collides) return clampedX to clampedY

            val candidates = listOf(
                clampedX to (clampedY - bubbleSizePx - 20f).coerceIn(minY, maxY),
                clampedX to (clampedY + bubbleSizePx + 20f).coerceIn(minY, maxY),
                minX to clampedY,
                maxX to clampedY,
                minX to minY,
                maxX to minY,
                minX to maxY,
                maxX to maxY
            )
            val free = candidates.filter { (cx, cy) ->
                val rect = ReservedZoneRect(cx, cy, cx + bubbleSizePx, cy + bubbleSizePx)
                reservedZones.none { it.overlaps(rect, margin = 12f) }
            }
            return free.minByOrNull { (cx, cy) ->
                hypot((cx - clampedX).toDouble(), (cy - clampedY).toDouble())
            } ?: (clampedX to clampedY)
        }

        LaunchedEffect(minX, maxX, minY, maxY, reservedZones) {
            if (!isDragging) {
                val (nx, ny) = findFreePoint(offsetX.value, offsetY.value)
                if (nx != offsetX.value) offsetX.animateTo(nx, tween(180))
                if (ny != offsetY.value) offsetY.animateTo(ny, tween(180))
            }
        }

        val interactionSource = remember { MutableInteractionSource() }
        val pressed by interactionSource.collectIsPressedAsState()
        val pressScale by animateFloatAsState(
            targetValue = when {
                isDragging -> 1.06f
                pressed -> 0.96f
                else -> 1f
            },
            animationSpec = tween(100),
            label = "floating_bubble_scale"
        )

        val unreadLabel = if (totalUnread > 99) "99+" else totalUnread.toString()

        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
                .size(56.dp)
                .scale(pressScale * popAnim.value)
                .pointerInput(maxX, maxY, reservedZones) {
                    detectDragGestures(
                        onDragStart = { isDragging = true },
                        onDragCancel = { isDragging = false },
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
                            isDragging = false
                            scope.launch {
                                val (fx, fy) = findFreePoint(offsetX.value, offsetY.value)
                                launch { offsetX.animateTo(fx, tween(180)) }
                                launch { offsetY.animateTo(fy, tween(180)) }
                                val savedX = if (maxX > 0f) fx / maxX else 0.88f
                                val savedY = if (maxY > 0f) fy / maxY else 0.56f
                                onPositionChanged(savedX, savedY)
                            }
                        }
                    )
                }
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .semantics {
                    contentDescription = "Chat, $totalUnread unread messages"
                    customActions = buildList {
                        add(CustomAccessibilityAction("Open chat") {
                            onClick()
                            true
                        })
                        add(CustomAccessibilityAction("Move to left") {
                            scope.launch {
                                offsetX.animateTo(minX, tween(180))
                                onPositionChanged(0.05f, if (maxY > 0f) offsetY.value / maxY else 0.56f)
                            }
                            true
                        })
                        add(CustomAccessibilityAction("Move to right") {
                            scope.launch {
                                offsetX.animateTo(maxX, tween(180))
                                onPositionChanged(0.95f, if (maxY > 0f) offsetY.value / maxY else 0.56f)
                            }
                            true
                        })
                        if (onDismissUntilNextMessage != null) {
                            add(CustomAccessibilityAction("Dismiss") {
                                onDismissUntilNextMessage()
                                true
                            })
                        }
                    }
                }
                .testTag("floating_chat_bubble"),
            contentAlignment = Alignment.Center
        ) {
            // 52dp white circle
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .shadow(if (isDragging) 12.dp else 6.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(0.5.dp, Color(0xFFEEEEF3), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                AppIcon(
                    name = YukiIconName.CHAT_BUBBLE_CYAN,
                    contentDescription = null,
                    size = 26.dp
                )
            }

            // Unread badge top-right
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                    .clip(CircleShape)
                    .background(SpecBadgeRed)
                    .border(2.dp, Color.White, CircleShape)
                    .padding(horizontal = if (unreadLabel.length > 1) 4.dp else 0.dp)
                    .testTag("floating_chat_bubble_badge"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = unreadLabel,
                    fontFamily = FigtreeFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1
                )
            }
        }
    }
}

package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.ui.theme.*

/**
 * 10. YukiAvatar, YukiCoverImage, YukiBadge, YukiDot
 */
@Composable
fun YukiAvatar(
    imageUrl: String,
    name: String,
    size: Dp,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    ringColor: Color? = null,
    ringBrush: Brush? = null,
    ringWidth: Dp = 2.dp,
    isOnline: Boolean = false
) {
    val colors = YukiThemeTokens.colors
    val context = LocalContext.current
    val bundledRes = parseBundledDrawableRes(imageUrl)

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        val ringModifier = when {
            ringBrush != null -> Modifier
                .border(ringWidth, ringBrush, shape)
                .padding(ringWidth + 2.dp)
            ringColor != null -> Modifier
                .border(ringWidth, ringColor, shape)
                .padding(ringWidth + 2.dp)
            else -> Modifier
        }
        val innerModifier = Modifier
            .fillMaxSize()
            .then(ringModifier)
            .clip(shape)
            .background(colors.primaryContainer)

        Box(
            modifier = innerModifier,
            contentAlignment = Alignment.Center
        ) {
            when {
                bundledRes != null -> {
                    Image(
                        painter = painterResource(id = bundledRes),
                        contentDescription = "$name avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                imageUrl.isNotBlank() -> {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(imageUrl)
                            .crossfade(150)
                            .build(),
                        contentDescription = "$name avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                else -> {
                    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString()
                    if (initial != null && initial.isNotBlank()) {
                        Text(
                            text = initial,
                            style = YukiThemeTokens.typography.body16.copy(fontWeight = FontWeight.Bold),
                            color = if (colors.isDark) colors.primary else colors.primaryPressed
                        )
                    } else {
                        AppIcon(
                            name = YukiIconName.USER_OUTLINE,
                            contentDescription = "$name avatar",
                            tint = colors.primary,
                            size = size * 0.5f
                        )
                    }
                }
            }
        }

        if (isOnline) {
            Box(
                modifier = Modifier
                    .size((size * 0.25f).coerceAtLeast(10.dp))
                    .align(Alignment.BottomEnd)
                    .background(colors.surface, CircleShape)
                    .padding(1.5.dp)
                    .background(colors.onlineGreen, CircleShape)
            )
        }
    }
}

@Composable
fun YukiCoverImage(
    imageUrl: String,
    contentDescription: String,
    size: Dp,
    cornerRadius: Dp = 15.dp,
    modifier: Modifier = Modifier
) {
    val colors = YukiThemeTokens.colors
    val context = LocalContext.current
    val shape = RoundedCornerShape(cornerRadius)
    val bundledRes = parseBundledDrawableRes(imageUrl)

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(colors.cyanTint12),
        contentAlignment = Alignment.Center
    ) {
        when {
            bundledRes != null -> {
                Image(
                    painter = painterResource(id = bundledRes),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            imageUrl.isNotBlank() -> {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(imageUrl)
                        .crossfade(150)
                        .build(),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                AppIcon(
                    name = YukiIconName.NAV_VOICE_ROOM,
                    contentDescription = contentDescription,
                    tint = colors.primary,
                    size = size * 0.45f,
                    variant = IconVariant.FILLED
                )
            }
        }
    }
}

@Composable
fun YukiBadge(
    count: Int,
    modifier: Modifier = Modifier
) {
    if (count <= 0) return
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val label = if (count > 99) "99+" else count.toString()

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 17.dp, minHeight = 17.dp)
            .clip(CircleShape)
            .background(SpecRed)
            .padding(horizontal = if (label.length > 1) 4.dp else 0.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = typo.badge10,
            color = YukiWhite,
            maxLines = 1
        )
    }
}

@Composable
fun YukiDot(
    modifier: Modifier = Modifier,
    color: Color = SpecRed
) {
    Box(
        modifier = modifier
            .size(YukiThemeTokens.dimens.badgeDotSize)
            .clip(CircleShape)
            .background(color)
    )
}

/**
 * 11. YukiListRow
 */
@Composable
fun YukiListRow(
    title: String,
    subtitle: String? = null,
    leading: @Composable () -> Unit,
    trailing: @Composable (() -> Unit)? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    minHeight: Dp = 60.dp,
    showDivider: Boolean = true
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .clickable(onClick = onClick)
                .padding(horizontal = dimens.screenMargin, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            leading()
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = typo.body16,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = typo.body14,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (trailing != null) {
                Spacer(modifier = Modifier.width(10.dp))
                trailing()
            }
        }
        if (showDivider) {
            HorizontalDivider(
                thickness = 0.5.dp,
                color = colors.divider,
                modifier = Modifier.padding(start = 76.dp, end = dimens.screenMargin)
            )
        }
    }
}

/**
 * 12. YukiTabRow (cyan underline, bold primary selected, secondary unselected)
 */
@Composable
fun <T> YukiTabRow(
    tabs: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    centered: Boolean = false
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = if (centered) 24.dp else 16.dp),
        horizontalArrangement = if (centered) Arrangement.SpaceEvenly else Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { (key, label) ->
            val isSelected = key == selected
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onSelect(key) }
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = label,
                    style = typo.heading17.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (isSelected) colors.textPrimary else colors.textSecondary
                )
                Spacer(modifier = Modifier.height(5.dp))
                Box(
                    modifier = Modifier
                        .width(20.dp)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) SpecCyanBlob else Color.Transparent)
                )
            }
        }
    }
}

/**
 * 13. YukiEmptyState, YukiErrorState, YukiLoading
 */
@Composable
fun YukiEmptyState(
    message: String,
    modifier: Modifier = Modifier,
    icon: YukiIconName? = null,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        YukiMascotTileIllustration(size = 68.dp, cornerRadius = 16.dp)
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = message,
            style = typo.body14,
            color = colors.textSecondary,
            textAlign = TextAlign.Center
        )
        if (!actionText.isNullOrBlank() && onAction != null) {
            Spacer(modifier = Modifier.height(16.dp))
            YukiOutlineButton(text = actionText, onClick = onAction)
        }
    }
}

@Composable
fun YukiErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AppIcon(
            name = YukiIconName.INFO_CIRCLE,
            contentDescription = null,
            tint = colors.pink,
            size = 56.dp
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = message,
            style = typo.body14,
            color = colors.textSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        YukiOutlineButton(text = "Retry", onClick = onRetry)
    }
}

@Composable
fun YukiLoading(modifier: Modifier = Modifier) {
    val colors = YukiThemeTokens.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = colors.primary)
    }
}

@Composable
fun YukiShimmerList(
    rowCount: Int = 6,
    modifier: Modifier = Modifier
) {
    val colors = YukiThemeTokens.colors
    val transition = rememberInfiniteTransition(label = "yuki_shimmer")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )
    val brush = Brush.horizontalGradient(
        colors = listOf(colors.shell, colors.surface, colors.shell),
        startX = progress * 400f - 200f,
        endX = progress * 400f + 200f
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(rowCount) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(brush)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(brush)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(brush)
                    )
                }
            }
        }
    }
}

/**
 * 14. YukiSnackbar & YukiOfflineBanner
 */
@Composable
fun YukiSnackbar(
    data: SnackbarData,
    isError: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography

    Surface(
        shape = YukiThemeTokens.shapes.pill,
        color = colors.charcoal,
        shadowElevation = 6.dp,
        modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isError) {
                AppIcon(
                    name = YukiIconName.INFO_CIRCLE,
                    contentDescription = null,
                    tint = colors.pink,
                    size = 18.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = data.visuals.message,
                style = typo.body14,
                color = YukiWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            data.visuals.actionLabel?.let { actionLabel ->
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = actionLabel,
                    style = typo.body14.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.primary,
                    modifier = Modifier.clickable { data.performAction() }
                )
            }
        }
    }
}

@Composable
fun YukiOfflineBanner(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    if (!visible) return
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography

    Surface(
        color = colors.cyanTint12,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            AppIcon(
                name = YukiIconName.INFO_CIRCLE,
                contentDescription = null,
                tint = if (colors.isDark) colors.primary else colors.primaryPressed,
                size = 16.dp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "You're offline. Some features may not work.",
                style = typo.body14,
                color = colors.textPrimary
            )
        }
    }
}

/**
 * 15. Voice-room Dark System Message & Chat Bubble helpers
 */
@Composable
fun YukiSystemMessage(
    text: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography

    Surface(
        shape = YukiThemeTokens.shapes.bubbleCard,
        color = colors.darkCardOverlay,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Top
        ) {
            AppIcon(
                name = YukiIconName.SYSTEM_BELL,
                contentDescription = null,
                size = 14.dp,
                modifier = Modifier.padding(top = 2.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = text,
                    style = typo.body14,
                    color = colors.onDarkPrimary
                )
                if (!actionLabel.isNullOrBlank() && onActionClick != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = actionLabel,
                        style = typo.support12.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.onDarkSecondary,
                        modifier = Modifier.clickable(onClick = onActionClick)
                    )
                }
            }
        }
    }
}

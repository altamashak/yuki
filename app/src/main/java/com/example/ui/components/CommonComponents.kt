package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.theme.*

/**
 * Compatibility wrappers & secondary components built strictly on YukiThemeTokens.
 */
@Composable
fun AppBarGreen(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    trailingAction: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    YukiPushedTopBar(
        title = title,
        onBack = onBack,
        trailingAction = trailingAction,
        modifier = modifier
    )
}

@Composable
fun GroupedCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    YukiSettingsGroup(modifier = modifier, content = content)
}

@Composable
fun MintIcon(
    icon: YukiIconName,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp
) {
    val colors = YukiThemeTokens.colors
    Box(
        modifier = modifier
            .size(size)
            .background(colors.cyanTint12, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        AppIcon(
            name = icon,
            contentDescription = null,
            tint = if (colors.isDark) colors.primary else colors.primaryPressed,
            size = iconSize
        )
    }
}

@Composable
fun SettingsRow(
    title: String,
    subtitle: String? = null,
    icon: YukiIconName? = null,
    titleColor: Color = YukiThemeTokens.colors.textPrimary,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            AppIcon(
                name = icon,
                contentDescription = null,
                tint = colors.textPrimary,
                size = 24.dp
            )
            Spacer(modifier = Modifier.width(14.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = typo.body16,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = typo.support12,
                    color = colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        } else if (onClick != null) {
            Spacer(modifier = Modifier.width(8.dp))
            AppIcon(
                name = YukiIconName.CHEVRON_RIGHT,
                contentDescription = null,
                tint = colors.textSecondary,
                size = 14.dp
            )
        }
    }
}

@Composable
fun SectionHeader(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = YukiThemeTokens.typography.meta11.copy(fontWeight = FontWeight.SemiBold),
        color = YukiThemeTokens.colors.textSecondary,
        modifier = modifier.padding(horizontal = 16.dp, vertical = 6.dp)
    )
}

@Composable
fun ActionChip(
    label: String,
    icon: YukiIconName? = null,
    isPrimary: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    Surface(
        shape = YukiThemeTokens.shapes.pill,
        color = if (isPrimary) colors.primary else colors.shell,
        modifier = modifier
            .heightIn(min = 40.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                AppIcon(
                    name = icon,
                    contentDescription = null,
                    tint = if (isPrimary) YukiWhite else colors.textPrimary,
                    size = 16.dp
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = typo.support12.copy(fontWeight = FontWeight.SemiBold),
                color = if (isPrimary) YukiWhite else colors.textPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun YukiIdPill(
    maskedId: String,
    onCopy: () -> Unit,
    onShowQr: () -> Unit,
    onClickText: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    Surface(
        shape = YukiThemeTokens.shapes.pill,
        color = colors.shell,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ID: $maskedId",
                style = typo.support12,
                color = colors.textSecondary,
                modifier = Modifier.clickable(onClick = onClickText)
            )
            Spacer(modifier = Modifier.width(6.dp))
            IconButton(
                onClick = onCopy,
                modifier = Modifier.size(28.dp)
            ) {
                AppIcon(
                    name = YukiIconName.COPY_OUTLINE,
                    contentDescription = "Copy ID",
                    tint = colors.textSecondary,
                    size = 14.dp
                )
            }
            IconButton(
                onClick = onShowQr,
                modifier = Modifier.size(28.dp)
            ) {
                AppIcon(
                    name = YukiIconName.QR_CODE,
                    contentDescription = "Show QR",
                    tint = colors.primary,
                    size = 16.dp
                )
            }
        }
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    icon: YukiIconName? = null
) {
    YukiPrimaryButton(
        text = text,
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        isLoading = isLoading,
        icon = icon
    )
}

@Composable
fun MintButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    icon: YukiIconName? = null
) {
    YukiOutlineButton(
        text = text,
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled && !isLoading,
        icon = icon
    )
}

@Composable
fun EmptyState(
    title: String,
    subtitle: String,
    buttonText: String? = null,
    onButtonClick: (() -> Unit)? = null,
    icon: YukiIconName = YukiIconName.INBOX_EMPTY,
    modifier: Modifier = Modifier
) {
    val message = if (subtitle.isNotBlank()) "$title\n$subtitle" else title
    YukiEmptyState(
        message = message,
        icon = icon,
        actionText = buttonText,
        onAction = onButtonClick,
        modifier = modifier
    )
}

@Composable
fun OfflineBanner(
    visible: Boolean = true,
    modifier: Modifier = Modifier
) {
    YukiOfflineBanner(visible = visible, modifier = modifier)
}

@Composable
fun InfoRow(
    text: String,
    icon: YukiIconName = YukiIconName.SHIELD_CHECK,
    modifier: Modifier = Modifier
) {
    val colors = YukiThemeTokens.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.padding(horizontal = 4.dp)
    ) {
        AppIcon(
            name = icon,
            contentDescription = null,
            tint = colors.primary,
            size = 16.dp
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            style = YukiThemeTokens.typography.support12,
            color = colors.textSecondary
        )
    }
}

@Composable
fun RingedAvatar(
    imageUrl: String,
    name: String,
    size: Dp = 56.dp,
    hasUnseenMoment: Boolean = false,
    isOnline: Boolean = false,
    modifier: Modifier = Modifier
) {
    YukiAvatar(
        imageUrl = imageUrl,
        name = name,
        size = size,
        ringColor = if (hasUnseenMoment) YukiThemeTokens.colors.primary else null,
        ringWidth = 2.dp,
        isOnline = isOnline,
        modifier = modifier
    )
}

@Composable
fun DashedAddTile(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clickable(
            indication = null,
            interactionSource = remember { MutableInteractionSource() },
            onClick = onClick
        )
    ) {
        Box(
            modifier = Modifier.size(64.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )
                drawCircle(
                    color = colors.primary,
                    radius = (this.size.minDimension / 2f) - 2.dp.toPx(),
                    style = stroke
                )
            }
            AppIcon(
                name = YukiIconName.PLUS,
                contentDescription = "Add story",
                tint = colors.primary,
                size = 26.dp
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Your story",
            style = typo.meta11,
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun YukiSegmentedControl(
    selectedSegment: Int,
    onSegmentSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(colors.shell, RoundedCornerShape(22.dp))
            .padding(4.dp)
    ) {
        val segmentWidth = maxWidth / 2
        val animatedOffset by animateDpAsState(
            targetValue = if (selectedSegment == 0) 0.dp else segmentWidth,
            label = "pill_offset"
        )

        Box(
            modifier = Modifier
                .offset(x = animatedOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .shadow(2.dp, RoundedCornerShape(18.dp))
                .background(colors.surface, RoundedCornerShape(18.dp))
        )

        Row(modifier = Modifier.fillMaxSize()) {
            listOf("Chats", "Groups").forEachIndexed { index, title ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) { onSegmentSelected(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        style = typo.body14.copy(
                            fontWeight = if (selectedSegment == index) FontWeight.SemiBold else FontWeight.Normal
                        ),
                        color = if (selectedSegment == index) colors.textPrimary else colors.textSecondary
                    )
                }
            }
        }
    }
}

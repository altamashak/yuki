package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.RoomCategory
import com.example.ui.theme.*
import kotlinx.coroutines.delay

/**
 * 1. YukiTopBar:
 * (a) Tab title: left Title20, optional inline badge/icon next to title, right icon actions
 * (b) Pushed: back chevron left (or custom icon like Close), centered Heading17, optional right action
 * (c) Search: Shell pill search field + "Cancel" text action
 */
@Composable
fun YukiTabTopBar(
    title: String,
    modifier: Modifier = Modifier,
    leadingContent: @Composable (() -> Unit)? = null,
    titleTrailing: @Composable (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    Surface(
        color = colors.canvas,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .displayCutoutPadding()
                .height(dimens.appBarHeight)
                .padding(horizontal = dimens.screenMargin),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingContent != null) {
                leadingContent()
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = title,
                style = typo.title20,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (titleTrailing != null) {
                Spacer(modifier = Modifier.width(6.dp))
                titleTrailing()
            }
            Spacer(modifier = Modifier.weight(1f))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                content = actions
            )
        }
    }
}

@Composable
fun YukiPushedTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    backIcon: YukiIconName = YukiIconName.BACK_CHEVRON,
    backContentDescription: String = "Back",
    containerColor: Color = YukiThemeTokens.colors.canvas,
    contentColor: Color = YukiThemeTokens.colors.textPrimary,
    trailingAction: @Composable (() -> Unit)? = null,
    trailingContent: @Composable (() -> Unit)? = null
) {
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens
    val effectiveTrailing = trailingAction ?: trailingContent

    Surface(
        color = containerColor,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .displayCutoutPadding()
                .height(dimens.appBarHeight)
                .padding(horizontal = 4.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(48.dp)
                    .testTag("top_bar_back")
            ) {
                AppIcon(
                    name = backIcon,
                    contentDescription = backContentDescription,
                    tint = contentColor,
                    size = 20.dp
                )
            }

            Text(
                text = title,
                style = typo.heading17,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 64.dp)
            )

            if (effectiveTrailing != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    effectiveTrailing()
                }
            }
        }
    }
}

@Composable
fun YukiSearchTopBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    autoFocus: Boolean = false,
    onSearch: () -> Unit = {}
) {
    val colors = YukiThemeTokens.colors
    val dimens = YukiThemeTokens.dimens

    Surface(
        color = colors.canvas,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .displayCutoutPadding()
                .height(dimens.appBarHeight + 4.dp)
                .padding(horizontal = dimens.screenMargin),
            verticalAlignment = Alignment.CenterVertically
        ) {
            YukiSearchField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = placeholder,
                autoFocus = autoFocus,
                onSearch = onSearch,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            YukiTextAction(
                text = "Cancel",
                onClick = onCancel,
                color = colors.textPrimary
            )
        }
    }
}

/**
 * Single source of truth for post action artwork across Home and Moments feeds (§9).
 */
object YukiPostActionIcons {
    val LikeUnselected: YukiIconName = YukiIconName.FEED_HEART_OUTLINE
    val LikeSelected: YukiIconName = YukiIconName.FEED_HEART_RED
    val Comment: YukiIconName = YukiIconName.FEED_COMMENT
    val Share: YukiIconName = YukiIconName.FEED_SEND
    val BookmarkUnselected: YukiIconName = YukiIconName.FEED_BOOKMARK
    val BookmarkSelected: YukiIconName = YukiIconName.FEED_BOOKMARK_FILLED
}

/**
 * 2. YukiBottomNavBar — Legacy wrapper backed by AppIcon (§6A).
 */
data class YukiBottomNavItemData(
    val id: String,
    val label: String,
    val selectedIcon: YukiIconName? = null,
    val unselectedIcon: YukiIconName? = null,
    val unreadCount: Int = 0,
    val showDot: Boolean = false,
    @DrawableRes val selectedIconRes: Int? = null,
    @DrawableRes val unselectedIconRes: Int? = null
)

private val NavBarSelectedCyan = SpecNavActiveCyan
private val NavBarSelectedText = SpecNavLabelActive
private val NavBarUnselectedGrey = SpecNavLabelInactive
private val NavBarRedBadge = SpecBadgeRed
private val NavBarHairline = SpecHairlineDivider

@Composable
fun YukiBottomNavBar(
    items: List<YukiBottomNavItemData>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER")
    currentPageOffset: Float = items.indexOfFirst { it.id == selectedId }.coerceAtLeast(0).toFloat()
) {
    val colors = YukiThemeTokens.colors
    val barBg = if (colors.isDark) colors.surface else Color.White
    val selectedLabelColor = if (colors.isDark) colors.textPrimary else NavBarSelectedText
    val unselectedColor = if (colors.isDark) colors.textSecondary else NavBarUnselectedGrey

    Surface(
        color = barBg,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(
                thickness = 0.5.dp,
                color = if (colors.isDark) colors.outline else NavBarHairline
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(62.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val isSelected = item.id == selectedId
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1f else 0.96f,
                        animationSpec = tween(durationMillis = 150),
                        label = "nav_scale_${item.id}"
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelect(item.id) }
                            .testTag("bottom_nav_${item.id.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier.size(30.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val iconRes = if (isSelected) item.selectedIconRes else item.unselectedIconRes
                            val appIcon = if (isSelected) item.selectedIcon else item.unselectedIcon
                            val iconTint = if (isSelected) NavBarSelectedCyan else unselectedColor
                            if (appIcon != null) {
                                AppIcon(
                                    name = appIcon,
                                    contentDescription = item.label,
                                    tint = if (isSelected) null else unselectedColor,
                                    variant = if (isSelected) IconVariant.ACTIVE else IconVariant.INACTIVE,
                                    size = 25.dp,
                                    modifier = Modifier.scale(iconScale)
                                )
                            } else if (iconRes != null) {
                                Icon(
                                    painter = painterResource(id = iconRes),
                                    contentDescription = item.label,
                                    tint = iconTint,
                                    modifier = Modifier
                                        .size(25.dp)
                                        .scale(iconScale)
                                )
                            }
                            if (item.unreadCount > 0) {
                                val badgeText = if (item.unreadCount > 99) "99+" else item.unreadCount.toString()
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 5.dp, y = (-2).dp)
                                        .heightIn(min = 17.dp)
                                        .widthIn(min = 17.dp)
                                        .clip(CircleShape)
                                        .background(NavBarRedBadge)
                                        .padding(horizontal = if (badgeText.length > 1) 4.dp else 0.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = badgeText,
                                        fontFamily = FigtreeFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 12.sp,
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                            } else if (item.showDot) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 2.dp, y = 1.dp)
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(NavBarRedBadge)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            fontFamily = FigtreeFontFamily,
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            letterSpacing = 0.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) selectedLabelColor else unselectedColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * 3. Buttons: YukiPrimaryButton, YukiOutlineButton, YukiTextAction
 */
@Composable
fun YukiPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    icon: YukiIconName? = null,
    height: Dp = YukiThemeTokens.dimens.primaryButtonHeight
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography

    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = YukiThemeTokens.shapes.pill,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = YukiWhite,
            disabledContainerColor = colors.shell,
            disabledContentColor = colors.textSecondary
        ),
        contentPadding = PaddingValues(horizontal = 20.dp),
        modifier = modifier.heightIn(min = height)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = YukiWhite,
                strokeWidth = 2.dp,
                modifier = Modifier.size(20.dp)
            )
        } else {
            if (icon != null) {
                AppIcon(name = icon, contentDescription = null, tint = YukiWhite, size = 18.dp)
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = typo.body16.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun YukiSoftButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: YukiIconName? = null,
    height: Dp = 44.dp
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography

    Button(
        onClick = onClick,
        enabled = enabled,
        shape = YukiThemeTokens.shapes.pill,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primaryContainer,
            contentColor = if (colors.isDark) colors.primary else colors.primaryPressed,
            disabledContainerColor = colors.shell,
            disabledContentColor = colors.textSecondary
        ),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
        contentPadding = PaddingValues(horizontal = 18.dp),
        modifier = modifier.heightIn(min = height)
    ) {
        if (icon != null) {
            AppIcon(
                name = icon,
                contentDescription = null,
                tint = if (colors.isDark) colors.primary else colors.primaryPressed,
                size = 18.dp
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = typo.body16.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun YukiOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = YukiThemeTokens.colors.primary,
    height: Dp = YukiThemeTokens.dimens.dialogButtonHeight,
    icon: YukiIconName? = null
) {
    val typo = YukiThemeTokens.typography
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = YukiThemeTokens.shapes.pill,
        border = BorderStroke(1.dp, if (enabled) color else YukiThemeTokens.colors.outline),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = color,
            disabledContentColor = YukiThemeTokens.colors.textSecondary
        ),
        contentPadding = PaddingValues(horizontal = 18.dp),
        modifier = modifier.heightIn(min = height)
    ) {
        if (icon != null) {
            AppIcon(name = icon, contentDescription = null, tint = color, size = 18.dp)
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = typo.body16.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun YukiTextAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = YukiThemeTokens.colors.primary
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Text(
            text = text,
            style = typo.body16.copy(fontWeight = FontWeight.SemiBold),
            color = if (enabled) color else colors.textSecondary,
            maxLines = 1
        )
    }
}

/**
 * 4. YukiChip / YukiTagPill / YukiTagLabel
 */
@Composable
fun YukiChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography

    Surface(
        shape = YukiThemeTokens.shapes.pill,
        color = if (selected) colors.cyanTint8 else colors.surface,
        border = BorderStroke(1.dp, if (selected) colors.primary else colors.divider),
        modifier = modifier
            .heightIn(min = YukiThemeTokens.dimens.chipHeight)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = YukiThemeTokens.dimens.chipHorizontalPadding, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = typo.support12.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = if (selected) colors.primary else colors.textPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun YukiTagLabel(
    category: RoomCategory,
    modifier: Modifier = Modifier
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val isFriends = category == RoomCategory.FRIENDS
    val bg = if (isFriends) colors.pinkTint12 else colors.cyanTint12
    val fg = if (isFriends) colors.pink else if (colors.isDark) colors.primary else colors.primaryPressed

    Surface(
        shape = YukiThemeTokens.shapes.pill,
        color = bg,
        modifier = modifier
    ) {
        Text(
            text = category.displayLabel,
            style = typo.meta11.copy(fontWeight = FontWeight.Medium),
            color = fg,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

/**
 * 5. YukiSearchField & YukiTextField
 */
@Composable
fun YukiSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    autoFocus: Boolean = false,
    pillShape: Boolean = true,
    onSearch: () -> Unit = {}
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(autoFocus) {
        if (autoFocus) {
            delay(80L)
            runCatching { focusRequester.requestFocus() }
        }
    }

    val shape = if (pillShape) YukiThemeTokens.shapes.pill else YukiThemeTokens.shapes.inputField
    Row(
        modifier = modifier
            .heightIn(min = dimens.searchFieldHeight)
            .clip(shape)
            .background(colors.shell)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIcon(
            name = YukiIconName.SEARCH,
            contentDescription = null,
            tint = colors.textSecondary,
            size = 16.dp
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = typo.body14,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = typo.body14.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(colors.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
            )
        }
        if (value.isNotEmpty()) {
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(colors.textSecondary.copy(alpha = 0.25f))
                    .clickable { onValueChange("") },
                contentAlignment = Alignment.Center
            ) {
                AppIcon(
                    name = YukiIconName.CLOSE_X,
                    contentDescription = "Clear",
                    tint = colors.surface,
                    size = 12.dp
                )
            }
        }
    }
}

@Composable
fun YukiTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 6,
    minHeight: Dp = 46.dp,
    keyboardType: KeyboardType = KeyboardType.Text,
    showClearButton: Boolean = true
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .clip(YukiThemeTokens.shapes.inputField)
            .background(colors.shell)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top
    ) {
        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = typo.body14,
                    color = colors.textSecondary
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                maxLines = maxLines,
                textStyle = typo.body14.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(colors.primary),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (showClearButton && value.isNotEmpty() && singleLine) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(colors.textSecondary.copy(alpha = 0.28f))
                    .clickable { onValueChange("") },
                contentAlignment = Alignment.Center
            ) {
                AppIcon(
                    name = YukiIconName.CLOSE_X,
                    contentDescription = "Clear",
                    tint = colors.surface,
                    size = 12.dp
                )
            }
        }
    }
}

@Composable
fun YukiOutlinedField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: YukiIconName? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    isError: Boolean = false,
    supportingText: String? = null,
    readOnly: Boolean = false
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label, style = typo.support12) },
        placeholder = if (placeholder.isNotBlank()) {
            { Text(text = placeholder, style = typo.body16, color = colors.textSecondary) }
        } else null,
        leadingIcon = if (leadingIcon != null) {
            {
                AppIcon(
                    name = leadingIcon,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    size = 20.dp
                )
            }
        } else null,
        trailingIcon = trailingIcon,
        singleLine = singleLine,
        readOnly = readOnly,
        isError = isError,
        supportingText = if (!supportingText.isNullOrBlank()) {
            { Text(text = supportingText, style = typo.support12) }
        } else null,
        textStyle = typo.body16.copy(color = colors.textPrimary),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = YukiThemeTokens.shapes.inputField,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colors.primary,
            unfocusedBorderColor = colors.outline,
            focusedContainerColor = colors.surface,
            unfocusedContainerColor = colors.surface,
            focusedLabelColor = colors.primary,
            unfocusedLabelColor = colors.textSecondary,
            cursorColor = colors.primary,
            errorBorderColor = colors.pink,
            errorLabelColor = colors.pink
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = YukiThemeTokens.dimens.inputFieldHeight)
    )
}

/**
 * 5b. YukiPinBoxes (S-VR4 / S-VR4b):
 * 4 x 48x56dp Shell boxes r=10dp, 12dp gap, masked dot or digit, shake on error (3 cycles 250ms)
 */
@Composable
fun YukiPinBoxes(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    errorSignal: Int = 0,
    masked: Boolean = true,
    autoFocus: Boolean = true,
    onComplete: (String) -> Unit = {}
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val focusRequester = remember { FocusRequester() }
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(autoFocus) {
        if (autoFocus) {
            delay(100L)
            runCatching { focusRequester.requestFocus() }
        }
    }

    LaunchedEffect(errorSignal) {
        if (errorSignal > 0) {
            val pattern = listOf(-12f, 12f, -10f, 10f, -6f, 6f, 0f)
            pattern.forEach { target ->
                shakeOffset.animateTo(target, tween(durationMillis = 36, easing = FastOutSlowInEasing))
            }
        }
    }

    Box(
        modifier = modifier.offset(x = shakeOffset.value.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(4) { index ->
                val filled = index < value.length
                val focused = index == value.length.coerceAtMost(3)
                Box(
                    modifier = Modifier
                        .size(width = 48.dp, height = 56.dp)
                        .clip(YukiThemeTokens.shapes.pinBox)
                        .background(colors.shell)
                        .border(
                            width = if (focused || filled) 1.5.dp else 1.dp,
                            color = if (errorSignal > 0 && value.isNotEmpty()) colors.pink
                            else if (focused) colors.primary
                            else colors.outline,
                            shape = YukiThemeTokens.shapes.pinBox
                        )
                        .testTag("pin_box_$index"),
                    contentAlignment = Alignment.Center
                ) {
                    if (filled) {
                        if (masked) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .background(colors.textPrimary, CircleShape)
                            )
                        } else {
                            Text(
                                text = value[index].toString(),
                                style = typo.title20,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }
        }

        // Hidden input overlaying the PIN boxes with full hit target bounds
        BasicTextField(
            value = value,
            onValueChange = { raw ->
                val digits = raw.filter { it.isDigit() }.take(4)
                onValueChange(digits)
                if (digits.length == 4) {
                    onComplete(digits)
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.NumberPassword,
                imeAction = ImeAction.Done
            ),
            decorationBox = {},
            modifier = Modifier
                .matchParentSize()
                .alpha(0f)
                .focusRequester(focusRequester)
                .testTag("pin_hidden_input")
        )
    }
}

/**
 * 6 & 7. YukiSettingsGroup / YukiSettingsRow / YukiSwitch
 */
@Composable
fun YukiSettingsGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = YukiThemeTokens.colors
    Surface(
        shape = YukiThemeTokens.shapes.card,
        color = colors.surface,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            content = content
        )
    }
}

@Composable
fun YukiSettingsRow(
    label: String,
    modifier: Modifier = Modifier,
    icon: YukiIconName? = null,
    value: String? = null,
    valueColor: Color = YukiThemeTokens.colors.textSecondary,
    labelColor: Color = YukiThemeTokens.colors.textPrimary,
    showChevron: Boolean = true,
    showDivider: Boolean = false,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = dimens.settingsRowHeight)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(horizontal = dimens.screenMargin, vertical = 12.dp),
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
            Text(
                text = label,
                style = typo.body16,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (!value.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = value,
                    style = typo.body14,
                    color = valueColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (trailing != null) {
                Spacer(modifier = Modifier.width(8.dp))
                trailing()
            } else if (showChevron && onClick != null) {
                Spacer(modifier = Modifier.width(6.dp))
                AppIcon(
                    name = YukiIconName.CHEVRON_RIGHT,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    size = 14.dp
                )
            }
        }
        if (showDivider) {
            HorizontalDivider(
                thickness = 0.5.dp,
                color = colors.divider,
                modifier = Modifier.padding(start = if (icon != null) 54.dp else dimens.screenMargin)
            )
        }
    }
}

@Composable
fun YukiSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = YukiThemeTokens.colors
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = YukiWhite,
            checkedTrackColor = colors.primary,
            checkedBorderColor = colors.primary,
            uncheckedThumbColor = YukiWhite,
            uncheckedTrackColor = colors.switchOffTrack,
            uncheckedBorderColor = colors.switchOffTrack
        ),
        modifier = modifier
    )
}

/**
 * 8. YukiDialog (§3.5 & §4)
 */
@Composable
fun YukiDialog(
    onDismissRequest: () -> Unit,
    title: String? = null,
    message: String? = null,
    confirmText: String = "Confirm",
    cancelText: String? = "Cancel",
    onConfirm: () -> Unit,
    isDestructive: Boolean = false,
    isLoading: Boolean = false,
    confirmEnabled: Boolean = true,
    content: @Composable (ColumnScope.() -> Unit)? = null
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.scrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest
                )
                .imePadding()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = YukiThemeTokens.shapes.dialog,
                color = colors.surface,
                modifier = Modifier
                    .widthIn(max = dimens.dialogMaxWidth)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                Column(
                    modifier = Modifier.padding(dimens.dialogInnerPadding),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!title.isNullOrBlank()) {
                        Text(
                            text = title,
                            style = typo.heading17,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    if (!message.isNullOrBlank()) {
                        Text(
                            text = message,
                            style = typo.body16.copy(fontWeight = FontWeight.Normal),
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                    if (content != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        content()
                    }
                    Spacer(modifier = Modifier.height(22.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (!cancelText.isNullOrBlank()) {
                            YukiSoftButton(
                                text = cancelText,
                                onClick = onDismissRequest,
                                height = dimens.dialogButtonHeight,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (isDestructive) {
                            Button(
                                onClick = onConfirm,
                                enabled = confirmEnabled && !isLoading,
                                shape = YukiThemeTokens.shapes.pill,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.pink,
                                    contentColor = YukiWhite
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = dimens.dialogButtonHeight)
                            ) {
                                Text(
                                    text = confirmText,
                                    style = typo.body16.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1
                                )
                            }
                        } else {
                            YukiPrimaryButton(
                                text = confirmText,
                                onClick = onConfirm,
                                enabled = confirmEnabled,
                                isLoading = isLoading,
                                height = dimens.dialogButtonHeight,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 9. YukiBottomSheet & YukiDarkSheet
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YukiBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = YukiThemeTokens.colors
    val dimens = YukiThemeTokens.dimens

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        shape = YukiThemeTokens.shapes.bottomSheetTop,
        containerColor = colors.surface,
        contentColor = colors.textPrimary,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .size(width = dimens.sheetDragHandleWidth, height = dimens.sheetDragHandleHeight)
                    .clip(CircleShape)
                    .background(colors.divider)
            )
        },
        modifier = modifier.widthIn(max = dimens.sheetMaxWidth),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YukiDarkSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = YukiThemeTokens.colors
    val dimens = YukiThemeTokens.dimens

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        shape = YukiThemeTokens.shapes.bottomSheetTop,
        containerColor = colors.charcoal,
        contentColor = colors.onDarkPrimary,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .size(width = dimens.sheetDragHandleWidth, height = dimens.sheetDragHandleHeight)
                    .clip(CircleShape)
                    .background(colors.darkOutline)
            )
        },
        modifier = modifier.widthIn(max = dimens.sheetMaxWidth),
        content = content
    )
}

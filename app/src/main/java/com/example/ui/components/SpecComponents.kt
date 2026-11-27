package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.model.Moment
import com.example.ui.theme.*
import kotlinx.coroutines.launch

// ============================================================================
// §6 Reusable Component Catalogue — Navigation, Feed, Primitives & Onboarding
// ============================================================================

enum class PrimaryButtonVariant {
    CYAN, PURPLE
}

data class BottomTabItemSpec(
    val id: String,
    val label: String,
    val iconName: YukiIconName,
    val activeIconName: YukiIconName = iconName,
    val activeLabelColor: Color = SpecNavy,
    val badgeCount: Int = 0,
    val showDot: Boolean = false,
    val activePillText: String? = null
)

/** §4 & §6: TabBadge (red circle digits or red "..." pill or 8dp red dot) */
@Composable
fun TabBadge(
    count: Int = 0,
    showDot: Boolean = false,
    pillText: String? = null,
    modifier: Modifier = Modifier
) {
    when {
        !pillText.isNullOrBlank() -> {
            Box(
                modifier = modifier
                    .defaultMinSize(minWidth = 20.dp, minHeight = 14.dp)
                    .clip(CircleShape)
                    .background(SpecRed)
                    .padding(horizontal = 5.dp, vertical = 1.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = pillText,
                    style = YukiThemeTokens.typography.badge10.copy(fontSize = 9.sp),
                    color = Color.White,
                    maxLines = 1
                )
            }
        }
        count > 0 -> {
            val label = if (count > 99) "99+" else count.toString()
            Box(
                modifier = modifier
                    .defaultMinSize(minWidth = 15.dp, minHeight = 15.dp)
                    .clip(CircleShape)
                    .background(SpecRed)
                    .padding(horizontal = if (label.length > 1) 4.dp else 0.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = YukiThemeTokens.typography.badge10,
                    color = Color.White,
                    maxLines = 1
                )
            }
        }
        showDot -> {
            Box(
                modifier = modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(SpecRed)
            )
        }
    }
}

/** §4 & §6: 5-Tab Bottom Navigation Bar (52dp + safe-area, white, hairline, icon crossfade) */
@Composable
fun BottomTabBar(
    items: List<BottomTabItemSpec>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SpecBg,
        tonalElevation = 0.dp,
        shadowElevation = 6.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(thickness = 0.5.dp, color = SpecCardBorder)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(54.dp)
                    .padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = item.id == selectedId
                    val scale by animateFloatAsState(
                        targetValue = if (selected) 1f else 0.96f,
                        animationSpec = tween(160),
                        label = "tab_scale_${item.id}"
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
                            AppIcon(
                                name = if (selected) item.activeIconName else item.iconName,
                                contentDescription = item.label,
                                variant = if (selected) IconVariant.ACTIVE else IconVariant.INACTIVE,
                                tint = if (selected) null else SpecSlate,
                                size = 24.dp,
                                modifier = Modifier.scale(scale)
                            )
                            val badgeMod = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 5.dp, y = (-2).dp)
                            if (selected && !item.activePillText.isNullOrBlank()) {
                                TabBadge(pillText = item.activePillText, modifier = badgeMod)
                            } else if (item.badgeCount > 0 || item.showDot) {
                                TabBadge(
                                    count = item.badgeCount,
                                    showDot = item.showDot,
                                    modifier = badgeMod
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            fontFamily = PoppinsFontFamily,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) item.activeLabelColor else SpecSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 12.sp
                        )
                    }
                }
            }
        }
    }
}

/** §5.1 & §6: CoinPill (32dp height, #F4F5FA fill, 20dp single gold coin, 15dp/700 value, 16dp orange '+') */
@Composable
fun CoinPill(
    balance: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = Color(0xFFF4F5FA),
        modifier = modifier
            .heightIn(min = 32.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(start = 6.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIcon(
                name = YukiIconName.GOLD_COIN_SINGLE,
                contentDescription = "Gold coins",
                size = 20.dp
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = balance,
                fontFamily = FigtreeFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = SpecTextPrimaryDark,
                maxLines = 1
            )
            Spacer(modifier = Modifier.width(6.dp))
            AppIcon(
                name = YukiIconName.FEED_PLUS_ORANGE,
                contentDescription = "Top up Gold",
                size = 16.dp
            )
        }
    }
}

/** §5.1 & §6: HexShortcut (50dp hexagon icon + 11dp navy label + optional 8dp red dot) */
@Composable
fun HexShortcut(
    label: String,
    ringBrush: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showRedDot: Boolean = false,
    showCrownTopLeft: Boolean = false,
    innerContent: @Composable BoxScope.() -> Unit
) {
    Column(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(56.dp),
            contentAlignment = Alignment.Center
        ) {
            HexShortcutFrame(ringBrush = ringBrush, size = 50.dp, content = innerContent)
            if (showCrownTopLeft) {
                AppIcon(
                    name = YukiIconName.FEED_CROWN,
                    contentDescription = null,
                    size = 18.dp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 1.dp, y = 0.dp)
                )
            }
            if (showRedDot) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-3).dp, y = 3.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(SpecRed)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontFamily = PoppinsFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
            color = SpecNavy,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** §5.1 & §6: VerifiedBadge (14dp purple circle + white check) */
@Composable
fun VerifiedBadge(
    size: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    AppIcon(
        name = YukiIconName.FEED_VERIFIED,
        contentDescription = "Verified",
        size = size,
        modifier = modifier
    )
}

/** §5.1 & §6: FollowPill (56x24dp cyan horizontal gradient or muted Following state) */
@Composable
fun FollowPill(
    isFollowing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 56.dp, minHeight = 24.dp)
            .clip(CircleShape)
            .then(
                if (isFollowing) {
                    Modifier.background(SpecFieldFill)
                } else {
                    Modifier.background(YukiFollowPillGradient)
                }
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isFollowing) "Following" else "Follow",
            fontFamily = PoppinsFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isFollowing) SpecSlate else SpecNavy,
            maxLines = 1
        )
    }
}

/** §5.1 & §6: CarouselCounter ("1/16" dark translucent pill) */
@Composable
fun CarouselCounter(
    current: Int,
    total: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(22.dp)
            .clip(CircleShape)
            .background(Color(0xBF141932))
            .padding(horizontal = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$current/$total",
            fontFamily = PoppinsFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            maxLines = 1
        )
    }
}

/** §5.1 & §6: PostActionBar (overlay or flat light mode for text posts) */
@Composable
fun PostActionBar(
    momentId: String,
    isLiked: Boolean,
    likeCountText: String,
    commentsCount: Int,
    reactionCount: Int,
    hasReacted: Boolean,
    isSaved: Boolean,
    onOverlay: Boolean,
    onLike: () -> Unit,
    onComment: () -> Unit,
    onReact: () -> Unit,
    onShare: () -> Unit,
    onBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentTint = if (onOverlay) Color.White else SpecNavy
    val heartScale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val textShadow = if (onOverlay) {
        Shadow(color = Color(0x99000000), offset = Offset(0f, 1f), blurRadius = 4f)
    } else null

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .defaultMinSize(minHeight = 36.dp)
                .clickable {
                    scope.launch {
                        heartScale.snapTo(1f)
                        heartScale.animateTo(1.2f, tween(75))
                        heartScale.animateTo(1f, tween(75))
                    }
                    onLike()
                }
                .padding(end = 10.dp)
                .testTag("home_like_button_$momentId")
        ) {
            AppIcon(
                name = if (isLiked) YukiIconName.FEED_HEART_RED else YukiIconName.FEED_HEART_OUTLINE,
                contentDescription = if (isLiked) "Unlike" else "Like",
                tint = if (isLiked) null else contentTint,
                size = 22.dp,
                modifier = Modifier.scale(heartScale.value)
            )
            if (likeCountText.isNotBlank()) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = likeCountText,
                    fontFamily = PoppinsFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = contentTint,
                    style = androidx.compose.ui.text.TextStyle(shadow = textShadow)
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .defaultMinSize(minHeight = 36.dp)
                .clickable(onClick = onComment)
                .padding(horizontal = 6.dp)
                .testTag("home_comment_button_$momentId")
        ) {
            AppIcon(
                name = YukiIconName.FEED_COMMENT,
                contentDescription = "Comments",
                tint = contentTint,
                size = 21.dp
            )
            if (commentsCount > 0) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = formatCompactCount(commentsCount),
                    fontFamily = PoppinsFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = contentTint,
                    style = androidx.compose.ui.text.TextStyle(shadow = textShadow)
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .defaultMinSize(minHeight = 36.dp)
                .clickable(onClick = onReact)
                .padding(horizontal = 6.dp)
                .testTag("home_react_button_$momentId")
        ) {
            AppIcon(
                name = YukiIconName.FEED_REACTION_SPARKLE,
                contentDescription = "Sparkle reaction",
                tint = if (hasReacted) SpecCyan else contentTint,
                size = 21.dp
            )
            if (reactionCount > 0) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = formatCompactCount(reactionCount),
                    fontFamily = PoppinsFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = contentTint,
                    style = androidx.compose.ui.text.TextStyle(shadow = textShadow)
                )
            }
        }

        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 36.dp, minHeight = 36.dp)
                .clickable(onClick = onShare)
                .padding(horizontal = 6.dp)
                .testTag("home_share_button_$momentId"),
            contentAlignment = Alignment.Center
        ) {
            AppIcon(
                name = YukiIconName.FEED_SEND,
                contentDescription = "Share post",
                tint = contentTint,
                size = 20.dp
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 36.dp, minHeight = 36.dp)
                .clickable(onClick = onBookmark)
                .testTag("home_save_button_$momentId"),
            contentAlignment = Alignment.CenterEnd
        ) {
            AppIcon(
                name = if (isSaved) YukiIconName.FEED_BOOKMARK_FILLED else YukiIconName.FEED_BOOKMARK,
                contentDescription = if (isSaved) "Remove bookmark" else "Bookmark post",
                tint = if (isSaved) (if (onOverlay) Color.White else SpecNavy) else contentTint,
                size = 21.dp
            )
        }
    }
}

/** §5.1 & §6: PostCard matching S1 exact geometry */
@Composable
fun PostCard(
    moment: Moment,
    onAuthorClick: () -> Unit,
    onFollowClick: () -> Unit,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onReactClick: () -> Unit,
    onShareClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onKebabClick: () -> Unit,
    showFollowPill: Boolean = !moment.isFollowingAuthor,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val mediaItems = remember(moment.imageUrl, moment.imageUrls) {
        if (moment.imageUrls.isNotEmpty()) {
            moment.imageUrls
        } else {
            moment.imageUrl.split(",").map { it.trim() }.filter { it.isNotBlank() }
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SpecBg,
        border = BorderStroke(1.dp, SpecCardBorder),
        shadowElevation = 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 11.dp)
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = SpecShadowLavender,
                spotColor = SpecShadowLavender
            )
            .testTag("home_post_card_${moment.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Card header (~44dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onAuthorClick),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    YukiAvatar(
                        imageUrl = moment.userAvatar,
                        name = moment.userName,
                        size = 38.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = moment.userName,
                        fontFamily = PoppinsFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SpecNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (moment.isVerified || moment.isFollowingAuthor) {
                        Spacer(modifier = Modifier.width(5.dp))
                        VerifiedBadge(size = 14.dp)
                    }
                }
                if (showFollowPill) {
                    FollowPill(
                        isFollowing = moment.isFollowingAuthor,
                        onClick = onFollowClick,
                        modifier = Modifier.testTag("home_follow_button_${moment.id}")
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                IconButton(
                    onClick = onKebabClick,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("home_post_kebab_${moment.id}")
                ) {
                    AppIcon(
                        name = YukiIconName.FEED_KEBAB,
                        contentDescription = "Post options",
                        tint = SpecLavGrey,
                        size = 18.dp
                    )
                }
            }

            // Media (~1.04:1 w:h aspect, 16dp radius, inset 4dp inside card)
            if (mediaItems.isNotEmpty()) {
                val pagerState = rememberPagerState(pageCount = { mediaItems.size })
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                        .aspectRatio(1.04f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(SpecBubbleRecv)
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        val url = mediaItems[page]
                        val resId = parseBundledDrawableRes(url)
                        if (resId != null) {
                            Image(
                                painter = painterResource(id = resId),
                                contentDescription = moment.caption.ifBlank { "Feed image" },
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(url)
                                    .crossfade(180)
                                    .build(),
                                contentDescription = moment.caption.ifBlank { "Feed image" },
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    // Top-right counter ONLY when multiple images (>1)
                    if (mediaItems.size > 1) {
                        CarouselCounter(
                            current = pagerState.currentPage + 1,
                            total = mediaItems.size,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 10.dp, end = 10.dp)
                                .testTag("home_photo_counter_${moment.id}")
                        )
                    }

                    // Bottom gradient scrim + white overlay action icons
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(68.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0x88000000))
                                )
                            )
                    )
                    PostActionBar(
                        momentId = moment.id,
                        isLiked = moment.isLiked,
                        likeCountText = if (moment.likeCount > 0) formatCompactCount(moment.likeCount) else "",
                        commentsCount = moment.commentsCount,
                        reactionCount = moment.reactionCount,
                        hasReacted = moment.hasReacted,
                        isSaved = moment.isSaved,
                        onOverlay = true,
                        onLike = onLikeClick,
                        onComment = onCommentClick,
                        onReact = onReactClick,
                        onShare = onShareClick,
                        onBookmark = onBookmarkClick,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }

            // Below media metadata & caption
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                if (moment.likeCount > 0) {
                    val avatars = if (moment.likerAvatars.isNotEmpty()) {
                        moment.likerAvatars.take(3)
                    } else {
                        listOf(moment.userAvatar, "", "").take(3)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.width((20 + (avatars.size - 1) * 14).dp)) {
                            avatars.forEachIndexed { idx, av ->
                                Box(
                                    modifier = Modifier
                                        .offset(x = (idx * 14).dp)
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                        .padding(1.5.dp)
                                ) {
                                    YukiAvatar(
                                        imageUrl = av,
                                        name = moment.userName,
                                        size = 17.dp
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${formatCompactCount(moment.likeCount)} Liked",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal,
                            color = SpecSlate
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                }

                if (moment.caption.isNotBlank()) {
                    Text(
                        text = moment.caption,
                        fontFamily = PoppinsFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SpecNavy
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                if (mediaItems.isEmpty()) {
                    PostActionBar(
                        momentId = moment.id,
                        isLiked = moment.isLiked,
                        likeCountText = if (moment.likeCount > 0) formatCompactCount(moment.likeCount) else "",
                        commentsCount = moment.commentsCount,
                        reactionCount = moment.reactionCount,
                        hasReacted = moment.hasReacted,
                        isSaved = moment.isSaved,
                        onOverlay = false,
                        onLike = onLikeClick,
                        onComment = onCommentClick,
                        onReact = onReactClick,
                        onShare = onShareClick,
                        onBookmark = onBookmarkClick,
                        modifier = Modifier
                            .padding(vertical = 4.dp)
                            .testTag("home_text_post_actions_${moment.id}")
                    )
                }

                Text(
                    text = formatRelativeShort(moment.timestamp),
                    fontFamily = PoppinsFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = SpecSlate
                )
            }
        }
    }
}

/** §6: PrimaryButton (cyan | purple) */
@Composable
fun PrimaryButton(
    text: String,
    variant: PrimaryButtonVariant,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    trailingIcon: YukiIconName? = null
) {
    val bgColor = when {
        !enabled && variant == PrimaryButtonVariant.CYAN -> SpecDisabledCyan
        !enabled && variant == PrimaryButtonVariant.PURPLE -> SpecPurple.copy(alpha = 0.42f)
        variant == PrimaryButtonVariant.CYAN -> SpecCyan
        else -> SpecPurple
    }
    val height = if (variant == PrimaryButtonVariant.PURPLE) 48.dp else 46.dp
    Surface(
        shape = CircleShape,
        color = bgColor,
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .clickable(enabled = enabled && !isLoading, onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(0.5.dp, Color.White.copy(alpha = 0.08f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = text,
                        fontFamily = PoppinsFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    if (trailingIcon != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        AppIcon(
                            name = trailingIcon,
                            contentDescription = null,
                            tint = Color.White,
                            size = 18.dp
                        )
                    }
                }
            }
        }
    }
}

/** §5.2 & §6: FloatingLabelField ("Your Name" floating inside top border) */
@Composable
fun FloatingLabelField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: YukiIconName,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    isError: Boolean = false,
    inputModifier: Modifier = Modifier
) {
    val borderColor = if (isError) SpecRed else SpecPurpleBorder
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(45.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIcon(
                name = leadingIcon,
                contentDescription = null,
                tint = Color(0xFF8A86B8),
                size = 20.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty() && placeholder.isNotBlank()) {
                    Text(
                        text = placeholder,
                        fontFamily = PoppinsFontFamily,
                        fontSize = 15.sp,
                        color = SpecLavGrey
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = YukiThemeTokens.typography.listTitle15.copy(
                        color = SpecNavy,
                        fontWeight = FontWeight.Medium
                    ),
                    cursorBrush = SolidColor(SpecPurple),
                    modifier = inputModifier.fillMaxWidth()
                )
            }
        }
        // Top-border floating label chip
        Text(
            text = label,
            fontFamily = PoppinsFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
            color = if (isError) SpecRed else SpecLavGrey,
            modifier = Modifier
                .padding(start = 14.dp)
                .offset(y = (-8).dp)
                .background(Color.White)
                .padding(horizontal = 5.dp)
        )
    }
}

/** §5.2 & §6: GenderCard (115x93dp, 11dp radius, illustrated chibi avatar, animated purple check) */
@Composable
fun GenderCard(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) SpecPurple else Color(0xFFE6E3F3),
        animationSpec = tween(150),
        label = "gender_border"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) SpecPurpleSelectedBg else Color.White,
        animationSpec = tween(150),
        label = "gender_bg"
    )

    Box(
        modifier = modifier
            .height(93.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(bgColor)
            .border(if (selected) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(11.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(16.dp)
                .clip(CircleShape)
                .background(if (selected) SpecPurple else Color.Transparent)
                .then(
                    if (!selected) Modifier.border(1.dp, SpecPurpleAgeBorder, CircleShape)
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                AppIcon(
                    name = YukiIconName.CHECK,
                    contentDescription = null,
                    tint = Color.White,
                    size = 10.dp
                )
            }
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            GenderAvatarIllustration(gender = label, size = 44.dp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                fontFamily = PoppinsFontFamily,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = SpecNavy,
                maxLines = 1
            )
        }
    }
}

/** §5.2 & §6: SelectField (40dp height, 11dp radius, #D7D0F0 border, chevron down) */
@Composable
fun SelectField(
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(11.dp),
        color = Color.White,
        border = BorderStroke(1.dp, SpecPurpleAgeBorder),
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = value,
                fontFamily = PoppinsFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = SpecNavy
            )
            AppIcon(
                name = YukiIconName.CHEVRON_DOWN,
                contentDescription = "Select option",
                tint = SpecLavGrey,
                size = 16.dp
            )
        }
    }
}

/** §6: Toggle (47x29dp / 49x29dp animated switch with cyan ON track + white knob) */
@Composable
fun Toggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) SpecCyan else Color(0xFFE1E3E8),
        animationSpec = tween(200),
        label = "toggle_track"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 21.dp else 3.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "toggle_knob"
    )

    Box(
        modifier = modifier
            .size(width = 48.dp, height = 29.dp)
            .clip(CircleShape)
            .background(if (enabled) trackColor else trackColor.copy(alpha = 0.5f))
            .clickable(enabled = enabled) { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(23.dp)
                .shadow(1.5.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White)
                .then(
                    if (checked) Modifier.border(1.5.dp, SpecCyan, CircleShape) else Modifier
                )
        )
    }
}

/** §6 & §10.1: EmptyState & Skeleton */
@Composable
fun EmptyState(
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    YukiEmptyState(
        message = message,
        actionText = actionLabel,
        onAction = onAction,
        modifier = modifier
    )
}

@Composable
fun Skeleton(
    rows: Int = 5,
    modifier: Modifier = Modifier
) {
    YukiShimmerList(rowCount = rows, modifier = modifier)
}

fun formatCompactCount(value: Int): String {
    return when {
        value >= 1_000_000 -> String.format("%.1fM", value / 1_000_000f).replace(".0M", "M")
        value >= 10_000 -> String.format("%.1fK", value / 1_000f).replace(".0K", "K")
        value >= 1_000 -> String.format("%.1fK", value / 1_000f).replace(".0K", "K")
        else -> value.toString()
    }
}

fun formatRelativeShort(timestampMs: Long): String {
    val diff = (System.currentTimeMillis() - timestampMs).coerceAtLeast(0L)
    val mins = diff / 60_000L
    val hours = diff / 3_600_000L
    val days = diff / 86_400_000L
    return when {
        mins < 1 -> "Just now"
        mins < 60 -> "${mins}m ago"
        hours < 24 -> "${hours}h ago"
        else -> "${days}d ago"
    }
}

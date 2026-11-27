package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * S1 — 雪 YUKI Home Feed Screen (§5.1).
 * Exact light layout:
 * - Top Header: 46dp avatar | CoinPill | Mystery Society cover badge | Events star
 * - 3-Column HexShortcut Row: Ranking (crown top-left) | Tasks (red dot) | Friends
 * - Feed: PostCards (carousel counter, FollowPill, white overlay actions, 3-avatar Liked row, caption, timestamp)
 * - Loading Skeleton / Error Retry / Compact Empty states preserved cleanly.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeFeedScreen(
    currentUser: User?,
    contacts: List<Contact>,
    conversations: List<Conversation>,
    stories: List<Story>,
    voiceRooms: List<VoiceRoom>,
    moments: List<Moment>,
    calls: List<CallRecord>,
    onConversationClick: (Conversation) -> Unit,
    onSeeAllChats: () -> Unit,
    onVoiceRoomClick: (VoiceRoom) -> Unit,
    onSeeAllVoiceRooms: () -> Unit,
    onSeeAllMoments: () -> Unit,
    onOpenUserProfile: (String) -> Unit,
    onAddStoryClick: () -> Unit,
    onViewStoryClick: (Story) -> Unit,
    onOpenCalls: () -> Unit,
    onOpenAddContact: () -> Unit,
    onOpenQrScanner: () -> Unit,
    onCreateVoiceRoom: () -> Unit,
    onCreateMoment: () -> Unit,
    modifier: Modifier = Modifier,
    commentsMap: Map<String, List<MomentComment>> = emptyMap(),
    onOpenContacts: () -> Unit = onOpenAddContact,
    onLikeMoment: (String) -> Unit = {},
    onReactMoment: (String) -> Unit = {},
    onSaveMoment: (String) -> Unit = {},
    onAddComment: (momentId: String, text: String) -> Unit = { _, _ -> },
    onFollowToggle: (String) -> Unit = {},
    onDeleteOwnMoment: (String) -> Unit = {},
    onOpenWallet: () -> Unit = {},
    onOpenRanking: () -> Unit = {},
    onOpenTasks: () -> Unit = {},
    onOpenEvents: () -> Unit = {},
    onOpenMysterySociety: () -> Unit = {},
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: (() -> Unit)? = null,
    coinBalance: Int? = null,
    pendingTasksCount: Int = 0,
    verifiedUserIds: Set<String> = emptySet(),
    @Suppress("UNUSED_PARAMETER")
    onRepostMoment: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val typo = YukiThemeTokens.typography

    var activeCommentMomentId by remember { mutableStateOf<String?>(null) }
    var activeOptionsMoment by remember { mutableStateOf<Moment?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }

    val balanceText = when {
        isLoading || coinBalance == null -> "—"
        else -> formatCompactCount(coinBalance)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpecBg)
    ) {
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                scope.launch {
                    isRefreshing = true
                    delay(450L)
                    isRefreshing = false
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("home_feed_list"),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. S1 Top Header Bar
                item(key = "home_header") {
                    S1TopHeader(
                        currentUser = currentUser,
                        balanceText = balanceText,
                        onAvatarClick = { onOpenUserProfile("self") },
                        onCoinsClick = onOpenWallet,
                        onMysterySocietyClick = onOpenMysterySociety,
                        onEventsClick = onOpenEvents,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                    )
                }

                // 2. S1 3-Column Rounded-Hexagon Shortcut Row (Ranking | Tasks | Friends)
                item(key = "home_shortcuts") {
                    S1ShortcutsRow(
                        pendingTasksCount = pendingTasksCount,
                        onRankingClick = onOpenRanking,
                        onTasksClick = onOpenTasks,
                        onFriendsClick = onOpenContacts,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .padding(horizontal = 20.dp)
                    )
                }

                // 3. Feed States: Cached/Populated Posts | Loading Skeleton | Error | Empty
                when {
                    moments.isNotEmpty() -> {
                        items(moments, key = { it.id }) { moment ->
                            val momentComments = commentsMap[moment.id].orEmpty()
                            val effectiveCommentCount = maxOf(moment.commentsCount, momentComments.size)
                            val enrichedMoment = moment.copy(
                                commentsCount = effectiveCommentCount,
                                isVerified = moment.isVerified || (moment.userId in verifiedUserIds)
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 600.dp)
                            ) {
                                PostCard(
                                    moment = enrichedMoment,
                                    onAuthorClick = { onOpenUserProfile(moment.userId) },
                                    onFollowClick = { onFollowToggle(moment.userId) },
                                    onLikeClick = { onLikeMoment(moment.id) },
                                    onCommentClick = { activeCommentMomentId = moment.id },
                                    onReactClick = { onReactMoment(moment.id) },
                                    onShareClick = {
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, "${moment.userName} on Yuki: ${moment.caption}")
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Share post"))
                                    },
                                    onBookmarkClick = { onSaveMoment(moment.id) },
                                    onKebabClick = { activeOptionsMoment = moment },
                                    showFollowPill = moment.userId != currentUser?.id
                                )
                            }
                        }
                    }

                    isLoading -> {
                        item(key = "home_feed_skeleton") {
                            Skeleton(
                                rows = 5,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 600.dp)
                                    .testTag("home_feed_skeleton")
                            )
                        }
                    }

                    !errorMessage.isNullOrBlank() -> {
                        item(key = "home_feed_error") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SpecFieldFill,
                                border = BorderStroke(1.dp, SpecCardBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 600.dp)
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                                    .testTag("home_feed_error")
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = errorMessage,
                                        fontFamily = PoppinsFontFamily,
                                        fontSize = 14.sp,
                                        color = SpecNavy,
                                        textAlign = TextAlign.Center
                                    )
                                    if (onRetry != null) {
                                        YukiOutlineButton(text = "Retry", onClick = onRetry)
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        item(key = "home_feed_empty") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 600.dp)
                                    .padding(horizontal = 24.dp, vertical = 20.dp)
                                    .testTag("home_feed_empty"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "No posts yet. Share your first moment.",
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 14.sp,
                                    color = SpecSlate,
                                    textAlign = TextAlign.Center
                                )
                                TextButton(
                                    onClick = onCreateMoment,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("home_empty_share_moment")
                                ) {
                                    Text(
                                        text = "Share Moment",
                                        fontFamily = PoppinsFontFamily,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SpecCyan
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Kebab Options Bottom Sheet
    activeOptionsMoment?.let { target ->
        SpecBottomSheet(onDismiss = { activeOptionsMoment = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Post Actions",
                    fontFamily = NunitoFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecNavy,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                SettingsRow(
                    title = if (target.isSaved) "Remove Bookmark" else "Bookmark Post",
                    leadingIcon = if (target.isSaved) YukiIconName.FEED_BOOKMARK_FILLED else YukiIconName.FEED_BOOKMARK,
                    onClick = {
                        onSaveMoment(target.id)
                        activeOptionsMoment = null
                    }
                )
                SettingsRow(
                    title = "View ${target.userName}'s Profile",
                    leadingIcon = YukiIconName.USER_OUTLINE,
                    onClick = {
                        onOpenUserProfile(target.userId)
                        activeOptionsMoment = null
                    }
                )
                if (target.userId == currentUser?.id) {
                    SettingsRow(
                        title = "Delete Post",
                        leadingIcon = YukiIconName.DELETE_OUTLINE,
                        onClick = {
                            onDeleteOwnMoment(target.id)
                            activeOptionsMoment = null
                        }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    // Comment Bottom Sheet
    val activeCommentMoment = remember(activeCommentMomentId, moments) {
        activeCommentMomentId?.let { id -> moments.find { it.id == id } }
    }
    activeCommentMoment?.let { targetMoment ->
        val comments = commentsMap[targetMoment.id] ?: emptyList()
        var newCommentText by remember(targetMoment.id) { mutableStateOf("") }

        SpecBottomSheet(onDismiss = { activeCommentMomentId = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
                    .imePadding()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Comments (${maxOf(targetMoment.commentsCount, comments.size)})",
                        fontFamily = NunitoFontFamily,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = SpecNavy,
                        modifier = Modifier.weight(1f)
                    )
                    YukiTextAction(
                        text = "Moments",
                        onClick = {
                            activeCommentMomentId = null
                            onSeeAllMoments()
                        },
                        color = SpecCyan
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                if (comments.isEmpty()) {
                    EmptyState(
                        message = "No comments yet — start the conversation",
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(comments, key = { it.id }) { comment ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                YukiAvatar(
                                    imageUrl = comment.userAvatar,
                                    name = comment.userName,
                                    size = 34.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = comment.userName,
                                        style = typo.support12.copy(fontWeight = FontWeight.SemiBold),
                                        color = SpecNavy
                                    )
                                    Text(
                                        text = comment.text,
                                        style = typo.body14,
                                        color = SpecNavy
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    YukiTextField(
                        value = newCommentText,
                        onValueChange = { newCommentText = it },
                        placeholder = "Add a comment…",
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_comment_input")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            val trimmed = newCommentText.trim()
                            if (trimmed.isNotEmpty()) {
                                onAddComment(targetMoment.id, trimmed)
                                newCommentText = ""
                            }
                        },
                        enabled = newCommentText.isNotBlank(),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (newCommentText.isNotBlank()) SpecCyan else SpecFieldFill)
                            .testTag("home_comment_send")
                    ) {
                        AppIcon(
                            name = YukiIconName.FEED_SEND,
                            contentDescription = "Post comment",
                            tint = if (newCommentText.isNotBlank()) Color.White else SpecLavGrey,
                            size = 19.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun S1TopHeader(
    currentUser: User?,
    balanceText: String,
    onAvatarClick: () -> Unit,
    onCoinsClick: () -> Unit,
    onMysterySocietyClick: () -> Unit,
    onEventsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .statusBarsPadding()
            .displayCutoutPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .clickable(onClick = onAvatarClick)
                .testTag("home_avatar_button"),
            contentAlignment = Alignment.Center
        ) {
            YukiAvatar(
                imageUrl = currentUser?.avatarUrl ?: "",
                name = currentUser?.name ?: "Yuki",
                size = 46.dp
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        CoinPill(
            balance = balanceText,
            onClick = onCoinsClick,
            modifier = Modifier.testTag("home_coin_pill")
        )

        Spacer(modifier = Modifier.weight(1f))

        // Mystery Society card (42x36dp cover + two-line label)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onMysterySocietyClick)
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .testTag("home_feature_tile")
        ) {
            Box(
                modifier = Modifier
                    .size(width = 42.dp, height = 34.dp)
                    .clip(RoundedCornerShape(8.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_mystery_society_cover),
                    contentDescription = "Mystery Society",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                AppIcon(
                    name = YukiIconName.FEED_MYSTERY_SOCIETY,
                    contentDescription = null,
                    size = 18.dp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Mystery\nSociety",
                fontFamily = PoppinsFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = SpecLavGrey,
                lineHeight = 11.sp,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Events star icon + label
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onEventsClick)
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .testTag("home_events_button")
        ) {
            AppIcon(
                name = YukiIconName.FEED_EVENTS_STAR,
                contentDescription = "Events",
                size = 34.dp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Events",
                fontFamily = PoppinsFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = SpecLavGrey,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun S1ShortcutsRow(
    pendingTasksCount: Int,
    onRankingClick: () -> Unit,
    onTasksClick: () -> Unit,
    onFriendsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .heightIn(min = 112.dp)
    ) {
        val compact = maxWidth < 340.dp
        val artW = if (compact) 60.dp else 68.dp
        val artH = if (compact) 56.dp else 64.dp
        val labelSize = if (compact) 13.sp else 15.sp

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            R08ShortcutItem(
                label = "Ranking",
                labelSize = labelSize,
                onClick = onRankingClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_shortcut_ranking")
            ) {
                Box(modifier = Modifier.size(width = artW, height = artH)) {
                    RankingEntryBlobArt(modifier = Modifier.fillMaxSize())
                }
            }

            R08ShortcutItem(
                label = "Tasks",
                labelSize = labelSize,
                onClick = onTasksClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_shortcut_tasks")
            ) {
                Box(modifier = Modifier.size(width = artW, height = artH)) {
                    TasksEntryBlobArt(modifier = Modifier.fillMaxSize())
                    // Separate live red dot shown ONLY when a claimable/new task exists (§7.2)
                    if (pendingTasksCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-2).dp, y = 2.dp)
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(SpecHomeLiveDotRed)
                                .border(1.5.dp, Color.White, CircleShape)
                                .testTag("home_tasks_live_dot")
                        )
                    }
                }
            }

            R08ShortcutItem(
                label = "Friends",
                labelSize = labelSize,
                onClick = onFriendsClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_friends_pill")
            ) {
                Box(modifier = Modifier.size(width = artW, height = artH)) {
                    FriendsEntryBlobArt(modifier = Modifier.fillMaxSize())
                }
            }
        }
    }
}

@Composable
private fun R08ShortcutItem(
    label: String,
    labelSize: androidx.compose.ui.unit.TextUnit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    art: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        art()
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontFamily = NunitoFontFamily,
            fontSize = labelSize,
            fontWeight = FontWeight.Bold,
            color = SpecR08NavyLabel,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Moment
import com.example.model.MomentComment
import com.example.ui.components.*
import com.example.ui.theme.*

/**
 * Discover Tab (Moments Feed Screen) — Light editorial feed built on §6 PostCard + CategoryChips
 */
@Composable
fun MomentsFeedScreen(
    moments: List<Moment>,
    commentsMap: Map<String, List<MomentComment>>,
    onLikeClick: (String) -> Unit,
    onSaveClick: (String) -> Unit,
    onAddComment: (momentId: String, text: String) -> Unit,
    onFollowToggle: (userId: String) -> Unit,
    onDeleteOwnMoment: (String) -> Unit,
    onReportMoment: (Moment, String) -> Unit,
    onOpenUserProfile: (String) -> Unit,
    @Suppress("UNUSED_PARAMETER")
    onPostMoment: (imageUrl: String, caption: String) -> Unit,
    onCreateMomentClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    onReactClick: (String) -> Unit = {}
) {
    val context = LocalContext.current

    var selectedFeedSegment by remember { mutableIntStateOf(0) } // 0 = For You, 1 = Following
    var activeCommentMoment by remember { mutableStateOf<Moment?>(null) }
    var activeMenuMoment by remember { mutableStateOf<Moment?>(null) }
    var deleteConfirmMoment by remember { mutableStateOf<Moment?>(null) }
    var hiddenMomentIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showNotificationsSheet by remember { mutableStateOf(false) }

    val visibleMoments = remember(moments, hiddenMomentIds) {
        moments.filterNot { it.id in hiddenMomentIds }
    }
    val forYouList = visibleMoments
    val followingList = remember(visibleMoments) { visibleMoments.filter { it.isFollowingAuthor } }
    val currentDisplayList = if (selectedFeedSegment == 0) forYouList else followingList

    val recentCommentsCount = remember(commentsMap) { commentsMap.values.sumOf { it.size } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpecBgAlt)
    ) {
        // White top bar with "Discover" + Activity + Camera
        Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .displayCutoutPadding()
                        .height(52.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Discover",
                        fontFamily = NunitoFontFamily,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = SpecNavy,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier.size(44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = { showNotificationsSheet = true },
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("moments_notifications_button")
                        ) {
                            AppIcon(
                                name = YukiIconName.BELL_OUTLINE,
                                contentDescription = "Moments activity",
                                tint = SpecNavy,
                                size = 21.dp
                            )
                        }
                        if (recentCommentsCount > 0) {
                            TabBadge(
                                count = recentCommentsCount,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 4.dp, end = 4.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onCreateMomentClick,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("moments_create_button")
                    ) {
                        AppIcon(
                            name = YukiIconName.CAMERA_OUTLINE,
                            contentDescription = "Create Moment",
                            tint = SpecNavy,
                            size = 21.dp
                        )
                    }
                }

                CategoryChips(
                    items = listOf(0 to "For You", 1 to "Following"),
                    selected = selectedFeedSegment,
                    onSelect = { selectedFeedSegment = it },
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }

        if (currentDisplayList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                EmptyState(
                    message = if (selectedFeedSegment == 0) {
                        "No Moments yet. Share a photo or thought."
                    } else {
                        "Follow people to see their Moments here."
                    },
                    actionLabel = "Create Moment",
                    onAction = onCreateMomentClick
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(top = 10.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(currentDisplayList, key = { it.id }) { moment ->
                    PostCard(
                        moment = moment,
                        onAuthorClick = { onOpenUserProfile(moment.userId) },
                        onFollowClick = { onFollowToggle(moment.userId) },
                        onLikeClick = { onLikeClick(moment.id) },
                        onCommentClick = { activeCommentMoment = moment },
                        onReactClick = { onReactClick(moment.id) },
                        onShareClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Moment by ${moment.userName} on 雪 YUKI: ${moment.caption}")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Moment"))
                        },
                        onBookmarkClick = { onSaveClick(moment.id) },
                        onKebabClick = { activeMenuMoment = moment },
                        showFollowPill = true
                    )
                }
            }
        }
    }

    // Comments Sheet
    activeCommentMoment?.let { m ->
        val comments = commentsMap[m.id] ?: emptyList()
        var newCommentText by remember { mutableStateOf("") }

        SpecBottomSheet(onDismiss = { activeCommentMoment = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
                    .imePadding()
            ) {
                Text(
                    text = "Comments (${comments.size})",
                    fontFamily = NunitoFontFamily,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecNavy
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (comments.isEmpty()) {
                    EmptyState(
                        message = "No comments yet",
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(comments, key = { it.id }) { c ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                YukiAvatar(imageUrl = c.userAvatar, name = c.userName, size = 34.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = c.userName,
                                        fontFamily = PoppinsFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SpecNavy
                                    )
                                    Text(
                                        text = c.text,
                                        fontFamily = PoppinsFontFamily,
                                        fontSize = 14.sp,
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
                        placeholder = "Add comment…",
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (newCommentText.isNotBlank()) {
                                onAddComment(m.id, newCommentText.trim())
                                newCommentText = ""
                            }
                        },
                        enabled = newCommentText.isNotBlank(),
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (newCommentText.isNotBlank()) SpecCyan else SpecBgAlt)
                    ) {
                        AppIcon(
                            name = YukiIconName.FEED_SEND,
                            contentDescription = "Send",
                            tint = if (newCommentText.isNotBlank()) Color.White else SpecLavGrey,
                            size = 18.dp
                        )
                    }
                }
            }
        }
    }

    // Notifications Sheet
    if (showNotificationsSheet) {
        val allComments = remember(commentsMap) { commentsMap.values.flatten().sortedByDescending { it.timestamp } }
        SpecBottomSheet(onDismiss = { showNotificationsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Moments Activity",
                    fontFamily = NunitoFontFamily,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecNavy
                )
                if (allComments.isEmpty()) {
                    EmptyState(
                        message = "No recent activity",
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 300.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(allComments, key = { it.id }) { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                YukiAvatar(imageUrl = item.userAvatar, name = item.userName, size = 38.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${item.userName} commented",
                                        fontFamily = PoppinsFontFamily,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SpecNavy
                                    )
                                    Text(
                                        text = item.text,
                                        fontFamily = PoppinsFontFamily,
                                        fontSize = 12.sp,
                                        color = SpecSlate
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Kebab Options Sheet
    activeMenuMoment?.let { moment ->
        SpecBottomSheet(onDismiss = { activeMenuMoment = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    YukiAvatar(imageUrl = moment.userAvatar, name = moment.userName, size = 40.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(moment.userName, fontFamily = NunitoFontFamily, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SpecNavy)
                        if (moment.userUsername.isNotBlank()) {
                            Text(moment.userUsername, fontFamily = PoppinsFontFamily, fontSize = 12.sp, color = SpecSlate)
                        }
                    }
                }

                YukiSettingsGroup {
                    YukiSettingsRow(
                        label = "View Profile",
                        icon = YukiIconName.USER_OUTLINE,
                        showDivider = true,
                        onClick = {
                            activeMenuMoment = null
                            onOpenUserProfile(moment.userId)
                        }
                    )
                    YukiSettingsRow(
                        label = if (moment.isFollowingAuthor) "Unfollow ${moment.userName}" else "Follow ${moment.userName}",
                        icon = if (moment.isFollowingAuthor) YukiIconName.PERSON_REMOVE else YukiIconName.PERSON_ADD,
                        showDivider = true,
                        onClick = {
                            activeMenuMoment = null
                            onFollowToggle(moment.userId)
                        }
                    )
                    YukiSettingsRow(
                        label = "Hide this Moment",
                        icon = YukiIconName.VISIBILITY_OFF,
                        showDivider = true,
                        onClick = {
                            activeMenuMoment = null
                            hiddenMomentIds = hiddenMomentIds + moment.id
                            Toast.makeText(context, "Moment hidden", Toast.LENGTH_SHORT).show()
                        }
                    )
                    YukiSettingsRow(
                        label = "Report Moment",
                        icon = YukiIconName.FLAG_OUTLINE,
                        labelColor = SpecRed,
                        showDivider = true,
                        onClick = {
                            activeMenuMoment = null
                            onReportMoment(moment, "Inappropriate content")
                            Toast.makeText(context, "Report submitted", Toast.LENGTH_SHORT).show()
                        }
                    )
                    YukiSettingsRow(
                        label = "Delete Moment",
                        icon = YukiIconName.DELETE_OUTLINE,
                        labelColor = SpecRed,
                        showChevron = false,
                        onClick = {
                            activeMenuMoment = null
                            deleteConfirmMoment = moment
                        }
                    )
                }
            }
        }
    }

    deleteConfirmMoment?.let { moment ->
        YukiDialog(
            onDismissRequest = { deleteConfirmMoment = null },
            title = "Delete Moment?",
            message = "This Moment will be permanently deleted.",
            confirmText = "Delete",
            cancelText = "Cancel",
            isDestructive = true,
            onConfirm = {
                deleteConfirmMoment = null
                onDeleteOwnMoment(moment.id)
                Toast.makeText(context, "Moment deleted", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

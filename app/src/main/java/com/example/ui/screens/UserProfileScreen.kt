package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.Contact
import com.example.model.Moment
import com.example.model.RelationshipStatus
import com.example.model.Story
import com.example.ui.components.*
import com.example.ui.theme.*

/**
 * S-PR2 — Other Member Profile (Light/Dark via YukiThemeTokens)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileScreen(
    contact: Contact,
    moments: List<Moment>,
    stories: List<Story>,
    onBack: () -> Unit,
    onMessageClick: () -> Unit,
    onVoiceCallClick: () -> Unit,
    onVideoCallClick: () -> Unit,
    onAddContact: () -> Unit,
    onRemoveContact: () -> Unit,
    onBlockUser: () -> Unit,
    onUnblockUser: () -> Unit,
    onReportUser: (reason: String, note: String) -> Unit,
    onViewStory: () -> Unit,
    activeRoomTitle: String? = null,
    onJoinRoomClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    var showMenu by remember { mutableStateOf(false) }
    var showRemoveDialog by remember { mutableStateOf(false) }
    var showBlockDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var showIdSheet by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("Spam or suspicious behavior") }
    var reportNote by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) }

    if (contact.relationship == RelationshipStatus.BLOCKED_ME) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(colors.canvas)
                .navigationBarsPadding()
        ) {
            YukiPushedTopBar(title = "", onBack = onBack)
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                YukiEmptyState(
                    message = "This account isn't available",
                    icon = YukiIconName.BLOCK_CIRCLE
                )
            }
        }
        return
    }

    val userMoments = remember(moments, contact.id) { moments.filter { it.userId == contact.id } }
    val userStories = remember(stories, contact.id) { stories.filter { it.userId == contact.id } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .navigationBarsPadding()
    ) {
        YukiPushedTopBar(
            title = "",
            onBack = onBack,
            trailingAction = {
                Box {
                    IconButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.size(48.dp)
                    ) {
                        AppIcon(
                            name = YukiIconName.MORE_HORIZ,
                            contentDescription = "More options",
                            tint = colors.textPrimary,
                            size = 22.dp
                        )
                    }

                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Share Profile", style = typo.body14) },
                            leadingIcon = { AppIcon(name = YukiIconName.EXPORT_SHARE, contentDescription = null, tint = colors.textPrimary, size = 18.dp) },
                            onClick = {
                                showMenu = false
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Connect with ${contact.name} on 雪 YUKI!\nhttps://yuki.app/u/${contact.username}"
                                    )
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Profile"))
                            }
                        )

                        if (contact.relationship == RelationshipStatus.CONTACT) {
                            DropdownMenuItem(
                                text = { Text("Remove Contact", style = typo.body14, color = colors.pink) },
                                leadingIcon = { AppIcon(name = YukiIconName.PERSON_REMOVE, contentDescription = null, tint = colors.pink, size = 18.dp) },
                                onClick = {
                                    showMenu = false
                                    showRemoveDialog = true
                                }
                            )
                        }

                        if (contact.relationship == RelationshipStatus.BLOCKED_BY_ME) {
                            DropdownMenuItem(
                                text = { Text("Unblock User", style = typo.body14) },
                                leadingIcon = { AppIcon(name = YukiIconName.LOCK_OPEN, contentDescription = null, tint = colors.textPrimary, size = 18.dp) },
                                onClick = {
                                    showMenu = false
                                    onUnblockUser()
                                }
                            )
                        } else {
                            DropdownMenuItem(
                                text = { Text("Block User", style = typo.body14, color = colors.pink) },
                                leadingIcon = { AppIcon(name = YukiIconName.BLOCK_CIRCLE, contentDescription = null, tint = colors.pink, size = 18.dp) },
                                onClick = {
                                    showMenu = false
                                    showBlockDialog = true
                                }
                            )
                        }

                        DropdownMenuItem(
                            text = { Text("Report User", style = typo.body14, color = colors.pink) },
                            leadingIcon = { AppIcon(name = YukiIconName.FLAG_OUTLINE, contentDescription = null, tint = colors.pink, size = 18.dp) },
                            onClick = {
                                showMenu = false
                                showReportDialog = true
                            }
                        )
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // Profile Header
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(colors.cyanTint8, colors.canvas)
                            )
                        )
                        .padding(horizontal = dimens.screenMargin, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    YukiAvatar(
                        imageUrl = contact.avatarUrl,
                        name = contact.name,
                        size = 88.dp,
                        shape = RoundedCornerShape(20.dp),
                        ringColor = if (contact.hasMoment) colors.primary else null,
                        isOnline = contact.isOnline,
                        modifier = Modifier.clickable(enabled = contact.hasMoment) { onViewStory() }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = contact.name,
                        style = typo.title20,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (contact.username.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = contact.username,
                            style = typo.body14,
                            color = colors.textSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        shape = YukiThemeTokens.shapes.pill,
                        color = colors.shell,
                        modifier = Modifier.clickable { showIdSheet = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ID: ${contact.maskedYukiId}",
                                style = typo.support12,
                                color = colors.textSecondary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            AppIcon(
                                name = YukiIconName.INFO_CIRCLE,
                                contentDescription = "View ID details",
                                tint = colors.primary,
                                size = 14.dp
                            )
                        }
                    }

                    if (!activeRoomTitle.isNullOrBlank() && onJoinRoomClick != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = YukiThemeTokens.shapes.pill,
                            color = colors.cyanTint12,
                            modifier = Modifier.clickable(onClick = onJoinRoomClick)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppIcon(
                                    name = YukiIconName.NAV_VOICE_ROOM,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    size = 15.dp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "In Voice Room: $activeRoomTitle ›",
                                    style = typo.support12.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (colors.isDark) colors.primary else colors.primaryPressed,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (contact.bio.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = contact.bio,
                            style = typo.body14,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center,
                            maxLines = 3
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Relationship Action Row
                    when (contact.relationship) {
                        RelationshipStatus.CONTACT -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                YukiPrimaryButton(
                                    text = "Message",
                                    icon = YukiIconName.NAV_CHATS,
                                    onClick = onMessageClick,
                                    modifier = Modifier.weight(1f)
                                )
                                ProfileActionCircleButton(
                                    icon = YukiIconName.CHAT_PHONE_OUTLINE,
                                    contentDescription = "Voice Call",
                                    onClick = onVoiceCallClick
                                )
                                ProfileActionCircleButton(
                                    icon = YukiIconName.CHAT_VIDEO_OUTLINE,
                                    contentDescription = "Video Call",
                                    onClick = onVideoCallClick
                                )
                            }
                        }
                        RelationshipStatus.NONE -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                YukiPrimaryButton(
                                    text = "Add Contact",
                                    icon = YukiIconName.PERSON_ADD,
                                    onClick = onAddContact,
                                    modifier = Modifier.weight(1f)
                                )
                                YukiOutlineButton(
                                    text = "Message",
                                    onClick = onMessageClick
                                )
                            }
                        }
                        RelationshipStatus.REQUEST_SENT -> {
                            YukiOutlineButton(
                                text = "Request Sent · Cancel",
                                onClick = onRemoveContact,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        RelationshipStatus.REQUEST_RECEIVED -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                YukiPrimaryButton(
                                    text = "Accept",
                                    onClick = onAddContact,
                                    modifier = Modifier.weight(1f)
                                )
                                YukiOutlineButton(
                                    text = "Decline",
                                    onClick = onRemoveContact,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        RelationshipStatus.BLOCKED_BY_ME -> {
                            Button(
                                onClick = onUnblockUser,
                                shape = YukiThemeTokens.shapes.pill,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.pink,
                                    contentColor = YukiWhite
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = dimens.primaryButtonHeight)
                            ) {
                                Text("Unblock", style = typo.body16.copy(fontWeight = FontWeight.SemiBold))
                            }
                        }
                        RelationshipStatus.BLOCKED_ME -> {
                            Text(
                                text = "Unavailable",
                                style = typo.body14,
                                color = colors.textSecondary
                            )
                        }
                        RelationshipStatus.SELF -> Unit
                    }
                }
            }

            // Tabs
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(thickness = 0.5.dp, color = colors.divider)
                    YukiTabRow(
                        tabs = listOf(0 to "Moments", 1 to "Stories"),
                        selected = selectedTab,
                        onSelect = { selectedTab = it },
                        centered = true
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = colors.divider)
                }
            }

            if (selectedTab == 0) {
                if (userMoments.isEmpty()) {
                    item {
                        YukiEmptyState(
                            message = "No Moments posted yet",
                            icon = YukiIconName.GALLERY_OUTLINE
                        )
                    }
                } else {
                    items(userMoments, key = { it.id }) { moment ->
                        Surface(
                            shape = YukiThemeTokens.shapes.card,
                            color = colors.shell,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = dimens.screenMargin, vertical = 6.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                if (moment.imageUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = moment.imageUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                }
                                if (moment.caption.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = moment.caption,
                                        style = typo.body14,
                                        color = colors.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                if (userStories.isEmpty()) {
                    item {
                        YukiEmptyState(
                            message = "No active Stories in the last 24 hours",
                            icon = YukiIconName.CLOCK_OUTLINE
                        )
                    }
                } else {
                    items(userStories, key = { it.id }) { story ->
                        YukiListRow(
                            title = story.caption.ifBlank { "Story" },
                            subtitle = "Expires in 24h",
                            leading = {
                                AsyncImage(
                                    model = story.mediaUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            },
                            onClick = onViewStory
                        )
                    }
                }
            }
        }
    }

    if (showIdSheet) {
        YukiBottomSheet(onDismissRequest = { showIdSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("雪 YUKI ID", style = typo.heading17, color = colors.textPrimary)
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = YukiThemeTokens.shapes.card,
                    color = colors.cyanTint8,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = contact.yukiId,
                        style = typo.title20,
                        color = if (colors.isDark) colors.primary else colors.primaryPressed,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    YukiOutlineButton(
                        text = "Copy ID",
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("YUKI ID", contact.yukiId))
                            Toast.makeText(context, "YUKI ID copied", Toast.LENGTH_SHORT).show()
                            showIdSheet = false
                        },
                        modifier = Modifier.weight(1f)
                    )
                    YukiPrimaryButton(
                        text = "Share",
                        icon = YukiIconName.EXPORT_SHARE,
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "YUKI ID: ${contact.yukiId}")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share YUKI ID"))
                            showIdSheet = false
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showRemoveDialog) {
        YukiDialog(
            onDismissRequest = { showRemoveDialog = false },
            title = "Remove Contact?",
            message = "Are you sure you want to remove ${contact.name} from your contacts? Chat history will be preserved.",
            confirmText = "Remove",
            isDestructive = true,
            onConfirm = {
                onRemoveContact()
                showRemoveDialog = false
                onBack()
            }
        )
    }

    if (showBlockDialog) {
        YukiDialog(
            onDismissRequest = { showBlockDialog = false },
            title = "Block ${contact.name}?",
            message = "Blocked users cannot send you messages, make calls, or view your online status or moments.",
            confirmText = "Block",
            isDestructive = true,
            onConfirm = {
                onBlockUser()
                showBlockDialog = false
                onBack()
            }
        )
    }

    if (showReportDialog) {
        YukiDialog(
            onDismissRequest = { showReportDialog = false },
            title = "Report ${contact.name}",
            confirmText = "Submit Report",
            isDestructive = true,
            onConfirm = {
                onReportUser(reportReason, reportNote)
                showReportDialog = false
                Toast.makeText(context, "Report submitted. Thank you for keeping 雪 YUKI safe.", Toast.LENGTH_LONG).show()
            }
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Select a reason for reporting:",
                    style = typo.support12,
                    color = colors.textSecondary
                )
                listOf(
                    "Spam or suspicious behavior",
                    "Harassment or bullying",
                    "Inappropriate media",
                    "Impersonation",
                    "Other"
                ).forEach { reason ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { reportReason = reason }
                            .padding(vertical = 2.dp)
                    ) {
                        RadioButton(
                            selected = reportReason == reason,
                            onClick = { reportReason = reason },
                            colors = RadioButtonDefaults.colors(selectedColor = colors.primary)
                        )
                        Text(text = reason, style = typo.body14, color = colors.textPrimary)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                YukiTextField(
                    value = reportNote,
                    onValueChange = { reportNote = it },
                    placeholder = "Optional note…",
                    singleLine = false,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
private fun ProfileActionCircleButton(
    icon: YukiIconName,
    contentDescription: String,
    onClick: () -> Unit
) {
    val colors = YukiThemeTokens.colors
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(colors.shell)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        AppIcon(
            name = icon,
            contentDescription = contentDescription,
            tint = colors.primary,
            size = 22.dp
        )
    }
}

package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Community
import com.example.model.Contact
import com.example.model.Conversation
import com.example.model.Story
import com.example.ui.components.*
import com.example.ui.theme.*

/**
 * S4 — Chats Tab (HomeScreen)
 * Header: "Chats" (24/800 Nunito) + rotated teal paintbrush compose icon; right: two 45x35dp outlined pills (Search + ... overflow).
 * Horizontal StoryAvatar strip (Your Story + gradient ring stories).
 * 70dp ChatRow items with 52dp circular / 4-photo mosaic avatar, red unread badge, Official tag, swipe-left Mute/Hide/Delete & long-press sheet.
 */
@Composable
fun HomeScreen(
    conversations: List<Conversation>,
    contacts: List<Contact>,
    stories: List<Story>,
    communities: List<Community>,
    isSearchActive: Boolean,
    searchQuery: String,
    onSearchClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCloseSearch: () -> Unit,
    onAddStoryClick: () -> Unit,
    onViewStoryClick: (Story) -> Unit,
    onOpenUserProfile: (String) -> Unit,
    onConversationClick: (Conversation) -> Unit,
    onHideConversation: (Conversation) -> Unit = {},
    onNewChatClick: () -> Unit,
    onCommunityClick: (Community) -> Unit,
    modifier: Modifier = Modifier,
    onOpenHiddenChats: () -> Unit = {},
    onOpenCalls: () -> Unit = {},
    onOpenContacts: () -> Unit = {},
    onSearchGroup: () -> Unit = {},
    onNewGroup: () -> Unit = {},
    onNewCommunity: () -> Unit = {},
    onScanQr: () -> Unit = {},
    onTogglePinConversation: (Conversation) -> Unit = {},
    onToggleMuteConversation: (Conversation) -> Unit = {},
    onMarkConversationRead: (Conversation) -> Unit = {},
    onDeleteConversation: (Conversation) -> Unit = {},
    currentUserAvatarUrl: String = "",
    currentUserName: String = "You"
) {
    val context = LocalContext.current
    val typo = YukiThemeTokens.typography

    var showMoreMenu by remember { mutableStateOf(false) }
    var searchExpanded by remember(isSearchActive) { mutableStateOf(isSearchActive || searchQuery.isNotBlank()) }
    var activeMenuConv by remember { mutableStateOf<Conversation?>(null) }
    var convToHide by remember { mutableStateOf<Conversation?>(null) }
    var convToDelete by remember { mutableStateOf<Conversation?>(null) }
    var inlineSearch by remember(searchQuery) { mutableStateOf(searchQuery) }

    val ownStory = remember(stories) { stories.find { it.isOwn } }
    val otherStories = remember(stories) { stories.filterNot { it.isOwn } }

    val filteredConversations = remember(conversations, inlineSearch) {
        val q = inlineSearch.trim()
        conversations
            .filterNot { it.isHidden }
            .filter {
                q.isBlank() ||
                    it.title.contains(q, ignoreCase = true) ||
                    it.lastMessageText.contains(q, ignoreCase = true)
            }
            .sortedByDescending { it.isPinned }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpecBg)
    ) {
        // S4 Header: "Chats" + rotated paintbrush + two 45x35dp outlined pill buttons
        Surface(color = SpecBg, modifier = Modifier.fillMaxWidth()) {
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
                    text = "Chats",
                    fontFamily = NunitoFontFamily,
                    fontSize = 24.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold,
                    color = SpecNavy,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(6.dp))
                IconButton(
                    onClick = onNewChatClick,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("chats_compose_button")
                ) {
                    AppIcon(
                        name = YukiIconName.CHAT_PAINTBRUSH,
                        contentDescription = "New Chat",
                        size = 20.dp,
                        modifier = Modifier.rotate(-12f)
                    )
                }
                IconButton(
                    onClick = onOpenHiddenChats,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("chats_hidden_lock_button")
                ) {
                    AppIcon(
                        name = YukiIconName.LOCK_OUTLINE,
                        contentDescription = "Hidden Chats",
                        tint = SpecSlate,
                        size = 16.dp
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // 45x35dp outlined Search pill
                Surface(
                    onClick = {
                        if (searchExpanded) {
                            searchExpanded = false
                            inlineSearch = ""
                            onCloseSearch()
                        } else {
                            searchExpanded = true
                            onSearchClick()
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    color = if (searchExpanded) SpecCyanSoft else Color.White,
                    border = BorderStroke(1.dp, if (searchExpanded) SpecCyan else Color(0xFFE6E8F0)),
                    modifier = Modifier
                        .size(width = 45.dp, height = 35.dp)
                        .testTag("chats_search_toggle_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AppIcon(
                            name = YukiIconName.SEARCH,
                            contentDescription = "Search chats",
                            tint = if (searchExpanded) SpecCyan else SpecNavy,
                            size = 18.dp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // 45x35dp outlined "..." overflow pill
                Box {
                    Surface(
                        onClick = { showMoreMenu = true },
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFE6E8F0)),
                        modifier = Modifier
                            .size(width = 45.dp, height = 35.dp)
                            .testTag("chats_plus_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            AppIcon(
                                name = YukiIconName.MORE_HORIZ,
                                contentDescription = "More chat actions",
                                tint = SpecNavy,
                                size = 18.dp
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showMoreMenu,
                        onDismissRequest = { showMoreMenu = false },
                        containerColor = Color.White
                    ) {
                        DropdownMenuItem(
                            text = { Text("Add Friend", style = typo.body14, color = SpecNavy) },
                            leadingIcon = { AppIcon(YukiIconName.PERSON_ADD, contentDescription = null, tint = SpecCyan, size = 18.dp) },
                            onClick = { showMoreMenu = false; onNewChatClick() }
                        )
                        DropdownMenuItem(
                            text = { Text("Contacts", style = typo.body14, color = SpecNavy) },
                            leadingIcon = { AppIcon(YukiIconName.USER_OUTLINE, contentDescription = null, tint = SpecCyan, size = 18.dp) },
                            onClick = { showMoreMenu = false; onOpenContacts() }
                        )
                        DropdownMenuItem(
                            text = { Text("Calls", style = typo.body14, color = SpecNavy) },
                            leadingIcon = { AppIcon(YukiIconName.CHAT_PHONE_OUTLINE, contentDescription = null, tint = SpecCyan, size = 18.dp) },
                            onClick = { showMoreMenu = false; onOpenCalls() }
                        )
                        DropdownMenuItem(
                            text = { Text("New Group", style = typo.body14, color = SpecNavy) },
                            leadingIcon = { AppIcon(YukiIconName.GROUPS, contentDescription = null, tint = SpecCyan, size = 18.dp) },
                            onClick = { showMoreMenu = false; onNewGroup() }
                        )
                        DropdownMenuItem(
                            text = { Text("Search Group", style = typo.body14, color = SpecNavy) },
                            leadingIcon = { AppIcon(YukiIconName.SEARCH, contentDescription = null, tint = SpecCyan, size = 18.dp) },
                            onClick = { showMoreMenu = false; onSearchGroup() }
                        )
                        DropdownMenuItem(
                            text = { Text("New Community", style = typo.body14, color = SpecNavy) },
                            leadingIcon = { AppIcon(YukiIconName.GLOBE_PUBLIC, contentDescription = null, tint = SpecCyan, size = 18.dp) },
                            onClick = { showMoreMenu = false; onNewCommunity() }
                        )
                        DropdownMenuItem(
                            text = { Text("Scan QR", style = typo.body14, color = SpecNavy) },
                            leadingIcon = { AppIcon(YukiIconName.QR_CODE, contentDescription = null, tint = SpecCyan, size = 18.dp) },
                            onClick = { showMoreMenu = false; onScanQr() }
                        )
                        DropdownMenuItem(
                            text = { Text("Hidden Chats", style = typo.body14, color = SpecNavy) },
                            leadingIcon = { AppIcon(YukiIconName.VISIBILITY_OFF, contentDescription = null, tint = SpecSlate, size = 18.dp) },
                            onClick = { showMoreMenu = false; onOpenHiddenChats() }
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = searchExpanded) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                YukiSearchField(
                    value = inlineSearch,
                    onValueChange = {
                        inlineSearch = it
                        onSearchQueryChange(it)
                    },
                    placeholder = "Search conversations or messages",
                    autoFocus = true,
                    modifier = Modifier.testTag("chats_search_field")
                )
            }
        }

        // S4 Horizontal Stories Strip
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                StoryAvatar(
                    label = "Your Story",
                    imageUrl = currentUserAvatarUrl,
                    ringVariant = 0,
                    isOwnWithPlus = true,
                    onClick = {
                        if (ownStory != null) onViewStoryClick(ownStory) else onAddStoryClick()
                    }
                )
            }

            items(otherStories.size, key = { idx -> otherStories[idx].id }) { idx ->
                val story = otherStories[idx]
                StoryAvatar(
                    label = story.userName.split(" ").first(),
                    imageUrl = story.userAvatar,
                    ringVariant = idx,
                    isOwnWithPlus = false,
                    onClick = { onViewStoryClick(story) }
                )
            }
        }

        HorizontalDivider(thickness = 0.5.dp, color = SpecCardBorder)

        if (filteredConversations.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                YukiEmptyState(
                    message = if (inlineSearch.isNotBlank()) "No results for \"$inlineSearch\"" else "No chats yet",
                    icon = YukiIconName.INBOX_EMPTY,
                    actionText = if (inlineSearch.isBlank()) "Start a chat" else null,
                    onAction = if (inlineSearch.isBlank()) onNewChatClick else null
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filteredConversations, key = { it.id }) { conv ->
                    ChatRow(
                        conversation = conv,
                        onClick = { onConversationClick(conv) },
                        onLongClick = { activeMenuConv = conv },
                        onSwipeMute = { onToggleMuteConversation(conv) },
                        onSwipeHide = { convToHide = conv },
                        onSwipeDelete = { convToDelete = conv }
                    )
                }
            }
        }
    }

    // Long-press Conversation Sheet
    activeMenuConv?.let { target ->
        SpecBottomSheet(onDismiss = { activeMenuConv = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    YukiAvatar(imageUrl = target.avatarUrl, name = target.title, size = 44.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(target.title, style = typo.heading17, color = SpecNavy)
                        if (target.subtitle.isNotBlank()) {
                            Text(target.subtitle, style = typo.support12, color = SpecSlate)
                        }
                    }
                }

                YukiSettingsGroup {
                    YukiSettingsRow(
                        label = if (target.isPinned) "Unpin conversation" else "Pin to top",
                        icon = YukiIconName.PIN_OUTLINE,
                        showDivider = true,
                        onClick = {
                            activeMenuConv = null
                            onTogglePinConversation(target)
                        }
                    )
                    YukiSettingsRow(
                        label = if (target.isMuted) "Unmute notifications" else "Mute notifications",
                        icon = if (target.isMuted) YukiIconName.SYSTEM_BELL else YukiIconName.BELL_OUTLINE,
                        showDivider = true,
                        onClick = {
                            activeMenuConv = null
                            onToggleMuteConversation(target)
                        }
                    )
                    if (target.unreadCount > 0) {
                        YukiSettingsRow(
                            label = "Mark as read",
                            icon = YukiIconName.CHAT_DOUBLE_CHECK,
                            showDivider = true,
                            onClick = {
                                activeMenuConv = null
                                onMarkConversationRead(target)
                            }
                        )
                    }
                    YukiSettingsRow(
                        label = "Hide chat",
                        icon = YukiIconName.VISIBILITY_OFF,
                        showDivider = true,
                        onClick = {
                            convToHide = target
                            activeMenuConv = null
                        }
                    )
                    YukiSettingsRow(
                        label = "Delete conversation",
                        icon = YukiIconName.DELETE_OUTLINE,
                        labelColor = SpecRed,
                        showChevron = false,
                        onClick = {
                            convToDelete = target
                            activeMenuConv = null
                        }
                    )
                }
            }
        }
    }

    convToHide?.let { target ->
        YukiDialog(
            onDismissRequest = { convToHide = null },
            title = "Hide this chat?",
            message = "It will disappear from your chat list, contacts, and search. Open it from Hidden Chats using the lock icon.",
            confirmText = "Hide Chat",
            cancelText = "Cancel",
            onConfirm = {
                convToHide = null
                onHideConversation(target)
                Toast.makeText(context, "${target.title} moved to Hidden Chats", Toast.LENGTH_SHORT).show()
            }
        )
    }

    convToDelete?.let { target ->
        YukiDialog(
            onDismissRequest = { convToDelete = null },
            title = "Delete Conversation?",
            message = "Delete all messages with ${target.title}? This cannot be undone.",
            confirmText = "Delete",
            cancelText = "Cancel",
            isDestructive = true,
            onConfirm = {
                convToDelete = null
                onDeleteConversation(target)
                Toast.makeText(context, "Conversation deleted", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Community
import com.example.model.Contact
import com.example.model.Conversation
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

/**
 * S-CH4 Reusable Alphabetical Contact Picker (Invite Friends to Voice Room / Group Member Picker)
 */
fun contactSectionKey(name: String): String {
    val first = name.trim().firstOrNull()?.uppercaseChar() ?: '#'
    return if (first in 'A'..'Z') first.toString() else "#"
}

fun groupContactsAlphabetically(contacts: List<Contact>, query: String): Map<String, List<Contact>> {
    val q = query.trim()
    val filtered = if (q.isBlank()) {
        contacts
    } else {
        contacts.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.yukiId.contains(q, ignoreCase = true) ||
                it.username.contains(q, ignoreCase = true)
        }
    }
    return filtered
        .sortedBy { it.name.lowercase() }
        .groupBy { contactSectionKey(it.name) }
}

@Composable
fun SelectFriendsScreen(
    contacts: List<Contact>,
    onConfirmSelection: (List<Contact>) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Select Friends",
    confirmLabelPrefix: String = "Confirm",
    minSelection: Int = 1,
    initialSelectedIds: Set<String> = emptySet()
) {
    BackHandler { onBack() }

    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedIds by remember(initialSelectedIds) { mutableStateOf(initialSelectedIds) }

    val grouped = remember(contacts, searchQuery) {
        groupContactsAlphabetically(contacts, searchQuery)
    }

    val indexLetters = remember { ('A'..'Z').map { it.toString() } + "#" }
    val sectionScrollPositions = remember(grouped) {
        val map = mutableMapOf<String, Int>()
        var cursor = 0
        grouped.forEach { (letter, itemsInGroup) ->
            map[letter] = cursor
            cursor += 1 + itemsInGroup.size
        }
        map
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
    ) {
        YukiPushedTopBar(
            title = title,
            onBack = onBack
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.screenMargin, vertical = 8.dp)
        ) {
            YukiSearchField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = "Search",
                modifier = Modifier.testTag("select_friends_search")
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (grouped.isEmpty()) {
                YukiEmptyState(
                    message = if (contacts.isEmpty()) "No contacts yet" else "No matching friends",
                    icon = YukiIconName.SEARCH
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(end = 24.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    grouped.forEach { (letter, groupContacts) ->
                        item(key = "header_$letter") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(colors.shell)
                                    .padding(horizontal = dimens.screenMargin, vertical = 6.dp)
                            ) {
                                Text(
                                    text = letter,
                                    style = typo.support12.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.textSecondary
                                )
                            }
                        }

                        items(groupContacts, key = { it.id }) { contact ->
                            val isSelected = contact.id in selectedIds
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 60.dp)
                                        .clickable {
                                            selectedIds = if (isSelected) {
                                                selectedIds - contact.id
                                            } else {
                                                selectedIds + contact.id
                                            }
                                        }
                                        .padding(horizontal = dimens.screenMargin, vertical = 8.dp)
                                        .testTag("select_friend_row_${contact.id}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    YukiAvatar(
                                        imageUrl = contact.avatarUrl,
                                        name = contact.name,
                                        size = 44.dp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = contact.name,
                                            style = typo.body16,
                                            color = colors.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (contact.username.isNotBlank()) {
                                            Text(
                                                text = contact.username,
                                                style = typo.support12,
                                                color = colors.textSecondary,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) colors.primary else colors.canvas)
                                            .border(
                                                width = 1.5.dp,
                                                color = if (isSelected) colors.primary else colors.divider,
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            AppIcon(
                                                name = YukiIconName.CHECK,
                                                contentDescription = "Selected",
                                                tint = YukiWhite,
                                                size = 14.dp
                                            )
                                        }
                                    }
                                }
                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = colors.divider,
                                    modifier = Modifier.padding(start = 72.dp, end = 8.dp)
                                )
                            }
                        }
                    }
                }

                // Right vertical A..Z, # index rail
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 4.dp, top = 4.dp, bottom = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    indexLetters.forEach { letter ->
                        val targetIdx = sectionScrollPositions[letter]
                        Text(
                            text = letter,
                            style = typo.meta11.copy(
                                fontWeight = if (targetIdx != null) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = if (targetIdx != null) colors.primary else colors.textSecondary.copy(alpha = 0.55f),
                            modifier = Modifier
                                .clickable(enabled = targetIdx != null) {
                                    targetIdx?.let { pos ->
                                        scope.launch { listState.animateScrollToItem(pos) }
                                    }
                                }
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }

        // Bottom Confirm Bar
        Surface(
            color = colors.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                HorizontalDivider(thickness = 0.5.dp, color = colors.divider)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = dimens.screenMargin, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${selectedIds.size} selected",
                        style = typo.body14,
                        color = colors.textSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    YukiPrimaryButton(
                        text = "$confirmLabelPrefix (${selectedIds.size})",
                        enabled = selectedIds.size >= minSelection,
                        onClick = {
                            val chosen = contacts.filter { it.id in selectedIds }
                            onConfirmSelection(chosen)
                        },
                        modifier = Modifier.testTag("select_friends_confirm")
                    )
                }
            }
        }
    }
}

/**
 * S-CH3 Search Group Screen
 */
@Composable
fun SearchGroupScreen(
    conversations: List<Conversation>,
    communities: List<Community>,
    onOpenGroup: (Conversation) -> Unit,
    onOpenCommunity: (Community) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    var query by remember { mutableStateOf("") }
    val q = query.trim()

    val matchingGroups = remember(conversations, q) {
        conversations.filter { conv ->
            conv.isGroup && !conv.isHidden && (
                q.isBlank() ||
                    conv.title.contains(q, ignoreCase = true) ||
                    conv.id.contains(q, ignoreCase = true)
                )
        }
    }

    val matchingCommunities = remember(communities, q) {
        communities.filter { comm ->
            q.isBlank() ||
                comm.name.contains(q, ignoreCase = true) ||
                comm.description.contains(q, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .navigationBarsPadding()
    ) {
        YukiPushedTopBar(
            title = "Search Group",
            onBack = onBack
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.screenMargin, vertical = 8.dp)
        ) {
            YukiSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Search group name or ID",
                autoFocus = true
            )
        }

        if (matchingGroups.isEmpty() && matchingCommunities.isEmpty()) {
            YukiEmptyState(
                message = if (q.isBlank()) "No group chats joined yet" else "No groups found",
                icon = YukiIconName.GROUPS,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (matchingCommunities.isNotEmpty()) {
                    item {
                        Text(
                            text = "Communities",
                            style = typo.support12.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textSecondary,
                            modifier = Modifier.padding(horizontal = dimens.screenMargin, vertical = 8.dp)
                        )
                    }
                    items(matchingCommunities, key = { it.id }) { comm ->
                        YukiListRow(
                            title = comm.name,
                            subtitle = "${comm.memberCount} members · ${comm.channels.size} channels",
                            leading = {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.cyanTint12),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AppIcon(
                                        name = YukiIconName.GROUPS,
                                        contentDescription = null,
                                        tint = colors.primary,
                                        size = 22.dp
                                    )
                                }
                            },
                            onClick = { onOpenCommunity(comm) }
                        )
                    }
                }

                if (matchingGroups.isNotEmpty()) {
                    item {
                        Text(
                            text = "Group Chats",
                            style = typo.support12.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textSecondary,
                            modifier = Modifier.padding(horizontal = dimens.screenMargin, vertical = 8.dp)
                        )
                    }
                    items(matchingGroups, key = { it.id }) { group ->
                        ChatRowItem(
                            conversation = group,
                            onClick = { onOpenGroup(group) }
                        )
                    }
                }
            }
        }
    }
}

package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Community
import com.example.model.Contact
import com.example.model.Conversation
import com.example.model.RelationshipStatus
import com.example.ui.components.*
import com.example.ui.theme.*

/**
 * S-PR5 — Contacts (Friends | Group Chat tabs, Edit mode, New Contacts row -> S-PR6)
 * Also renders S-PR6 (New Contacts / Requests sub-view) inline cleanly.
 */
@Composable
fun ContactsListScreen(
    contacts: List<Contact>,
    onOpenAddContact: () -> Unit,
    onOpenUserProfile: (String) -> Unit,
    onRemoveContact: (String) -> Unit,
    onBack: () -> Unit,
    groupConversations: List<Conversation> = emptyList(),
    communities: List<Community> = emptyList(),
    onOpenGroup: (Conversation) -> Unit = {},
    onAcceptContact: (Contact) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    var showNewContactsView by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Friends, 1 = Group Chat
    var isEditMode by remember { mutableStateOf(false) }
    var selectedForDelete by remember { mutableStateOf<Set<String>>(emptySet()) }
    var searchQuery by remember { mutableStateOf("") }
    var contactToRemove by remember { mutableStateOf<Contact?>(null) }

    BackHandler {
        when {
            showNewContactsView -> showNewContactsView = false
            isEditMode -> {
                isEditMode = false
                selectedForDelete = emptySet()
            }
            else -> onBack()
        }
    }

    if (showNewContactsView) {
        NewContactsSubScreen(
            contacts = contacts,
            onAcceptContact = onAcceptContact,
            onOpenUserProfile = onOpenUserProfile,
            onOpenAddContact = onOpenAddContact,
            onBack = { showNewContactsView = false },
            modifier = modifier
        )
        return
    }

    val visibleContacts = remember(contacts) {
        contacts.filter { !it.isHidden && it.relationship != RelationshipStatus.REQUEST_RECEIVED }
    }
    val pendingRequestsCount = remember(contacts) {
        contacts.count { it.relationship == RelationshipStatus.REQUEST_RECEIVED }
    }

    val groupedFriends = remember(visibleContacts, searchQuery) {
        groupContactsAlphabetically(visibleContacts, searchQuery)
    }

    val filteredGroups = remember(groupConversations, searchQuery) {
        val q = searchQuery.trim()
        groupConversations.filter { conv ->
            conv.isGroup && !conv.isHidden && (
                q.isBlank() || conv.title.contains(q, ignoreCase = true)
                )
        }
    }

    val filteredCommunities = remember(communities, searchQuery) {
        val q = searchQuery.trim()
        communities.filter { q.isBlank() || it.name.contains(q, ignoreCase = true) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .navigationBarsPadding()
    ) {
        YukiPushedTopBar(
            title = "Contacts",
            onBack = {
                if (isEditMode) {
                    isEditMode = false
                    selectedForDelete = emptySet()
                } else {
                    onBack()
                }
            },
            trailingAction = {
                if (selectedTab == 0 && visibleContacts.isNotEmpty()) {
                    YukiTextAction(
                        text = if (isEditMode) "Done" else "Edit",
                        color = colors.primary,
                        onClick = {
                            isEditMode = !isEditMode
                            selectedForDelete = emptySet()
                        }
                    )
                }
            }
        )

        YukiTabRow(
            tabs = listOf(0 to "Friends", 1 to "Group Chat"),
            selected = selectedTab,
            onSelect = {
                selectedTab = it
                isEditMode = false
                selectedForDelete = emptySet()
            },
            centered = true
        )
        HorizontalDivider(thickness = 0.5.dp, color = colors.divider)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.screenMargin, vertical = 10.dp)
        ) {
            YukiSearchField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = "Search Nickname or ID",
                modifier = Modifier.testTag("contacts_search_field")
            )
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // First row: New Contacts -> S-PR6
                if (!isEditMode && searchQuery.isBlank()) {
                    item(key = "new_contacts_row") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 58.dp)
                                .clickable { showNewContactsView = true }
                                .padding(horizontal = dimens.screenMargin, vertical = 8.dp)
                                .testTag("contacts_new_contacts_row"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(colors.cyanTint12),
                                contentAlignment = Alignment.Center
                            ) {
                                AppIcon(
                                    name = YukiIconName.PERSON_ADD,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    size = 20.dp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "New Contacts",
                                style = typo.body16,
                                color = colors.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            if (pendingRequestsCount > 0) {
                                YukiBadge(count = pendingRequestsCount)
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            AppIcon(
                                name = YukiIconName.CHEVRON_RIGHT,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                size = 14.dp
                            )
                        }
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = colors.divider,
                            modifier = Modifier.padding(start = 68.dp, end = dimens.screenMargin)
                        )
                    }
                }

                if (visibleContacts.isEmpty()) {
                    item {
                        YukiEmptyState(
                            message = "No contacts yet\nAdd someone using their YUKI ID or QR code.",
                            icon = YukiIconName.GROUPS,
                            actionText = "Add Contact",
                            onAction = onOpenAddContact
                        )
                    }
                } else if (groupedFriends.isEmpty()) {
                    item {
                        YukiEmptyState(
                            message = "No matching contacts",
                            icon = YukiIconName.SEARCH
                        )
                    }
                } else {
                    groupedFriends.forEach { (letter, groupList) ->
                        item(key = "header_$letter") {
                            Text(
                                text = letter,
                                style = typo.meta11.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.textSecondary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(colors.shell)
                                    .padding(horizontal = dimens.screenMargin, vertical = 4.dp)
                            )
                        }

                        items(groupList, key = { it.id }) { contact ->
                            val isSelected = contact.id in selectedForDelete
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .clickable {
                                            if (isEditMode) {
                                                selectedForDelete = if (isSelected) {
                                                    selectedForDelete - contact.id
                                                } else {
                                                    selectedForDelete + contact.id
                                                }
                                            } else {
                                                onOpenUserProfile(contact.id)
                                            }
                                        }
                                        .padding(horizontal = dimens.screenMargin, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isEditMode) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) colors.pink else colors.canvas)
                                                .border(
                                                    width = 1.5.dp,
                                                    color = if (isSelected) colors.pink else colors.divider,
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSelected) {
                                                AppIcon(
                                                    name = YukiIconName.CHECK,
                                                    contentDescription = "Selected",
                                                    tint = YukiWhite,
                                                    size = 13.dp
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                    }

                                    YukiAvatar(
                                        imageUrl = contact.avatarUrl,
                                        name = contact.name,
                                        size = 40.dp,
                                        isOnline = contact.isOnline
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
                                        Text(
                                            text = if (contact.username.isNotBlank()) contact.username else "ID: ${contact.maskedYukiId}",
                                            style = typo.support12,
                                            color = colors.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (!isEditMode) {
                                        IconButton(
                                            onClick = { contactToRemove = contact },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            AppIcon(
                                                name = YukiIconName.MORE_HORIZ,
                                                contentDescription = "Contact options",
                                                tint = colors.textSecondary,
                                                size = 20.dp
                                            )
                                        }
                                    }
                                }
                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = colors.divider,
                                    modifier = Modifier.padding(start = 68.dp, end = dimens.screenMargin)
                                )
                            }
                        }
                    }
                }
            }

            if (isEditMode && selectedForDelete.isNotEmpty()) {
                Surface(
                    color = colors.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        HorizontalDivider(thickness = 0.5.dp, color = colors.divider)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = dimens.screenMargin, vertical = 12.dp)
                        ) {
                            Button(
                                onClick = {
                                    selectedForDelete.forEach { onRemoveContact(it) }
                                    Toast.makeText(
                                        context,
                                        "Removed ${selectedForDelete.size} contact(s)",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    selectedForDelete = emptySet()
                                    isEditMode = false
                                },
                                shape = YukiThemeTokens.shapes.pill,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.pink,
                                    contentColor = YukiWhite
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = dimens.primaryButtonHeight)
                            ) {
                                Text(
                                    text = "Remove (${selectedForDelete.size})",
                                    style = typo.body16.copy(fontWeight = FontWeight.SemiBold)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Group Chat tab
            if (filteredGroups.isEmpty() && filteredCommunities.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    YukiEmptyState(
                        message = "No group chats yet",
                        icon = YukiIconName.GROUPS
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 600.dp)
                        .align(Alignment.CenterHorizontally)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    if (filteredGroups.isNotEmpty()) {
                        items(filteredGroups, key = { it.id }) { group ->
                            YukiListRow(
                                title = group.title,
                                subtitle = "${group.memberCount} members",
                                leading = {
                                    YukiAvatar(
                                        imageUrl = group.avatarUrl,
                                        name = group.title,
                                        size = 44.dp
                                    )
                                },
                                onClick = { onOpenGroup(group) }
                            )
                        }
                    }
                    if (filteredCommunities.isNotEmpty()) {
                        item {
                            Text(
                                text = "Communities",
                                style = typo.support12.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.textSecondary,
                                modifier = Modifier.padding(horizontal = dimens.screenMargin, vertical = 8.dp)
                            )
                        }
                        items(filteredCommunities, key = { it.id }) { comm ->
                            YukiListRow(
                                title = comm.name,
                                subtitle = "${comm.memberCount} members",
                                leading = {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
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
                                onClick = {
                                    filteredGroups.firstOrNull()?.let(onOpenGroup)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (contactToRemove != null) {
        YukiDialog(
            onDismissRequest = { contactToRemove = null },
            title = "Remove Contact",
            message = "Remove ${contactToRemove?.name} from your contacts?",
            confirmText = "Remove",
            isDestructive = true,
            onConfirm = {
                contactToRemove?.id?.let { onRemoveContact(it) }
                Toast.makeText(context, "${contactToRemove?.name} removed", Toast.LENGTH_SHORT).show()
                contactToRemove = null
            }
        )
    }
}

/**
 * S-PR6 — New Contacts / Requests sub-view
 */
@Composable
private fun NewContactsSubScreen(
    contacts: List<Contact>,
    onAcceptContact: (Contact) -> Unit,
    onOpenUserProfile: (String) -> Unit,
    onOpenAddContact: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    val items = remember(contacts) {
        val pending = contacts.filter { it.relationship == RelationshipStatus.REQUEST_RECEIVED }
        val connected = contacts.filter { it.relationship == RelationshipStatus.CONTACT && !it.isHidden }
        pending + connected
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .navigationBarsPadding()
    ) {
        YukiPushedTopBar(
            title = "New Contacts",
            onBack = onBack,
            trailingAction = {
                YukiTextAction(
                    text = "Add",
                    color = colors.primary,
                    onClick = onOpenAddContact
                )
            }
        )
        HorizontalDivider(thickness = 0.5.dp, color = colors.divider)

        if (items.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                YukiEmptyState(
                    message = "No recent contact requests",
                    icon = YukiIconName.PERSON_ADD,
                    actionText = "Add Contact",
                    onAction = onOpenAddContact
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth()
            ) {
                items(items, key = { it.id }) { contact ->
                    val isPending = contact.relationship == RelationshipStatus.REQUEST_RECEIVED
                    YukiListRow(
                        title = contact.name,
                        subtitle = if (isPending) "Wants to connect" else contact.bio.ifBlank { "Connected on 雪 YUKI" },
                        leading = {
                            YukiAvatar(
                                imageUrl = contact.avatarUrl,
                                name = contact.name,
                                size = 48.dp,
                                isOnline = contact.isOnline
                            )
                        },
                        trailing = {
                            if (isPending) {
                                Button(
                                    onClick = { onAcceptContact(contact) },
                                    shape = YukiThemeTokens.shapes.pill,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.primary,
                                        contentColor = YukiWhite
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text("Accept", style = typo.body14.copy(fontWeight = FontWeight.SemiBold))
                                }
                            } else {
                                Text(
                                    text = "Added",
                                    style = typo.body14,
                                    color = colors.textSecondary
                                )
                            }
                        },
                        onClick = { onOpenUserProfile(contact.id) }
                    )
                }
            }
        }
    }
}

package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.model.Conversation
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun HiddenChatsScreen(
    hiddenConversations: List<Conversation>,
    onOpenConversation: (Conversation) -> Unit,
    onUnhideConversation: (String) -> Unit,
    onLockNow: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val colors = YukiThemeTokens.colors
    var convToUnhide by remember { mutableStateOf<Conversation?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .navigationBarsPadding()
    ) {
        YukiPushedTopBar(
            title = "Hidden Chats",
            onBack = onBack,
            trailingAction = {
                IconButton(onClick = onLockNow, modifier = Modifier.size(48.dp)) {
                    AppIcon(
                        name = YukiIconName.LOCK_OUTLINE,
                        contentDescription = "Lock now",
                        tint = colors.primary,
                        size = 20.dp
                    )
                }
            }
        )

        if (hiddenConversations.isEmpty()) {
            YukiEmptyState(
                message = "No hidden chats.\nLong-press a conversation in Chats and select Hide chat.",
                icon = YukiIconName.LOCK_OUTLINE,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(hiddenConversations, key = { it.id }) { conv ->
                    YukiListRow(
                        title = conv.title,
                        subtitle = conv.lastMessageText.ifBlank { "Hidden conversation" },
                        leading = {
                            YukiAvatar(
                                imageUrl = conv.avatarUrl,
                                name = conv.title,
                                size = 48.dp,
                                isOnline = conv.isOnline
                            )
                        },
                        trailing = {
                            IconButton(
                                onClick = { convToUnhide = conv },
                                modifier = Modifier.size(48.dp)
                            ) {
                                AppIcon(
                                    name = YukiIconName.VISIBILITY_OUTLINE,
                                    contentDescription = "Unhide chat",
                                    tint = colors.textSecondary,
                                    size = 20.dp
                                )
                            }
                        },
                        onClick = { onOpenConversation(conv) }
                    )
                }
            }
        }
    }

    convToUnhide?.let { target ->
        YukiDialog(
            onDismissRequest = { convToUnhide = null },
            title = "Unhide Chat?",
            message = "Restore ${target.title} to your main Chats list and notifications.",
            confirmText = "Unhide",
            cancelText = "Cancel",
            onConfirm = {
                onUnhideConversation(target.id)
                Toast.makeText(context, "${target.title} unhidden", Toast.LENGTH_SHORT).show()
                convToUnhide = null
            }
        )
    }
}

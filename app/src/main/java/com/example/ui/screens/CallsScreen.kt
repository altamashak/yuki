package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CallDirection
import com.example.model.CallRecord
import com.example.model.CallType
import com.example.model.Contact
import com.example.ui.components.*
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

/**
 * S-CL1 Pushed Calls Screen (reachable from Chats top bar Phone icon and Home Quick Call chip)
 */
@Composable
fun CallsScreen(
    calls: List<CallRecord>,
    contacts: List<Contact>,
    onStartCall: (Contact, CallType) -> Unit,
    onOpenUserProfile: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null
) {
    if (onBack != null) {
        BackHandler { onBack() }
    }

    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    var selectedFilter by remember { mutableIntStateOf(0) } // 0 = All, 1 = Missed
    val hiddenContactIds = remember(contacts) { contacts.filter { it.isHidden }.map { it.id }.toSet() }

    val filteredCalls = remember(calls, selectedFilter, hiddenContactIds) {
        val visibleCalls = calls.filter { it.contactId !in hiddenContactIds }
        if (selectedFilter == 0) visibleCalls else visibleCalls.filter { it.direction == CallDirection.MISSED }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .navigationBarsPadding()
    ) {
        if (onBack != null) {
            YukiPushedTopBar(
                title = "Calls",
                onBack = onBack
            )
        } else {
            YukiTabTopBar(title = "Calls")
        }

        YukiTabRow(
            tabs = listOf(0 to "All", 1 to "Missed"),
            selected = selectedFilter,
            onSelect = { selectedFilter = it },
            centered = true
        )

        HorizontalDivider(thickness = 0.5.dp, color = colors.divider)

        if (filteredCalls.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                YukiEmptyState(
                    message = if (selectedFilter == 1) "No missed calls" else "No recent calls",
                    icon = YukiIconName.CHAT_PHONE_OUTLINE
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filteredCalls, key = { it.id }) { call ->
                    val contact = contacts.find { it.id == call.contactId } ?: Contact(
                        id = call.contactId,
                        name = call.contactName,
                        yukiId = "",
                        username = "",
                        bio = "",
                        avatarUrl = call.contactAvatar
                    )

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = dimens.chatRowPitch)
                                .clickable { onOpenUserProfile(contact.id) }
                                .padding(horizontal = dimens.screenMargin, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            YukiAvatar(
                                imageUrl = call.contactAvatar,
                                name = call.contactName,
                                size = dimens.chatAvatarSize
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = call.contactName,
                                    style = typo.body16.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (call.direction == CallDirection.MISSED) colors.pink else colors.textPrimary
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    when (call.direction) {
                                        CallDirection.INCOMING -> AppIcon(
                                            name = YukiIconName.REPLY_ARROW,
                                            contentDescription = "Incoming",
                                            tint = colors.primary,
                                            size = 14.dp
                                        )
                                        CallDirection.OUTGOING -> AppIcon(
                                            name = YukiIconName.ARROW_RIGHT,
                                            contentDescription = "Outgoing",
                                            tint = colors.textSecondary,
                                            size = 14.dp
                                        )
                                        CallDirection.MISSED -> AppIcon(
                                            name = YukiIconName.CLOSE_X,
                                            contentDescription = "Missed",
                                            tint = colors.pink,
                                            size = 14.dp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    val timeStr = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
                                        .format(Date(call.timestamp))
                                    Text(
                                        text = "$timeStr · ${call.durationText}",
                                        style = typo.support12,
                                        color = colors.textSecondary
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable { onStartCall(contact, call.type) },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(colors.cyanTint12),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AppIcon(
                                        name = if (call.type == CallType.VIDEO) YukiIconName.CHAT_VIDEO_OUTLINE else YukiIconName.CHAT_PHONE_OUTLINE,
                                        contentDescription = "Call back",
                                        tint = colors.primary,
                                        size = 20.dp
                                    )
                                }
                            }
                        }

                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = colors.divider,
                            modifier = Modifier.padding(start = 76.dp, end = dimens.screenMargin)
                        )
                    }
                }
            }
        }
    }
}

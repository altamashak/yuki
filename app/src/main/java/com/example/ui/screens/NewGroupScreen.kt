package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.model.Contact
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun NewGroupScreen(
    contacts: List<Contact>,
    onCreateGroup: (name: String, memberIds: List<String>) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableIntStateOf(1) }
    var selectedContacts by remember { mutableStateOf<List<Contact>>(emptyList()) }
    var groupName by remember { mutableStateOf("") }

    val context = LocalContext.current
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    BackHandler {
        if (step == 2) step = 1 else onBack()
    }

    if (step == 1) {
        SelectFriendsScreen(
            contacts = contacts,
            title = "New Group",
            confirmLabelPrefix = "Next",
            minSelection = 1,
            initialSelectedIds = selectedContacts.map { it.id }.toSet(),
            onConfirmSelection = { chosen ->
                selectedContacts = chosen
                step = 2
            },
            onBack = onBack,
            modifier = modifier
        )
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(colors.groupedBackground)
                .navigationBarsPadding()
        ) {
            YukiPushedTopBar(
                title = "Group Details",
                onBack = { step = 1 }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(dimens.screenMargin),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(colors.cyanTint12),
                    contentAlignment = Alignment.Center
                ) {
                    AppIcon(
                        name = YukiIconName.GROUPS,
                        contentDescription = null,
                        tint = colors.primary,
                        size = 44.dp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Surface(
                    shape = YukiThemeTokens.shapes.card,
                    color = colors.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Group Name",
                            style = typo.body14,
                            color = colors.textSecondary
                        )
                        YukiTextField(
                            value = groupName,
                            onValueChange = { if (it.length <= 50) groupName = it },
                            placeholder = "Enter group name"
                        )
                        Text(
                            text = "${groupName.length}/50",
                            style = typo.meta11,
                            color = colors.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Members (${selectedContacts.size})",
                    style = typo.body14,
                    color = colors.textSecondary,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(selectedContacts, key = { it.id }) { c ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(60.dp)
                        ) {
                            YukiAvatar(imageUrl = c.avatarUrl, name = c.name, size = 44.dp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = c.name,
                                style = typo.meta11,
                                color = colors.textSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                YukiPrimaryButton(
                    text = "Create Group",
                    enabled = groupName.isNotBlank() && selectedContacts.isNotEmpty(),
                    onClick = {
                        val trimmed = groupName.trim()
                        onCreateGroup(trimmed, selectedContacts.map { it.id })
                        Toast.makeText(context, "Group \"$trimmed\" created", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

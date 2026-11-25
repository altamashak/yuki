package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.Contact
import com.example.ui.components.*
import com.example.ui.theme.*

/**
 * S-PR4 — Member Preview Screen (used from ID Search & QR Scan)
 */
@Composable
fun MemberPreviewScreen(
    contact: Contact,
    isAlreadyContact: Boolean,
    onAddContact: (Contact) -> Unit,
    onMessageClick: (Contact) -> Unit,
    onBlockUser: (Contact) -> Unit,
    onReportUser: (Contact, reason: String) -> Unit,
    onDone: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    var isAddedSuccess by remember { mutableStateOf(false) }
    var isAdding by remember { mutableStateOf(false) }
    var showFullId by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .navigationBarsPadding()
    ) {
        YukiPushedTopBar(
            title = if (isAddedSuccess) "Connected" else "Member",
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
                            text = { Text("Block Member", style = typo.body14, color = colors.pink) },
                            leadingIcon = { AppIcon(name = YukiIconName.BLOCK_CIRCLE, contentDescription = null, tint = colors.pink, size = 18.dp) },
                            onClick = {
                                showMenu = false
                                onBlockUser(contact)
                                Toast.makeText(context, "${contact.name} blocked", Toast.LENGTH_SHORT).show()
                                onBack()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Report Member", style = typo.body14, color = colors.pink) },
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

        if (isAddedSuccess) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                AnimatedVisibility(visible = true, enter = fadeIn() + scaleIn()) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(colors.cyanTint12),
                        contentAlignment = Alignment.Center
                    ) {
                        AppIcon(
                            name = YukiIconName.CHECK,
                            contentDescription = null,
                            tint = colors.primary,
                            size = 40.dp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "${contact.name} Added",
                    style = typo.title20,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "You can now chat, place voice & video calls, and share Voice Rooms.",
                    style = typo.body14,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(32.dp))

                YukiPrimaryButton(
                    text = "Message",
                    icon = YukiIconName.NAV_CHATS,
                    onClick = { onMessageClick(contact) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                YukiOutlineButton(
                    text = "Done",
                    onClick = onDone,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth()
                    .padding(horizontal = dimens.screenMargin, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    YukiAvatar(
                        imageUrl = contact.avatarUrl,
                        name = contact.name,
                        size = 88.dp,
                        shape = RoundedCornerShape(20.dp),
                        isOnline = contact.isOnline
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = contact.name,
                        style = typo.title20,
                        color = colors.textPrimary
                    )

                    if (contact.username.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = contact.username,
                            style = typo.body14,
                            color = colors.textSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        shape = YukiThemeTokens.shapes.pill,
                        color = colors.cyanTint8,
                        modifier = Modifier.clickable {
                            showFullId = !showFullId
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("YUKI ID", contact.yukiId))
                            Toast.makeText(context, "YUKI ID copied", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppIcon(
                                name = YukiIconName.SHIELD_CHECK,
                                contentDescription = null,
                                tint = colors.primary,
                                size = 15.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (showFullId) "ID: YK-${contact.yukiId}" else "ID: ${contact.maskedYukiId}",
                                style = typo.support12.copy(fontWeight = FontWeight.SemiBold),
                                color = if (colors.isDark) colors.primary else colors.primaryPressed
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            AppIcon(
                                name = YukiIconName.COPY_OUTLINE,
                                contentDescription = "Copy YUKI ID",
                                tint = colors.primary,
                                size = 14.dp
                            )
                        }
                    }

                    if (contact.bio.isNotBlank()) {
                        Spacer(modifier = Modifier.height(18.dp))
                        Surface(
                            shape = YukiThemeTokens.shapes.card,
                            color = colors.shell,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = contact.bio,
                                style = typo.body14,
                                color = colors.textSecondary,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }

                    if (contact.mutualContactsCount > 0) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "${contact.mutualContactsCount} mutual contacts on 雪 YUKI",
                            style = typo.support12,
                            color = colors.textSecondary
                        )
                    }
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    if (isAlreadyContact) {
                        YukiPrimaryButton(
                            text = "Message",
                            icon = YukiIconName.NAV_CHATS,
                            onClick = { onMessageClick(contact) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        YukiPrimaryButton(
                            text = "Add Contact",
                            icon = YukiIconName.PERSON_ADD,
                            isLoading = isAdding,
                            onClick = {
                                isAdding = true
                                onAddContact(contact)
                                isAdding = false
                                isAddedSuccess = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    if (showReportDialog) {
        var reportReason by remember { mutableStateOf("Spam or suspicious activity") }
        YukiDialog(
            onDismissRequest = { showReportDialog = false },
            title = "Report Member",
            confirmText = "Submit Report",
            isDestructive = true,
            onConfirm = {
                onReportUser(contact, reportReason)
                showReportDialog = false
                Toast.makeText(context, "Report submitted. Thank you for keeping 雪 YUKI safe.", Toast.LENGTH_LONG).show()
            }
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Select a reason for reporting ${contact.name}:",
                    style = typo.support12,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                listOf(
                    "Spam or suspicious activity",
                    "Harassment or unwanted contact",
                    "Inappropriate content or profile",
                    "Impersonation"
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
            }
        }
    }
}

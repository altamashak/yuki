package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ActiveSession
import com.example.model.Contact
import com.example.model.PrivacySettings
import com.example.ui.components.*
import com.example.ui.theme.*

/**
 * Restyled legacy SettingsScreen using YukiThemeTokens (zero Forest Green).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: PrivacySettings,
    blockedUsers: List<Contact>,
    activeSessions: List<ActiveSession>,
    onUpdateSettings: (PrivacySettings) -> Unit,
    onUnblockUser: (String) -> Unit,
    onSignOutOtherSessions: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    var currentSettings by remember(settings) { mutableStateOf(settings) }
    var showCleanupDialog by remember { mutableStateOf(false) }
    var showBlockedUsersSheet by remember { mutableStateOf(false) }
    var showSessionsSheet by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.groupedBackground)
            .navigationBarsPadding()
    ) {
        YukiPushedTopBar(title = "Privacy & Security", onBack = onBack)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { SectionHeader("PRIVACY") }

            item {
                YukiSettingsGroup {
                    SettingToggleItem(
                        title = "Read Receipts",
                        subtitle = "Show read indicators when messages are opened",
                        checked = currentSettings.readReceipts,
                        onCheckedChange = {
                            currentSettings = currentSettings.copy(readReceipts = it)
                            onUpdateSettings(currentSettings)
                        }
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = colors.divider)
                    SettingToggleItem(
                        title = "Typing Indicators",
                        subtitle = "Let participants see when you are composing a reply",
                        checked = currentSettings.typingIndicators,
                        onCheckedChange = {
                            currentSettings = currentSettings.copy(typingIndicators = it)
                            onUpdateSettings(currentSettings)
                        }
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = colors.divider)
                    SettingToggleItem(
                        title = "Discoverable by YUKI ID",
                        subtitle = "Allow members to search your profile by YUKI ID",
                        checked = currentSettings.findByYukiId,
                        onCheckedChange = {
                            currentSettings = currentSettings.copy(findByYukiId = it)
                            onUpdateSettings(currentSettings)
                        }
                    )
                }
            }

            item {
                YukiSettingsGroup {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Who Can Contact Me", style = typo.body16, color = colors.textPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Everyone", "Contacts Only").forEach { opt ->
                                YukiChip(
                                    text = opt,
                                    selected = currentSettings.whoCanContactMe == opt,
                                    onClick = {
                                        currentSettings = currentSettings.copy(whoCanContactMe = opt)
                                        onUpdateSettings(currentSettings)
                                    }
                                )
                            }
                        }
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = colors.divider)
                    YukiSettingsRow(
                        label = "Blocked Users",
                        value = if (blockedUsers.isEmpty()) "None" else "${blockedUsers.size}",
                        showDivider = false,
                        onClick = { showBlockedUsersSheet = true }
                    )
                }
            }

            item { SectionHeader("SECURITY") }

            item {
                YukiSettingsGroup {
                    SettingToggleItem(
                        title = "App Lock",
                        subtitle = "Require PIN when returning to 雪 YUKI",
                        checked = currentSettings.appLockEnabled,
                        onCheckedChange = {
                            currentSettings = currentSettings.copy(appLockEnabled = it)
                            onUpdateSettings(currentSettings)
                        }
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = colors.divider)
                    YukiSettingsRow(
                        label = "Active Sessions",
                        value = "${activeSessions.size}",
                        showDivider = true,
                        onClick = { showSessionsSheet = true }
                    )
                    YukiSettingsRow(
                        label = "Auto Chat Cleanup (24h)",
                        value = if (currentSettings.autoCleanup24h) "On" else "Off",
                        trailing = {
                            YukiSwitch(
                                checked = currentSettings.autoCleanup24h,
                                onCheckedChange = {
                                    if (it) showCleanupDialog = true
                                    else {
                                        currentSettings = currentSettings.copy(autoCleanup24h = false)
                                        onUpdateSettings(currentSettings)
                                    }
                                }
                            )
                        },
                        showDivider = false,
                        onClick = { showCleanupDialog = true }
                    )
                }
            }
        }
    }

    if (showBlockedUsersSheet) {
        YukiBottomSheet(onDismissRequest = { showBlockedUsersSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = dimens.screenMargin, vertical = 16.dp)
            ) {
                Text("Blocked Users", style = typo.heading17, color = colors.textPrimary)
                Spacer(modifier = Modifier.height(12.dp))
                if (blockedUsers.isEmpty()) {
                    YukiEmptyState(message = "You haven't blocked anyone.")
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(blockedUsers, key = { it.id }) { u ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                YukiAvatar(imageUrl = u.avatarUrl, name = u.name, size = 42.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(u.name, style = typo.body16, color = colors.textPrimary)
                                    Text(u.maskedYukiId, style = typo.support12, color = colors.textSecondary)
                                }
                                YukiTextAction(
                                    text = "Unblock",
                                    onClick = {
                                        onUnblockUser(u.id)
                                        Toast.makeText(context, "Unblocked ${u.name}", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSessionsSheet) {
        YukiBottomSheet(onDismissRequest = { showSessionsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = dimens.screenMargin, vertical = 16.dp)
            ) {
                Text("Active Sessions", style = typo.heading17, color = colors.textPrimary)
                Spacer(modifier = Modifier.height(12.dp))
                activeSessions.forEach { sess ->
                    Surface(
                        shape = YukiThemeTokens.shapes.card,
                        color = colors.shell,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            AppIcon(name = YukiIconName.VIBRATE_PHONE, contentDescription = null, tint = colors.primary, size = 22.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sess.deviceName, style = typo.body16, color = colors.textPrimary)
                                Text("${sess.platform} · ${sess.lastActive}", style = typo.support12, color = colors.textSecondary)
                            }
                            if (sess.isCurrentDevice) {
                                Text("This device", style = typo.meta11.copy(fontWeight = FontWeight.SemiBold), color = colors.primary)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        onSignOutOtherSessions()
                        Toast.makeText(context, "Signed out of all other sessions", Toast.LENGTH_SHORT).show()
                        showSessionsSheet = false
                    },
                    shape = YukiThemeTokens.shapes.pill,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.pink, contentColor = YukiWhite),
                    modifier = Modifier.fillMaxWidth().heightIn(min = dimens.primaryButtonHeight)
                ) {
                    Text("Sign Out All Other Devices", style = typo.body16.copy(fontWeight = FontWeight.SemiBold))
                }
            }
        }
    }

    if (showCleanupDialog) {
        YukiDialog(
            onDismissRequest = { showCleanupDialog = false },
            title = "Auto Chat Cleanup (24h)",
            message = "Local views of eligible messages older than 24 hours will be cleared automatically.",
            confirmText = "Enable",
            onConfirm = {
                currentSettings = currentSettings.copy(autoCleanup24h = true)
                onUpdateSettings(currentSettings)
                showCleanupDialog = false
            }
        )
    }
}

@Composable
fun SettingToggleItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = typo.body16, color = colors.textPrimary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, style = typo.support12, color = colors.textSecondary)
        }
        Spacer(modifier = Modifier.width(12.dp))
        YukiSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

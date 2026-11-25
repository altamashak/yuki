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
import com.example.model.User
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
private fun PrivacyRadioOptionListScreen(
    title: String,
    description: String,
    options: List<Pair<String, String?>>,
    selectedOption: String,
    onSelect: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    var selected by remember(selectedOption) { mutableStateOf(selectedOption) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.groupedBackground)
            .navigationBarsPadding()
    ) {
        YukiPushedTopBar(title = title, onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth()
                .padding(horizontal = dimens.screenMargin, vertical = 16.dp)
        ) {
            Text(
                text = description,
                style = typo.body14,
                color = colors.textSecondary,
                modifier = Modifier.padding(bottom = 14.dp)
            )
            YukiSettingsGroup {
                options.forEachIndexed { idx, (opt, subtitle) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selected = opt
                                onSelect(opt)
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = opt, style = typo.body16, color = colors.textPrimary)
                            if (!subtitle.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = subtitle, style = typo.support12, color = colors.textSecondary)
                            }
                        }
                        RadioButton(
                            selected = selected.equals(opt, ignoreCase = true),
                            onClick = {
                                selected = opt
                                onSelect(opt)
                            },
                            colors = RadioButtonDefaults.colors(selectedColor = colors.primary)
                        )
                    }
                    if (idx < options.lastIndex) {
                        HorizontalDivider(thickness = 0.5.dp, color = colors.divider)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileVisibilityScreen(
    currentVisibility: String,
    onSave: (String) -> Unit,
    onBack: () -> Unit
) {
    PrivacyRadioOptionListScreen(
        title = "Profile Visibility",
        description = "Choose who can see your profile photo, bio, and online presence on 雪 YUKI.",
        options = listOf("Everyone" to null, "My Contacts" to null, "Nobody" to null),
        selectedOption = currentVisibility,
        onSelect = onSave,
        onBack = onBack
    )
}

@Composable
fun LastSeenScreen(
    currentLastSeen: String,
    onSave: (String) -> Unit,
    onBack: () -> Unit
) {
    PrivacyRadioOptionListScreen(
        title = "Last Seen & Online",
        description = "If you hide your Last Seen status, you also won't see others' Last Seen timestamps.",
        options = listOf("Everyone" to null, "Contacts Only" to null, "Nobody" to null),
        selectedOption = currentLastSeen,
        onSelect = onSave,
        onBack = onBack
    )
}

@Composable
fun WhoCanContactMeScreen(
    currentSetting: String,
    onSave: (String) -> Unit,
    onBack: () -> Unit
) {
    PrivacyRadioOptionListScreen(
        title = "Who Can Contact Me",
        description = "Control who can start direct chats and calls with your YUKI ID.",
        options = listOf(
            "Everyone" to "Anyone with your YUKI ID or QR code",
            "Contacts Only" to "Only members in your contacts list",
            "Approval Required" to "New messages arrive as requests first"
        ),
        selectedOption = currentSetting,
        onSelect = onSave,
        onBack = onBack
    )
}

@Composable
fun StoryPrivacyScreen(
    currentPrivacy: String,
    onSave: (String) -> Unit,
    onBack: () -> Unit
) {
    PrivacyRadioOptionListScreen(
        title = "Story Privacy",
        description = "Choose who can view your newly posted 24-hour Stories.",
        options = listOf("Everyone" to null, "Contacts Only" to null, "Close Friends" to null),
        selectedOption = currentPrivacy,
        onSelect = onSave,
        onBack = onBack
    )
}

@Composable
fun DisappearingDefaultScreen(
    currentTtl: Long,
    onSave: (Long) -> Unit,
    onBack: () -> Unit
) {
    val options = listOf(
        0L to "Off",
        86400L to "24 Hours",
        604800L to "7 Days",
        2592000L to "30 Days"
    )
    val currentLabel = options.firstOrNull { it.first == currentTtl }?.second ?: "Off"
    PrivacyRadioOptionListScreen(
        title = "Disappearing Messages",
        description = "When enabled, newly started chats will automatically erase messages after the chosen timer.",
        options = options.map { it.second to null },
        selectedOption = currentLabel,
        onSelect = { chosenLabel ->
            val ttl = options.firstOrNull { it.second == chosenLabel }?.first ?: 0L
            onSave(ttl)
        },
        onBack = onBack
    )
}

@Composable
fun BlockedUsersScreen(
    blockedUsers: List<Contact>,
    onUnblock: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.groupedBackground)
            .navigationBarsPadding()
    ) {
        YukiPushedTopBar(title = "Blocked Users", onBack = onBack)

        if (blockedUsers.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                YukiEmptyState(
                    message = "No blocked members",
                    icon = YukiIconName.SHIELD_CHECK
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(blockedUsers, key = { it.id }) { user ->
                    YukiSettingsGroup {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            YukiAvatar(imageUrl = user.avatarUrl, name = user.name, size = 44.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(user.name, style = typo.body16, color = colors.textPrimary)
                                Text(user.username, style = typo.support12, color = colors.textSecondary)
                            }
                            YukiOutlineButton(
                                text = "Unblock",
                                height = 36.dp,
                                onClick = {
                                    onUnblock(user.id)
                                    Toast.makeText(context, "${user.name} unblocked", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppLockSettingsScreen(
    settings: PrivacySettings,
    onUpdateSettings: (PrivacySettings) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    var isEnabled by remember(settings.appLockEnabled) { mutableStateOf(settings.appLockEnabled) }
    var pin by remember(settings.pinCode) { mutableStateOf(settings.pinCode) }
    var showPinDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.groupedBackground)
            .navigationBarsPadding()
    ) {
        YukiPushedTopBar(title = "App Lock", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth()
                .padding(horizontal = dimens.screenMargin, vertical = 16.dp)
        ) {
            YukiSettingsGroup {
                YukiSettingsRow(
                    icon = YukiIconName.LOCK_OUTLINE,
                    label = "Require PIN or Biometrics",
                    trailing = {
                        YukiSwitch(
                            checked = isEnabled,
                            onCheckedChange = {
                                isEnabled = it
                                onUpdateSettings(settings.copy(appLockEnabled = it))
                                Toast.makeText(
                                    context,
                                    if (it) "App Lock turned ON" else "App Lock turned OFF",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    },
                    showDivider = isEnabled
                )
                if (isEnabled) {
                    YukiSettingsRow(
                        icon = YukiIconName.LOCK_OPEN,
                        label = "Change PIN Code",
                        value = "${pin.length} digits",
                        showDivider = false,
                        onClick = { showPinDialog = true }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            InfoRow(text = "App Lock protects your conversations when returning to 雪 YUKI.")
        }
    }

    if (showPinDialog) {
        var tempPin by remember { mutableStateOf("") }
        YukiDialog(
            onDismissRequest = { showPinDialog = false },
            title = "Set New PIN",
            confirmText = "Save PIN",
            confirmEnabled = tempPin.length in 4..6,
            onConfirm = {
                if (tempPin.length >= 4) {
                    pin = tempPin
                    onUpdateSettings(settings.copy(pinCode = tempPin))
                    showPinDialog = false
                    Toast.makeText(context, "PIN code updated", Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            YukiTextField(
                value = tempPin,
                onValueChange = { raw ->
                    val digits = raw.filter { it.isDigit() }.take(6)
                    tempPin = digits
                },
                placeholder = "Enter 4-6 digits",
                keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword
            )
        }
    }
}

@Composable
fun ActiveSessionsScreen(
    sessions: List<ActiveSession>,
    onSignOutOtherSessions: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.groupedBackground)
            .navigationBarsPadding()
    ) {
        YukiPushedTopBar(title = "Active Sessions", onBack = onBack)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { SectionHeader("THIS DEVICE") }

            item {
                val current = sessions.find { it.isCurrentDevice }
                    ?: ActiveSession("curr", "Android Device", "Android", "Active now", true)
                YukiSettingsGroup {
                    YukiSettingsRow(
                        icon = YukiIconName.VIBRATE_PHONE,
                        label = current.deviceName,
                        value = "Online",
                        valueColor = colors.primary,
                        showChevron = false,
                        showDivider = false
                    )
                }
            }

            val others = sessions.filterNot { it.isCurrentDevice }
            if (others.isNotEmpty()) {
                item { SectionHeader("OTHER SESSIONS") }
                item {
                    YukiSettingsGroup {
                        others.forEachIndexed { idx, s ->
                            YukiSettingsRow(
                                icon = YukiIconName.GLOBE_PUBLIC,
                                label = s.deviceName,
                                value = s.lastActive,
                                showChevron = false,
                                showDivider = idx < others.lastIndex
                            )
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            onSignOutOtherSessions()
                            Toast.makeText(context, "Signed out of all other sessions", Toast.LENGTH_SHORT).show()
                        },
                        shape = YukiThemeTokens.shapes.pill,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.pinkTint12,
                            contentColor = colors.pink
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = dimens.primaryButtonHeight)
                    ) {
                        Text("Sign Out All Other Devices", style = typo.body16.copy(fontWeight = FontWeight.SemiBold))
                    }
                }
            }
        }
    }
}

@Composable
fun LoginSecurityScreen(
    user: User?,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val colors = YukiThemeTokens.colors
    val dimens = YukiThemeTokens.dimens

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.groupedBackground)
            .navigationBarsPadding()
    ) {
        YukiPushedTopBar(title = "Login & Security", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth()
                .padding(horizontal = dimens.screenMargin, vertical = 16.dp)
        ) {
            YukiSettingsGroup {
                YukiSettingsRow(
                    icon = YukiIconName.USER_OUTLINE,
                    label = "Sign-In Provider",
                    value = "Google",
                    showChevron = false,
                    showDivider = true
                )
                YukiSettingsRow(
                    icon = YukiIconName.INFO_CIRCLE,
                    label = "Connected Account",
                    value = user?.email?.ifBlank { "Google Account" } ?: "Google Account",
                    showChevron = false,
                    showDivider = true
                )
                YukiSettingsRow(
                    icon = YukiIconName.SHIELD_CHECK,
                    label = "Session Token",
                    value = user?.id?.take(10) ?: "active",
                    showChevron = false,
                    showDivider = false
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            InfoRow(text = "Your account verification is secured by Google Identity Services.")
        }
    }
}

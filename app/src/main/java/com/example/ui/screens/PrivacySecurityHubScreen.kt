package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.PrivacySettings
import com.example.ui.components.*
import com.example.ui.theme.*

private data class SafetyBannerCardData(
    val title: String,
    val subtitle: String,
    val detail: String,
    val icon: YukiIconName,
    val gradientStart: Color,
    val gradientEnd: Color
)

/**
 * S-ST6 — Privacy & Security Hub
 * Includes 3 Safety Banner Cards ("Stay cautious...", "Spot scams", "Respect others' privacy")
 * + Privacy & Security grouped rows using YukiThemeTokens.
 * Excludes Youth/Parental control.
 */
@Composable
fun PrivacySecurityHubScreen(
    settings: PrivacySettings,
    blockedUsersCount: Int,
    activeSessionsCount: Int,
    hiddenChatsCount: Int = 0,
    onUpdateSettings: (PrivacySettings) -> Unit,
    onOpenProfileVisibility: () -> Unit,
    onOpenLastSeen: () -> Unit,
    onOpenWhoCanContactMe: () -> Unit,
    onOpenMomentsPrivacy: () -> Unit,
    onOpenStoryPrivacy: () -> Unit,
    onOpenDisappearingDefault: () -> Unit,
    onOpenBlockedUsers: () -> Unit,
    onOpenAppLock: () -> Unit,
    onOpenActiveSessions: () -> Unit,
    onOpenLoginSecurity: () -> Unit,
    onOpenHiddenChats: () -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    var selectedSafetyTip by remember { mutableStateOf<SafetyBannerCardData?>(null) }

    val safetyTips = remember(colors.isDark) {
        listOf(
            SafetyBannerCardData(
                title = "Stay cautious when meeting people online",
                subtitle = "Protect your personal details and contact info.",
                detail = "Keep conversations inside 雪 YUKI until you trust someone. Never share passwords, verification codes, home addresses, or financial information.",
                icon = YukiIconName.SHIELD_CHECK,
                gradientStart = colors.primary,
                gradientEnd = colors.primaryPressed
            ),
            SafetyBannerCardData(
                title = "Spot scams",
                subtitle = "Watch out for urgent payment or prize requests.",
                detail = "雪 YUKI never asks for money, gift cards, or security codes inside Voice Rooms or chats. Report suspicious accounts from any room or profile menu.",
                icon = YukiIconName.INFO_CIRCLE,
                gradientStart = colors.orange,
                gradientEnd = colors.pink
            ),
            SafetyBannerCardData(
                title = "Respect others' privacy",
                subtitle = "Keep room chats and shared moments welcoming.",
                detail = "Ask before sharing someone else's voice, photos, or profile link. You can mute, block, or report abusive behavior at any time.",
                icon = YukiIconName.LOCK_OUTLINE,
                gradientStart = colors.pink,
                gradientEnd = colors.primary
            )
        )
    }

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
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // S-ST6 Safety Banner Cards
            item(key = "safety_cards") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = dimens.screenMargin),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(safetyTips, key = { it.title }) { tip ->
                        Surface(
                            shape = YukiThemeTokens.shapes.card,
                            color = Color.Transparent,
                            modifier = Modifier
                                .width(272.dp)
                                .heightIn(min = 112.dp)
                                .clickable { selectedSafetyTip = tip }
                        ) {
                            Row(
                                modifier = Modifier
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(tip.gradientStart, tip.gradientEnd)
                                        )
                                    )
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tip.title,
                                        style = typo.body16.copy(fontWeight = FontWeight.Bold),
                                        color = YukiWhite,
                                        maxLines = 2
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = tip.subtitle,
                                        style = typo.support12,
                                        color = YukiWhite.copy(alpha = 0.88f),
                                        maxLines = 2
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                AppIcon(
                                    name = tip.icon,
                                    contentDescription = null,
                                    tint = YukiWhite.copy(alpha = 0.9f),
                                    size = 34.dp
                                )
                            }
                        }
                    }
                }
            }

            // PRIVACY GROUP
            item {
                SectionHeader(text = "PRIVACY")
                YukiSettingsGroup(modifier = Modifier.padding(horizontal = dimens.screenMargin)) {
                    YukiSettingsRow(
                        icon = YukiIconName.VISIBILITY_OUTLINE,
                        label = "Profile Visibility",
                        value = settings.profileVisibility,
                        showDivider = true,
                        onClick = onOpenProfileVisibility
                    )
                    YukiSettingsRow(
                        icon = YukiIconName.CLOCK_OUTLINE,
                        label = "Last Seen & Online",
                        value = settings.lastSeen,
                        showDivider = true,
                        onClick = onOpenLastSeen
                    )
                    YukiSettingsRow(
                        icon = YukiIconName.USER_OUTLINE,
                        label = "Who Can Contact Me",
                        value = settings.whoCanContactMe,
                        showDivider = true,
                        onClick = onOpenWhoCanContactMe
                    )
                    YukiSettingsRow(
                        icon = YukiIconName.SETTINGS_MOMENTS,
                        label = "Moments Privacy",
                        value = "Followers",
                        showDivider = true,
                        onClick = onOpenMomentsPrivacy
                    )
                    YukiSettingsRow(
                        icon = YukiIconName.GALLERY_OUTLINE,
                        label = "Story Privacy",
                        value = settings.storyVisibility,
                        showDivider = true,
                        onClick = onOpenStoryPrivacy
                    )
                    YukiSettingsRow(
                        icon = YukiIconName.CHAT_DOUBLE_CHECK,
                        label = "Read Receipts",
                        trailing = {
                            YukiSwitch(
                                checked = settings.readReceipts,
                                onCheckedChange = {
                                    onUpdateSettings(settings.copy(readReceipts = it))
                                    Toast.makeText(context, if (it) "Read receipts enabled" else "Read receipts disabled", Toast.LENGTH_SHORT).show()
                                }
                            )
                        },
                        showDivider = true
                    )
                    YukiSettingsRow(
                        icon = YukiIconName.CHAT_PAINTBRUSH,
                        label = "Typing Indicators",
                        trailing = {
                            YukiSwitch(
                                checked = settings.typingIndicators,
                                onCheckedChange = {
                                    onUpdateSettings(settings.copy(typingIndicators = it))
                                }
                            )
                        },
                        showDivider = true
                    )
                    YukiSettingsRow(
                        icon = YukiIconName.SETTINGS_VISITORS,
                        label = "Appear in Visitors",
                        trailing = {
                            YukiSwitch(
                                checked = settings.appearInVisitors,
                                onCheckedChange = {
                                    onUpdateSettings(settings.copy(appearInVisitors = it))
                                }
                            )
                        },
                        showDivider = true
                    )
                    YukiSettingsRow(
                        icon = YukiIconName.CLOCK_OUTLINE,
                        label = "Disappearing Messages",
                        value = when (settings.disappearingDefaultTtl) {
                            86400L -> "24 Hours"
                            604800L -> "7 Days"
                            2592000L -> "30 Days"
                            else -> "Off"
                        },
                        showDivider = true,
                        onClick = onOpenDisappearingDefault
                    )
                    YukiSettingsRow(
                        icon = YukiIconName.BLOCK_CIRCLE,
                        label = "Blocked Users",
                        value = "$blockedUsersCount",
                        showDivider = false,
                        onClick = onOpenBlockedUsers
                    )
                }
            }

            // SECURITY GROUP
            item {
                SectionHeader(text = "SECURITY")
                YukiSettingsGroup(modifier = Modifier.padding(horizontal = dimens.screenMargin)) {
                    YukiSettingsRow(
                        icon = YukiIconName.LOCK_OUTLINE,
                        label = "App Lock",
                        value = if (settings.appLockEnabled) "Enabled" else "Off",
                        showDivider = true,
                        onClick = onOpenAppLock
                    )
                    YukiSettingsRow(
                        icon = YukiIconName.GLOBE_PUBLIC,
                        label = "Active Sessions",
                        value = "$activeSessionsCount",
                        showDivider = true,
                        onClick = onOpenActiveSessions
                    )
                    YukiSettingsRow(
                        icon = YukiIconName.SHIELD_CHECK,
                        label = "Login & Security",
                        value = "Google",
                        showDivider = true,
                        onClick = onOpenLoginSecurity
                    )
                    YukiSettingsRow(
                        icon = YukiIconName.VISIBILITY_OFF,
                        label = "Hidden Chats",
                        value = if (hiddenChatsCount > 0) "$hiddenChatsCount" else "None",
                        showDivider = true,
                        onClick = onOpenHiddenChats
                    )
                    YukiSettingsRow(
                        icon = YukiIconName.VIBRATE_PHONE,
                        label = "Shake to Unlock",
                        trailing = {
                            YukiSwitch(
                                checked = settings.shakeToUnlockEnabled,
                                onCheckedChange = {
                                    onUpdateSettings(settings.copy(shakeToUnlockEnabled = it))
                                }
                            )
                        },
                        showDivider = false
                    )
                }
            }

            item {
                Text(
                    text = "Your privacy controls apply across chats, calls, Moments, and Stories.",
                    style = typo.support12,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(horizontal = dimens.screenMargin, vertical = 4.dp)
                )
            }
        }
    }

    selectedSafetyTip?.let { tip ->
        YukiDialog(
            onDismissRequest = { selectedSafetyTip = null },
            title = tip.title,
            message = tip.detail,
            confirmText = "Got it",
            cancelText = "Close",
            onConfirm = { selectedSafetyTip = null }
        )
    }
}

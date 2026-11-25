package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.model.User
import com.example.ui.components.*
import com.example.ui.theme.*

/**
 * Tab 5 — "Me" Profile Screen (§5 & §7.3, Light Design Tokens + all 15 PDF SETTINGS_* icons)
 */
@Composable
fun ProfileScreen(
    user: User?,
    @Suppress("UNUSED_PARAMETER")
    onOpenAddContact: () -> Unit,
    onShowQr: () -> Unit,
    onOpenEditProfile: () -> Unit,
    onOpenMoments: () -> Unit,
    onOpenSavedMoments: () -> Unit,
    onOpenVisitors: () -> Unit,
    onOpenContacts: () -> Unit,
    @Suppress("UNUSED_PARAMETER")
    onSwitchToChatsTab: () -> Unit,
    @Suppress("UNUSED_PARAMETER")
    onSwitchToCallsTab: () -> Unit,
    onOpenPrivacySecurity: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenStorage: () -> Unit,
    onOpenSettingsHub: () -> Unit,
    onOpenHelpSupport: () -> Unit,
    @Suppress("UNUSED_PARAMETER")
    onOpenAboutYuki: () -> Unit,
    @Suppress("UNUSED_PARAMETER")
    onOpenLegalDocument: (String) -> Unit,
    onOpenHiddenChats: () -> Unit = {},
    hasLowAccountSecurity: Boolean = false,
    onUpdateAvatar: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    coinBalance: Long = 1000L,
    onOpenWallet: () -> Unit = {},
    onOpenRanking: () -> Unit = {},
    onOpenTasks: () -> Unit = {},
    onOpenComponentGallery: () -> Unit = {}
) {
    val context = LocalContext.current
    val colors = YukiThemeTokens.colors

    var showIdSheet by remember { mutableStateOf(false) }
    var showAvatarOptions by remember { mutableStateOf(false) }
    var showAvatarViewer by remember { mutableStateOf(false) }
    var activeFeatureModal by remember { mutableStateOf<Pair<String, String>?>(null) }

    val avatarPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUpdateAvatar(uri.toString())
            Toast.makeText(context, "Profile photo updated", Toast.LENGTH_SHORT).show()
        }
    }

    fun copyYukiId() {
        val fullId = if (user?.yukiId.isNullOrBlank()) "" else "YK-${user?.yukiId}"
        if (fullId.isNotBlank()) {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("YUKI ID", fullId))
            Toast.makeText(context, "YUKI ID copied", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareInvite() {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Join ${user?.name ?: "me"} on 雪 YUKI!\nYUKI ID: YK-${user?.yukiId ?: ""}\nhttps://yuki.app"
            )
        }
        context.startActivity(Intent.createChooser(shareIntent, "Invite Friends to 雪 YUKI"))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpecBgAlt)
    ) {
        // White Top Bar: "Me" + CoinPill + Gear
        Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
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
                    text = "Me",
                    fontFamily = NunitoFontFamily,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecNavy,
                    modifier = Modifier.weight(1f)
                )
                CoinPill(
                    balance = coinBalance.toString(),
                    onClick = onOpenWallet
                )
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    onClick = onOpenSettingsHub,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("profile_settings_button")
                ) {
                    AppIcon(
                        name = YukiIconName.SETTINGS_GEAR,
                        contentDescription = "Settings",
                        tint = SpecNavy,
                        size = 22.dp
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Hero Header Card + 4 Quick Shortcuts
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFFEAF9FE), Color.White)
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenEditProfile),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(84.dp)) {
                            YukiAvatar(
                                imageUrl = user?.avatarUrl ?: "",
                                name = user?.name ?: "YUKI",
                                size = 84.dp,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.clickable {
                                    if (!user?.avatarUrl.isNullOrBlank()) showAvatarViewer = true
                                    else showAvatarOptions = true
                                }
                            )
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .align(Alignment.BottomEnd)
                                    .offset(x = 4.dp, y = 4.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(1.dp, SpecCardBorder, CircleShape)
                                    .clickable { showAvatarOptions = true },
                                contentAlignment = Alignment.Center
                            ) {
                                AppIcon(
                                    name = YukiIconName.CAMERA_OUTLINE,
                                    contentDescription = "Change profile photo",
                                    tint = SpecCyan,
                                    size = 13.dp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = user?.name?.ifBlank { "雪 YUKI Member" } ?: "雪 YUKI Member",
                                    fontFamily = NunitoFontFamily,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SpecNavy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                LevelBadge(level = 4, vipTier = "V1")
                            }

                            if (!user?.bio.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = user.bio,
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 13.sp,
                                    color = SpecSlate,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else if (!user?.username.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                val handle = if (user.username.startsWith("@")) user.username else "@${user.username}"
                                Text(
                                    text = handle,
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 13.sp,
                                    color = SpecSlate,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFF3F4FA),
                                modifier = Modifier.clickable { showIdSheet = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "ID: ${user?.maskedYukiId ?: "YK-••••"}",
                                        fontFamily = PoppinsFontFamily,
                                        fontSize = 12.sp,
                                        color = SpecSlate
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clickable { copyYukiId() },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AppIcon(
                                            name = YukiIconName.COPY_OUTLINE,
                                            contentDescription = "Copy YUKI ID",
                                            tint = SpecCyan,
                                            size = 13.dp
                                        )
                                    }
                                }
                            }
                        }

                        IconButton(
                            onClick = onOpenEditProfile,
                            modifier = Modifier.size(44.dp)
                        ) {
                            AppIcon(
                                name = YukiIconName.CHEVRON_RIGHT,
                                contentDescription = "Edit Profile",
                                tint = SpecLavGrey,
                                size = 15.dp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // 4 × 54dp Quick Shortcuts
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileQuickShortcut(
                            icon = YukiIconName.CHAT_PAINTBRUSH,
                            label = "Edit Profile",
                            onClick = onOpenEditProfile,
                            testTag = "profile_shortcut_edit"
                        )
                        ProfileQuickShortcut(
                            icon = YukiIconName.QR_CODE,
                            label = "My QR",
                            onClick = onShowQr,
                            testTag = "profile_shortcut_qr"
                        )
                        ProfileQuickShortcut(
                            icon = YukiIconName.GROUPS,
                            label = "Contacts",
                            onClick = onOpenContacts,
                            testTag = "profile_shortcut_contacts"
                        )
                        ProfileQuickShortcut(
                            icon = YukiIconName.VISIBILITY_OUTLINE,
                            label = "Visitors",
                            onClick = onOpenVisitors,
                            testTag = "profile_shortcut_visitors"
                        )
                    }
                }
            }

            // Group 1: Member Center & Showcase (VIP, Shop, Play Show, My Home)
            item {
                SettingsGroup {
                    SettingsRow(
                        leadingIcon = YukiIconName.SETTINGS_VIP_CENTER,
                        title = "VIP Center",
                        valueText = "V1 Active",
                        onClick = onOpenWallet
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 52.dp))
                    SettingsRow(
                        leadingIcon = YukiIconName.SETTINGS_SHOP,
                        title = "Shop",
                        valueText = "Frames & Gifts",
                        onClick = onOpenWallet
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 52.dp))
                    SettingsRow(
                        leadingIcon = YukiIconName.SETTINGS_PLAY_SHOW,
                        title = "Play Show",
                        valueText = "Live Rank",
                        onClick = onOpenRanking
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 52.dp))
                    SettingsRow(
                        leadingIcon = YukiIconName.SETTINGS_MY_HOME,
                        title = "My Home",
                        onClick = onOpenEditProfile
                    )
                }
            }

            // Group 2: Social & Growth (Moments, Saved, Stats, Visitors, Invite, Badges, Contributions)
            item {
                SettingsGroup {
                    SettingsRow(
                        leadingIcon = YukiIconName.SETTINGS_MOMENTS,
                        title = "Moments",
                        onClick = onOpenMoments
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 52.dp))
                    SettingsRow(
                        leadingIcon = YukiIconName.FEED_BOOKMARK,
                        title = "Saved Moments",
                        onClick = onOpenSavedMoments
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 52.dp))
                    SettingsRow(
                        leadingIcon = YukiIconName.SETTINGS_STATS,
                        title = "Stats & Ranking",
                        onClick = onOpenRanking
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 52.dp))
                    SettingsRow(
                        leadingIcon = YukiIconName.SETTINGS_VISITORS,
                        title = "Visitors",
                        onClick = onOpenVisitors
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 52.dp))
                    SettingsRow(
                        leadingIcon = YukiIconName.SETTINGS_INVITE_FRIENDS,
                        title = "Invite Friends",
                        onClick = { shareInvite() }
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 52.dp))
                    SettingsRow(
                        leadingIcon = YukiIconName.SETTINGS_BADGE,
                        title = "Badges",
                        valueText = "3 Unlocked",
                        onClick = onOpenTasks
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 52.dp))
                    SettingsRow(
                        leadingIcon = YukiIconName.SETTINGS_CONTRIBUTIONS,
                        title = "Contributions",
                        onClick = onOpenTasks
                    )
                }
            }

            // Group 3: Privacy, Safety, Language & Preferences
            item {
                SettingsGroup {
                    SettingsRow(
                        leadingIcon = YukiIconName.SETTINGS_SECURITY_CENTER,
                        title = "Privacy & Security",
                        onClick = onOpenPrivacySecurity
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 52.dp))
                    SettingsRow(
                        leadingIcon = YukiIconName.LOCK_OUTLINE,
                        title = "Hidden Chats",
                        onClick = onOpenHiddenChats
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 52.dp))
                    SettingsRow(
                        leadingIcon = YukiIconName.SETTINGS_LANGUAGE,
                        title = "Language",
                        valueText = "English",
                        onClick = {
                            activeFeatureModal = "Language" to "YUKI automatically displays all global scripts (Bengali, Kannada, Japanese, Hindi, and Latin) cleanly with Noto Unicode fallback."
                        }
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 52.dp))
                    SettingsRow(
                        leadingIcon = YukiIconName.SETTINGS_PARENTAL,
                        title = "Parental Control",
                        onClick = {
                            activeFeatureModal = "Parental Control" to "18+ age verification is enforced on profile setup. Enable App Lock inside Privacy & Security for additional protection."
                        }
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 52.dp))
                    SettingsRow(
                        leadingIcon = YukiIconName.BELL_OUTLINE,
                        title = "Notifications",
                        onClick = onOpenNotifications
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 52.dp))
                    SettingsRow(
                        leadingIcon = YukiIconName.SLIDERS_TUNE,
                        title = "Appearance",
                        onClick = onOpenAppearance
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 52.dp))
                    SettingsRow(
                        leadingIcon = YukiIconName.FILE_OUTLINE,
                        title = "Storage & Data",
                        onClick = onOpenStorage
                    )
                }
            }

            // Group 4: Support, Settings & Design System Gallery
            item {
                SettingsGroup {
                    SettingsRow(
                        leadingIcon = YukiIconName.SETTINGS_HELP_CENTER,
                        title = "Help Center",
                        onClick = onOpenHelpSupport
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 52.dp))
                    SettingsRow(
                        leadingIcon = YukiIconName.SETTINGS_GEAR,
                        title = "Settings",
                        valueText = if (hasLowAccountSecurity) "Low account security" else null,
                        onClick = onOpenSettingsHub
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 52.dp))
                    SettingsRow(
                        leadingIcon = YukiIconName.GRID_FOUR,
                        title = "Component Gallery",
                        valueText = "UI Spec",
                        onClick = onOpenComponentGallery,
                        modifier = Modifier.testTag("profile_component_gallery_row")
                    )
                }
            }

            // Footer
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "雪 YUKI · Version ${BuildConfig.VERSION_NAME}",
                        fontFamily = PoppinsFontFamily,
                        fontSize = 12.sp,
                        color = SpecSlate
                    )
                }
            }
        }
    }

    // Feature Info Modal
    activeFeatureModal?.let { (title, body) ->
        YukiDialog(
            onDismissRequest = { activeFeatureModal = null },
            title = title,
            message = body,
            confirmText = "OK",
            cancelText = null,
            onConfirm = { activeFeatureModal = null }
        )
    }

    // YUKI ID Details Sheet
    if (showIdSheet) {
        SpecBottomSheet(onDismiss = { showIdSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(SpecCyanSoft),
                    contentAlignment = Alignment.Center
                ) {
                    AppIcon(
                        name = YukiIconName.SHIELD_CHECK,
                        contentDescription = null,
                        tint = SpecCyan,
                        size = 28.dp
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Your YUKI ID",
                    fontFamily = NunitoFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecNavy
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Share your YUKI ID or QR code with friends to connect directly.",
                    fontFamily = PoppinsFontFamily,
                    fontSize = 14.sp,
                    color = SpecSlate,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SpecCyanSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "YK-${user?.yukiId ?: ""}",
                        fontFamily = NunitoFontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = SpecNavy,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                PrimaryButton(
                    text = "Copy Full ID",
                    variant = PrimaryButtonVariant.CYAN,
                    trailingIcon = YukiIconName.COPY_OUTLINE,
                    onClick = {
                        copyYukiId()
                        showIdSheet = false
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
                YukiOutlineButton(
                    text = "Show QR Code",
                    onClick = {
                        showIdSheet = false
                        onShowQr()
                    },
                    color = SpecCyan,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    // Avatar Options Sheet
    if (showAvatarOptions) {
        SpecBottomSheet(onDismiss = { showAvatarOptions = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp)
            ) {
                Text(
                    text = "Profile Photo",
                    fontFamily = NunitoFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecNavy,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
                YukiSettingsRow(
                    icon = YukiIconName.GALLERY_OUTLINE,
                    label = "Choose from Gallery",
                    showChevron = false,
                    showDivider = !user?.avatarUrl.isNullOrBlank(),
                    onClick = {
                        showAvatarOptions = false
                        avatarPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                )
                if (!user?.avatarUrl.isNullOrBlank()) {
                    YukiSettingsRow(
                        icon = YukiIconName.DELETE_OUTLINE,
                        label = "Remove Current Photo",
                        labelColor = SpecRed,
                        showChevron = false,
                        showDivider = false,
                        onClick = {
                            showAvatarOptions = false
                            onUpdateAvatar("")
                            Toast.makeText(context, "Photo removed", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }

    // Fullscreen Avatar Viewer
    if (showAvatarViewer && !user?.avatarUrl.isNullOrBlank()) {
        Dialog(onDismissRequest = { showAvatarViewer = false }) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.9f))
                    .clickable { showAvatarViewer = false },
                contentAlignment = Alignment.Center
            ) {
                val resId = parseBundledDrawableRes(user?.avatarUrl)
                if (resId != null) {
                    AsyncImage(
                        model = resId,
                        contentDescription = "Avatar fullscreen",
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .clip(RoundedCornerShape(24.dp))
                    )
                } else {
                    AsyncImage(
                        model = user?.avatarUrl,
                        contentDescription = "Avatar fullscreen",
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .clip(RoundedCornerShape(24.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileQuickShortcut(
    icon: YukiIconName,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(SpecBgAlt),
            contentAlignment = Alignment.Center
        ) {
            AppIcon(
                name = icon,
                contentDescription = label,
                tint = SpecNavy,
                size = 22.dp
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontFamily = PoppinsFontFamily,
            fontSize = 12.sp,
            color = SpecNavy,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

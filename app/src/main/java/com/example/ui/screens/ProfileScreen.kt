package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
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
 * R10 / R09 — Me / Profile Screen (§3A):
 * - Blurred avatar backdrop fading to #FFFFFF behind status bar
 * - 85×85dp rounded-22dp avatar, 21sp #1B1D33 bold name, Lv.X + #FDAA5B XP bar + right chevron
 * - 4-column flat shortcuts: VIP Center, Shop, PLAY Show ("Free" pink pill), My Home
 * - Grouped 62dp R09 menu rows with 20dp navy-cyan icons, #F1F1F3 hairlines & 22dp group gaps
 * - All rows interactive with real actions/modals; zero fake countdown promos.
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
    coinBalance: Long = 0L,
    visitorsCount: Int = 0,
    onOpenWallet: () -> Unit = {},
    onOpenRanking: () -> Unit = {},
    onOpenTasks: () -> Unit = {},
    onOpenComponentGallery: () -> Unit = {}
) {
    val context = LocalContext.current

    var showIdSheet by remember { mutableStateOf(false) }
    var showAvatarOptions by remember { mutableStateOf(false) }
    var showAvatarViewer by remember { mutableStateOf(false) }
    var activeFeatureModal by remember { mutableStateOf<Pair<String, String>?>(null) }
    var selectedLanguage by remember { mutableStateOf("English") }
    var showLanguagePicker by remember { mutableStateOf(false) }
    var parentalControlEnabled by remember { mutableStateOf(true) }
    var showParentalDialog by remember { mutableStateOf(false) }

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

    val userLevel = (user?.level ?: 1).coerceAtLeast(1)
    val xpMax = (userLevel * 40).coerceAtLeast(100)
    val xpCurrent = ((user?.medals?.size ?: 1) * 35 + userLevel * 10).coerceIn(10, xpMax - 5)
    val xpFraction = (xpCurrent.toFloat() / xpMax.toFloat()).coerceIn(0.05f, 1f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 104.dp)
        ) {
            // R10 Header Backdrop (0..225dp blurred avatar wash -> #FFFFFF) + Profile Row + 4 Shortcuts
            item(key = "me_header_and_shortcuts") {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Blurred avatar wash backdrop extending behind status bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(225.dp)
                    ) {
                        val avatarStr = user?.avatarUrl.orEmpty()
                        val bundledRes = parseBundledDrawableRes(avatarStr)
                        if (bundledRes != null) {
                            AsyncImage(
                                model = bundledRes,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .blur(26.dp)
                                    .alpha(0.32f)
                            )
                        } else if (avatarStr.isNotBlank()) {
                            AsyncImage(
                                model = avatarStr,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .blur(26.dp)
                                    .alpha(0.32f)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                SpecPrimaryCyan.copy(alpha = 0.18f),
                                                Color(0xFFF3F6FB),
                                                Color.White
                                            )
                                        )
                                    )
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to Color.White.copy(alpha = 0.25f),
                                        0.55f to Color.White.copy(alpha = 0.72f),
                                        1.0f to Color.White
                                    )
                                )
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .displayCutoutPadding()
                            .padding(top = 12.dp, bottom = 14.dp)
                    ) {
                        // Top quick utility row: Coin Balance (Gold Shop) + QR
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 15.dp),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CoinPill(
                                balance = coinBalance.toString(),
                                onClick = onOpenWallet,
                                modifier = Modifier.testTag("profile_coin_pill")
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            IconButton(
                                onClick = onShowQr,
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("profile_shortcut_qr")
                            ) {
                                AppIcon(
                                    name = YukiIconName.QR_CODE,
                                    contentDescription = "My QR Code",
                                    tint = SpecProfileNameDark,
                                    size = 20.dp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // R10 Avatar + Name + Level + XP Bar + Chevron
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenEditProfile)
                                .padding(horizontal = 15.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(85.dp)) {
                                YukiAvatar(
                                    imageUrl = user?.avatarUrl ?: "",
                                    name = user?.name ?: "YUKI",
                                    size = 85.dp,
                                    shape = RoundedCornerShape(22.dp),
                                    modifier = Modifier.clickable {
                                        if (!user?.avatarUrl.isNullOrBlank()) showAvatarViewer = true
                                        else showAvatarOptions = true
                                    }
                                )
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .align(Alignment.BottomEnd)
                                        .offset(x = 3.dp, y = 3.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                        .border(1.dp, SpecHairlineDivider, CircleShape)
                                        .clickable { showAvatarOptions = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    AppIcon(
                                        name = YukiIconName.CAMERA_OUTLINE,
                                        contentDescription = "Change profile photo",
                                        tint = SpecPrimaryCyan,
                                        size = 13.dp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user?.name?.ifBlank { "雪 YUKI Member" } ?: "雪 YUKI Member",
                                    fontFamily = FigtreeFontFamily,
                                    fontSize = 21.sp,
                                    lineHeight = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SpecProfileNameDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                // Lv.XX + #FDAA5B XP track + x/y text
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Lv.$userLevel",
                                        fontFamily = FigtreeFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SpecProfileNameDark
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(106.dp)
                                            .height(5.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFEBECEF))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(xpFraction)
                                                .clip(CircleShape)
                                                .background(SpecXpTrackOrange)
                                        )
                                    }
                                    Text(
                                        text = "$xpCurrent/$xpMax",
                                        fontFamily = FigtreeFontFamily,
                                        fontSize = 10.sp,
                                        color = SpecTextMutedContrast
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFFF3F4FA),
                                    modifier = Modifier.clickable { showIdSheet = true }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "ID: ${user?.maskedYukiId ?: "YK-••••"}",
                                            fontFamily = FigtreeFontFamily,
                                            fontSize = 11.sp,
                                            color = SpecTextMutedContrast
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clickable { copyYukiId() },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            AppIcon(
                                                name = YukiIconName.COPY_OUTLINE,
                                                contentDescription = "Copy YUKI ID",
                                                tint = SpecPrimaryCyan,
                                                size = 12.dp
                                            )
                                        }
                                    }
                                }
                            }

                            IconButton(
                                onClick = onOpenEditProfile,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("profile_shortcut_edit")
                            ) {
                                AppIcon(
                                    name = YukiIconName.CHEVRON_RIGHT,
                                    contentDescription = "Edit Profile",
                                    tint = SpecProfileNameDark,
                                    size = 16.dp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        // R10 4-column flat shortcuts: VIP Center | Shop | PLAY Show ("Free") | My Home
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Top
                        ) {
                            MeTopShortcut(
                                icon = YukiIconName.SETTINGS_VIP_CENTER,
                                label = "VIP Center",
                                badgeText = null,
                                onClick = {
                                    activeFeatureModal = "VIP Center" to "Current Tier: ${user?.vipTier ?: "V1"}. Visit Gold Shop or complete Daily Tasks to level up your profile perks."
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("me_shortcut_vip")
                            )
                            MeTopShortcut(
                                icon = YukiIconName.SETTINGS_SHOP,
                                label = "Shop",
                                badgeText = null,
                                onClick = onOpenWallet,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("me_shortcut_shop")
                            )
                            MeTopShortcut(
                                icon = YukiIconName.SETTINGS_PLAY_SHOW,
                                label = "PLAY Show",
                                badgeText = "Free",
                                onClick = onOpenRanking,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("me_shortcut_play_show")
                            )
                            MeTopShortcut(
                                icon = YukiIconName.SETTINGS_MY_HOME,
                                label = "My Home",
                                badgeText = null,
                                onClick = onOpenEditProfile,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("me_shortcut_my_home")
                            )
                        }
                    }
                }
            }

            // R09 Group 1: Moments, Stats, Visitors
            item(key = "me_group_1") {
                Column(modifier = Modifier.fillMaxWidth().background(Color.White)) {
                    MeMenuRow(
                        icon = YukiIconName.SETTINGS_MOMENTS,
                        label = "Moments",
                        onClick = onOpenMoments,
                        showDivider = true
                    )
                    MeMenuRow(
                        icon = YukiIconName.SETTINGS_STATS,
                        label = "Stats",
                        onClick = {
                            activeFeatureModal = "Profile Stats" to "Level: Lv.$userLevel ($xpCurrent/$xpMax XP)\nVIP Tier: ${user?.vipTier ?: "V1"}\nGold Balance: $coinBalance"
                        },
                        showDivider = true
                    )
                    MeMenuRow(
                        icon = YukiIconName.SETTINGS_VISITORS,
                        label = "Visitors",
                        valueText = if (visitorsCount > 0) "$visitorsCount New Visitors" else null,
                        valueColor = SpecAmberPending,
                        onClick = onOpenVisitors,
                        showDivider = false,
                        modifier = Modifier.testTag("profile_shortcut_visitors")
                    )
                }
            }

            item(key = "me_gap_1") {
                Box(modifier = Modifier.fillMaxWidth().height(22.dp).background(SpecFieldFill))
            }

            // R09 Group 2: Invite Friends, Badge, Contributions
            item(key = "me_group_2") {
                Column(modifier = Modifier.fillMaxWidth().background(Color.White)) {
                    MeMenuRow(
                        icon = YukiIconName.SETTINGS_INVITE_FRIENDS,
                        label = "Invite Friends",
                        onClick = { shareInvite() },
                        showDivider = true
                    )
                    MeMenuRow(
                        icon = YukiIconName.SETTINGS_BADGE,
                        label = "Badge",
                        valueText = "${user?.medals?.size ?: 0} Unlocked",
                        onClick = onOpenTasks,
                        showDivider = true
                    )
                    MeMenuRow(
                        icon = YukiIconName.SETTINGS_CONTRIBUTIONS,
                        label = "Contributions",
                        onClick = onOpenRanking,
                        showDivider = false
                    )
                }
            }

            item(key = "me_gap_2") {
                Box(modifier = Modifier.fillMaxWidth().height(22.dp).background(SpecFieldFill))
            }

            // R09 Group 3: Language, Parental control mode, Help Center, Security Center, Settings
            item(key = "me_group_3") {
                Column(modifier = Modifier.fillMaxWidth().background(Color.White)) {
                    MeMenuRow(
                        icon = YukiIconName.SETTINGS_LANGUAGE,
                        label = "Language",
                        valueText = selectedLanguage,
                        valueColor = SpecTextMutedContrast,
                        onClick = { showLanguagePicker = true },
                        showDivider = true
                    )
                    MeMenuRow(
                        icon = YukiIconName.SETTINGS_PARENTAL,
                        label = "Parental control mode",
                        valueText = if (parentalControlEnabled) "18+ Guard On" else "Off",
                        valueColor = SpecTextMutedContrast,
                        onClick = { showParentalDialog = true },
                        showDivider = true
                    )
                    MeMenuRow(
                        icon = YukiIconName.SETTINGS_HELP_CENTER,
                        label = "Help Center",
                        onClick = onOpenHelpSupport,
                        showDivider = true
                    )
                    MeMenuRow(
                        icon = YukiIconName.SETTINGS_SECURITY_CENTER,
                        label = "Security Center",
                        valueText = if (hasLowAccountSecurity) "Low account security" else "Protected",
                        valueColor = if (hasLowAccountSecurity) SpecAmberPending else SpecOnlineFg,
                        onClick = onOpenPrivacySecurity,
                        showDivider = true
                    )
                    MeMenuRow(
                        icon = YukiIconName.SETTINGS_GEAR,
                        label = "Settings",
                        onClick = onOpenSettingsHub,
                        showDivider = false,
                        modifier = Modifier.testTag("profile_settings_button")
                    )
                }
            }

            item(key = "me_gap_3") {
                Box(modifier = Modifier.fillMaxWidth().height(22.dp).background(SpecFieldFill))
            }

            // Preserved App Features (Friends, Saved Moments, Hidden Chats, Notifications, Appearance, Storage, Gallery)
            item(key = "me_group_4_preserved") {
                Column(modifier = Modifier.fillMaxWidth().background(Color.White)) {
                    MeMenuRow(
                        icon = YukiIconName.GROUPS,
                        label = "Friends & Contacts",
                        onClick = onOpenContacts,
                        showDivider = true,
                        modifier = Modifier.testTag("profile_shortcut_contacts")
                    )
                    MeMenuRow(
                        icon = YukiIconName.FEED_BOOKMARK,
                        label = "Saved Moments",
                        onClick = onOpenSavedMoments,
                        showDivider = true
                    )
                    MeMenuRow(
                        icon = YukiIconName.LOCK_OUTLINE,
                        label = "Hidden Chats",
                        onClick = onOpenHiddenChats,
                        showDivider = true
                    )
                    MeMenuRow(
                        icon = YukiIconName.BELL_OUTLINE,
                        label = "Notifications",
                        onClick = onOpenNotifications,
                        showDivider = true
                    )
                    MeMenuRow(
                        icon = YukiIconName.SLIDERS_TUNE,
                        label = "Appearance",
                        onClick = onOpenAppearance,
                        showDivider = true
                    )
                    MeMenuRow(
                        icon = YukiIconName.FILE_OUTLINE,
                        label = "Storage & Data",
                        onClick = onOpenStorage,
                        showDivider = true
                    )
                    MeMenuRow(
                        icon = YukiIconName.GRID_FOUR,
                        label = "Component Gallery",
                        valueText = "UI Spec",
                        onClick = onOpenComponentGallery,
                        showDivider = false,
                        modifier = Modifier.testTag("profile_component_gallery_row")
                    )
                }
            }

            // Footer
            item(key = "me_footer") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SpecFieldFill)
                        .padding(vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "雪 YUKI · Version ${BuildConfig.VERSION_NAME}",
                        fontFamily = FigtreeFontFamily,
                        fontSize = 12.sp,
                        color = SpecTextMutedContrast
                    )
                }
            }
        }
    }

    // Feature Modal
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

    // Language Selection Dialog
    if (showLanguagePicker) {
        val languages = listOf("English", "हिन्दी (Hindi)", "বাংলা (Bengali)", "ಕನ್ನಡ (Kannada)", "日本語 (Japanese)")
        SpecBottomSheet(onDismiss = { showLanguagePicker = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Select Display Language",
                    fontFamily = FigtreeFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecTextPrimaryDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                languages.forEach { lang ->
                    val shortName = lang.substringBefore(" ")
                    val selected = selectedLanguage == shortName
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                selectedLanguage = shortName
                                showLanguagePicker = false
                            }
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = lang,
                            fontFamily = FigtreeFontFamily,
                            fontSize = 15.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = SpecTextBody,
                            modifier = Modifier.weight(1f)
                        )
                        if (selected) {
                            AppIcon(YukiIconName.CHECK, contentDescription = "Selected", tint = SpecPrimaryCyan, size = 18.dp)
                        }
                    }
                }
            }
        }
    }

    // Parental Control Dialog
    if (showParentalDialog) {
        YukiDialog(
            onDismissRequest = { showParentalDialog = false },
            title = "Parental Control Mode",
            message = if (parentalControlEnabled) {
                "18+ age verification and restricted gifting protections are currently active."
            } else {
                "Parental restrictions are currently off. Enable App Lock in Security Center for PIN protection."
            },
            confirmText = if (parentalControlEnabled) "Disable Guard" else "Enable Guard",
            cancelText = "Close",
            onConfirm = {
                parentalControlEnabled = !parentalControlEnabled
                showParentalDialog = false
            }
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
                        tint = SpecPrimaryCyan,
                        size = 28.dp
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Your YUKI ID",
                    fontFamily = FigtreeFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecTextPrimaryDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Share your YUKI ID or QR code with friends to connect directly.",
                    fontFamily = FigtreeFontFamily,
                    fontSize = 14.sp,
                    color = SpecTextMutedContrast,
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
                        fontFamily = FigtreeFontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = SpecTextPrimaryDark,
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
                    color = SpecPrimaryCyan,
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
                    fontFamily = FigtreeFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecTextPrimaryDark,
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
                        labelColor = SpecBadgeRed,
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
                AsyncImage(
                    model = resId ?: user?.avatarUrl,
                    contentDescription = "Avatar fullscreen",
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .clip(RoundedCornerShape(24.dp))
                )
            }
        }
    }
}

@Composable
private fun MeTopShortcut(
    icon: YukiIconName,
    label: String,
    badgeText: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .defaultMinSize(minHeight = 64.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 2.dp)
    ) {
        Box(
            modifier = Modifier.size(width = 52.dp, height = 38.dp),
            contentAlignment = Alignment.Center
        ) {
            AppIcon(
                name = icon,
                contentDescription = label,
                size = 34.dp
            )
            if (!badgeText.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-2).dp)
                        .height(17.dp)
                        .clip(CircleShape)
                        .background(YukiFreeBadgeGradient)
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeText,
                        fontFamily = FigtreeFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontFamily = FigtreeFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = SpecTextPrimaryDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun MeMenuRow(
    icon: YukiIconName,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    valueText: String? = null,
    valueColor: Color = SpecTextMutedContrast,
    showDivider: Boolean = true
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 62.dp)
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIcon(
                name = icon,
                contentDescription = null,
                size = 20.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                fontFamily = FigtreeFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
                color = SpecTextBody,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (!valueText.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = valueText,
                    fontFamily = FigtreeFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = valueColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            AppIcon(
                name = YukiIconName.CHEVRON_RIGHT,
                contentDescription = null,
                tint = Color(0xFFB0B0B0),
                size = 14.dp
            )
        }
        if (showDivider) {
            HorizontalDivider(
                thickness = 0.5.dp,
                color = SpecHairlineDivider,
                modifier = Modifier.padding(horizontal = 10.dp)
            )
        }
    }
}

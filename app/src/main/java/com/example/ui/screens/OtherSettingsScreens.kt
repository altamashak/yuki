package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import coil.annotation.ExperimentalCoilApi
import coil.imageLoader
import com.example.BuildConfig
import com.example.R
import com.example.model.User
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// ---------------------------------------------------------------------------
// S-ST3 — Message Notifications
// ---------------------------------------------------------------------------
@Composable
fun NotificationSettingsScreen(
    onBack: () -> Unit,
    messagesEnabled: Boolean = true,
    soundEnabled: Boolean = true,
    vibrateEnabled: Boolean = true,
    onUpdatePrefs: (messages: Boolean?, sound: Boolean?, vibrate: Boolean?) -> Unit = { _, _, _ -> }
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val osNotificationsEnabled = remember {
        NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    var localMessages by remember(messagesEnabled) { mutableStateOf(messagesEnabled) }
    var localSound by remember(soundEnabled) { mutableStateOf(soundEnabled) }
    var localVibrate by remember(vibrateEnabled) { mutableStateOf(vibrateEnabled) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.groupedBackground)
            .navigationBarsPadding()
    ) {
        YukiPushedTopBar(title = "Notifications", onBack = onBack)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!osNotificationsEnabled) {
                item {
                    Surface(
                        shape = YukiThemeTokens.shapes.card,
                        color = colors.cyanTint12,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                }
                                runCatching { context.startActivity(intent) }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppIcon(
                                name = YukiIconName.BELL_OUTLINE,
                                contentDescription = null,
                                tint = colors.primary,
                                size = 22.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "System notifications are turned off. Tap to enable in Android settings.",
                                style = typo.body14,
                                color = colors.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item {
                YukiSettingsGroup {
                    YukiSettingsRow(
                        label = "Notify me when I receive a message",
                        showDivider = false,
                        trailing = {
                            YukiSwitch(
                                checked = localMessages,
                                onCheckedChange = {
                                    localMessages = it
                                    onUpdatePrefs(it, null, null)
                                }
                            )
                        }
                    )
                }
            }

            item {
                YukiSettingsGroup {
                    YukiSettingsRow(
                        label = "Sound",
                        showDivider = true,
                        trailing = {
                            YukiSwitch(
                                checked = localSound,
                                onCheckedChange = {
                                    localSound = it
                                    onUpdatePrefs(null, it, null)
                                }
                            )
                        }
                    )
                    YukiSettingsRow(
                        label = "Vibration",
                        showDivider = false,
                        trailing = {
                            YukiSwitch(
                                checked = localVibrate,
                                onCheckedChange = {
                                    localVibrate = it
                                    onUpdatePrefs(null, null, it)
                                }
                            )
                        }
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// S-ST4 — Appearance (Theme Mode & Chat Background)
// ---------------------------------------------------------------------------
@Composable
fun AppearanceSettingsScreen(
    onBack: () -> Unit,
    selectedThemeMode: String = "System",
    onSelectThemeMode: (String) -> Unit = {},
    selectedChatBg: String = "default",
    onSelectChatBg: (String) -> Unit = {}
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography

    var currentTheme by remember(selectedThemeMode) { mutableStateOf(selectedThemeMode) }
    var currentBg by remember(selectedChatBg) { mutableStateOf(selectedChatBg) }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            currentBg = uri.toString()
            onSelectChatBg(uri.toString())
            Toast.makeText(context, "Custom wallpaper selected", Toast.LENGTH_SHORT).show()
        }
    }

    val themeOptions = listOf(
        "System" to "Match device settings",
        "Light" to "White canvas with Violet accents",
        "Dark" to "Deep Violet dark canvas with elevated cards"
    )

    val wallpaperOptions = listOf(
        Triple("default", "Default", colors.canvas),
        Triple("cyan", "Lavender Tint", colors.primaryContainer),
        Triple("charcoal", "Dark Card", colors.charcoal),
        Triple("deep_blue", "Deep Violet", colors.deepBlue)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.groupedBackground)
            .navigationBarsPadding()
    ) {
        YukiPushedTopBar(title = "Appearance", onBack = onBack)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { SectionHeader("DARK MODE") }

            item {
                YukiSettingsGroup {
                    themeOptions.forEachIndexed { idx, (key, subtitle) ->
                        val isSelected = currentTheme.equals(key, ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    currentTheme = key
                                    onSelectThemeMode(key)
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = key, style = typo.body16, color = colors.textPrimary)
                                Text(text = subtitle, style = typo.support12, color = colors.textSecondary)
                            }
                            RadioButton(
                                selected = isSelected,
                                onClick = {
                                    currentTheme = key
                                    onSelectThemeMode(key)
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = colors.primary)
                            )
                        }
                        if (idx < themeOptions.lastIndex) {
                            HorizontalDivider(thickness = 0.5.dp, color = colors.divider)
                        }
                    }
                }
            }

            item { SectionHeader("CHAT BACKGROUND") }

            item {
                YukiSettingsGroup {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            wallpaperOptions.forEach { (key, label, swatch) ->
                                val isSelected = currentBg == key
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            currentBg = key
                                            onSelectChatBg(key)
                                        }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(68.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(swatch)
                                            .border(
                                                width = if (isSelected) 2.dp else 1.dp,
                                                color = if (isSelected) colors.primary else colors.divider,
                                                shape = RoundedCornerShape(12.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            AppIcon(
                                                name = YukiIconName.CHECK,
                                                contentDescription = "Selected",
                                                tint = colors.primary,
                                                size = 20.dp
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = label,
                                        style = typo.support12.copy(
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                        ),
                                        color = if (isSelected) colors.primary else colors.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        YukiOutlineButton(
                            text = "Choose from Gallery",
                            onClick = {
                                galleryPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// S-ST8 — Storage & Clear Cache
// ---------------------------------------------------------------------------
@OptIn(ExperimentalCoilApi::class)
@Composable
fun StorageSettingsScreen(
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography

    var isCalculating by remember { mutableStateOf(true) }
    var cacheSizeBytes by remember { mutableLongStateOf(0L) }
    var filesSizeBytes by remember { mutableLongStateOf(0L) }
    var refreshKey by remember { mutableIntStateOf(0) }
    var showClearCacheConfirm by remember { mutableStateOf(false) }

    fun measureDir(dir: java.io.File?): Long {
        if (dir == null || !dir.exists()) return 0L
        var size = 0L
        val children = dir.listFiles() ?: return 0L
        for (f in children) {
            size += if (f.isDirectory) measureDir(f) else f.length()
        }
        return size
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0
        return when {
            gb >= 1.0 -> String.format(java.util.Locale.US, "%.2f GB", gb)
            mb >= 1.0 -> String.format(java.util.Locale.US, "%.1f MB", mb)
            else -> String.format(java.util.Locale.US, "%.0f KB", kb.coerceAtLeast(1.0))
        }
    }

    LaunchedEffect(refreshKey) {
        isCalculating = true
        withContext(Dispatchers.IO) {
            val cache = measureDir(context.cacheDir) + measureDir(context.externalCacheDir)
            val files = measureDir(context.filesDir)
            cacheSizeBytes = cache
            filesSizeBytes = files
        }
        isCalculating = false
    }

    val totalAppBytes = cacheSizeBytes + filesSizeBytes

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.groupedBackground)
            .navigationBarsPadding()
    ) {
        YukiPushedTopBar(
            title = "Storage & Data",
            onBack = onBack,
            trailingAction = {
                IconButton(onClick = { refreshKey++ }, modifier = Modifier.size(48.dp)) {
                    AppIcon(
                        name = YukiIconName.CLOCK_OUTLINE,
                        contentDescription = "Recalculate",
                        tint = colors.textPrimary,
                        size = 20.dp
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { SectionHeader("STORAGE USAGE") }

            item {
                YukiSettingsGroup {
                    Column(modifier = Modifier.padding(16.dp)) {
                        if (isCalculating) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = colors.primary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Calculating storage…", style = typo.body14, color = colors.textSecondary)
                            }
                        } else {
                            Text(
                                text = "Total App Storage: ${formatBytes(totalAppBytes)}",
                                style = typo.body16.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            val totalSafe = totalAppBytes.coerceAtLeast(1L).toFloat()
                            val cacheFraction = (cacheSizeBytes.toFloat() / totalSafe).coerceIn(0.05f, 0.95f)
                            val filesFraction = (1f - cacheFraction).coerceIn(0.05f, 0.95f)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(colors.shell)
                            ) {
                                Box(modifier = Modifier.weight(cacheFraction).fillMaxHeight().background(colors.primary))
                                Box(modifier = Modifier.weight(filesFraction).fillMaxHeight().background(colors.divider))
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Text("Cached Media: ${formatBytes(cacheSizeBytes)}", style = typo.support12, color = colors.textSecondary)
                                Text("App Data: ${formatBytes(filesSizeBytes)}", style = typo.support12, color = colors.textSecondary)
                            }
                        }
                    }

                    HorizontalDivider(thickness = 0.5.dp, color = colors.divider)

                    YukiSettingsRow(
                        icon = YukiIconName.DELETE_OUTLINE,
                        label = "Clear Cache",
                        value = if (isCalculating) "…" else formatBytes(cacheSizeBytes),
                        showDivider = false,
                        onClick = { showClearCacheConfirm = true }
                    )
                }
            }
        }
    }

    if (showClearCacheConfirm) {
        YukiDialog(
            onDismissRequest = { showClearCacheConfirm = false },
            title = "Clear Cache?",
            message = "This removes temporary cached images and thumbnails (${formatBytes(cacheSizeBytes)}). Your chats, profile, and account stay intact.",
            confirmText = "Clear Cache",
            onConfirm = {
                showClearCacheConfirm = false
                var freed = 0L
                runCatching {
                    context.imageLoader.memoryCache?.clear()
                    context.imageLoader.diskCache?.clear()
                    context.cacheDir.listFiles()?.forEach { file ->
                        val len = if (file.isDirectory) measureDir(file) else file.length()
                        if (file.deleteRecursively()) freed += len
                    }
                    context.externalCacheDir?.listFiles()?.forEach { file ->
                        val len = if (file.isDirectory) measureDir(file) else file.length()
                        if (file.deleteRecursively()) freed += len
                    }
                }
                refreshKey++
                Toast.makeText(context, "Freed ${formatBytes(freed)} of cache", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

// ---------------------------------------------------------------------------
// S-ST1 & S-ST2 — Settings Hub & Account Management Sub-view
// ---------------------------------------------------------------------------
@Composable
fun SettingsHubScreen(
    user: User?,
    onOpenPrivacy: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenStorage: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    onBack: () -> Unit,
    onOpenHelp: () -> Unit = {},
    onOpenLegalDocument: (String) -> Unit = {},
    onOpenAbout: () -> Unit = {}
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography

    var showAccountSubView by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    BackHandler {
        if (showAccountSubView) showAccountSubView = false else onBack()
    }

    if (showAccountSubView) {
        // S-ST2 Account Management
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.groupedBackground)
                .navigationBarsPadding()
        ) {
            YukiPushedTopBar(title = "Account", onBack = { showAccountSubView = false })

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        shape = YukiThemeTokens.shapes.card,
                        color = colors.cyanTint8,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Keep your Google sign-in active to protect and sync your 雪 YUKI profile.",
                            style = typo.body14,
                            color = if (colors.isDark) colors.primary else colors.primaryPressed,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                item {
                    YukiSettingsGroup {
                        YukiSettingsRow(
                            icon = YukiIconName.INFO_CIRCLE,
                            label = "Email",
                            value = user?.email?.ifBlank { "Not set" } ?: "Not set",
                            showChevron = false,
                            showDivider = true
                        )
                        YukiSettingsRow(
                            icon = YukiIconName.SHIELD_CHECK,
                            label = "Google",
                            value = if (!user?.email.isNullOrBlank()) "Linked" else "Unlinked",
                            valueColor = if (!user?.email.isNullOrBlank()) colors.primary else colors.orange,
                            showChevron = false,
                            showDivider = false
                        )
                    }
                }

                item {
                    YukiSettingsGroup {
                        YukiSettingsRow(
                            icon = YukiIconName.DELETE_OUTLINE,
                            label = "Delete Account",
                            labelColor = colors.pink,
                            showChevron = false,
                            showDivider = false,
                            onClick = { showDeleteDialog = true }
                        )
                    }
                }
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.groupedBackground)
                .navigationBarsPadding()
        ) {
            YukiPushedTopBar(title = "Settings", onBack = onBack)

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    YukiSettingsGroup {
                        YukiSettingsRow(
                            icon = YukiIconName.USER_OUTLINE,
                            label = "Account",
                            value = user?.email?.ifBlank { "Google" } ?: "Google",
                            showDivider = false,
                            onClick = { showAccountSubView = true }
                        )
                    }
                }

                item {
                    YukiSettingsGroup {
                        YukiSettingsRow(
                            icon = YukiIconName.BELL_OUTLINE,
                            label = "Notifications",
                            showDivider = true,
                            onClick = onOpenNotifications
                        )
                        YukiSettingsRow(
                            icon = YukiIconName.SHIELD_CHECK,
                            label = "Privacy & Security",
                            showDivider = true,
                            onClick = onOpenPrivacy
                        )
                        YukiSettingsRow(
                            icon = YukiIconName.CHAT_PAINTBRUSH,
                            label = "Appearance",
                            showDivider = false,
                            onClick = onOpenAppearance
                        )
                    }
                }

                item {
                    YukiSettingsGroup {
                        YukiSettingsRow(
                            icon = YukiIconName.FILE_OUTLINE,
                            label = "Storage & Clear Cache",
                            showDivider = false,
                            onClick = onOpenStorage
                        )
                    }
                }

                item {
                    YukiSettingsGroup {
                        YukiSettingsRow(
                            icon = YukiIconName.SETTINGS_HELP_CENTER,
                            label = "Help Center",
                            showDivider = true,
                            onClick = onOpenHelp
                        )
                        YukiSettingsRow(
                            icon = YukiIconName.SHIELD_CHECK,
                            label = "Privacy Policy",
                            showDivider = true,
                            onClick = { onOpenLegalDocument("privacy") }
                        )
                        YukiSettingsRow(
                            icon = YukiIconName.FILE_OUTLINE,
                            label = "Terms of Service",
                            showDivider = true,
                            onClick = { onOpenLegalDocument("terms") }
                        )
                        YukiSettingsRow(
                            icon = YukiIconName.INFO_CIRCLE,
                            label = "About YUKI",
                            value = BuildConfig.VERSION_NAME,
                            showDivider = false,
                            onClick = onOpenAbout
                        )
                    }
                }

                item {
                    YukiSettingsGroup {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .clickable { showLogoutDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Log Out",
                                style = typo.body16.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.pink
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        YukiDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = "Log Out?",
            message = "You will be signed out of this session on this device.",
            confirmText = "Log Out",
            isDestructive = true,
            onConfirm = {
                showLogoutDialog = false
                onSignOut()
            }
        )
    }

    if (showDeleteDialog) {
        YukiDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = "Delete YUKI Account?",
            message = "This will permanently delete your YUKI ID, conversation history, and published Stories.",
            confirmText = "Delete Forever",
            isDestructive = true,
            onConfirm = {
                showDeleteDialog = false
                onDeleteAccount()
            }
        )
    }
}

// ---------------------------------------------------------------------------
// S-ST5 — Help Center
// ---------------------------------------------------------------------------
private data class HelpCategoryItem(
    val id: String,
    val label: String,
    val icon: YukiIconName,
    val tintIndex: Int // 0 = cyan, 1 = pink, 2 = orange
)

private data class HelpFaqEntry(
    val categoryId: String,
    val question: String,
    val answer: String
)

@Composable
fun HelpSupportScreen(
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var expandedFaq by remember { mutableStateOf<String?>(null) }

    val faqs = listOf(
        HelpFaqEntry("account", stringResource(R.string.faq_q_account_google), stringResource(R.string.faq_a_account_google)),
        HelpFaqEntry("voice", stringResource(R.string.faq_q_voice_seat), stringResource(R.string.faq_a_voice_seat)),
        HelpFaqEntry("voice", stringResource(R.string.faq_q_voice_password), stringResource(R.string.faq_a_voice_password)),
        HelpFaqEntry("chats", stringResource(R.string.faq_q_chats_hidden), stringResource(R.string.faq_a_chats_hidden)),
        HelpFaqEntry("chats", stringResource(R.string.faq_q_calls_history), stringResource(R.string.faq_a_calls_history)),
        HelpFaqEntry("privacy", stringResource(R.string.faq_q_privacy_report), stringResource(R.string.faq_a_privacy_report))
    )

    val categories = listOf(
        HelpCategoryItem("account", "Account & Login", YukiIconName.USER_OUTLINE, 0),
        HelpCategoryItem("using", "Using YUKI", YukiIconName.NAV_DISCOVER, 1),
        HelpCategoryItem("voice", "Voice Rooms", YukiIconName.NAV_VOICE_ROOM, 0),
        HelpCategoryItem("chats", "Chats & Calls", YukiIconName.NAV_CHATS, 2),
        HelpCategoryItem("privacy", "Privacy & Safety", YukiIconName.SHIELD_CHECK, 1),
        HelpCategoryItem("other", "Other", YukiIconName.SETTINGS_HELP_CENTER, 2)
    )

    val filteredFaqs = remember(searchQuery, selectedCategory, faqs) {
        val q = searchQuery.trim()
        faqs.filter { entry ->
            val catOk = selectedCategory == null || selectedCategory == "using" || selectedCategory == "other" || entry.categoryId == selectedCategory
            val qOk = q.isBlank() || entry.question.contains(q, ignoreCase = true) || entry.answer.contains(q, ignoreCase = true)
            catOk && qOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas)
            .navigationBarsPadding()
    ) {
        YukiPushedTopBar(title = "Help Center", onBack = onBack)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = dimens.screenMargin, vertical = 8.dp)
        ) {
            YukiSearchField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = "Search your problems"
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = dimens.screenMargin, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (filteredFaqs.isEmpty()) {
                item {
                    YukiEmptyState(
                        message = "No matching questions.",
                        icon = YukiIconName.SETTINGS_HELP_CENTER
                    )
                }
            } else {
                items(filteredFaqs.size, key = { filteredFaqs[it].question }) { idx ->
                    val entry = filteredFaqs[idx]
                    val isOpen = expandedFaq == entry.question
                    Surface(
                        shape = YukiThemeTokens.shapes.card,
                        color = colors.shell,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedFaq = if (isOpen) null else entry.question }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(colors.cyanTint12),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "?",
                                        style = typo.body16.copy(fontWeight = FontWeight.Bold),
                                        color = colors.primary
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = entry.question,
                                    style = typo.body16,
                                    color = colors.textPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                AppIcon(
                                    name = if (isOpen) YukiIconName.CHEVRON_DOWN else YukiIconName.CHEVRON_RIGHT,
                                    contentDescription = null,
                                    tint = colors.textSecondary,
                                    size = if (isOpen) 18.dp else 14.dp,
                                    modifier = if (isOpen) Modifier.rotate(180f) else Modifier
                                )
                            }
                            if (isOpen) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = entry.answer,
                                    style = typo.body14,
                                    color = colors.textSecondary,
                                    modifier = Modifier.padding(start = 44.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom 2x3 Category Grid + Feedback Link
        Surface(
            color = colors.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth()
                    .padding(horizontal = dimens.screenMargin, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HorizontalDivider(thickness = 0.5.dp, color = colors.divider)
                Spacer(modifier = Modifier.height(12.dp))

                categories.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { cat ->
                            val isSelected = selectedCategory == cat.id
                            val (bgTint, fgTint) = when (cat.tintIndex) {
                                1 -> colors.pinkTint12 to colors.pink
                                2 -> colors.orangeTint12 to colors.orange
                                else -> colors.cyanTint12 to colors.primary
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) colors.shell else colors.surface,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        selectedCategory = if (isSelected) null else cat.id
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(bgTint),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AppIcon(
                                            name = cat.icon,
                                            contentDescription = cat.label,
                                            tint = fgTint,
                                            size = 18.dp
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = cat.label,
                                        style = typo.support12,
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                YukiTextAction(
                    text = "Send Feedback",
                    color = colors.primary,
                    onClick = {
                        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:support@yuki.app")).apply {
                            putExtra(Intent.EXTRA_SUBJECT, "雪 YUKI Feedback (v${BuildConfig.VERSION_NAME})")
                        }
                        runCatching { context.startActivity(intent) }
                            .onFailure {
                                Toast.makeText(context, "Contact support at support@yuki.app", Toast.LENGTH_LONG).show()
                            }
                    }
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// About YUKI Screen
// ---------------------------------------------------------------------------
@Composable
fun AboutYukiScreen(
    onOpenTerms: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.groupedBackground)
            .navigationBarsPadding()
    ) {
        YukiPushedTopBar(title = "About YUKI", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth()
                .padding(horizontal = dimens.screenMargin, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.yuki_cat_logo),
                contentDescription = "Yuki logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(24.dp))
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text("雪 YUKI", style = typo.title20, color = colors.textPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                style = typo.support12,
                color = colors.textSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "雪 means 'snow' in Japanese — serene, calm, and uncluttered communication.",
                style = typo.body14,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            YukiSettingsGroup {
                YukiSettingsRow(
                    icon = YukiIconName.FILE_OUTLINE,
                    label = "Terms of Service",
                    showDivider = true,
                    onClick = onOpenTerms
                )
                YukiSettingsRow(
                    icon = YukiIconName.SHIELD_CHECK,
                    label = "Privacy Policy",
                    showDivider = true,
                    onClick = onOpenPrivacy
                )
                YukiSettingsRow(
                    icon = YukiIconName.INFO_CIRCLE,
                    label = "Open-Source Licenses",
                    value = "Apache 2.0 / MIT",
                    showChevron = false,
                    showDivider = false
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "© 2026 雪 YUKI",
                style = typo.meta11,
                color = colors.textSecondary
            )
        }
    }
}

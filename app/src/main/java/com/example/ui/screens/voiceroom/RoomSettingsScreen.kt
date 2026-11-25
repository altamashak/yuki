package com.example.ui.screens.voiceroom

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

enum class RoomSettingsSubView {
    MAIN,
    TITLE,
    ANNOUNCEMENT,
    TAG,
    BACKGROUND,
    PASSWORD
}

/**
 * S12 (Light Pushed Settings Screen — 8 white SettingsGroup blocks separated by 12dp #F4F5F8 gaps)
 * + S-VR10a/b/c/d Sub-Views + Password Screen
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoomSettingsScreen(
    room: VoiceRoom,
    currentUserId: String,
    onUpdateSettings: suspend (
        title: String?,
        announcement: String?,
        postAnnouncementMsg: Boolean,
        mode: RoomMode?,
        tag: RoomCategory?,
        bg: RoomBackground?,
        banText: Boolean?,
        banPhoto: Boolean?
    ) -> Result<Unit>,
    onUpdatePassword: suspend (enabled: Boolean, rawPassword: String?) -> Result<Unit>,
    onCloseRoom: suspend () -> Result<Unit>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    initialSubView: RoomSettingsSubView = RoomSettingsSubView.MAIN,
    onOpenAdmins: () -> Unit = {},
    onUpdatePartnerSeatMode: suspend (String) -> Result<Unit> = { Result.success(Unit) },
    onUpdateCoverUrl: suspend (String) -> Result<Unit> = { Result.success(Unit) },
    onUpdateExtras: suspend (banRedPacket: Boolean?, manageEvent: Boolean?, fee: Int?) -> Result<Unit> = { _, _, _ -> Result.success(Unit) }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val isOwner = room.isOwner(currentUserId)
    val isAdmin = room.isAdmin(currentUserId)

    var subView by remember(initialSubView) { mutableStateOf(initialSubView) }
    var showModeDialog by remember { mutableStateOf(false) }
    var showRemovePasswordDialog by remember { mutableStateOf(false) }
    var showCloseConfirmDialog by remember { mutableStateOf(false) }
    var showFeeDialog by remember { mutableStateOf(false) }
    var showInfoModalTitle by remember { mutableStateOf<String?>(null) }

    var highQualityMode by remember { mutableStateOf(true) }
    var partnerSeatEnabled by remember(room.partnerSeatMode) {
        mutableStateOf(room.partnerSeatMode.equals("ENABLED", ignoreCase = true))
    }
    var banRedPacket by remember(room.banRedPacket) { mutableStateOf(room.banRedPacket) }
    var manageEventEnabled by remember(room.manageEventEnabled) { mutableStateOf(room.manageEventEnabled) }
    var membershipFee by remember(room.membershipFee) { mutableIntStateOf(room.membershipFee) }

    val coverPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = onUpdateCoverUrl(uri.toString())
                Toast.makeText(
                    context,
                    if (res.isSuccess) "Room cover updated" else (res.exceptionOrNull()?.message ?: "Update failed"),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    BackHandler {
        if (subView != RoomSettingsSubView.MAIN) {
            subView = RoomSettingsSubView.MAIN
        } else {
            onBack()
        }
    }

    if (!isAdmin) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(SpecBgAlt)
        ) {
            YukiPushedTopBar(title = "Settings", onBack = onBack)
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                YukiEmptyState(
                    message = "Only the room owner or authorized admins can change settings.",
                    icon = YukiIconName.LOCK_OUTLINE
                )
            }
        }
        return
    }

    when (subView) {
        RoomSettingsSubView.TITLE -> {
            RoomTitleEditSubView(
                initialTitle = room.title,
                onSave = { newTitle ->
                    scope.launch {
                        val res = onUpdateSettings(newTitle, null, false, null, null, null, null, null)
                        if (res.isSuccess) {
                            subView = RoomSettingsSubView.MAIN
                        } else {
                            Toast.makeText(
                                context,
                                res.exceptionOrNull()?.message ?: "Update failed",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                },
                onBack = { subView = RoomSettingsSubView.MAIN },
                modifier = modifier
            )
            return
        }

        RoomSettingsSubView.ANNOUNCEMENT -> {
            RoomAnnouncementEditSubView(
                initialAnnouncement = room.announcement,
                onSave = { newAnnouncement, postToChat ->
                    scope.launch {
                        val res = onUpdateSettings(null, newAnnouncement, postToChat, null, null, null, null, null)
                        if (res.isSuccess) {
                            subView = RoomSettingsSubView.MAIN
                        } else {
                            Toast.makeText(
                                context,
                                res.exceptionOrNull()?.message ?: "Update failed",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                },
                onBack = { subView = RoomSettingsSubView.MAIN },
                modifier = modifier
            )
            return
        }

        RoomSettingsSubView.TAG -> {
            RoomTagEditSubView(
                initialCategory = room.categoryEnum(),
                onSave = { cat ->
                    scope.launch {
                        val res = onUpdateSettings(null, null, false, null, cat, null, null, null)
                        if (res.isSuccess) {
                            subView = RoomSettingsSubView.MAIN
                        } else {
                            Toast.makeText(
                                context,
                                res.exceptionOrNull()?.message ?: "Update failed",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                },
                onBack = { subView = RoomSettingsSubView.MAIN },
                modifier = modifier
            )
            return
        }

        RoomSettingsSubView.BACKGROUND -> {
            RoomBackgroundEditSubView(
                initialBackground = room.backgroundEnum(),
                roomTitle = room.title,
                ownerAvatar = room.ownerAvatar,
                ownerName = room.ownerName,
                onSave = { bg ->
                    scope.launch {
                        val res = onUpdateSettings(null, null, false, null, null, bg, null, null)
                        if (res.isSuccess) {
                            subView = RoomSettingsSubView.MAIN
                        } else {
                            Toast.makeText(
                                context,
                                res.exceptionOrNull()?.message ?: "Update failed",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                },
                onBack = { subView = RoomSettingsSubView.MAIN },
                modifier = modifier
            )
            return
        }

        RoomSettingsSubView.PASSWORD -> {
            SetRoomPasswordScreen(
                onPasswordConfirmed = { pin ->
                    scope.launch {
                        val res = onUpdatePassword(true, pin)
                        Toast.makeText(
                            context,
                            if (res.isSuccess) "Room password updated"
                            else (res.exceptionOrNull()?.message ?: "Failed"),
                            Toast.LENGTH_SHORT
                        ).show()
                        if (res.isSuccess) {
                            subView = RoomSettingsSubView.MAIN
                        }
                    }
                },
                onBack = { subView = RoomSettingsSubView.MAIN },
                modifier = modifier
            )
            return
        }

        RoomSettingsSubView.MAIN -> Unit
    }

    // S12 Main Settings Screen
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpecBgAlt)
    ) {
        // White top bar with centered Title
        Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .displayCutoutPadding()
                    .height(52.dp)
                    .padding(horizontal = 4.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(48.dp)
                        .testTag("top_bar_back")
                ) {
                    AppIcon(
                        name = YukiIconName.BACK_CHEVRON,
                        contentDescription = "Back",
                        tint = SpecNavy,
                        size = 20.dp
                    )
                }
                Text(
                    text = "Settings",
                    fontFamily = NunitoFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecNavy,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Group 1: Title, Cover, Announcement, Room Mode, Room Tag, Room Background
            SettingsGroup {
                SettingsRow(
                    title = "Title",
                    valueText = room.title,
                    onClick = { subView = RoomSettingsSubView.TITLE },
                    modifier = Modifier.testTag("settings_room_title_row")
                )
                HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 16.dp))
                SettingsRow(
                    title = "Cover",
                    trailingContent = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            YukiCoverImage(
                                imageUrl = room.coverUrl,
                                contentDescription = "Room cover",
                                size = 34.dp,
                                cornerRadius = 8.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            AppIcon(
                                name = YukiIconName.CHEVRON_RIGHT,
                                contentDescription = null,
                                tint = Color(0xFFA8ABC0),
                                size = 14.dp
                            )
                        }
                    },
                    onClick = {
                        coverPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.testTag("settings_room_cover_row")
                )
                HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 16.dp))
                SettingsRow(
                    title = "Announcement",
                    valueText = if (room.announcement.isBlank()) "Add" else room.announcement,
                    onClick = { subView = RoomSettingsSubView.ANNOUNCEMENT },
                    modifier = Modifier.testTag("settings_room_announcement_row")
                )
                HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 16.dp))
                SettingsRow(
                    title = "Room Mode",
                    valueText = room.modeEnum().wireValue,
                    onClick = { showModeDialog = true },
                    modifier = Modifier.testTag("settings_room_mode_row")
                )
                HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 16.dp))
                SettingsRow(
                    title = "Room Tag",
                    valueText = room.categoryEnum().displayLabel,
                    onClick = { subView = RoomSettingsSubView.TAG },
                    modifier = Modifier.testTag("settings_room_tag_row")
                )
                HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 16.dp))
                SettingsRow(
                    title = "Room Background",
                    valueText = room.backgroundEnum().displayName,
                    onClick = { subView = RoomSettingsSubView.BACKGROUND },
                    modifier = Modifier.testTag("settings_room_bg_row")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Group 2: Partner Seat Mode, High Quality Mode
            SettingsGroup {
                SettingsRow(
                    title = "Partner Seat Mode",
                    trailingContent = {
                        Toggle(
                            checked = partnerSeatEnabled,
                            onCheckedChange = { checked ->
                                partnerSeatEnabled = checked
                                scope.launch {
                                    onUpdatePartnerSeatMode(if (checked) "ENABLED" else "DISABLED")
                                }
                            },
                            modifier = Modifier.testTag("settings_partner_seat_switch")
                        )
                    },
                    showChevron = false,
                    modifier = Modifier.testTag("settings_partner_seat_row")
                )
                HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 16.dp))
                SettingsRow(
                    title = "High Quality Mode",
                    trailingContent = {
                        Toggle(
                            checked = highQualityMode,
                            onCheckedChange = {
                                highQualityMode = it
                                Toast.makeText(
                                    context,
                                    if (it) "High Quality audio enabled" else "Standard audio enabled",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    },
                    showChevron = false
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Group 3: Ban Text Chat, Ban Red Packet, Ban Photo Chat
            SettingsGroup {
                SettingsRow(
                    title = "Ban Text Chat",
                    trailingContent = {
                        Toggle(
                            checked = room.banTextChat,
                            onCheckedChange = { checked ->
                                scope.launch {
                                    val res = onUpdateSettings(null, null, false, null, null, null, checked, null)
                                    if (res.isFailure) {
                                        Toast.makeText(context, res.exceptionOrNull()?.message ?: "Update failed", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            modifier = Modifier.testTag("settings_ban_text_switch")
                        )
                    },
                    showChevron = false
                )
                HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 16.dp))
                SettingsRow(
                    title = "Ban Red Packet",
                    trailingContent = {
                        Toggle(
                            checked = banRedPacket,
                            onCheckedChange = { checked ->
                                banRedPacket = checked
                                scope.launch { onUpdateExtras(checked, null, null) }
                            }
                        )
                    },
                    showChevron = false
                )
                HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 16.dp))
                SettingsRow(
                    title = "Ban Photo Chat",
                    trailingContent = {
                        Toggle(
                            checked = room.banPhotoChat,
                            onCheckedChange = { checked ->
                                scope.launch {
                                    val res = onUpdateSettings(null, null, false, null, null, null, null, checked)
                                    if (res.isFailure) {
                                        Toast.makeText(context, res.exceptionOrNull()?.message ?: "Update failed", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            modifier = Modifier.testTag("settings_ban_photo_switch")
                        )
                    },
                    showChevron = false
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Group 4: Password
            SettingsGroup {
                SettingsRow(
                    title = "Password",
                    trailingContent = {
                        Toggle(
                            checked = room.hasPassword,
                            onCheckedChange = { enabled ->
                                if (enabled) {
                                    subView = RoomSettingsSubView.PASSWORD
                                } else {
                                    showRemovePasswordDialog = true
                                }
                            },
                            modifier = Modifier.testTag("settings_password_switch")
                        )
                    },
                    showChevron = false,
                    onClick = { subView = RoomSettingsSubView.PASSWORD }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Group 5: Manage event & Membership Fees
            SettingsGroup {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Manage event",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 15.sp,
                            color = SpecNavy
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Turning it off prevents events in the room",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 11.sp,
                            color = SpecLavGrey
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Toggle(
                        checked = manageEventEnabled,
                        onCheckedChange = { checked ->
                            manageEventEnabled = checked
                            scope.launch { onUpdateExtras(null, checked, null) }
                        }
                    )
                }
                HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 16.dp))
                SettingsRow(
                    title = "Membership Fees",
                    trailingContent = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = membershipFee.toString(),
                                fontFamily = PoppinsFontFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SpecNavy
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            AppIcon(
                                name = YukiIconName.FEED_COIN,
                                contentDescription = "Coins",
                                size = 16.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            AppIcon(
                                name = YukiIconName.CHEVRON_RIGHT,
                                contentDescription = null,
                                tint = Color(0xFFA8ABC0),
                                size = 14.dp
                            )
                        }
                    },
                    onClick = { showFeeDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Group 6: Admin, Blocklist, Operation Record
            SettingsGroup {
                SettingsRow(
                    title = "Admin",
                    valueText = "${room.adminUids.size}/4",
                    onClick = onOpenAdmins,
                    modifier = Modifier.testTag("settings_admins_row")
                )
                HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 16.dp))
                SettingsRow(
                    title = "Blocklist",
                    onClick = { showInfoModalTitle = "Room Blocklist" }
                )
                HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 16.dp))
                SettingsRow(
                    title = "Operation Record",
                    onClick = { showInfoModalTitle = "Operation Record" }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Group 7: Associated Groups, Room ID
            SettingsGroup {
                SettingsRow(
                    title = "Associated Groups",
                    valueText = "None",
                    onClick = { showInfoModalTitle = "Associated Groups" }
                )
                HorizontalDivider(thickness = 0.5.dp, color = SpecDivider, modifier = Modifier.padding(start = 16.dp))
                SettingsRow(
                    title = "Room ID",
                    valueText = room.publicRoomId,
                    showChevron = false,
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Room ID", room.publicRoomId))
                        Toast.makeText(context, "Copied Room ID", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            if (isOwner) {
                Spacer(modifier = Modifier.height(12.dp))
                // Group 8: Close Room
                SettingsGroup {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(55.dp)
                            .clickable { showCloseConfirmDialog = true }
                            .testTag("settings_close_room_row"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Close Room",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SpecRed
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }

    if (showModeDialog) {
        var selectedMode by remember(room.roomMode) { mutableStateOf(room.modeEnum()) }
        YukiDialog(
            onDismissRequest = { showModeDialog = false },
            title = "Room Mode",
            confirmText = "Save",
            cancelText = "Cancel",
            onConfirm = {
                showModeDialog = false
                scope.launch {
                    onUpdateSettings(null, null, false, selectedMode, null, null, null, null)
                }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RoomMode.gridModes.forEach { mode ->
                    val isSelected = selectedMode == mode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) SpecCyanSoft else SpecBgAlt)
                            .clickable { selectedMode = mode }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { selectedMode = mode },
                            colors = RadioButtonDefaults.colors(selectedColor = SpecCyan)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = mode.wireValue,
                                fontFamily = PoppinsFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SpecNavy
                            )
                            Text(
                                text = mode.subtitle,
                                fontFamily = PoppinsFontFamily,
                                fontSize = 12.sp,
                                color = SpecSlate
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFeeDialog) {
        val options = listOf(0, 10, 30, 50, 100)
        YukiDialog(
            onDismissRequest = { showFeeDialog = false },
            title = "Membership Fees",
            confirmText = "Done",
            cancelText = "Cancel",
            onConfirm = {
                showFeeDialog = false
                scope.launch { onUpdateExtras(null, null, membershipFee) }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                options.forEach { fee ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { membershipFee = fee }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = membershipFee == fee,
                            onClick = { membershipFee = fee },
                            colors = RadioButtonDefaults.colors(selectedColor = SpecCyan)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (fee == 0) "Free" else "$fee Coins",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 14.sp,
                            color = SpecNavy
                        )
                    }
                }
            }
        }
    }

    showInfoModalTitle?.let { modalTitle ->
        YukiDialog(
            onDismissRequest = { showInfoModalTitle = null },
            title = modalTitle,
            message = "No recent records for this Voice Room.",
            confirmText = "OK",
            cancelText = null,
            onConfirm = { showInfoModalTitle = null }
        )
    }

    if (showRemovePasswordDialog) {
        YukiDialog(
            onDismissRequest = { showRemovePasswordDialog = false },
            title = "Remove Password?",
            message = "Anyone will be able to enter this room without a passcode.",
            confirmText = "Remove",
            cancelText = "Cancel",
            isDestructive = true,
            onConfirm = {
                showRemovePasswordDialog = false
                scope.launch {
                    val res = onUpdatePassword(false, null)
                    Toast.makeText(
                        context,
                        if (res.isSuccess) "Room password removed"
                        else (res.exceptionOrNull()?.message ?: "Failed"),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    if (showCloseConfirmDialog) {
        YukiDialog(
            onDismissRequest = { showCloseConfirmDialog = false },
            title = "Close \"${room.title}\"?",
            message = "All active participants will be disconnected and the room will close.",
            confirmText = "Close Room",
            cancelText = "Cancel",
            isDestructive = true,
            onConfirm = {
                showCloseConfirmDialog = false
                scope.launch {
                    val res = onCloseRoom()
                    if (res.isFailure) {
                        Toast.makeText(
                            context,
                            res.exceptionOrNull()?.message ?: "Failed to close room",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        )
    }
}

@Composable
private fun RoomTitleEditSubView(
    initialTitle: String,
    onSave: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var draftTitle by remember(initialTitle) { mutableStateOf(initialTitle) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    val trimmed = draftTitle.trim()
    val hasChanges = trimmed != initialTitle.trim()
    val canSave = trimmed.length in 2..60 && hasChanges

    fun attemptBack() {
        if (hasChanges) showDiscardDialog = true else onBack()
    }

    BackHandler { attemptBack() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpecBgAlt)
    ) {
        YukiPushedTopBar(
            title = "Title",
            onBack = ::attemptBack,
            trailingAction = {
                YukiTextAction(
                    text = "Save",
                    enabled = canSave,
                    onClick = { onSave(trimmed) }
                )
            }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    YukiTextField(
                        value = draftTitle,
                        onValueChange = { if (it.length <= 60) draftTitle = it },
                        placeholder = "Enter room title",
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${draftTitle.length}/60 characters (min 2)",
                        fontFamily = PoppinsFontFamily,
                        fontSize = 12.sp,
                        color = SpecSlate
                    )
                }
            }
        }
    }

    if (showDiscardDialog) {
        YukiDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = "Discard changes?",
            message = "Your updated room title hasn't been saved.",
            confirmText = "Discard",
            cancelText = "Keep editing",
            isDestructive = true,
            onConfirm = {
                showDiscardDialog = false
                onBack()
            }
        )
    }
}

@Composable
private fun RoomAnnouncementEditSubView(
    initialAnnouncement: String,
    onSave: (String, Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var draft by remember(initialAnnouncement) { mutableStateOf(initialAnnouncement) }
    var postToChat by remember { mutableStateOf(true) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    val hasChanges = draft.trim() != initialAnnouncement.trim()

    fun attemptBack() {
        if (hasChanges) showDiscardDialog = true else onBack()
    }

    BackHandler { attemptBack() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpecBgAlt)
    ) {
        YukiPushedTopBar(
            title = "Announcement",
            onBack = ::attemptBack,
            trailingAction = {
                YukiTextAction(
                    text = "Save",
                    enabled = hasChanges,
                    onClick = { onSave(draft.trim(), postToChat) }
                )
            }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    YukiTextField(
                        value = draft,
                        onValueChange = { if (it.length <= 500) draft = it },
                        placeholder = "Write a room announcement",
                        singleLine = false,
                        maxLines = 8,
                        minHeight = 160.dp,
                        showClearButton = false
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "People entering the room will see this at the top of the chat.",
                        fontFamily = PoppinsFontFamily,
                        fontSize = 12.sp,
                        color = SpecSlate
                    )
                }
            }

            SettingsGroup {
                SettingsRow(
                    title = "Post notice in room chat",
                    trailingContent = {
                        Toggle(
                            checked = postToChat,
                            onCheckedChange = { postToChat = it }
                        )
                    },
                    showChevron = false
                )
            }
        }
    }

    if (showDiscardDialog) {
        YukiDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = "Discard changes?",
            message = "Your updated announcement hasn't been saved.",
            confirmText = "Discard",
            cancelText = "Keep editing",
            isDestructive = true,
            onConfirm = {
                showDiscardDialog = false
                onBack()
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoomTagEditSubView(
    initialCategory: RoomCategory,
    onSave: (RoomCategory) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectable = RoomCategory.selectableTags
    val normalizedInitial = if (initialCategory in selectable) initialCategory else RoomCategory.CHAT
    var selectedTag by remember(initialCategory) { mutableStateOf(normalizedInitial) }

    BackHandler { onBack() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpecBgAlt)
    ) {
        YukiPushedTopBar(
            title = "Room Tag",
            onBack = onBack,
            trailingAction = {
                YukiTextAction(
                    text = "Save",
                    onClick = { onSave(selectedTag) }
                )
            }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "A suitable tag helps more people find your room",
                fontFamily = PoppinsFontFamily,
                fontSize = 12.sp,
                color = SpecSlate
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                FlowRow(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    selectable.forEach { cat ->
                        TagPill(
                            label = cat.displayLabel,
                            selected = selectedTag == cat,
                            onClick = { selectedTag = cat }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoomBackgroundEditSubView(
    initialBackground: RoomBackground,
    roomTitle: String,
    ownerAvatar: String,
    ownerName: String,
    onSave: (RoomBackground) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedBg by remember(initialBackground) { mutableStateOf(initialBackground) }

    BackHandler { onBack() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpecBgAlt)
            .navigationBarsPadding()
    ) {
        YukiPushedTopBar(
            title = "Room Background",
            onBack = onBack,
            trailingAction = {
                YukiTextAction(
                    text = "Save",
                    onClick = { onSave(selectedBg) }
                )
            }
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxHeight(0.88f)
                    .aspectRatio(9f / 19f)
                    .widthIn(min = 160.dp, max = 230.dp)
            ) {
                RoomBackgroundCanvas(
                    background = selectedBg,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(0x33FFFFFF))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = roomTitle.take(12),
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 10.sp,
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x33FFFFFF))
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        YukiAvatar(
                            imageUrl = ownerAvatar,
                            name = ownerName,
                            size = 36.dp,
                            ringColor = SpecCyan,
                            ringWidth = 1.5.dp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        repeat(2) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                repeat(4) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(Color(0x28FFFFFF))
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x28FFFFFF))
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(20.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x33FFFFFF))
                            )
                            repeat(3) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x33FFFFFF))
                                )
                            }
                        }
                    }
                }
            }
        }

        Surface(
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RoomBackground.entries.forEach { bg ->
                    val isSelected = selectedBg == bg
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { selectedBg = bg }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .then(
                                    if (isSelected) {
                                        Modifier.border(2.dp, SpecCyan, RoundedCornerShape(12.dp))
                                    } else {
                                        Modifier.border(1.dp, SpecDivider, RoundedCornerShape(12.dp))
                                    }
                                )
                        ) {
                            RoomBackgroundCanvas(
                                background = bg,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(SpecCyan),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AppIcon(
                                            name = YukiIconName.CHECK,
                                            contentDescription = "Selected",
                                            tint = Color.White,
                                            size = 12.dp
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = bg.displayName,
                            fontFamily = PoppinsFontFamily,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) SpecCyan else SpecSlate,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

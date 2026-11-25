package com.example.ui.screens.voiceroom

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.screens.AdvancedVoiceRoomSheet
import com.example.ui.theme.*
import kotlinx.coroutines.launch

/**
 * S9 — Create Voice Room Screen
 * Light white canvas, CLOSE_X top-left + "Create Voice Room",
 * #F4F5F8 name input w/ CLEAR_X_CIRCLE, Password Toggle,
 * 3-col ModeCard grid (Normal, Acquaint, Auction, Video, Games w/ NEW ribbon),
 * "Select Room Tag" TagPills, "Create Advanced Voice Room >" #D9A22B trigger,
 * bottom 46dp Cyan PrimaryButton("Confirm").
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateVoiceRoomScreen(
    onCreateRoom: suspend (
        title: String,
        description: String,
        category: RoomCategory,
        coverUrl: String,
        visibility: RoomVisibility,
        rawPassword: String?,
        seatPermission: SeatPermission
    ) -> Result<VoiceRoom>,
    onRoomCreated: (VoiceRoom) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    defaultOwnerName: String = "",
    onUpdateRoomModeAfterCreate: (suspend (roomId: String, mode: RoomMode) -> Unit)? = null
) {
    var showPinSetup by remember { mutableStateOf(false) }
    var showAdvancedSheet by remember { mutableStateOf(false) }
    var highQualityAudio by remember { mutableStateOf(true) }
    var inviteOnlySeats by remember { mutableStateOf(false) }

    BackHandler(enabled = !showPinSetup) { onBack() }

    val typo = YukiThemeTokens.typography
    val scope = rememberCoroutineScope()

    val initialName = remember(defaultOwnerName) {
        if (defaultOwnerName.isNotBlank()) "${defaultOwnerName.trim()}'s room" else ""
    }
    var title by remember { mutableStateOf(initialName) }
    var category by remember { mutableStateOf(RoomCategory.FRIENDS) }
    var selectedMode by remember { mutableStateOf(RoomMode.NORMAL) }
    var requirePassword by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    if (showPinSetup) {
        SetRoomPasswordScreen(
            onPasswordConfirmed = { code ->
                password = code
                requirePassword = true
                showPinSetup = false
            },
            onBack = {
                if (password.length != 4) requirePassword = false
                showPinSetup = false
            }
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpecBg)
            .navigationBarsPadding()
            .imePadding()
    ) {
        YukiPushedTopBar(
            title = "Create Voice Room",
            onBack = onBack,
            backIcon = YukiIconName.CLOSE_X,
            backContentDescription = "Close"
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .widthIn(max = 560.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // S9 #F4F5F8 Rounded 12dp Name Input w/ CLEAR_X_CIRCLE
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SpecFieldFill)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (title.isEmpty()) {
                        Text(
                            text = "Enter a room name",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 15.sp,
                            color = SpecLavGrey
                        )
                    }
                    BasicTextField(
                        value = title,
                        onValueChange = {
                            if (it.length <= 60) {
                                title = it
                                errorMessage = null
                            }
                        },
                        singleLine = true,
                        textStyle = typo.body16.copy(color = SpecNavy),
                        cursorBrush = SolidColor(SpecCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_room_title_input")
                    )
                }
                if (title.isNotEmpty()) {
                    AppIcon(
                        name = YukiIconName.CLEAR_X_CIRCLE,
                        contentDescription = "Clear room name",
                        tint = SpecLavGrey,
                        size = 18.dp,
                        modifier = Modifier
                            .clickable {
                                title = ""
                                errorMessage = null
                            }
                    )
                }
            }

            // Password Toggle Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable {
                        if (!requirePassword) {
                            showPinSetup = true
                        } else {
                            requirePassword = false
                            password = ""
                        }
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Password",
                        fontFamily = PoppinsFontFamily,
                        fontSize = 15.sp,
                        color = SpecNavy
                    )
                    if (requirePassword && password.length == 4) {
                        Text(
                            text = "4-digit passcode set",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 12.sp,
                            color = SpecCyan
                        )
                    }
                }
                Toggle(
                    checked = requirePassword,
                    onCheckedChange = { checked ->
                        if (checked) {
                            showPinSetup = true
                        } else {
                            requirePassword = false
                            password = ""
                        }
                    }
                )
            }

            // S9 3-Column ModeCard Grid (Normal, Acquaint, Auction, Video, Games NEW)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Room mode",
                    fontFamily = PoppinsFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = SpecSlate
                )
                val rows = remember { RoomMode.gridModes.chunked(3) }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { rowModes ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowModes.forEach { mode ->
                                ModeCard(
                                    mode = mode,
                                    selected = selectedMode == mode,
                                    onClick = { selectedMode = mode },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("create_mode_${mode.wireValue.lowercase()}")
                                )
                            }
                            repeat(3 - rowModes.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // S9 "Select Room Tag" TagPills
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Select Room Tag",
                    fontFamily = PoppinsFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = SpecSlate
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RoomCategory.selectableTags.forEach { cat ->
                        TagPill(
                            label = cat.displayLabel,
                            selected = category == cat,
                            onClick = { category = cat },
                            modifier = Modifier.testTag("create_category_${cat.wireValue.lowercase()}")
                        )
                    }
                }
            }

            // Gold Text Link -> Advanced Voice Room Modal
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { showAdvancedSheet = true }
                    .padding(vertical = 4.dp)
                    .testTag("advanced_voice_room_trigger")
            ) {
                Text(
                    text = "Create Advanced Voice Room",
                    fontFamily = PoppinsFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFD9A22B)
                )
                Spacer(modifier = Modifier.width(4.dp))
                AppIcon(
                    name = YukiIconName.CHEVRON_RIGHT,
                    contentDescription = null,
                    tint = Color(0xFFD9A22B),
                    size = 13.dp
                )
            }

            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage ?: "",
                    fontFamily = PoppinsFontFamily,
                    fontSize = 12.sp,
                    color = SpecRed,
                    modifier = Modifier.testTag("create_room_name_error")
                )
            }
        }

        // Bottom Confirm Pill Button (46dp height, SpecCyan)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            PrimaryButton(
                text = "Confirm",
                variant = PrimaryButtonVariant.CYAN,
                isLoading = isSubmitting,
                onClick = {
                    val cleanTitle = title.trim()
                    if (cleanTitle.isEmpty()) {
                        errorMessage = "Enter a room name"
                        return@PrimaryButton
                    }
                    if (cleanTitle.length < 2) {
                        errorMessage = "Room name must be at least 2 characters"
                        return@PrimaryButton
                    }
                    errorMessage = null
                    isSubmitting = true
                    scope.launch {
                        val result = onCreateRoom(
                            cleanTitle,
                            "",
                            category,
                            "",
                            RoomVisibility.PUBLIC,
                            if (requirePassword && password.length == 4) password else null,
                            if (inviteOnlySeats) SeatPermission.INVITED_ONLY else SeatPermission.ANYONE
                        )
                        if (result.isSuccess) {
                            val created = result.getOrThrow()
                            if (selectedMode != RoomMode.NORMAL && onUpdateRoomModeAfterCreate != null) {
                                runCatching { onUpdateRoomModeAfterCreate(created.id, selectedMode) }
                            }
                            isSubmitting = false
                            onRoomCreated(created.copy(roomMode = selectedMode.wireValue))
                        } else {
                            isSubmitting = false
                            errorMessage = result.exceptionOrNull()?.message ?: "Failed to create room."
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("submit_create_room_button")
            )
        }
    }

    if (showAdvancedSheet) {
        AdvancedVoiceRoomSheet(
            highQualityAudio = highQualityAudio,
            onHighQualityChange = { highQualityAudio = it },
            inviteOnlySeats = inviteOnlySeats,
            onInviteOnlyChange = { inviteOnlySeats = it },
            onDismiss = { showAdvancedSheet = false }
        )
    }
}

package com.example.ui.screens.voiceroom

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.RoomBackground
import com.example.ui.components.YukiDialog
import com.example.ui.components.YukiPinBoxes
import com.example.ui.components.YukiPushedTopBar
import com.example.ui.components.YukiTextField
import com.example.ui.theme.*

fun roomBackgroundBrush(background: RoomBackground): Brush {
    return when (background) {
        RoomBackground.BRIEF -> Brush.verticalGradient(
            listOf(YukiRoomDarkBase, YukiRoomDarkSurface)
        )
        RoomBackground.MIDNIGHT -> Brush.verticalGradient(
            listOf(YukiRoomDarkBase, Color(0xFF211746))
        )
        RoomBackground.SAKURA -> Brush.verticalGradient(
            listOf(YukiRoomDarkBase, YukiBadgeRed.copy(alpha = 0.28f))
        )
        RoomBackground.MIST -> Brush.verticalGradient(
            listOf(YukiRoomDarkBase, YukiWarningAmber.copy(alpha = 0.26f))
        )
    }
}

fun roomBackgroundPreviewColor(background: RoomBackground): Color {
    return when (background) {
        RoomBackground.BRIEF -> YukiRoomDarkBase
        RoomBackground.MIDNIGHT -> YukiViolet
        RoomBackground.SAKURA -> YukiBadgeRed
        RoomBackground.MIST -> YukiWarningAmber
    }
}

@Composable
fun RoomBackgroundCanvas(
    background: RoomBackground,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .background(YukiRoomDarkBase)
            .background(roomBackgroundBrush(background))
            .then(
                if (background == RoomBackground.MIDNIGHT) {
                    Modifier.background(
                        Brush.radialGradient(
                            colors = listOf(YukiViolet.copy(alpha = 0.24f), Color.Transparent),
                            radius = 900f
                        )
                    )
                } else Modifier
            ),
        content = content
    )
}

/**
 * S-VR4 Pushed Screen — Set New Password (4 boxes + automatic numeric keyboard)
 */
@Composable
fun SetRoomPasswordScreen(
    onPasswordConfirmed: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    var pin by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .navigationBarsPadding()
            .imePadding()
    ) {
        YukiPushedTopBar(
            title = "Set New Password",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Enter Password",
                style = typo.body16,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(24.dp))
            YukiPinBoxes(
                value = pin,
                onValueChange = { pin = it },
                masked = true,
                autoFocus = true,
                onComplete = { completed ->
                    if (completed.length == 4) {
                        onPasswordConfirmed(completed)
                    }
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Enter 4 digits to lock this Voice Room",
                style = typo.support12,
                color = colors.textSecondary
            )
        }
    }
}

/**
 * S-VR4b — Enter Room Password Dialog (4 boxes + shake on wrong code)
 */
@Composable
fun RoomPasswordDialog(
    roomTitle: String,
    isVerifying: Boolean,
    errorText: String?,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    var password by remember { mutableStateOf("") }
    var shakeSignal by remember { mutableIntStateOf(0) }

    LaunchedEffect(errorText) {
        if (!errorText.isNullOrBlank()) {
            shakeSignal++
        }
    }

    YukiDialog(
        onDismissRequest = onDismiss,
        title = "Enter Password",
        message = roomTitle,
        confirmText = "Confirm",
        cancelText = "Cancel",
        isLoading = isVerifying,
        confirmEnabled = password.length == 4 && !isVerifying,
        onConfirm = { onConfirm(password) }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            YukiPinBoxes(
                value = password,
                onValueChange = { password = it },
                errorSignal = shakeSignal,
                masked = true,
                autoFocus = true,
                onComplete = { code ->
                    if (!isVerifying) onConfirm(code)
                },
                modifier = Modifier.testTag("room_password_input")
            )
            if (!errorText.isNullOrBlank()) {
                Text(
                    text = errorText,
                    style = typo.support12,
                    color = colors.pink
                )
            }
        }
    }
}

/**
 * S-VR11 — Exit confirmation dialog ("Exit from the room?")
 */
@Composable
fun LeaveRoomConfirmDialog(
    roomTitle: String,
    onConfirmLeave: () -> Unit,
    onDismiss: () -> Unit
) {
    YukiDialog(
        onDismissRequest = onDismiss,
        message = "Exit from the room?",
        confirmText = "Confirm",
        cancelText = "Cancel",
        onConfirm = onConfirmLeave,
        content = null
    )
}

@Composable
fun SwitchRoomConfirmDialog(
    currentRoomTitle: String,
    targetRoomTitle: String,
    onConfirmSwitch: () -> Unit,
    onDismiss: () -> Unit
) {
    YukiDialog(
        onDismissRequest = onDismiss,
        title = "Switch Voice Room?",
        message = "Leave \"$currentRoomTitle\" to join \"$targetRoomTitle\"?",
        confirmText = "Confirm",
        cancelText = "Cancel",
        onConfirm = onConfirmSwitch
    )
}

@Composable
fun ReportRoomDialog(
    targetName: String,
    onSubmitReport: (reason: String, details: String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val reasons = listOf(
        "Harassment or abusive audio",
        "Spam or disruption",
        "Inappropriate room content",
        "Privacy or safety concern"
    )
    var selectedReason by remember { mutableStateOf(reasons.first()) }
    var details by remember { mutableStateOf("") }

    YukiDialog(
        onDismissRequest = onDismiss,
        title = "Report $targetName",
        confirmText = "Submit",
        cancelText = "Cancel",
        isDestructive = true,
        onConfirm = { onSubmitReport(selectedReason, details) }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            reasons.forEach { reason ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedReason = reason },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedReason == reason,
                        onClick = { selectedReason = reason },
                        colors = RadioButtonDefaults.colors(selectedColor = colors.primary)
                    )
                    Text(
                        text = reason,
                        style = typo.body14,
                        color = colors.textPrimary
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            YukiTextField(
                value = details,
                onValueChange = { details = it },
                placeholder = "Details (optional)",
                singleLine = false,
                maxLines = 3
            )
        }
    }
}

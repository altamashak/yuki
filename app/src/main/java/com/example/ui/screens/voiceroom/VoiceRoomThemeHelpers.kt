package com.example.ui.screens.voiceroom

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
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
        RoomBackground.BRIEF -> Brush.verticalGradient(listOf(SpecRoomCharcoal, SpecRoomCharcoal))
        RoomBackground.MIDNIGHT -> Brush.verticalGradient(listOf(SpecNeonBg, Color(0xFF0A0832)))
        RoomBackground.SAKURA -> YukiBlueNightGradient
        RoomBackground.MIST -> Brush.verticalGradient(listOf(SpecRoomCharcoal, Color(0xFF332D34)))
    }
}

fun roomBackgroundPreviewColor(background: RoomBackground): Color {
    return when (background) {
        RoomBackground.BRIEF -> SpecRoomCharcoal
        RoomBackground.MIDNIGHT -> Color(0xFF3B2475)
        RoomBackground.SAKURA -> SpecBlueNightEnd
        RoomBackground.MIST -> YukiWarningAmber
    }
}

private val NEON_STAR_SPECKS = listOf(
    Triple(0.08f, 0.14f, 0.35f), Triple(0.22f, 0.09f, 0.45f), Triple(0.41f, 0.16f, 0.25f),
    Triple(0.67f, 0.11f, 0.40f), Triple(0.84f, 0.19f, 0.30f), Triple(0.93f, 0.12f, 0.45f),
    Triple(0.14f, 0.32f, 0.28f), Triple(0.76f, 0.34f, 0.38f), Triple(0.89f, 0.42f, 0.24f),
    Triple(0.31f, 0.48f, 0.32f), Triple(0.54f, 0.44f, 0.22f), Triple(0.11f, 0.61f, 0.42f),
    Triple(0.62f, 0.67f, 0.30f), Triple(0.81f, 0.74f, 0.26f), Triple(0.27f, 0.79f, 0.35f)
)

private val BLUE_NIGHT_DOTS = listOf(
    Triple(0.12f, 0.18f, 1.8f), Triple(0.29f, 0.11f, 1.4f), Triple(0.71f, 0.15f, 2.0f),
    Triple(0.88f, 0.26f, 1.5f), Triple(0.17f, 0.46f, 1.6f), Triple(0.83f, 0.54f, 2.2f),
    Triple(0.44f, 0.68f, 1.4f), Triple(0.91f, 0.78f, 1.8f)
)

@Composable
fun RoomBackgroundCanvas(
    background: RoomBackground,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val textMeasurer = rememberTextMeasurer()

    Box(
        modifier = modifier.background(roomBackgroundBrush(background))
    ) {
        when (background) {
            RoomBackground.BRIEF -> Unit // Flat #2A2B30 Charcoal: zero gradients, grids, or background art

            RoomBackground.MIDNIGHT -> {
                // Neon Night (#040420) + 34dp faint white grid + deterministic specks + dimmed YUKI neon sign & balloons
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val step = 34.dp.toPx()
                    val gridColor = Color.White.copy(alpha = 0.045f)
                    var x = 0f
                    while (x <= w) {
                        drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                        x += step
                    }
                    var y = 0f
                    while (y <= h) {
                        drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                        y += step
                    }

                    // Fixed-seed 1–2dp white specks
                    NEON_STAR_SPECKS.forEachIndexed { idx, (fx, fy, alpha) ->
                        drawCircle(
                            color = Color.White.copy(alpha = alpha),
                            radius = if (idx % 2 == 0) 1.5.dp.toPx() else 1.dp.toPx(),
                            center = Offset(w * fx, h * fy)
                        )
                    }

                    // Subtle dimmed neon YUKI wall sign at x 18..196dp, y 170..253dp
                    val signX = 18.dp.toPx()
                    val signY = 170.dp.toPx()
                    val signW = 174.dp.toPx()
                    val signH = 76.dp.toPx()
                    drawRoundRect(
                        color = Color(0xFF934DF8).copy(alpha = 0.10f),
                        topLeft = Offset(signX, signY),
                        size = Size(signW, signH),
                        cornerRadius = CornerRadius(14.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color(0xFF3DF5FF).copy(alpha = 0.22f),
                        topLeft = Offset(signX, signY),
                        size = Size(signW, signH),
                        cornerRadius = CornerRadius(14.dp.toPx()),
                        style = Stroke(width = 1.4.dp.toPx())
                    )
                    val measured = textMeasurer.measure(
                        text = "雪 YUKI",
                        style = TextStyle(
                            fontFamily = NunitoFontFamily,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    drawText(
                        textLayoutResult = measured,
                        color = Color(0xFF83F2FF).copy(alpha = 0.26f),
                        topLeft = Offset(
                            signX + (signW - measured.size.width) / 2f,
                            signY + (signH - measured.size.height) / 2f
                        )
                    )

                    // Lower-right dimmed neon balloon/ring outline decor
                    val balloonX = w * 0.84f
                    val balloonY = (h * 0.68f).coerceAtMost(620.dp.toPx())
                    drawCircle(
                        color = Color(0xFFFF4EA8).copy(alpha = 0.16f),
                        radius = 30.dp.toPx(),
                        center = Offset(balloonX, balloonY),
                        style = Stroke(width = 1.6.dp.toPx())
                    )
                    drawCircle(
                        color = Color(0xFF39EDF3).copy(alpha = 0.14f),
                        radius = 22.dp.toPx(),
                        center = Offset(balloonX - 24.dp.toPx(), balloonY + 28.dp.toPx()),
                        style = Stroke(
                            width = 1.3.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                        )
                    )
                }
            }

            RoomBackground.SAKURA -> {
                // Blue Night (#002657 -> #00367C) + sparse cyan-blue dots & faint orbital circles
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawCircle(
                        color = Color(0xFF1A64D6).copy(alpha = 0.14f),
                        radius = w * 0.42f,
                        center = Offset(w * 0.85f, h * 0.22f)
                    )
                    drawCircle(
                        color = Color(0xFF0E4A9E).copy(alpha = 0.18f),
                        radius = w * 0.36f,
                        center = Offset(w * 0.12f, h * 0.72f)
                    )
                    BLUE_NIGHT_DOTS.forEach { (fx, fy, rDp) ->
                        drawCircle(
                            color = Color(0xFF42A5FF).copy(alpha = 0.35f),
                            radius = rDp.dp.toPx(),
                            center = Offset(w * fx, h * fy)
                        )
                    }
                }
            }

            RoomBackground.MIST -> Unit
        }
        content()
    }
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

/**
 * §5.4 Owner explicit leave dialog: offers Leave, Cancel, and End room for everyone.
 */
@Composable
fun OwnerLeaveRoomDialog(
    hasAuthorisedAdmin: Boolean,
    onLeave: () -> Unit,
    onEndRoomForEveryone: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                text = "Leave Voice Room?",
                fontFamily = FigtreeFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SpecTextPrimaryDark
            )
        },
        text = {
            Text(
                text = if (hasAuthorisedAdmin) {
                    "Your authorised Room Admin can keep hosting while you are away."
                } else {
                    "No authorised admin is in the room. Leaving starts a 60-second closing timer unless an admin or you return."
                },
                fontFamily = FigtreeFontFamily,
                fontSize = 14.sp,
                color = SpecTextMutedContrast
            )
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onLeave,
                    colors = ButtonDefaults.buttonColors(containerColor = SpecPrimaryCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("owner_dialog_leave_button")
                ) {
                    Text(
                        text = "Leave",
                        fontFamily = FigtreeFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                OutlinedButton(
                    onClick = onEndRoomForEveryone,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("owner_dialog_end_all_button")
                ) {
                    Text(
                        text = "End room for everyone",
                        fontFamily = FigtreeFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = SpecBadgeRed
                    )
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("owner_dialog_cancel_button")
                ) {
                    Text(
                        text = "Cancel",
                        fontFamily = FigtreeFontFamily,
                        color = SpecTextMutedContrast
                    )
                }
            }
        }
    )
}

@Composable
fun OwnerEndRoomConfirmDialog(
    onConfirmEndForEveryone: () -> Unit,
    onDismiss: () -> Unit
) {
    YukiDialog(
        onDismissRequest = onDismiss,
        title = "End room for everyone?",
        message = "This will immediately disconnect all listeners and speakers and close the session.",
        confirmText = "End room",
        cancelText = "Cancel",
        isDestructive = true,
        onConfirm = onConfirmEndForEveryone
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

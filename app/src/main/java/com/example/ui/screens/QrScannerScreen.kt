package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.AppIcon
import com.example.ui.components.YukiIconName
import com.example.ui.components.YukiPrimaryButton
import com.example.ui.components.YukiTextAction
import com.example.ui.theme.*

/**
 * S-PR8 — QR Scanner Screen
 * Full-bleed DeepBlue dark surface, 280dp viewfinder with 4 cyan L-corners (4dp stroke, 24dp arms),
 * 2s sweeping cyan laser line, Album Photo Picker, and "My QR Code" cyan link.
 */
@Composable
fun QrScannerScreen(
    onQrScanned: (token: String) -> Unit,
    onEnterIdInstead: () -> Unit,
    onBack: () -> Unit,
    onOpenMyQr: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    SystemBarsEffect(darkIcons = false)

    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography

    val infiniteTransition = rememberInfiniteTransition(label = "qr_laser")
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0.06f,
        targetValue = 0.94f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "qr_scan_line"
    )

    val albumPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onQrScanned(uri.toString())
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.deepBlue)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar: Back, centered "Scan", right "Album"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(48.dp)
                ) {
                    AppIcon(
                        name = YukiIconName.BACK_CHEVRON,
                        contentDescription = "Back",
                        tint = colors.onDarkPrimary,
                        size = 20.dp
                    )
                }

                Text(
                    text = "Scan",
                    style = typo.heading17,
                    color = colors.onDarkPrimary
                )

                YukiTextAction(
                    text = "Album",
                    color = colors.onDarkPrimary,
                    onClick = {
                        albumPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                )
            }

            // 280dp Viewfinder with 4 cyan L-shaped corners + 2s sweeping laser line
            Box(
                modifier = Modifier
                    .size(280.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.darkCardOverlay)
                    .testTag("qr_scanner_viewfinder"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 4.dp.toPx()
                    val armPx = 24.dp.toPx()
                    val inset = strokePx / 2f
                    val w = size.width
                    val h = size.height

                    // Top-left L
                    drawLine(colors.primary, Offset(inset, inset), Offset(inset + armPx, inset), strokePx, StrokeCap.Round)
                    drawLine(colors.primary, Offset(inset, inset), Offset(inset, inset + armPx), strokePx, StrokeCap.Round)
                    // Top-right L
                    drawLine(colors.primary, Offset(w - inset - armPx, inset), Offset(w - inset, inset), strokePx, StrokeCap.Round)
                    drawLine(colors.primary, Offset(w - inset, inset), Offset(w - inset, inset + armPx), strokePx, StrokeCap.Round)
                    // Bottom-left L
                    drawLine(colors.primary, Offset(inset, h - inset - armPx), Offset(inset, h - inset), strokePx, StrokeCap.Round)
                    drawLine(colors.primary, Offset(inset, h - inset), Offset(inset + armPx, h - inset), strokePx, StrokeCap.Round)
                    // Bottom-right L
                    drawLine(colors.primary, Offset(w - inset - armPx, h - inset), Offset(w - inset, h - inset), strokePx, StrokeCap.Round)
                    drawLine(colors.primary, Offset(w - inset, h - inset - armPx), Offset(w - inset, h - inset), strokePx, StrokeCap.Round)

                    // Sweeping 2dp cyan scan line
                    val y = size.height * scanLineY
                    drawLine(
                        color = colors.primary,
                        start = Offset(20.dp.toPx(), y),
                        end = Offset(size.width - 20.dp.toPx(), y),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            // Bottom Actions
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
            ) {
                Text(
                    text = "Align a 雪 YUKI QR code inside the frame",
                    style = typo.body14,
                    color = colors.onDarkSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                YukiPrimaryButton(
                    text = "Enter YUKI ID instead",
                    onClick = onEnterIdInstead,
                    modifier = Modifier.fillMaxWidth(0.75f)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "My QR Code",
                    style = typo.body16.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.primary,
                    modifier = Modifier
                        .clickable { onOpenMyQr() }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.User
import com.example.ui.components.*
import com.example.ui.theme.*

/**
 * S-PR10 — QR Profile Screen (Cyan-tint background, centered white card, QR canvas, Copy/Scan/Share)
 */
@Composable
fun QrProfileScreen(
    user: User?,
    onResetQr: () -> Unit,
    onScanQr: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    var showResetConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(colors.cyanTint12, colors.canvas)
                )
            )
            .navigationBarsPadding()
    ) {
        YukiPushedTopBar(
            title = "My QR Code",
            onBack = onBack,
            containerColor = colors.cyanTint12.copy(alpha = 0f),
            trailingAction = {
                IconButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.size(48.dp)
                ) {
                    AppIcon(
                        name = YukiIconName.QR_CODE,
                        contentDescription = "Reset QR Code",
                        tint = colors.textPrimary,
                        size = 22.dp
                    )
                }
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 420.dp)
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth()
                .padding(horizontal = dimens.screenMargin, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = colors.surface,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    YukiAvatar(
                        imageUrl = user?.avatarUrl ?: "",
                        name = user?.name ?: "YUKI",
                        size = 72.dp,
                        shape = RoundedCornerShape(18.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = user?.name?.ifBlank { "雪 YUKI Member" } ?: "雪 YUKI Member",
                        style = typo.title20,
                        color = colors.textPrimary
                    )

                    if (!user?.username.isNullOrBlank()) {
                        Text(
                            text = user.username,
                            style = typo.support12,
                            color = colors.textSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    val payload = "https://yuki.app/q/${user?.qrToken ?: "demo_token"}"
                    QrCodeCanvas(
                        payload = payload,
                        modifier = Modifier
                            .fillMaxWidth(0.78f)
                            .aspectRatio(1f)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "ID: ${user?.maskedYukiId ?: "YK-••••"}",
                        style = typo.heading17,
                        color = if (colors.isDark) colors.primary else colors.primaryPressed
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Scan to add me on 雪 YUKI",
                        style = typo.support12,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                YukiOutlineButton(
                    text = "Copy ID",
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("YUKI ID", "YK-${user?.yukiId ?: ""}"))
                        Toast.makeText(context, "YUKI ID copied", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f)
                )

                YukiPrimaryButton(
                    text = "Scan QR",
                    icon = YukiIconName.CAMERA_OUTLINE,
                    onClick = onScanQr,
                    modifier = Modifier.weight(1f)
                )

                YukiOutlineButton(
                    text = "Share",
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Scan or open my 雪 YUKI QR link: https://yuki.app/q/${user?.qrToken}"
                            )
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share YUKI QR"))
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showResetConfirm) {
        YukiDialog(
            onDismissRequest = { showResetConfirm = false },
            title = "Reset QR Code?",
            message = "Your previous QR code will expire immediately. Existing contacts remain connected.",
            confirmText = "Reset",
            isDestructive = true,
            onConfirm = {
                onResetQr()
                showResetConfirm = false
                Toast.makeText(context, "New QR code generated", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

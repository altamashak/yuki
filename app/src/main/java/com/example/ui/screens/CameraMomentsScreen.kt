package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.model.Contact
import com.example.model.Moment
import com.example.ui.components.AppIcon
import com.example.ui.components.YukiAvatar
import com.example.ui.components.YukiDialog
import com.example.ui.components.YukiIconName
import com.example.ui.components.YukiOutlinedField
import com.example.ui.components.YukiPrimaryButton
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun CameraMomentsScreen(
    moments: List<Moment>,
    initialContactMoment: Contact? = null,
    onPostMoment: (imageUrl: String, caption: String) -> Unit,
    onQrScanned: (token: String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography

    var mode by remember { mutableIntStateOf(if (initialContactMoment != null) 0 else 1) }
    var activeMomentIndex by remember { mutableIntStateOf(0) }
    var momentProgress by remember { mutableFloatStateOf(0f) }
    var captionText by remember { mutableStateOf("") }
    var capturedImageUrl by remember { mutableStateOf<String?>(null) }
    var showManualCodeDialog by remember { mutableStateOf(false) }
    var manualCode by remember { mutableStateOf("") }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            runCatching {
                val file = java.io.File.createTempFile("moment_snap_", ".jpg", context.cacheDir)
                file.outputStream().use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
                }
                capturedImageUrl = file.toURI().toString()
            }.onFailure {
                Toast.makeText(context, "Unable to save captured photo", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraLauncher.launch(null)
        } else {
            Toast.makeText(context, "Camera permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            capturedImageUrl = uri.toString()
        }
    }

    val currentMomentList = remember(moments, initialContactMoment) {
        if (initialContactMoment != null) {
            moments.filter { it.userId == initialContactMoment.id }.ifEmpty { moments }
        } else moments
    }

    LaunchedEffect(mode, activeMomentIndex) {
        if (mode == 0 && currentMomentList.isNotEmpty()) {
            momentProgress = 0f
            for (i in 1..100) {
                delay(40)
                momentProgress = i / 100f
            }
            if (activeMomentIndex < currentMomentList.size - 1) {
                activeMomentIndex++
            } else {
                onClose()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.deepBlue)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        when (mode) {
            0 -> {
                if (currentMomentList.isNotEmpty()) {
                    val moment = currentMomentList[activeMomentIndex.coerceIn(0, currentMomentList.size - 1)]
                    AsyncImage(
                        model = moment.imageUrl,
                        contentDescription = "Moment image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.25f))
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            currentMomentList.forEachIndexed { idx, _ ->
                                val progress = when {
                                    idx < activeMomentIndex -> 1f
                                    idx == activeMomentIndex -> momentProgress
                                    else -> 0f
                                }
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(2.dp)),
                                    color = colors.primary,
                                    trackColor = colors.onDarkPrimary.copy(alpha = 0.3f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            YukiAvatar(
                                imageUrl = moment.userAvatar,
                                name = moment.userName,
                                size = 42.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = moment.userName,
                                    style = typo.body16.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.onDarkPrimary
                                )
                                Text(
                                    text = "Moment expires in 24h",
                                    style = typo.meta11,
                                    color = colors.onDarkSecondary
                                )
                            }
                            IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                                AppIcon(
                                    name = YukiIconName.CLOSE_X,
                                    contentDescription = "Close",
                                    tint = colors.onDarkPrimary,
                                    size = 22.dp
                                )
                            }
                        }
                    }

                    if (moment.caption.isNotBlank()) {
                        Surface(
                            shape = YukiThemeTokens.shapes.card,
                            color = colors.charcoal.copy(alpha = 0.85f),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 24.dp, vertical = 40.dp)
                        ) {
                            Text(
                                text = moment.caption,
                                style = typo.body16,
                                color = colors.onDarkPrimary,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            1 -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (capturedImageUrl == null) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(colors.deepBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                AppIcon(
                                    name = YukiIconName.CAMERA_OUTLINE,
                                    contentDescription = null,
                                    tint = colors.onDarkSecondary,
                                    size = 64.dp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Take a photo or choose from gallery",
                                    style = typo.body16,
                                    color = colors.onDarkSecondary
                                )
                            }
                        }
                    } else {
                        AsyncImage(
                            model = capturedImageUrl,
                            contentDescription = "Captured preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(48.dp)
                                .background(colors.darkSurfaceOverlay, CircleShape)
                        ) {
                            AppIcon(name = YukiIconName.CLOSE_X, contentDescription = "Close", tint = colors.onDarkPrimary, size = 22.dp)
                        }

                        Row(
                            modifier = Modifier
                                .background(colors.charcoal.copy(alpha = 0.8f), RoundedCornerShape(20.dp))
                                .padding(4.dp)
                        ) {
                            Text(
                                text = "Camera",
                                style = typo.support12.copy(fontWeight = FontWeight.SemiBold),
                                color = if (mode == 1) colors.primary else colors.onDarkPrimary,
                                modifier = Modifier
                                    .clickable { mode = 1 }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                            Text(
                                text = "Yuki Code",
                                style = typo.support12.copy(fontWeight = FontWeight.SemiBold),
                                color = if (mode == 2) colors.primary else colors.onDarkPrimary,
                                modifier = Modifier
                                    .clickable { mode = 2 }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        Spacer(modifier = Modifier.size(48.dp))
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (capturedImageUrl == null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(28.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        galleryLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier
                                        .size(52.dp)
                                        .background(colors.darkSurfaceOverlay, CircleShape)
                                ) {
                                    AppIcon(
                                        name = YukiIconName.GALLERY_OUTLINE,
                                        contentDescription = "Choose from gallery",
                                        tint = YukiWhite,
                                        size = 24.dp
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        val hasCamera = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.CAMERA
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (hasCamera) {
                                            cameraLauncher.launch(null)
                                        } else {
                                            cameraPermLauncher.launch(Manifest.permission.CAMERA)
                                        }
                                    },
                                    modifier = Modifier
                                        .size(76.dp)
                                        .background(YukiWhite, CircleShape)
                                        .padding(6.dp)
                                        .background(colors.primary, CircleShape)
                                ) {
                                    AppIcon(
                                        name = YukiIconName.CAMERA_OUTLINE,
                                        contentDescription = "Capture photo",
                                        tint = YukiWhite,
                                        size = 30.dp
                                    )
                                }

                                Spacer(modifier = Modifier.size(52.dp))
                            }
                        } else {
                            TextField(
                                value = captionText,
                                onValueChange = { captionText = it },
                                placeholder = {
                                    Text("Add caption to Moment…", color = colors.onDarkSecondary)
                                },
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = colors.charcoal.copy(alpha = 0.85f),
                                    unfocusedContainerColor = colors.charcoal.copy(alpha = 0.85f),
                                    focusedTextColor = colors.onDarkPrimary,
                                    unfocusedTextColor = colors.onDarkPrimary,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    cursorColor = colors.primary
                                ),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { capturedImageUrl = null },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onDarkPrimary)
                                ) {
                                    Text("Retake")
                                }
                                YukiPrimaryButton(
                                    text = "Share to Story (24h)",
                                    onClick = {
                                        capturedImageUrl?.let { url ->
                                            onPostMoment(url, captionText)
                                            onClose()
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            2 -> {
                val infiniteTransition = rememberInfiniteTransition(label = "laser")
                val scanLineY by infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(2000, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "scanLine"
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                            AppIcon(name = YukiIconName.CLOSE_X, contentDescription = "Close", tint = colors.onDarkPrimary, size = 22.dp)
                        }
                        Text(
                            text = "Find by YUKI Code",
                            style = typo.heading17,
                            color = colors.onDarkPrimary
                        )
                        Spacer(modifier = Modifier.size(48.dp))
                    }

                    Box(
                        modifier = Modifier
                            .size(260.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(colors.darkCardOverlay),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val y = size.height * scanLineY
                            drawLine(
                                color = colors.primary,
                                start = Offset(20f, y),
                                end = Offset(size.width - 20f, y),
                                strokeWidth = 3.dp.toPx()
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(bottom = 36.dp)
                    ) {
                        Text(
                            text = "Enter a friend's YUKI code to look up their profile",
                            style = typo.support12,
                            color = colors.onDarkSecondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        YukiPrimaryButton(
                            text = "Enter Code Manually",
                            onClick = { showManualCodeDialog = true }
                        )
                    }
                }
            }
        }
    }

    if (showManualCodeDialog) {
        YukiDialog(
            onDismissRequest = { showManualCodeDialog = false },
            title = "Enter YUKI Code",
            confirmText = "Find",
            cancelText = "Cancel",
            confirmEnabled = manualCode.isNotBlank(),
            onConfirm = {
                val clean = manualCode.trim()
                showManualCodeDialog = false
                if (clean.isNotEmpty()) {
                    onQrScanned(clean)
                }
            }
        ) {
            YukiOutlinedField(
                value = manualCode,
                onValueChange = { manualCode = it },
                label = "YUKI ID",
                placeholder = "YK-100200300"
            )
        }
    }
}

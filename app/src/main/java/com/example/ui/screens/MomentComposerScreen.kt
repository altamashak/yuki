package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.components.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MomentComposerScreen(
    onPostMoment: (imageUrl: String, caption: String, audience: String) -> Unit,
    onOpenCameraCapture: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens
    val focusRequester = remember { FocusRequester() }

    var textInput by remember { mutableStateOf("") }
    var selectedMediaUrl by remember { mutableStateOf<String?>(null) }
    var selectedAudience by remember { mutableStateOf("Public") }
    var showMediaSheet by remember { mutableStateOf(false) }
    var showAudienceSheet by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    var isPosting by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedMediaUrl = uri.toString()
        }
    }

    val isValid = textInput.trim().isNotBlank() || selectedMediaUrl != null

    BackHandler {
        if (isValid) showDiscardDialog = true else onBack()
    }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .displayCutoutPadding()
                    .height(dimens.appBarHeight)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { if (isValid) showDiscardDialog = true else onBack() },
                    modifier = Modifier.size(48.dp)
                ) {
                    AppIcon(
                        name = YukiIconName.CLOSE_X,
                        contentDescription = "Close",
                        tint = colors.textPrimary,
                        size = 22.dp
                    )
                }

                YukiPrimaryButton(
                    text = if (isPosting) "Posting…" else "Post",
                    enabled = isValid && !isPosting,
                    height = 38.dp,
                    onClick = {
                        if (isValid && !isPosting) {
                            isPosting = true
                            onPostMoment(selectedMediaUrl ?: "", textInput.trim(), selectedAudience)
                            Toast.makeText(context, "Moment posted to $selectedAudience", Toast.LENGTH_SHORT).show()
                            onBack()
                        }
                    }
                )
            }
        },
        bottomBar = {
            Surface(
                color = colors.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .navigationBarsPadding()
            ) {
                Column {
                    HorizontalDivider(thickness = 0.5.dp, color = colors.divider)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimens.screenMargin, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { textInput += " @" },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Text(
                                    text = "@",
                                    style = typo.heading17,
                                    color = colors.textSecondary
                                )
                            }
                            IconButton(
                                onClick = { textInput += " ❄️" },
                                modifier = Modifier.size(48.dp)
                            ) {
                                AppIcon(
                                    name = YukiIconName.CHAT_EMOJI,
                                    contentDescription = "Emoji",
                                    tint = colors.textSecondary,
                                    size = 22.dp
                                )
                            }
                            IconButton(
                                onClick = { showMediaSheet = true },
                                modifier = Modifier.size(48.dp)
                            ) {
                                AppIcon(
                                    name = YukiIconName.GALLERY_OUTLINE,
                                    contentDescription = "Add Media",
                                    tint = colors.textSecondary,
                                    size = 22.dp
                                )
                            }
                        }

                        VerticalDivider(
                            modifier = Modifier
                                .height(24.dp)
                                .padding(horizontal = 4.dp),
                            color = colors.divider,
                            thickness = 1.dp
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        Surface(
                            shape = YukiThemeTokens.shapes.pill,
                            color = colors.shell,
                            border = BorderStroke(0.5.dp, colors.divider),
                            modifier = Modifier
                                .heightIn(min = 38.dp)
                                .clip(YukiThemeTokens.shapes.pill)
                                .clickable { showAudienceSheet = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppIcon(
                                    name = YukiIconName.GLOBE_PUBLIC,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    size = 16.dp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = selectedAudience,
                                    style = typo.support12.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.textPrimary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                AppIcon(
                                    name = YukiIconName.CHEVRON_DOWN,
                                    contentDescription = null,
                                    tint = colors.textSecondary,
                                    size = 16.dp
                                )
                            }
                        }
                    }
                }
            }
        },
        containerColor = colors.canvas,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = dimens.screenMargin, vertical = 14.dp)
        ) {
            TextField(
                value = textInput,
                onValueChange = { if (it.length <= 500) textInput = it },
                placeholder = {
                    Text(
                        text = "What's on your mind?",
                        style = typo.title20.copy(fontWeight = FontWeight.Normal),
                        color = colors.textSecondary
                    )
                },
                textStyle = typo.body16,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = colors.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .focusRequester(focusRequester)
            )

            if (selectedMediaUrl != null) {
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    AsyncImage(
                        model = selectedMediaUrl,
                        contentDescription = "Attached media",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    IconButton(
                        onClick = { selectedMediaUrl = null },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(28.dp)
                            .background(colors.scrim, CircleShape)
                    ) {
                        AppIcon(
                            name = YukiIconName.CLOSE_X,
                            contentDescription = "Remove",
                            tint = YukiWhite,
                            size = 14.dp
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.cyanTint12)
                        .clickable { showMediaSheet = true },
                    contentAlignment = Alignment.Center
                ) {
                    AppIcon(
                        name = YukiIconName.PLUS,
                        contentDescription = "Add media",
                        tint = colors.primary,
                        size = 32.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showMediaSheet) {
        YukiBottomSheet(onDismissRequest = { showMediaSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimens.screenMargin)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                YukiSettingsGroup {
                    YukiSettingsRow(
                        label = "Image",
                        icon = YukiIconName.GALLERY_OUTLINE,
                        showDivider = true,
                        onClick = {
                            showMediaSheet = false
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                    YukiSettingsRow(
                        label = "Camera",
                        icon = YukiIconName.CAMERA_OUTLINE,
                        showDivider = true,
                        onClick = {
                            showMediaSheet = false
                            onOpenCameraCapture()
                        }
                    )
                    YukiSettingsRow(
                        label = "Video",
                        icon = YukiIconName.VIDEO_FILLED,
                        showDivider = false,
                        onClick = {
                            showMediaSheet = false
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        }
                    )
                }

                YukiOutlineButton(
                    text = "Cancel",
                    onClick = { showMediaSheet = false },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showAudienceSheet) {
        YukiBottomSheet(onDismissRequest = { showAudienceSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimens.screenMargin)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Who can view this Moment?",
                    style = typo.heading17,
                    color = colors.textPrimary
                )
                listOf(
                    "Public" to "Anyone on 雪 YUKI can see this in For You",
                    "Followers" to "Only users who follow your profile",
                    "Contacts" to "Only your mutual contacts"
                ).forEach { (aud, desc) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(YukiThemeTokens.shapes.card)
                            .background(if (selectedAudience == aud) colors.cyanTint8 else colors.shell)
                            .clickable {
                                selectedAudience = aud
                                showAudienceSheet = false
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedAudience == aud,
                            onClick = {
                                selectedAudience = aud
                                showAudienceSheet = false
                            },
                            colors = RadioButtonDefaults.colors(selectedColor = colors.primary)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(aud, style = typo.body16.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
                            Text(desc, style = typo.support12, color = colors.textSecondary)
                        }
                    }
                }
            }
        }
    }

    if (showDiscardDialog) {
        YukiDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = "Discard Moment?",
            message = "Are you sure you want to discard your draft?",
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

package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.model.LocalMediaItem
import com.example.model.Story
import com.example.ui.components.AppIcon
import com.example.ui.components.YukiAvatar
import com.example.ui.components.YukiBottomSheet
import com.example.ui.components.YukiIconName
import com.example.ui.components.YukiOutlineButton
import com.example.ui.components.YukiPrimaryButton
import com.example.ui.theme.*
import kotlinx.coroutines.delay

enum class StoryStep {
    PICKER, CAMERA, EDITOR
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateStoryFlowScreen(
    onPublishStory: (mediaUrl: String, caption: String) -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    var currentStep by remember { mutableStateOf(StoryStep.PICKER) }
    var galleryMedia by remember { mutableStateOf<List<LocalMediaItem>>(emptyList()) }
    var selectedMediaList by remember { mutableStateOf<List<LocalMediaItem>>(emptyList()) }
    var isMultiSelectMode by remember { mutableStateOf(false) }

    var editorMediaUrl by remember { mutableStateOf("") }
    var storyTextOverlay by remember { mutableStateOf("") }
    var isTextToolActive by remember { mutableStateOf(false) }
    var selectedTextColor by remember { mutableStateOf(YukiSwatchColors[0]) }

    val multiMediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(10)
    ) { uris ->
        if (uris.isNotEmpty()) {
            val items = uris.mapIndexed { idx, uri ->
                val mime = context.contentResolver.getType(uri) ?: ""
                LocalMediaItem(
                    id = "${System.currentTimeMillis()}_$idx",
                    uri = uri.toString(),
                    isVideo = mime.startsWith("video/")
                )
            }
            galleryMedia = (items + galleryMedia).distinctBy { it.uri }
            if (items.size == 1 && !isMultiSelectMode) {
                selectedMediaList = listOf(items.first())
                editorMediaUrl = items.first().uri
                currentStep = StoryStep.EDITOR
            } else {
                selectedMediaList = items
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            try {
                val tempFile = java.io.File.createTempFile("story_snap_", ".jpg", context.cacheDir)
                java.io.FileOutputStream(tempFile).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
                    out.flush()
                }
                val item = LocalMediaItem(
                    id = "${System.currentTimeMillis()}_cam",
                    uri = tempFile.toURI().toString(),
                    isVideo = false
                )
                galleryMedia = listOf(item) + galleryMedia
                editorMediaUrl = item.uri
                currentStep = StoryStep.EDITOR
            } catch (_: Exception) {
                Toast.makeText(context, "Unable to save photo", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraLauncher.launch(null)
        } else {
            Toast.makeText(context, "Camera permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchCameraWithPermission() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            cameraLauncher.launch(null)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    BackHandler {
        when (currentStep) {
            StoryStep.EDITOR -> currentStep = StoryStep.PICKER
            StoryStep.CAMERA -> currentStep = StoryStep.PICKER
            StoryStep.PICKER -> onBack()
        }
    }

    when (currentStep) {
        StoryStep.PICKER -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(colors.canvas)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.charcoal)
                        .statusBarsPadding()
                        .displayCutoutPadding()
                        .height(dimens.appBarHeight)
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        AppIcon(name = YukiIconName.CLOSE_X, contentDescription = "Close", tint = colors.onDarkPrimary, size = 22.dp)
                    }
                    Text(
                        text = "Add to Story",
                        style = typo.heading17,
                        color = colors.onDarkPrimary
                    )
                    IconButton(onClick = { launchCameraWithPermission() }, modifier = Modifier.size(48.dp)) {
                        AppIcon(name = YukiIconName.CAMERA_OUTLINE, contentDescription = "Camera", tint = colors.onDarkPrimary, size = 22.dp)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimens.screenMargin, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(YukiThemeTokens.shapes.pill)
                            .clickable {
                                multiMediaPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                )
                            }
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                    ) {
                        Text(
                            text = "Device Gallery",
                            style = typo.body16.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        AppIcon(
                            name = YukiIconName.CHEVRON_DOWN,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            size = 20.dp
                        )
                    }

                    if (galleryMedia.isNotEmpty()) {
                        Surface(
                            shape = YukiThemeTokens.shapes.pill,
                            color = if (isMultiSelectMode) colors.primaryContainer else colors.shell,
                            modifier = Modifier
                                .clip(YukiThemeTokens.shapes.pill)
                                .clickable { isMultiSelectMode = !isMultiSelectMode }
                        ) {
                            Text(
                                text = "Select",
                                style = typo.support12.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isMultiSelectMode) colors.primary else colors.textSecondary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                if (galleryMedia.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(colors.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            AppIcon(
                                name = YukiIconName.GALLERY_OUTLINE,
                                contentDescription = null,
                                tint = colors.primary,
                                size = 34.dp
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Share a photo or short clip",
                            style = typo.heading17,
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Choose media with Android Photo Picker or capture a fresh photo.",
                            style = typo.body14,
                            color = colors.textSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        YukiPrimaryButton(
                            text = "Choose Photos & Videos",
                            icon = YukiIconName.GALLERY_OUTLINE,
                            onClick = {
                                multiMediaPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        YukiOutlineButton(
                            text = "Take Photo",
                            icon = YukiIconName.CAMERA_OUTLINE,
                            onClick = { launchCameraWithPermission() },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        items(galleryMedia, key = { it.id }) { item ->
                            val isSelected = selectedMediaList.any { it.id == item.id }
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        if (isMultiSelectMode) {
                                            selectedMediaList = if (isSelected) {
                                                selectedMediaList.filterNot { it.id == item.id }
                                            } else {
                                                selectedMediaList + item
                                            }
                                        } else {
                                            selectedMediaList = listOf(item)
                                            editorMediaUrl = item.uri
                                            currentStep = StoryStep.EDITOR
                                        }
                                    }
                            ) {
                                AsyncImage(
                                    model = item.uri,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(22.dp)
                                            .background(colors.primary, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AppIcon(
                                            name = YukiIconName.CHECK,
                                            contentDescription = null,
                                            tint = YukiWhite,
                                            size = 14.dp
                                        )
                                    }
                                }
                                if (item.isVideo) {
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(6.dp)
                                            .background(colors.scrim, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 4.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AppIcon(
                                            name = YukiIconName.VIDEO_FILLED,
                                            contentDescription = null,
                                            tint = YukiWhite,
                                            size = 12.dp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (isMultiSelectMode && galleryMedia.isNotEmpty()) {
                    Surface(
                        color = colors.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            HorizontalDivider(thickness = 0.5.dp, color = colors.divider)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .navigationBarsPadding()
                                    .padding(horizontal = dimens.screenMargin, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (selectedMediaList.isNotEmpty()) {
                                        AsyncImage(
                                            model = selectedMediaList.first().uri,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                    }
                                    Text(
                                        text = "${selectedMediaList.size} selected",
                                        style = typo.body14.copy(fontWeight = FontWeight.SemiBold),
                                        color = colors.textPrimary
                                    )
                                }

                                YukiPrimaryButton(
                                    text = "Next",
                                    enabled = selectedMediaList.isNotEmpty(),
                                    height = 42.dp,
                                    onClick = {
                                        if (selectedMediaList.isNotEmpty()) {
                                            editorMediaUrl = selectedMediaList.first().uri
                                            currentStep = StoryStep.EDITOR
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        StoryStep.CAMERA -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(colors.deepBlue)
            ) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AppIcon(
                        name = YukiIconName.CAMERA_OUTLINE,
                        contentDescription = null,
                        tint = colors.onDarkSecondary,
                        size = 64.dp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Tap shutter to open device camera",
                        style = typo.body14,
                        color = colors.onDarkSecondary
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { currentStep = StoryStep.PICKER }, modifier = Modifier.size(48.dp)) {
                        AppIcon(name = YukiIconName.CLOSE_X, contentDescription = "Close", tint = colors.onDarkPrimary, size = 22.dp)
                    }
                    IconButton(onClick = onOpenSettings, modifier = Modifier.size(48.dp)) {
                        AppIcon(name = YukiIconName.SETTINGS_GEAR, contentDescription = "Settings", tint = colors.onDarkPrimary, size = 22.dp)
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 36.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { currentStep = StoryStep.PICKER },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.darkSurfaceOverlay)
                        ) {
                            AppIcon(name = YukiIconName.GALLERY_OUTLINE, contentDescription = "Gallery", tint = YukiWhite, size = 22.dp)
                        }
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .border(4.dp, YukiWhite, CircleShape)
                                .padding(6.dp)
                                .background(YukiWhite, CircleShape)
                                .clickable { launchCameraWithPermission() }
                        )
                        Spacer(modifier = Modifier.size(48.dp))
                    }
                }
            }
        }

        StoryStep.EDITOR -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(colors.deepBlue)
            ) {
                AsyncImage(
                    model = editorMediaUrl,
                    contentDescription = "Selected story media",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { currentStep = StoryStep.PICKER },
                        modifier = Modifier
                            .size(44.dp)
                            .background(colors.charcoal.copy(alpha = 0.7f), CircleShape)
                    ) {
                        AppIcon(name = YukiIconName.BACK_CHEVRON, contentDescription = "Back", tint = YukiWhite, size = 22.dp)
                    }
                    Spacer(modifier = Modifier.size(44.dp))
                }

                if (storyTextOverlay.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.charcoal.copy(alpha = 0.85f))
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                            .clickable { isTextToolActive = !isTextToolActive }
                    ) {
                        Text(
                            text = storyTextOverlay,
                            color = selectedTextColor,
                            style = typo.title20
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isTextToolActive) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colors.charcoal.copy(alpha = 0.88f), RoundedCornerShape(18.dp))
                                .padding(14.dp)
                        ) {
                            OutlinedTextField(
                                value = storyTextOverlay,
                                onValueChange = { if (it.length <= 120) storyTextOverlay = it },
                                placeholder = { Text("Add caption overlay…", color = colors.onDarkSecondary) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = YukiWhite,
                                    unfocusedTextColor = YukiWhite,
                                    focusedBorderColor = colors.primary,
                                    unfocusedBorderColor = colors.darkOutline,
                                    cursorColor = colors.primary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                YukiSwatchColors.forEach { c ->
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .background(c, CircleShape)
                                            .border(
                                                width = if (selectedTextColor == c) 2.dp else 0.dp,
                                                color = YukiWhite,
                                                shape = CircleShape
                                            )
                                            .clickable { selectedTextColor = c }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                listOf("😊", "❄️", "✨", "🤍", "🌸").forEach { emoji ->
                                    Text(
                                        text = emoji,
                                        style = typo.title20,
                                        modifier = Modifier.clickable {
                                            storyTextOverlay = if (storyTextOverlay.isBlank()) emoji else "$storyTextOverlay $emoji"
                                        }
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    Row(
                        modifier = Modifier
                            .background(colors.charcoal.copy(alpha = 0.72f), YukiThemeTokens.shapes.pill)
                            .padding(horizontal = 18.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { isTextToolActive = !isTextToolActive }) {
                            Text(
                                text = "Aa",
                                style = typo.heading17,
                                color = if (isTextToolActive) colors.primary else YukiWhite
                            )
                        }
                        IconButton(onClick = { isTextToolActive = true }) {
                            AppIcon(name = YukiIconName.CHAT_EMOJI, contentDescription = "Sticker", tint = YukiWhite, size = 22.dp)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    YukiPrimaryButton(
                        text = "Post Story",
                        onClick = {
                            onPublishStory(editorMediaUrl, storyTextOverlay.trim())
                            Toast.makeText(context, "Story posted to contacts (24h)", Toast.LENGTH_SHORT).show()
                            onBack()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoryViewerScreen(
    stories: List<Story>,
    initialIndex: Int = 0,
    onOpenProfile: (String) -> Unit,
    onDeleteStory: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (stories.isEmpty()) {
        LaunchedEffect(Unit) { onClose() }
        return
    }

    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    var currentIndex by remember { mutableIntStateOf(initialIndex.coerceIn(0, stories.size - 1)) }
    var progress by remember { mutableFloatStateOf(0f) }
    var showInsightsSheet by remember { mutableStateOf(false) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    val currentStory = stories[currentIndex]

    LaunchedEffect(currentIndex, showInsightsSheet) {
        if (!showInsightsSheet) {
            progress = 0f
            for (i in 1..100) {
                delay(40)
                progress = i / 100f
            }
            if (currentIndex < stories.size - 1) {
                currentIndex++
            } else {
                onClose()
            }
        }
    }

    val scale = (1f - (dragOffsetY / 1400f)).coerceIn(0.82f, 1f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = (1f - dragOffsetY / 700f).coerceIn(0.3f, 1f)))
            .graphicsLayer {
                translationY = dragOffsetY
                scaleX = scale
                scaleY = scale
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dragAmount ->
                        dragOffsetY = (dragOffsetY + dragAmount).coerceAtLeast(0f)
                    },
                    onDragEnd = {
                        if (dragOffsetY > 180f) {
                            onClose()
                        } else {
                            dragOffsetY = 0f
                        }
                    },
                    onDragCancel = {
                        dragOffsetY = 0f
                    }
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding()
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                if (currentIndex < stories.size - 1) currentIndex++ else onClose()
            }
    ) {
        AsyncImage(
            model = currentStory.mediaUrl,
            contentDescription = null,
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
                stories.forEachIndexed { idx, _ ->
                    val p = when {
                        idx < currentIndex -> 1f
                        idx == currentIndex -> progress
                        else -> 0f
                    }
                    LinearProgressIndicator(
                        progress = { p },
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = colors.primary,
                        trackColor = YukiWhite.copy(alpha = 0.3f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenProfile(currentStory.userId) }
                ) {
                    YukiAvatar(imageUrl = currentStory.userAvatar, name = currentStory.userName, size = 40.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = currentStory.userName,
                            style = typo.body16.copy(fontWeight = FontWeight.SemiBold),
                            color = YukiWhite
                        )
                        Text(
                            text = "Story · 24h",
                            style = typo.meta11,
                            color = YukiWhite.copy(alpha = 0.72f)
                        )
                    }
                }

                if (currentStory.isOwn) {
                    IconButton(
                        onClick = {
                            onDeleteStory(currentStory.id)
                            onClose()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        AppIcon(name = YukiIconName.DELETE_OUTLINE, contentDescription = "Delete", tint = YukiWhite, size = 22.dp)
                    }
                }

                IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                    AppIcon(name = YukiIconName.CLOSE_X, contentDescription = "Close", tint = YukiWhite, size = 22.dp)
                }
            }
        }

        if (currentStory.caption.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.charcoal.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp)
            ) {
                Text(
                    text = currentStory.caption,
                    style = typo.heading17,
                    color = YukiWhite,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                )
            }
        }

        if (currentStory.isOwn) {
            Surface(
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                color = colors.charcoal.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .clickable { showInsightsSheet = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppIcon(name = YukiIconName.VISIBILITY_OUTLINE, contentDescription = null, tint = YukiWhite, size = 18.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (currentStory.viewersCount == 0) "No views yet" else "${currentStory.viewersCount} views",
                        style = typo.support12.copy(fontWeight = FontWeight.SemiBold),
                        color = YukiWhite
                    )
                }
            }
        }
    }

    if (showInsightsSheet) {
        YukiBottomSheet(onDismissRequest = { showInsightsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimens.screenMargin)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Story Viewers", style = typo.title20, color = colors.textPrimary)
                if (currentStory.viewersCount == 0) {
                    Text("No views yet", style = typo.body14, color = colors.textSecondary)
                } else {
                    Text(
                        text = "${currentStory.viewersCount} contacts viewed this story in the past 24 hours.",
                        style = typo.body14,
                        color = colors.textSecondary
                    )
                }
            }
        }
    }
}

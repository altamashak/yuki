package com.example.ui.screens

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.model.Contact
import com.example.model.Conversation
import com.example.model.Message
import com.example.model.MessageType
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*

/**
 * S5 — Chat Conversation
 * 56dp pure white top bar (BACK_CHEVRON, 45dp avatar, name + green "Online" dot, Phone + Video + Kebab).
 * DateChip & SystemChip pills, ChatBubble variants (SENT, RECEIVED, VOICE w/ 30-bar waveform, IMAGE w/ download & double-check),
 * Composer + 7-item AttachmentTray (Album, Camera, Private Photos, Games / Red Packet, Contact Card, Voice Chat) + Gift sheet + Emoji picker.
 */
@Composable
fun ConversationScreen(
    conversation: Conversation,
    messages: List<Message>,
    onBack: () -> Unit,
    onOpenProfile: () -> Unit,
    onSendMessage: (text: String, type: MessageType, mediaUrl: String?, voiceDuration: Int, replyTo: Message?) -> Unit,
    onVoiceCall: () -> Unit,
    onVideoCall: () -> Unit,
    onSetDisappearingTtl: (Long) -> Unit,
    onClearChat: () -> Unit,
    onDeleteChat: () -> Unit,
    onHideChat: () -> Unit = {},
    modifier: Modifier = Modifier,
    chatBackground: String = "default",
    contacts: List<Contact> = emptyList(),
    selfAvatarUrl: String = "",
    selfName: String = "You",
    coinBalance: Int = 75,
    onSpendCoins: (Int, String) -> Boolean = { _, _ -> true }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography

    var inputText by remember { mutableStateOf("") }
    var showMenu by remember { mutableStateOf(false) }
    var showDisappearingDialog by remember { mutableStateOf(false) }
    var showAttachmentTray by remember { mutableStateOf(false) }
    var showEmojiPicker by remember { mutableStateOf(false) }
    var showGiftSheet by remember { mutableStateOf(false) }
    var showPrivatePhotosSheet by remember { mutableStateOf(false) }
    var showGamesSheet by remember { mutableStateOf(false) }
    var showRedPacketSheet by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var showHideConfirm by remember { mutableStateOf(false) }
    var showContactCardDialog by remember { mutableStateOf(false) }
    var replyTarget by remember { mutableStateOf<Message?>(null) }
    var previewImageUrl by remember { mutableStateOf<String?>(null) }

    // Voice playback state across voice bubbles
    var playingVoiceId by remember { mutableStateOf<String?>(null) }
    var voiceProgress by remember { mutableFloatStateOf(0f) }
    var activePlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    fun stopVoicePlayback() {
        runCatching { activePlayer?.stop() }
        runCatching { activePlayer?.release() }
        activePlayer = null
        playingVoiceId = null
        voiceProgress = 0f
    }

    LaunchedEffect(playingVoiceId) {
        val currentId = playingVoiceId ?: return@LaunchedEffect
        val targetMsg = messages.find { it.id == currentId }
        val durationMs = ((targetMsg?.voiceDurationSec ?: 4).coerceAtLeast(1) * 1000L)
        val started = System.currentTimeMillis()
        while (playingVoiceId == currentId) {
            val mp = activePlayer
            val progress = if (mp != null && mp.isPlaying && mp.duration > 0) {
                (mp.currentPosition.toFloat() / mp.duration.toFloat()).coerceIn(0f, 1f)
            } else {
                ((System.currentTimeMillis() - started).toFloat() / durationMs).coerceIn(0f, 1f)
            }
            voiceProgress = progress
            if (progress >= 0.99f && mp == null) {
                stopVoicePlayback()
                break
            }
            delay(80L)
        }
    }

    BackHandler {
        when {
            previewImageUrl != null -> previewImageUrl = null
            showEmojiPicker -> showEmojiPicker = false
            showAttachmentTray -> showAttachmentTray = false
            else -> onBack()
        }
    }

    // Real voice recording state
    var isRecordingVoice by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var recorderInstance by remember { mutableStateOf<MediaRecorder?>(null) }
    var recordingFile by remember { mutableStateOf<File?>(null) }

    fun stopAndCleanupRecorder(deleteFile: Boolean) {
        runCatching { recorderInstance?.stop() }
        runCatching { recorderInstance?.release() }
        recorderInstance = null
        if (deleteFile) {
            runCatching { recordingFile?.delete() }
            recordingFile = null
        }
        isRecordingVoice = false
        recordingSeconds = 0
    }

    fun startRealVoiceRecording() {
        val dir = File(context.cacheDir, "voice_notes").apply { mkdirs() }
        val file = File(dir, "voice_${System.currentTimeMillis()}.m4a")
        runCatching {
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(64000)
                setAudioSamplingRate(22050)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recordingFile = file
            recorderInstance = recorder
            recordingSeconds = 0
            isRecordingVoice = true
        }.onFailure {
            runCatching { file.delete() }
            Toast.makeText(context, "Microphone unavailable on this device", Toast.LENGTH_SHORT).show()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            stopAndCleanupRecorder(deleteFile = true)
            stopVoicePlayback()
        }
    }

    LaunchedEffect(isRecordingVoice) {
        while (isRecordingVoice) {
            delay(1000L)
            recordingSeconds++
        }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startRealVoiceRecording()
        else Toast.makeText(context, "YUKI needs your microphone to record voice messages.", Toast.LENGTH_SHORT).show()
    }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onSendMessage("Photo", MessageType.IMAGE, uri.toString(), 0, replyTarget)
            replyTarget = null
            showAttachmentTray = false
        }
    }

    val cameraPreviewLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val fileUri = runCatching {
                val dir = File(context.cacheDir, "chat_photos").apply { mkdirs() }
                val out = File(dir, "photo_${System.currentTimeMillis()}.jpg")
                FileOutputStream(out).use { fos -> bitmap.compress(Bitmap.CompressFormat.JPEG, 85, fos) }
                Uri.fromFile(out).toString()
            }.getOrNull()
            if (fileUri != null) {
                onSendMessage("Photo", MessageType.IMAGE, fileUri, 0, replyTarget)
                replyTarget = null
                showAttachmentTray = false
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) cameraPreviewLauncher.launch(null)
        else Toast.makeText(context, "Camera permission is needed to take photos.", Toast.LENGTH_SHORT).show()
    }

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val canvasColor = when (chatBackground) {
        "cyan", "violet" -> SpecCyanSoft.copy(alpha = 0.35f)
        "charcoal" -> SpecRoomBg
        "deep_blue" -> SpecMysteryBg
        else -> SpecBg
    }

    Scaffold(
        topBar = {
            Surface(color = SpecBg) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .displayCutoutPadding()
                            .height(56.dp)
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("conversation_back_button")
                        ) {
                            AppIcon(
                                name = YukiIconName.BACK_CHEVRON,
                                contentDescription = "Back",
                                tint = SpecNavy,
                                size = 18.dp
                            )
                        }

                        YukiAvatar(
                            imageUrl = conversation.avatarUrl,
                            name = conversation.title,
                            size = 45.dp,
                            isOnline = conversation.isOnline,
                            modifier = Modifier.clickable { onOpenProfile() }
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onOpenProfile() }
                        ) {
                            Text(
                                text = conversation.title,
                                fontFamily = PoppinsFontFamily,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = SpecNavy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val sub = if (conversation.isOnline) "Online" else conversation.subtitle
                            if (sub.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    if (conversation.isOnline) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .background(SpecOnline, CircleShape)
                                        )
                                    }
                                    Text(
                                        text = sub,
                                        fontFamily = PoppinsFontFamily,
                                        fontSize = 11.sp,
                                        color = if (conversation.isOnline) SpecOnline else SpecSlate,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = onVoiceCall,
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("conversation_voice_call_button")
                        ) {
                            AppIcon(
                                name = YukiIconName.CHAT_PHONE_OUTLINE,
                                contentDescription = "Voice Call",
                                tint = SpecNavy,
                                size = 21.dp
                            )
                        }

                        IconButton(
                            onClick = onVideoCall,
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("conversation_video_call_button")
                        ) {
                            AppIcon(
                                name = YukiIconName.CHAT_VIDEO_OUTLINE,
                                contentDescription = "Video Call",
                                tint = SpecNavy,
                                size = 21.dp
                            )
                        }

                        Box {
                            IconButton(
                                onClick = { showMenu = true },
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("conversation_more_button")
                            ) {
                                AppIcon(
                                    name = YukiIconName.KEBAB_VERT,
                                    contentDescription = "Chat options",
                                    tint = SpecNavy,
                                    size = 20.dp
                                )
                            }

                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false },
                                containerColor = Color.White
                            ) {
                                DropdownMenuItem(
                                    text = { Text("View profile", style = typo.body14, color = SpecNavy) },
                                    leadingIcon = { AppIcon(YukiIconName.USER_OUTLINE, contentDescription = null, tint = SpecCyan, size = 18.dp) },
                                    onClick = { showMenu = false; onOpenProfile() }
                                )
                                DropdownMenuItem(
                                    text = { Text("Disappearing messages", style = typo.body14, color = SpecNavy) },
                                    leadingIcon = { AppIcon(YukiIconName.CLOCK_OUTLINE, contentDescription = null, tint = SpecCyan, size = 18.dp) },
                                    onClick = { showMenu = false; showDisappearingDialog = true }
                                )
                                DropdownMenuItem(
                                    text = { Text("Hide chat", style = typo.body14, color = SpecNavy) },
                                    leadingIcon = { AppIcon(YukiIconName.VISIBILITY_OFF, contentDescription = null, tint = SpecCyan, size = 18.dp) },
                                    onClick = { showMenu = false; showHideConfirm = true }
                                )
                                DropdownMenuItem(
                                    text = { Text("Clear chat", style = typo.body14, color = SpecNavy) },
                                    leadingIcon = { AppIcon(YukiIconName.CLEAR_X_CIRCLE, contentDescription = null, tint = SpecSlate, size = 18.dp) },
                                    onClick = { showMenu = false; showClearConfirm = true }
                                )
                                DropdownMenuItem(
                                    text = { Text("Delete conversation", style = typo.body14, color = SpecRed) },
                                    leadingIcon = { AppIcon(YukiIconName.DELETE_OUTLINE, contentDescription = null, tint = SpecRed, size = 18.dp) },
                                    onClick = { showMenu = false; onDeleteChat(); onBack() }
                                )
                            }
                        }
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = SpecCardBorder)
                }
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SpecBg)
                    .imePadding()
            ) {
                HorizontalDivider(thickness = 0.5.dp, color = SpecCardBorder)

                AnimatedVisibility(visible = replyTarget != null) {
                    replyTarget?.let { target ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SpecCyanSoft.copy(alpha = 0.45f))
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(26.dp)
                                    .background(SpecCyan, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Replying to ${target.senderName}", fontFamily = PoppinsFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SpecCyan)
                                Text(target.text, fontFamily = PoppinsFontFamily, fontSize = 12.sp, color = SpecSlate, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(onClick = { replyTarget = null }, modifier = Modifier.size(30.dp)) {
                                AppIcon(YukiIconName.CLOSE_X, contentDescription = "Cancel reply", tint = SpecSlate, size = 14.dp)
                            }
                        }
                    }
                }

                if (isRecordingVoice) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { stopAndCleanupRecorder(deleteFile = true) },
                            modifier = Modifier
                                .size(38.dp)
                                .background(Color(0xFFFFE5EB), CircleShape)
                        ) {
                            AppIcon(YukiIconName.DELETE_OUTLINE, contentDescription = "Cancel voice recording", tint = SpecRed, size = 18.dp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(CircleShape)
                                .background(SpecFieldFill)
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(9.dp).background(SpecRed, CircleShape))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Recording… %d:%02d".format(recordingSeconds / 60, recordingSeconds % 60),
                                fontFamily = PoppinsFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = SpecNavy
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        IconButton(
                            onClick = {
                                val file = recordingFile
                                val dur = recordingSeconds.coerceAtLeast(1)
                                stopAndCleanupRecorder(deleteFile = false)
                                if (file != null && file.exists()) {
                                    onSendMessage("Voice note", MessageType.VOICE, Uri.fromFile(file).toString(), dur, replyTarget)
                                    replyTarget = null
                                }
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .background(SpecCyan, CircleShape)
                        ) {
                            AppIcon(YukiIconName.FEED_SEND, contentDescription = "Send voice note", tint = Color.White, size = 18.dp)
                        }
                    }
                } else {
                    Composer(
                        text = inputText,
                        onTextChange = { inputText = it },
                        onSend = {
                            if (inputText.isNotBlank()) {
                                onSendMessage(inputText, MessageType.TEXT, null, 0, replyTarget)
                                inputText = ""
                                replyTarget = null
                                showEmojiPicker = false
                            }
                        },
                        onMicClick = {
                            showEmojiPicker = false
                            showAttachmentTray = false
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) startRealVoiceRecording()
                            else recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        },
                        onEmojiClick = {
                            showAttachmentTray = false
                            showEmojiPicker = !showEmojiPicker
                        },
                        onGiftClick = {
                            showEmojiPicker = false
                            showAttachmentTray = false
                            showGiftSheet = true
                        },
                        onToggleTray = {
                            showEmojiPicker = false
                            showAttachmentTray = !showAttachmentTray
                        },
                        trayOpen = showAttachmentTray,
                        isRecordingVoice = isRecordingVoice
                    )
                }

                AnimatedVisibility(visible = showEmojiPicker) {
                    YukiEmojiPickerPanel(
                        onEmojiSelected = { emoji -> inputText += emoji },
                        onBackspace = {
                            if (inputText.isNotEmpty()) {
                                val lastBreak = Character.offsetByCodePoints(inputText, inputText.length, -1)
                                inputText = inputText.substring(0, lastBreak)
                            }
                        }
                    )
                }

                // S5 4-column AttachmentTray (7 items: Album, Camera, Private Photos, Games / Red Packet, Contact Card, Voice Chat)
                AnimatedVisibility(visible = showAttachmentTray) {
                    AttachmentTray(
                        onAlbum = {
                            galleryPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onCamera = {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) cameraPreviewLauncher.launch(null)
                            else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        },
                        onPrivatePhotos = {
                            showAttachmentTray = false
                            showPrivatePhotosSheet = true
                        },
                        onGames = {
                            showAttachmentTray = false
                            showGamesSheet = true
                        },
                        onRedPacket = {
                            showAttachmentTray = false
                            showRedPacketSheet = true
                        },
                        onContactCard = {
                            if (contacts.isEmpty()) {
                                Toast.makeText(context, "Add contacts first to share a card", Toast.LENGTH_SHORT).show()
                            } else {
                                showContactCardDialog = true
                            }
                        },
                        onVoiceChat = {
                            showAttachmentTray = false
                            onVoiceCall()
                        },
                        modifier = Modifier.navigationBarsPadding()
                    )
                }

                if (!showAttachmentTray && !showEmojiPicker) {
                    Spacer(modifier = Modifier.navigationBarsPadding())
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(canvasColor)
        ) {
            if (chatBackground.startsWith("content://") || chatBackground.startsWith("file://")) {
                AsyncImage(
                    model = chatBackground,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.28f)
                )
            }

            Column(modifier = Modifier.fillMaxSize()) {
                if (conversation.disappearingTtlSeconds > 0) {
                    val ttlText = when (conversation.disappearingTtlSeconds) {
                        86400L -> "24 hours"
                        604800L -> "7 days"
                        2592000L -> "30 days"
                        else -> "active"
                    }
                    Surface(color = SpecCyanSoft, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            AppIcon(YukiIconName.CLOCK_OUTLINE, contentDescription = null, tint = SpecCyan, size = 15.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Disappearing messages: $ttlText",
                                fontFamily = PoppinsFontFamily,
                                fontSize = 12.sp,
                                color = SpecNavy
                            )
                        }
                    }
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("conversation_message_list"),
                    contentPadding = PaddingValues(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (messages.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                SystemChip(
                                    text = "Say hello to ${conversation.title}!",
                                    showFriendsAddIcon = true
                                )
                            }
                        }
                    }

                    messages.forEachIndexed { index, msg ->
                        val prevDayKey = if (index > 0) chatCalendarDayKey(messages[index - 1].timestamp) else null
                        val currentDayKey = chatCalendarDayKey(msg.timestamp)
                        if (index == 0 || prevDayKey != currentDayKey) {
                            item(key = "date_sep_${currentDayKey}_$index") {
                                DateChip(
                                    text = formatChatDateHeader(msg.timestamp),
                                    modifier = Modifier
                                        .padding(vertical = 8.dp)
                                        .testTag("chat_date_separator_$index")
                                )
                            }
                        }

                        item(key = msg.id) {
                            if (msg.type == MessageType.SYSTEM) {
                                SystemChip(
                                    text = msg.text,
                                    showFriendsAddIcon = true,
                                    modifier = Modifier.padding(vertical = 6.dp)
                                )
                            } else {
                                val kind = when (msg.type) {
                                    MessageType.VOICE -> ChatBubbleKind.VOICE
                                    MessageType.IMAGE -> ChatBubbleKind.IMAGE
                                    else -> if (msg.isSelf) ChatBubbleKind.SENT else ChatBubbleKind.RECEIVED
                                }
                                val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(msg.timestamp))
                                ChatBubble(
                                    message = msg,
                                    kind = kind,
                                    peerAvatarUrl = conversation.avatarUrl,
                                    peerName = conversation.title,
                                    selfAvatarUrl = selfAvatarUrl,
                                    selfName = selfName,
                                    timeLabel = timeStr,
                                    isVoicePlaying = playingVoiceId == msg.id,
                                    voiceProgress = if (playingVoiceId == msg.id) voiceProgress else 0f,
                                    onVoicePlayToggle = {
                                        if (playingVoiceId == msg.id) {
                                            stopVoicePlayback()
                                        } else {
                                            stopVoicePlayback()
                                            val url = msg.mediaUrl
                                            if (!url.isNullOrBlank()) {
                                                runCatching {
                                                    val mp = MediaPlayer()
                                                    mp.setDataSource(context, Uri.parse(url))
                                                    mp.setOnCompletionListener { stopVoicePlayback() }
                                                    mp.prepare()
                                                    mp.start()
                                                    activePlayer = mp
                                                    playingVoiceId = msg.id
                                                }.onFailure {
                                                    playingVoiceId = msg.id
                                                }
                                            } else {
                                                playingVoiceId = msg.id
                                            }
                                        }
                                    },
                                    onImageDownloadClick = {
                                        val url = msg.mediaUrl
                                        if (!url.isNullOrBlank()) {
                                            scope.launch { saveChatImageToDisk(context, url) }
                                        }
                                    },
                                    onImageOpenClick = {
                                        previewImageUrl = msg.mediaUrl
                                    },
                                    modifier = Modifier.widthIn(max = 720.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (previewImageUrl != null) {
        val targetUrl = previewImageUrl.orEmpty()
        val resId = parseBundledDrawableRes(targetUrl)
        Dialog(
            onDismissRequest = { previewImageUrl = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SpecRoomBg)
            ) {
                if (resId != null) {
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = "Full image preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable { previewImageUrl = null }
                    )
                } else {
                    AsyncImage(
                        model = targetUrl,
                        contentDescription = "Full image preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable { previewImageUrl = null }
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { previewImageUrl = null },
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        AppIcon(YukiIconName.CLOSE_X, contentDescription = "Close preview", tint = Color.White, size = 20.dp)
                    }
                    IconButton(
                        onClick = {
                            if (targetUrl.isNotBlank()) {
                                scope.launch { saveChatImageToDisk(context, targetUrl) }
                            }
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        AppIcon(YukiIconName.CHAT_DOWNLOAD_CIRCLE, contentDescription = "Download image", size = 22.dp)
                    }
                }
            }
        }
    }

    if (showGiftSheet) {
        val gifts = remember { listOf("Rose Bouquet" to 10, "Crystal Heart" to 25, "Lavender Crown" to 50) }
        SpecBottomSheet(onDismiss = { showGiftSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Send Gift", fontFamily = NunitoFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SpecNavy)
                    CoinPill(balance = coinBalance.toString(), onClick = {})
                }
                gifts.forEach { (giftName, cost) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SpecFieldFill,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (onSpendCoins(cost, "Gift: $giftName")) {
                                    onSendMessage("🎁 Sent $giftName ($cost Coins)", MessageType.TEXT, null, 0, replyTarget)
                                    replyTarget = null
                                    showGiftSheet = false
                                } else {
                                    Toast.makeText(context, "Not enough coins", Toast.LENGTH_SHORT).show()
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AppIcon(YukiIconName.CHAT_GIFT, contentDescription = null, size = 24.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(giftName, fontFamily = PoppinsFontFamily, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = SpecNavy)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AppIcon(YukiIconName.FEED_COIN, contentDescription = null, size = 16.dp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("$cost", fontFamily = PoppinsFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SpecNavy)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    if (showPrivatePhotosSheet) {
        PrivatePhotosSheet(
            onSendPrivatePhoto = { uri ->
                onSendMessage("Private Photo (Disappearing)", MessageType.IMAGE, uri, 0, replyTarget)
                replyTarget = null
            },
            onDismiss = { showPrivatePhotosSheet = false }
        )
    }

    if (showGamesSheet) {
        GamesSheet(
            onSelectGame = { game ->
                onSendMessage("[Games] Let's play $game together!", MessageType.TEXT, null, 0, replyTarget)
                replyTarget = null
            },
            onDismiss = { showGamesSheet = false }
        )
    }

    if (showRedPacketSheet) {
        RedPacketSheet(
            coinBalance = coinBalance,
            onSendPacket = { amount, note ->
                if (onSpendCoins(amount, "Red Packet")) {
                    onSendMessage("🧧 Red Packet ($amount Coins): $note", MessageType.TEXT, null, 0, replyTarget)
                    replyTarget = null
                } else {
                    Toast.makeText(context, "Insufficient coin balance", Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { showRedPacketSheet = false }
        )
    }

    if (showContactCardDialog) {
        YukiDialog(
            onDismissRequest = { showContactCardDialog = false },
            title = "Share Contact Card",
            confirmText = "Close",
            cancelText = null,
            onConfirm = { showContactCardDialog = false }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                contacts.take(6).forEach { contact ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                showContactCardDialog = false
                                showAttachmentTray = false
                                onSendMessage(
                                    "👤 Contact Card: ${contact.name} (${contact.maskedYukiId})",
                                    MessageType.TEXT,
                                    null,
                                    0,
                                    replyTarget
                                )
                                replyTarget = null
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        YukiAvatar(imageUrl = contact.avatarUrl, name = contact.name, size = 36.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(contact.name, style = typo.body14.copy(fontWeight = FontWeight.SemiBold), color = SpecNavy)
                            Text(contact.maskedYukiId, style = typo.meta11, color = SpecSlate)
                        }
                    }
                }
            }
        }
    }

    if (showDisappearingDialog) {
        var selectedTtl by remember(conversation.disappearingTtlSeconds) {
            mutableLongStateOf(conversation.disappearingTtlSeconds)
        }
        YukiDialog(
            onDismissRequest = { showDisappearingDialog = false },
            title = "Disappearing Messages",
            message = "New messages in this chat will disappear after the selected duration.",
            confirmText = "Save",
            cancelText = "Cancel",
            onConfirm = {
                onSetDisappearingTtl(selectedTtl)
                showDisappearingDialog = false
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(
                    0L to "Off",
                    86400L to "24 Hours",
                    604800L to "7 Days",
                    2592000L to "30 Days"
                ).forEach { (ttl, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedTtl = ttl }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedTtl == ttl,
                            onClick = { selectedTtl = ttl },
                            colors = RadioButtonDefaults.colors(selectedColor = colors.primary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(label, style = typo.body16, color = SpecNavy)
                    }
                }
            }
        }
    }

    if (showClearConfirm) {
        YukiDialog(
            onDismissRequest = { showClearConfirm = false },
            title = "Clear Chat History?",
            message = "This removes all messages from your view in this conversation.",
            confirmText = "Clear",
            cancelText = "Cancel",
            isDestructive = true,
            onConfirm = {
                onClearChat()
                showClearConfirm = false
            }
        )
    }

    if (showHideConfirm) {
        YukiDialog(
            onDismissRequest = { showHideConfirm = false },
            title = "Hide this chat?",
            message = "It will disappear from your chat list, contacts, and search. Open it from Hidden Chats with your lock icon.",
            confirmText = "Hide Chat",
            cancelText = "Cancel",
            onConfirm = {
                showHideConfirm = false
                onHideChat()
                onBack()
            }
        )
    }
}

private suspend fun saveChatImageToDisk(context: Context, mediaUrl: String) {
    val result = withContext(Dispatchers.IO) {
        runCatching {
            val resId = parseBundledDrawableRes(mediaUrl)
            val bytes = if (resId != null) {
                context.resources.openRawResource(resId).use { it.readBytes() }
            } else {
                val parsed = Uri.parse(mediaUrl)
                when (parsed.scheme?.lowercase()) {
                    "http", "https" -> URL(mediaUrl).openStream().use { it.readBytes() }
                    "file" -> parsed.path?.let { File(it).takeIf(File::exists)?.readBytes() }
                    else -> context.contentResolver.openInputStream(parsed)?.use { it.readBytes() }
                }
            } ?: error("Unable to read image source")

            val filename = "YUKI_${System.currentTimeMillis()}.jpg"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/YUKI")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val destUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("MediaStore unavailable")
                resolver.openOutputStream(destUri)?.use { out -> out.write(bytes) }
                    ?: error("Failed to write image")
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(destUri, values, null, null)
                "Saved to Pictures/YUKI"
            } else {
                val dir = File(context.cacheDir, "saved_images").apply { mkdirs() }
                File(dir, filename).writeBytes(bytes)
                "Saved image copy"
            }
        }
    }
    Toast.makeText(
        context,
        result.getOrElse { it.message ?: "Unable to save image" },
        Toast.LENGTH_SHORT
    ).show()
}

private fun chatCalendarDayKey(timestamp: Long): Int {
    val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
    return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
}

private fun formatChatDateHeader(timestamp: Long): String {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply { timeInMillis = timestamp }
    val sameYear = now.get(Calendar.YEAR) == target.get(Calendar.YEAR)
    val dayDiff = now.get(Calendar.DAY_OF_YEAR) - target.get(Calendar.DAY_OF_YEAR)
    return when {
        sameYear && dayDiff == 0 -> {
            val timeStr = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestamp))
            "Today, $timeStr"
        }
        sameYear && dayDiff == 1 -> "Yesterday"
        sameYear -> SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(timestamp))
        else -> SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(timestamp))
    }
}

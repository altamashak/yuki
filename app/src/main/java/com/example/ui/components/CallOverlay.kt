package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.CallType
import com.example.model.Contact
import com.example.ui.theme.*
import kotlinx.coroutines.delay

/**
 * S3 — Full-Screen 1-to-1 Video Call + Light Audio Call Overlay (§5.3).
 * Uses exclusively `AppIcon` (`FULLSCREEN_COLLAPSE`, `VIDEO_FILLED`, `MIC_FILLED`/`MIC_OFF`,
 * `CAMERA_FLIP`, `HANDSET_DOWN`, `SPEAKER_WAVES`/`SPEAKER_OFF`, `CHAT_PHONE_OUTLINE`).
 */
@Composable
fun CallOverlay(
    contact: Contact,
    callType: CallType,
    onEndCall: (durationText: String) -> Unit,
    selfAvatarUrl: String = "",
    selfName: String = "You",
    modifier: Modifier = Modifier
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography

    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var isMuted by remember { mutableStateOf(false) }
    var isSpeakerOn by remember { mutableStateOf(callType == CallType.VIDEO) }
    var isVideoEnabled by remember { mutableStateOf(callType == CallType.VIDEO) }
    var isFrontCamera by remember { mutableStateOf(true) }

    SystemBarsEffect(darkIcons = !isVideoEnabled)

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            elapsedSeconds++
        }
    }

    val timerLabel = "%02d:%02d".format(elapsedSeconds / 60, elapsedSeconds % 60)

    val infiniteTransition = rememberInfiniteTransition(label = "call_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1050, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "call_pulse_scale"
    )
    val eqPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "call_eq_phase"
    )

    if (!isVideoEnabled) {
        // Light Audio Call Layout
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFFFAFAFF))
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val waveColor = colors.callGlowBlue.copy(alpha = 0.07f)
                val path1 = Path().apply {
                    moveTo(0f, size.height * 0.72f)
                    cubicTo(
                        size.width * 0.35f, size.height * 0.62f,
                        size.width * 0.65f, size.height * 0.84f,
                        size.width, size.height * 0.70f
                    )
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                val path2 = Path().apply {
                    moveTo(0f, size.height * 0.80f)
                    cubicTo(
                        size.width * 0.30f, size.height * 0.90f,
                        size.width * 0.70f, size.height * 0.68f,
                        size.width, size.height * 0.78f
                    )
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(path1, waveColor)
                drawPath(path2, waveColor)
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onEndCall(timerLabel) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("call_minimize_button")
                    ) {
                        AppIcon(
                            name = YukiIconName.BACK_CHEVRON,
                            contentDescription = "Minimize or end call",
                            tint = SpecNavy,
                            size = 20.dp
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Surface(
                        shape = CircleShape,
                        color = SpecCyanSoft
                    ) {
                        Text(
                            text = "Voice Call",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SpecCyan,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = contact.name,
                        fontFamily = NunitoFontFamily,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = SpecNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(SpecOnline)
                        )
                        Text(
                            text = if (contact.isOnline) "Online" else "Connecting",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 13.sp,
                            color = SpecSlate
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        AudioEqualizerBars(
                            active = !isMuted,
                            phase = eqPhase,
                            color = colors.callGlowBlue
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(204.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(200.dp)
                                    .scale(pulseScale)
                                    .background(colors.callGlowBlue.copy(alpha = 0.08f), CircleShape)
                            )
                            Box(
                                modifier = Modifier
                                    .size(184.dp)
                                    .border(2.dp, colors.callGlowBlue.copy(alpha = 0.28f), CircleShape)
                            )
                            YukiAvatar(
                                imageUrl = contact.avatarUrl,
                                name = contact.name,
                                size = 172.dp,
                                ringColor = colors.callGlowBlue,
                                ringWidth = 3.dp
                            )
                        }
                        AudioEqualizerBars(
                            active = !isMuted,
                            phase = 1f - eqPhase,
                            color = colors.callGlowBlue
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = timerLabel,
                        fontFamily = PoppinsFontFamily,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                        color = SpecNavy
                    )
                }

                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = SpecCyanSoft,
                    border = BorderStroke(1.dp, SpecCardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 18.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AudioCallCircleButton(
                            iconName = if (isSpeakerOn) YukiIconName.SPEAKER_WAVES else YukiIconName.SPEAKER_OFF,
                            label = "Speaker",
                            active = isSpeakerOn,
                            onClick = { isSpeakerOn = !isSpeakerOn }
                        )
                        AudioCallCircleButton(
                            iconName = YukiIconName.VIDEO_FILLED,
                            label = "Video",
                            active = false,
                            onClick = { isVideoEnabled = true }
                        )
                        AudioCallCircleButton(
                            iconName = if (isMuted) YukiIconName.MIC_OFF else YukiIconName.MIC_FILLED,
                            label = if (isMuted) "Unmute" else "Mute",
                            active = isMuted,
                            onClick = { isMuted = !isMuted }
                        )
                        AudioCallCircleButton(
                            iconName = YukiIconName.HANDSET_DOWN,
                            label = "End",
                            active = true,
                            isEndButton = true,
                            onClick = { onEndCall(timerLabel) }
                        )
                    }
                }
            }
        }
    } else {
        // S3 — Full-Bleed Dark Video Call Layout
        val remoteBundled = parseBundledDrawableRes(contact.avatarUrl)
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(SpecRoomBg)
                .testTag("video_call_overlay")
        ) {
            // Full-bleed remote camera feed (uses contact avatar or bundled neon call asset)
            when {
                remoteBundled != null -> {
                    Image(
                        painter = painterResource(id = remoteBundled),
                        contentDescription = "${contact.name} video feed",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                contact.avatarUrl.isNotBlank() -> {
                    AsyncImage(
                        model = contact.avatarUrl,
                        contentDescription = "${contact.name} video feed",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                else -> {
                    Image(
                        painter = painterResource(id = R.drawable.img_call_neon_girl),
                        contentDescription = "${contact.name} video feed",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Top dark gradient scrim for status / header legibility
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xBB0A0A14), Color.Transparent)
                        )
                    )
            )

            // Bottom dark gradient scrim for controls
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xCC0A0A14))
                        )
                    )
            )

            // Top-left collapse button + center video timer + remote user badge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .align(Alignment.TopCenter)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0x55141428))
                        .clickable { isVideoEnabled = false }
                        .testTag("call_collapse_button"),
                    contentAlignment = Alignment.Center
                ) {
                    AppIcon(
                        name = YukiIconName.FULLSCREEN_COLLAPSE,
                        contentDescription = "Minimize video call",
                        tint = Color.White,
                        size = 20.dp
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.align(Alignment.TopCenter)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AppIcon(
                            name = YukiIconName.VIDEO_FILLED,
                            contentDescription = null,
                            tint = Color.White,
                            size = 16.dp
                        )
                        Text(
                            text = timerLabel,
                            fontFamily = PoppinsFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            modifier = Modifier.testTag("call_timer_label")
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    YukiAvatar(
                        imageUrl = contact.avatarUrl,
                        name = contact.name,
                        size = 48.dp,
                        ringColor = Color.White.copy(alpha = 0.7f),
                        ringWidth = 1.5.dp
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = contact.name.ifBlank { "⚜ DANGER ⚜" },
                        fontFamily = PoppinsFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(SpecOnline)
                        )
                        Text(
                            text = "Online",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 12.sp,
                            color = Color(0xFFD9DCE8)
                        )
                    }
                }
            }

            // Draggable PiP self-camera view (top-right under status bar)
            val pipUrl = selfAvatarUrl.ifBlank { "res://drawable/${R.drawable.img_avatar_masked_boy}" }
            PipVideo(
                imageUrl = pipUrl,
                name = selfName,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 64.dp, end = 14.dp)
                    .testTag("call_pip_preview")
            )

            // Bottom 4 CallControlButtons (Mute, Flip Camera, End Call, Speaker)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 26.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CallControlButton(
                    iconName = if (isMuted) YukiIconName.MIC_OFF else YukiIconName.MIC_FILLED,
                    label = if (isMuted) "Unmute" else "Mute",
                    isActiveHighlight = isMuted,
                    onClick = { isMuted = !isMuted }
                )
                CallControlButton(
                    iconName = YukiIconName.CAMERA_FLIP,
                    label = "Flip Camera",
                    isActiveHighlight = !isFrontCamera,
                    onClick = { isFrontCamera = !isFrontCamera }
                )
                CallControlButton(
                    iconName = YukiIconName.HANDSET_DOWN,
                    label = "End Call",
                    isDestructive = true,
                    onClick = { onEndCall(timerLabel) }
                )
                CallControlButton(
                    iconName = if (isSpeakerOn) YukiIconName.SPEAKER_WAVES else YukiIconName.SPEAKER_OFF,
                    label = "Speaker",
                    isActiveHighlight = isSpeakerOn,
                    onClick = { isSpeakerOn = !isSpeakerOn }
                )
            }
        }
    }
}

@Composable
private fun AudioEqualizerBars(
    active: Boolean,
    phase: Float,
    color: Color
) {
    val heights = if (!active) {
        listOf(10.dp, 14.dp, 10.dp)
    } else {
        listOf(
            (12 + 16 * phase).dp,
            (28 - 14 * phase).dp,
            (14 + 18 * (1f - phase)).dp
        )
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        heights.forEach { h ->
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(h)
                    .clip(CircleShape)
                    .background(color.copy(alpha = if (active) 0.85f else 0.35f))
            )
        }
    }
}

@Composable
private fun AudioCallCircleButton(
    iconName: YukiIconName,
    label: String,
    active: Boolean,
    isEndButton: Boolean = false,
    onClick: () -> Unit
) {
    val bg = when {
        isEndButton -> SpecEndCall
        active -> SpecCyan
        else -> Color.White
    }
    val tint = if (isEndButton || active) Color.White else SpecNavy

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(bg),
            contentAlignment = Alignment.Center
        ) {
            AppIcon(
                name = iconName,
                contentDescription = label,
                tint = tint,
                size = 24.dp
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontFamily = PoppinsFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = SpecNavy
        )
    }
}

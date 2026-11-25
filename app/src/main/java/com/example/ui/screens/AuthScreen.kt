package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.GoogleSignInHelper
import com.example.data.LegalRepository
import com.example.ui.components.YukiDialog
import com.example.ui.theme.*

/**
 * A1 — Sign In / Entrance Screen
 * Replicates reference A1 (image_4327f9b8.png):
 * Cool off-white canvas, top-right "Help", centered yuki_cat_logo tile + "Yuki" + "Connect • Chat • Have Fun",
 * white outlined Google pill button with 4-color Google G mark + divider + "Sign in with Google",
 * and bottom Terms of Service / Privacy Policy underlined links.
 */
@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    skipSessionCheckForPreview: Boolean = false
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography

    var isCheckingSession by remember { mutableStateOf(!skipSessionCheckForPreview) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var legalDialogType by remember { mutableStateOf<String?>(null) }
    var showHelpDialog by remember { mutableStateOf(false) }

    val logoScale = remember { Animatable(0.92f) }
    LaunchedEffect(Unit) {
        logoScale.animateTo(1f, animationSpec = tween(durationMillis = 360))
    }

    LaunchedEffect(skipSessionCheckForPreview) {
        if (skipSessionCheckForPreview) {
            isCheckingSession = false
            return@LaunchedEffect
        }
        GoogleSignInHelper.attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isCheckingSession = false
                onAuthSuccess()
            },
            onUnauthenticated = {
                isCheckingSession = false
            },
            scope = scope
        )
    }

    val canvasBrush = if (colors.isDark) {
        Brush.verticalGradient(listOf(colors.canvas, colors.surface))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFFDFCFF), Color(0xFFF9F7FF), Color(0xFFFFFFFF)))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(canvasBrush)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Session restore indicator (only while CredentialManager checks an existing session)
        AnimatedVisibility(
            visible = isCheckingSession,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(200)),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                YukiLogoTile(
                    modifier = Modifier.scale(logoScale.value)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Yuki",
                    style = typo.display28.copy(fontSize = 30.sp, fontWeight = FontWeight.Bold),
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(18.dp))
                CircularProgressIndicator(
                    color = colors.primary,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Main A1 Sign-In layout
        AnimatedVisibility(
            visible = !isCheckingSession,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(150)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                // Top-right "Help" text action
                TextButton(
                    onClick = { showHelpDialog = true },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .heightIn(min = 48.dp)
                        .testTag("auth_help_button")
                ) {
                    Text(
                        text = "Help",
                        style = typo.body16.copy(fontWeight = FontWeight.Medium),
                        color = colors.textPrimary
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 420.dp)
                        .align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.weight(1.1f))

                    // Brand cluster (A1 center)
                    YukiLogoTile(
                        modifier = Modifier.scale(logoScale.value)
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = "Yuki",
                        style = typo.display28.copy(fontSize = 30.sp, fontWeight = FontWeight.Bold),
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Connect • Chat • Have Fun",
                        style = typo.body16,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.weight(0.95f))

                    // Error banner if sign-in fails
                    if (!errorMessage.isNullOrBlank()) {
                        Surface(
                            color = colors.pinkTint12,
                            shape = YukiThemeTokens.shapes.inputField,
                            border = BorderStroke(1.dp, colors.pink.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp)
                        ) {
                            Text(
                                text = errorMessage ?: "",
                                style = typo.support12,
                                color = colors.pink,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }

                    // Google Sign-In pill button matching reference A1
                    Surface(
                        onClick = {
                            if (!isLoading) {
                                errorMessage = null
                                isLoading = true
                                GoogleSignInHelper.onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isLoading = false
                                        onAuthSuccess()
                                    },
                                    onAuthError = { msg ->
                                        isLoading = false
                                        errorMessage = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = {
                                        isLoading = false
                                    }
                                )
                            }
                        },
                        enabled = !isLoading,
                        shape = CircleShape,
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.outline),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    color = colors.primary,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Signing in…",
                                    style = typo.button17,
                                    color = colors.textPrimary
                                )
                            } else {
                                GoogleGMark(modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(16.dp))
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(22.dp)
                                        .background(colors.outline)
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(
                                    text = "Sign in with Google",
                                    style = typo.button17,
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(0.65f))

                    // Legal footer with underlined violet links
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        val termsLabel = buildAnnotatedString {
                            append("By continuing, you agree to the ")
                        }
                        Text(
                            text = termsLabel,
                            style = typo.support12,
                            color = colors.textSecondary
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    ) {
                        Text(
                            text = "Terms of Service",
                            style = typo.support12.copy(
                                fontWeight = FontWeight.Medium,
                                textDecoration = TextDecoration.Underline
                            ),
                            color = colors.link,
                            modifier = Modifier
                                .clickable { legalDialogType = "terms" }
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                        )
                        Text(
                            text = " and ",
                            style = typo.support12,
                            color = colors.textSecondary
                        )
                        Text(
                            text = "Privacy Policy",
                            style = typo.support12.copy(
                                fontWeight = FontWeight.Medium,
                                textDecoration = TextDecoration.Underline
                            ),
                            color = colors.link,
                            modifier = Modifier
                                .clickable { legalDialogType = "privacy" }
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }

    if (showHelpDialog) {
        YukiDialog(
            onDismissRequest = { showHelpDialog = false },
            title = "Sign In Help",
            message = "Sign in using your Google account on this device. New accounts complete a quick profile setup before joining chats and voice rooms.",
            confirmText = "Got it",
            cancelText = null,
            onConfirm = { showHelpDialog = false }
        )
    }

    legalDialogType?.let { type ->
        val doc = if (type == "terms") LegalRepository.termsAndConditions else LegalRepository.privacyPolicy
        YukiDialog(
            onDismissRequest = { legalDialogType = null },
            title = doc.title,
            message = doc.sections.take(3).joinToString("\n\n") { "${it.title}\n${it.content}" },
            confirmText = "Close",
            cancelText = null,
            onConfirm = { legalDialogType = null }
        )
    }
}

@Composable
fun YukiLogoTile(
    size: androidx.compose.ui.unit.Dp = 88.dp,
    cornerRadius: androidx.compose.ui.unit.Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = R.drawable.yuki_cat_logo),
        contentDescription = "Yuki mascot logo",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(cornerRadius),
                ambientColor = YukiAccentYellow.copy(alpha = 0.25f),
                spotColor = YukiViolet.copy(alpha = 0.22f)
            )
            .clip(RoundedCornerShape(cornerRadius))
    )
}

@Composable
private fun GoogleGMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.21f
        val inset = strokeWidth / 2f
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        val topLeft = Offset(inset, inset)

        // Red top arc
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = -145f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Yellow left arc
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 145f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Green bottom arc
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 45f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Blue right arc + crossbar
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -8f,
            sweepAngle = 56f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.52f, size.height * 0.5f),
            end = Offset(size.width - inset, size.height * 0.5f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Butt
        )
    }
}

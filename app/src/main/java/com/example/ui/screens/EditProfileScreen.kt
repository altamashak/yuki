package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.User
import com.example.ui.components.*
import com.example.ui.theme.*

/**
 * S-PR3 — Edit Profile (Light/Dark via YukiThemeTokens)
 */
@Composable
fun EditProfileScreen(
    user: User?,
    onSaveProfile: (name: String, username: String, bio: String, avatarUrl: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    var draftName by remember { mutableStateOf(user?.name ?: "") }
    var draftUsername by remember { mutableStateOf(user?.username ?: "") }
    var draftBio by remember { mutableStateOf(user?.bio ?: "") }
    var draftAvatarUrl by remember { mutableStateOf(user?.avatarUrl ?: "") }
    var showDiscardDialog by remember { mutableStateOf(false) }

    val isDirty = remember(draftName, draftUsername, draftBio, draftAvatarUrl, user) {
        draftName != (user?.name ?: "") ||
            draftUsername != (user?.username ?: "") ||
            draftBio != (user?.bio ?: "") ||
            draftAvatarUrl != (user?.avatarUrl ?: "")
    }

    val isValid = remember(draftName, draftUsername, draftBio) {
        draftName.trim().length in 1..50 &&
            draftUsername.trim().length in 3..24 &&
            draftBio.length <= 140
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            draftAvatarUrl = uri.toString()
        }
    }

    BackHandler {
        if (isDirty) showDiscardDialog = true else onBack()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.groupedBackground)
            .navigationBarsPadding()
            .imePadding()
    ) {
        YukiPushedTopBar(
            title = "Edit Profile",
            onBack = { if (isDirty) showDiscardDialog = true else onBack() },
            trailingAction = {
                YukiTextAction(
                    text = "Save",
                    enabled = isDirty && isValid,
                    color = colors.primary,
                    onClick = {
                        if (isValid && isDirty) {
                            onSaveProfile(
                                draftName.trim(),
                                draftUsername.trim(),
                                draftBio.trim(),
                                draftAvatarUrl
                            )
                            Toast.makeText(context, "Profile updated", Toast.LENGTH_SHORT).show()
                            onBack()
                        }
                    },
                    modifier = Modifier.testTag("edit_profile_save")
                )
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimens.screenMargin, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 88dp rounded-square avatar + picker
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clickable {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                YukiAvatar(
                    imageUrl = draftAvatarUrl,
                    name = draftName,
                    size = 88.dp,
                    shape = RoundedCornerShape(20.dp)
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = 4.dp, y = 4.dp)
                        .clip(CircleShape)
                        .background(colors.primary)
                        .border(1.5.dp, colors.surface, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    AppIcon(
                        name = YukiIconName.CAMERA_OUTLINE,
                        contentDescription = "Change photo",
                        tint = YukiWhite,
                        size = 14.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Change Profile Photo",
                style = typo.support12.copy(fontWeight = FontWeight.SemiBold),
                color = colors.primary,
                modifier = Modifier.clickable {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Form Card
            YukiSettingsGroup {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column {
                        Text(
                            text = "Display Name",
                            style = typo.support12.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        YukiTextField(
                            value = draftName,
                            onValueChange = { if (it.length <= 50) draftName = it },
                            placeholder = "Enter display name",
                            modifier = Modifier.testTag("edit_profile_name_input")
                        )
                    }

                    Column {
                        Text(
                            text = "Username",
                            style = typo.support12.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        YukiTextField(
                            value = draftUsername,
                            onValueChange = { raw ->
                                val clean = raw.lowercase().filter { it.isLetterOrDigit() || it == '_' || it == '@' }
                                if (clean.length <= 24) draftUsername = clean
                            },
                            placeholder = "@username",
                            modifier = Modifier.testTag("edit_profile_username_input")
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (draftUsername.length >= 3) "Valid username format" else "Minimum 3 characters (a-z, 0-9, _)",
                            style = typo.meta11,
                            color = if (draftUsername.length >= 3) colors.primary else colors.pink
                        )
                    }

                    Column {
                        Text(
                            text = "Bio",
                            style = typo.support12.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        YukiTextField(
                            value = draftBio,
                            onValueChange = { if (it.length <= 140) draftBio = it },
                            placeholder = "Tell people a little about yourself",
                            singleLine = false,
                            maxLines = 3,
                            minHeight = 84.dp,
                            showClearButton = false
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${draftBio.length}/140",
                            style = typo.meta11,
                            color = colors.textSecondary,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Read-only YUKI ID Card
            YukiSettingsGroup {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "YUKI ID",
                            style = typo.support12,
                            color = colors.textSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = user?.maskedYukiId ?: "YK-••••",
                            style = typo.body16.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textPrimary
                        )
                    }
                    AppIcon(
                        name = YukiIconName.LOCK_OUTLINE,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        size = 18.dp
                    )
                }
            }
        }
    }

    if (showDiscardDialog) {
        YukiDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = "Discard Changes?",
            message = "You have unsaved edits in your profile. Discard them and go back?",
            confirmText = "Discard",
            cancelText = "Keep Editing",
            isDestructive = true,
            onConfirm = {
                showDiscardDialog = false
                onBack()
            }
        )
    }
}

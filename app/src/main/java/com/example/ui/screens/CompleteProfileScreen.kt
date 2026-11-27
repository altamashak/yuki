package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.model.User
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

/**
 * S2 — Complete Your Profile (Onboarding, §5.2).
 * Exact visual match:
 * - DecorativeLavenderPaws ambient background
 * - Top-left back chevron + centered YukiMascotTileIllustration(70dp) + "Yuki"
 * - "Complete Your Profile" (25sp/800 Nunito) + "Just a few details to get started!"
 * - 132dp avatar with 2dp #8A2BE2 ring, soft radial glow, 37dp camera badge + "Change Photo" pill
 * - FloatingLabelField ("Your Name" inside top border)
 * - 3 GenderCards (Male / Female / Other) with chibi GenderAvatarIllustration
 * - SelectField Age dropdown including "18+", "18–24", "25–34", "35–44", "45+", "Under 18" (disables Continue w/ error)
 * - PrimaryButtonVariant.PURPLE Continue CTA
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompleteProfileScreen(
    user: User?,
    onCompleteProfile: suspend (name: String, gender: String, ageRange: String, avatarUrl: String) -> Result<Unit>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    BackHandler(onBack = onBack)

    var name by remember(user?.id) { mutableStateOf(user?.name ?: "") }
    var avatarUrl by remember(user?.id) { mutableStateOf(user?.avatarUrl ?: "") }
    var selectedGender by remember(user?.id) { mutableStateOf(user?.gender ?: "") }
    val ageOptions = listOf("18+", "18–24", "25–34", "35–44", "45+", "Under 18")
    var selectedAge by remember(user?.id) { mutableStateOf(user?.ageRange?.ifBlank { "18+" } ?: "18+") }
    var ageMenuExpanded by remember { mutableStateOf(false) }
    var showPhotoSourceSheet by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            avatarUrl = uri.toString()
        }
    }

    val cameraPreviewLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            saveAvatarBitmapToCache(context, bitmap)?.let { fileUri ->
                avatarUrl = fileUri.toString()
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraPreviewLauncher.launch(null)
        } else {
            Toast.makeText(
                context,
                "Camera permission denied — choose a photo from gallery instead.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val isUnder18 = selectedAge == "Under 18"
    val canContinue = name.trim().isNotBlank() && selectedGender.isNotBlank() && !isUnder18 && !isSaving

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SpecBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        DecorativeLavenderPaws(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 24.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("complete_profile_back")
                ) {
                    AppIcon(
                        name = YukiIconName.BACK_CHEVRON,
                        contentDescription = "Back to Sign In",
                        tint = SpecNavy,
                        size = 20.dp
                    )
                }
            }

            YukiMascotTileIllustration(size = 70.dp, cornerRadius = 18.dp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Yuki",
                fontFamily = NunitoFontFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = SpecNavy
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Complete Your Profile",
                fontFamily = NunitoFontFamily,
                fontSize = 25.sp,
                fontWeight = FontWeight.ExtraBold,
                color = SpecNavy,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Just a few details to get started!",
                fontFamily = PoppinsFontFamily,
                fontSize = 14.sp,
                color = SpecLavGrey,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(18.dp))

            // 132dp avatar with soft radial glow, 2dp #8A2BE2 ring + 37dp camera badge
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(148.dp)
                    .clickable { showPhotoSourceSheet = true }
            ) {
                Box(
                    modifier = Modifier
                        .size(148.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(SpecPurple.copy(alpha = 0.22f), Color.Transparent)
                            ),
                            CircleShape
                        )
                )
                YukiAvatar(
                    imageUrl = avatarUrl,
                    name = name.ifBlank { "Yuki" },
                    size = 132.dp,
                    ringColor = SpecPurple,
                    ringWidth = 2.dp
                )
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(1.5.dp, SpecPurple),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-6).dp, y = (-6).dp)
                        .size(37.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AppIcon(
                            name = YukiIconName.CAMERA_OUTLINE,
                            contentDescription = "Change avatar photo",
                            tint = SpecPurple,
                            size = 18.dp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = CircleShape,
                color = Color(0xFFF3EEFD),
                modifier = Modifier
                    .height(34.dp)
                    .clip(CircleShape)
                    .clickable { showPhotoSourceSheet = true }
                    .testTag("complete_profile_change_photo")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AppIcon(
                        name = YukiIconName.GALLERY_OUTLINE,
                        contentDescription = null,
                        tint = SpecPurple,
                        size = 16.dp
                    )
                    Text(
                        text = "Change Photo",
                        fontFamily = PoppinsFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = SpecPurple
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Your Name FloatingLabelField
            FloatingLabelField(
                value = name,
                onValueChange = {
                    if (it.length <= 60) {
                        name = it
                        errorMessage = null
                    }
                },
                label = "Your Name",
                leadingIcon = YukiIconName.USER_OUTLINE,
                placeholder = "Enter display name",
                isError = name.isBlank() && errorMessage != null,
                inputModifier = Modifier.testTag("complete_profile_name_input")
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppIcon(
                    name = YukiIconName.GENDER_SYMBOL,
                    contentDescription = null,
                    tint = Color(0xFF8A86B8),
                    size = 18.dp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Gender",
                    fontFamily = PoppinsFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SpecNavy
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GenderCard(
                    label = "Male",
                    selected = selectedGender == "Male",
                    onClick = { selectedGender = "Male" },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("gender_option_male")
                )
                GenderCard(
                    label = "Female",
                    selected = selectedGender == "Female",
                    onClick = { selectedGender = "Female" },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("gender_option_female")
                )
                GenderCard(
                    label = "Other",
                    selected = selectedGender == "Other",
                    onClick = { selectedGender = "Other" },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("gender_option_other")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppIcon(
                    name = YukiIconName.CALENDAR_OUTLINE,
                    contentDescription = null,
                    tint = Color(0xFF8A86B8),
                    size = 18.dp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Age",
                    fontFamily = PoppinsFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SpecNavy
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            Box(modifier = Modifier.fillMaxWidth()) {
                SelectField(
                    value = selectedAge,
                    onClick = { ageMenuExpanded = true },
                    modifier = Modifier.testTag("complete_profile_age_dropdown")
                )

                DropdownMenu(
                    expanded = ageMenuExpanded,
                    onDismissRequest = { ageMenuExpanded = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    ageOptions.forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = option,
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 14.sp,
                                    color = if (option == "Under 18") SpecRed else SpecNavy
                                )
                            },
                            onClick = {
                                selectedAge = option
                                ageMenuExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppIcon(
                    name = YukiIconName.INFO_CIRCLE,
                    contentDescription = null,
                    tint = if (isUnder18) SpecRed else Color(0xFF8A86B8),
                    size = 15.dp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isUnder18) {
                        "You must be 18 or older to use Yuki"
                    } else {
                        "You must be 18 or older to use Yuki (self-declared)"
                    },
                    fontFamily = PoppinsFontFamily,
                    fontSize = 12.sp,
                    color = if (isUnder18) SpecRed else SpecLavGrey,
                    modifier = Modifier.testTag("complete_profile_age_notice")
                )
            }

            if (!errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = errorMessage ?: "",
                    fontFamily = PoppinsFontFamily,
                    fontSize = 12.sp,
                    color = SpecRed,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            PrimaryButton(
                text = "Continue",
                variant = PrimaryButtonVariant.PURPLE,
                enabled = canContinue,
                isLoading = isSaving,
                trailingIcon = YukiIconName.ARROW_RIGHT,
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isBlank()) {
                        errorMessage = "Please enter your name"
                        return@PrimaryButton
                    }
                    if (selectedGender.isBlank()) {
                        errorMessage = "Please choose a gender option"
                        return@PrimaryButton
                    }
                    if (isUnder18) {
                        errorMessage = "You must be 18 or older to use Yuki"
                        return@PrimaryButton
                    }
                    isSaving = true
                    errorMessage = null
                    scope.launch {
                        val res = onCompleteProfile(trimmed, selectedGender, selectedAge, avatarUrl)
                        isSaving = false
                        if (res.isFailure) {
                            errorMessage = res.exceptionOrNull()?.message ?: "Could not save profile"
                        }
                    }
                },
                modifier = Modifier.testTag("complete_profile_continue")
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showPhotoSourceSheet) {
        SpecBottomSheet(onDismiss = { showPhotoSourceSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Profile Photo",
                    fontFamily = NunitoFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecNavy
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(YukiThemeTokens.shapes.inputField)
                        .clickable {
                            showPhotoSourceSheet = false
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AppIcon(
                        name = YukiIconName.GALLERY_OUTLINE,
                        contentDescription = null,
                        tint = SpecPurple,
                        size = 22.dp
                    )
                    Text(
                        text = "Choose from Gallery",
                        fontFamily = PoppinsFontFamily,
                        fontSize = 15.sp,
                        color = SpecNavy
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(YukiThemeTokens.shapes.inputField)
                        .clickable {
                            showPhotoSourceSheet = false
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                cameraPreviewLauncher.launch(null)
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AppIcon(
                        name = YukiIconName.CAMERA_OUTLINE,
                        contentDescription = null,
                        tint = SpecPurple,
                        size = 22.dp
                    )
                    Text(
                        text = "Take Photo",
                        fontFamily = PoppinsFontFamily,
                        fontSize = 15.sp,
                        color = SpecNavy
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

private fun saveAvatarBitmapToCache(context: Context, bitmap: Bitmap): Uri? =
    runCatching {
        val dir = File(context.cacheDir, "avatars").apply { mkdirs() }
        val outFile = File(dir, "avatar_${System.currentTimeMillis()}.jpg")
        FileOutputStream(outFile).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 88, fos)
        }
        Uri.fromFile(outFile)
    }.getOrNull()

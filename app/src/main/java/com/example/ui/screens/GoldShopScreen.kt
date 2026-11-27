package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay

/**
 * R11 — Gold Shop Screen (§8).
 * - Preserves app identity 雪 YUKI, single Gold coin icon (NO "$"), real coinBalance, and ₹ INR pricing.
 * - §8.0 Release Blocker: UPI QR purchase flow is fail-closed when qrPaymentEnabled == false
 *   or assets/payment_qr.png is absent, preventing unverified billing or client-side Gold crediting.
 */
@Composable
fun GoldShopScreen(
    coinBalance: Int,
    config: GoldShopFeatureConfig,
    onSelectPackage: (GoldPackage) -> Unit,
    onOpenHistory: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val fontScale = LocalDensity.current.fontScale
    var selectedPkgId by remember { mutableStateOf<String?>(null) }
    var isNavigating by remember { mutableStateOf(false) }
    var showUnavailableDialog by remember { mutableStateOf(false) }

    val qrCheckoutReady = config.qrPaymentEnabled && config.qrAssetPresent

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFEFEFE))
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("gold_shop_screen")
    ) {
        // 56dp Top Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 8.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(48.dp)
                    .testTag("gold_shop_back")
            ) {
                AppIcon(
                    name = YukiIconName.BACK_CHEVRON,
                    contentDescription = "Back",
                    tint = Color(0xFF6C6B71),
                    size = 20.dp
                )
            }

            Text(
                text = "Gold Shop",
                fontFamily = FigtreeFontFamily,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0A0911),
                modifier = Modifier.align(Alignment.Center)
            )

            TextButton(
                onClick = onOpenHistory,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .heightIn(min = 48.dp)
                    .testTag("gold_shop_history_button")
            ) {
                Text(
                    text = "History",
                    fontFamily = FigtreeFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SpecPrimaryCyan
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Balance Bar
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFF6F7FA),
                border = BorderStroke(1.dp, SpecTaskCardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gold_shop_balance")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Balance:",
                        fontFamily = FigtreeFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SpecTextPrimaryDark
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AppIcon(
                            name = YukiIconName.GOLD_COIN_SINGLE,
                            contentDescription = "Gold",
                            size = 22.dp
                        )
                        Text(
                            text = coinBalance.toString(),
                            fontFamily = FigtreeFontFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = SpecTextPrimaryDark
                        )
                    }
                }
            }

            // Fail-closed Play / Merchant Billing Gate Notice (§8.0)
            if (!qrCheckoutReady) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SpecOwnerBg,
                    border = BorderStroke(1.dp, SpecGoldRing),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gold_shop_disabled_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AppIcon(
                            name = YukiIconName.INFO_CIRCLE,
                            contentDescription = null,
                            tint = SpecMembersFg,
                            size = 20.dp
                        )
                        Text(
                            text = "Payment unavailable: Direct QR purchases are currently disabled until verified merchant billing is active.",
                            fontFamily = FigtreeFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = Color(0xFF7B480C),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Responsive Package Grid (3 columns standard, 2 columns compact/large font scale)
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val columns = if (maxWidth < 340.dp || fontScale > 1.15f) 2 else 3
                val rows = YUKI_GOLD_PACKAGES.chunked(columns)

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { pkg ->
                                GoldPackageCard(
                                    pkg = pkg,
                                    selected = selectedPkgId == pkg.id,
                                    enabled = !isNavigating,
                                    onClick = {
                                        if (isNavigating) return@GoldPackageCard
                                        selectedPkgId = pkg.id
                                        if (!qrCheckoutReady) {
                                            showUnavailableDialog = true
                                        } else {
                                            isNavigating = true
                                            onSelectPackage(pkg)
                                            isNavigating = false
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // 3 Numbered Support / Policy Notes
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFF9FAFC),
                border = BorderStroke(1.dp, SpecTaskCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Recharge Notes",
                        fontFamily = FigtreeFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = SpecTextPrimaryDark
                    )
                    GoldNoteRow("1.", "Gold coins are delivered only after verified payment confirmation.")
                    GoldNoteRow("2.", "Bonus Gold and Gift Broadcast badges match your selected package tier.")
                    GoldNoteRow("3.", "Need help with an order? Check History or contact Help Center in Profile.")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showUnavailableDialog) {
        AlertDialog(
            onDismissRequest = { showUnavailableDialog = false },
            containerColor = Color.White,
            modifier = Modifier.testTag("gold_payment_unavailable_dialog"),
            title = {
                Text(
                    text = "Payment unavailable",
                    fontFamily = FigtreeFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecTextPrimaryDark
                )
            },
            text = {
                Text(
                    text = "Gold purchases are currently disabled because verified merchant billing / payment QR is not active in this build. No charge has been made.",
                    fontFamily = FigtreeFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = SpecTextMutedContrast
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { showUnavailableDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = "OK",
                        fontFamily = FigtreeFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SpecPrimaryCyan
                    )
                }
            }
        )
    }
}

@Composable
private fun GoldNoteRow(number: String, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = number,
            fontFamily = FigtreeFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = SpecTextMutedContrast
        )
        Text(
            text = text,
            fontFamily = FigtreeFontFamily,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            color = SpecTextMutedContrast,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun GoldPackageCard(
    pkg: GoldPackage,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = tween(110),
        label = "pkg_scale"
    )

    val cardShape = RoundedCornerShape(11.dp)

    Box(
        modifier = modifier
            .scale(scale)
            .heightIn(min = 158.dp)
            .then(
                if (selected) {
                    Modifier
                        .border(2.dp, SpecPrimaryCyan, RoundedCornerShape(13.dp))
                        .padding(2.dp)
                        .border(2.5.dp, Color.White, cardShape)
                } else {
                    Modifier
                }
            )
            .clip(cardShape)
            .background(YukiShopCardGradient)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag("gold_package_${pkg.id}")
    ) {
        // Top-left Bonus Tag
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .clip(RoundedCornerShape(topStart = 11.dp, bottomEnd = 10.dp))
                .background(SpecBonusTagBg)
                .padding(horizontal = 7.dp, vertical = 3.dp)
        ) {
            Text(
                text = "Extra ${pkg.bonusGold} Gold",
                fontFamily = FigtreeFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFD55310),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(SpecPrimaryCyan),
                contentAlignment = Alignment.Center
            ) {
                AppIcon(
                    name = YukiIconName.CHECK,
                    contentDescription = "Selected",
                    tint = Color.White,
                    size = 12.dp
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 26.dp, bottom = 10.dp, start = 8.dp, end = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GoldTierCoinArt(
                tier = pkg.tier,
                hasChest = pkg.hasGiftBroadcast,
                modifier = Modifier.size(width = 56.dp, height = 42.dp)
            )

            Text(
                text = "${pkg.baseGold} Gold",
                fontFamily = FigtreeFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (pkg.hasGiftBroadcast) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SpecBonusTagBg)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Gift Broadcast",
                        fontFamily = FigtreeFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFD55310),
                        maxLines = 1
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(4.dp))
            }

            // White price pill (38dp height)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = pkg.formattedPrice,
                    fontFamily = FigtreeFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecGoldPriceText,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * R12 — Gold Purchase / QR Payment + Proof Upload + Verification Status Screen (§8).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoldPurchaseScreen(
    order: GoldOrder?,
    coinBalance: Int,
    config: GoldShopFeatureConfig,
    onSubmitProof: (
        orderId: String,
        proofUri: String?,
        utr: String,
        paymentDateNote: String,
        mimeType: String?,
        sizeBytes: Long,
        confirmedPaid: Boolean
    ) -> Result<GoldOrder>,
    onExpireCheck: (String) -> Unit,
    onOpenHistory: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var showProofSheet by remember { mutableStateOf(false) }

    if (order == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Color.White)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "No active Gold order",
                fontFamily = FigtreeFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SpecTextPrimaryDark
            )
            Spacer(modifier = Modifier.height(12.dp))
            PrimaryButton(
                text = "Back to Gold Shop",
                variant = PrimaryButtonVariant.CYAN,
                onClick = onBack
            )
        }
        return
    }

    var remainingMs by remember(order.id, order.expiresAtMs, order.status) {
        mutableLongStateOf((order.expiresAtMs - System.currentTimeMillis()).coerceAtLeast(0L))
    }

    LaunchedEffect(order.id, order.status, order.expiresAtMs) {
        while (order.status == GoldOrderStatus.AWAITING_PAYMENT || order.status == GoldOrderStatus.CREATED) {
            val left = (order.expiresAtMs - System.currentTimeMillis()).coerceAtLeast(0L)
            remainingMs = left
            if (left <= 0L) {
                onExpireCheck(order.id)
                break
            }
            delay(1000L)
        }
    }

    val tier = YUKI_GOLD_PACKAGES.find { it.id == order.packageId }?.tier ?: 1
    val hasBroadcast = YUKI_GOLD_PACKAGES.find { it.id == order.packageId }?.hasGiftBroadcast == true
    val qrBitmap: Bitmap? = remember(config.qrPaymentEnabled, config.qrAssetPresent, config.qrAssetPath) {
        if (config.qrPaymentEnabled && config.qrAssetPresent) {
            runCatching {
                context.applicationContext.assets.open(config.qrAssetPath).use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }.getOrNull()
        } else {
            null
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAFC))
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("gold_purchase_screen")
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(Color.White)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("gold_purchase_back")
            ) {
                AppIcon(
                    name = YukiIconName.BACK_CHEVRON,
                    contentDescription = "Back",
                    tint = Color(0xFF6C6B71),
                    size = 20.dp
                )
            }
            Text(
                text = "Gold Purchase",
                fontFamily = FigtreeFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0A0911),
                modifier = Modifier.weight(1f)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.padding(end = 10.dp)
            ) {
                AppIcon(
                    name = YukiIconName.GOLD_COIN_SINGLE,
                    contentDescription = "Gold Balance",
                    size = 20.dp
                )
                Text(
                    text = coinBalance.toString(),
                    fontFamily = FigtreeFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecTextPrimaryDark
                )
            }
        }

        if (order.status != GoldOrderStatus.AWAITING_PAYMENT && order.status != GoldOrderStatus.CREATED) {
            GoldOrderStatusView(
                order = order,
                onResubmitProof = { showProofSheet = true },
                onOpenHistory = onOpenHistory,
                onBackToShop = onBack,
                modifier = Modifier.weight(1f)
            )
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Summary Banner (D4: real selected package values, NO "14 Answers Gold")
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 77.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(YukiPaymentBannerGradient)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("gold_purchase_summary_banner")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GoldTierCoinArt(
                            tier = tier,
                            hasChest = hasBroadcast,
                            modifier = Modifier.size(width = 50.dp, height = 38.dp)
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(36.dp)
                                .background(Color.White.copy(alpha = 0.50f))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${order.baseGold} Gold",
                                fontFamily = FigtreeFontFamily,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "+${order.bonusGold} bonus · ${order.totalGold} total",
                                fontFamily = FigtreeFontFamily,
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White)
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "₹${order.priceInr}",
                                fontFamily = FigtreeFontFamily,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = SpecGoldPriceText
                            )
                        }
                    }
                }

                // Main Payment Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, SpecTaskCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Top peach pill
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFFEE9CA), Color(0xFFFFE0C8))
                                    )
                                )
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AppIcon(
                                name = YukiIconName.SHIELD_CHECK,
                                contentDescription = null,
                                tint = Color(0xFFD54F20),
                                size = 16.dp
                            )
                            Text(
                                text = "Scan QR Code to Pay",
                                fontFamily = FigtreeFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD54F20)
                            )
                        }

                        // Amount + Copy amount pill
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Amount to Pay: ₹${order.priceInr}",
                                fontFamily = FigtreeFontFamily,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFD94F1B)
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFFFF3EC),
                                border = BorderStroke(1.dp, Color(0xFFF8C5AA)),
                                modifier = Modifier
                                    .heightIn(min = 32.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("Amount", order.priceInr.toString()))
                                        Toast.makeText(context, "Amount copied: ₹${order.priceInr}", Toast.LENGTH_SHORT).show()
                                    }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Copy amount",
                                        fontFamily = FigtreeFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFD54F20)
                                    )
                                }
                            }
                        }

                        // Countdown chip
                        val totalSec = (remainingMs / 1000L).toInt().coerceAtLeast(0)
                        val mins = totalSec / 60
                        val secs = totalSec % 60
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFF5F6FA),
                            modifier = Modifier.testTag("gold_purchase_countdown")
                        ) {
                            Text(
                                text = "Expires in %02d:%02d".format(mins, secs),
                                fontFamily = FigtreeFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SpecTextMutedContrast,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }

                        // QR Plate (fail-closed if asset absent or flag OFF)
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            val plateSize = minOf(257.dp, (maxWidth - 36.dp).coerceAtLeast(180.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFF8F9FC),
                                border = BorderStroke(1.dp, Color(0xFFE5E7EF)),
                                modifier = Modifier.size(plateSize)
                            ) {
                                if (qrBitmap != null) {
                                    Image(
                                        bitmap = qrBitmap.asImageBitmap(),
                                        contentDescription = "Verified Merchant UPI QR",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(12.dp)
                                    )
                                } else {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(18.dp)
                                            .testTag("gold_qr_unavailable_plate"),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        AppIcon(
                                            name = YukiIconName.INFO_CIRCLE,
                                            contentDescription = null,
                                            tint = SpecMembersFg,
                                            size = 36.dp
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = "Payment unavailable",
                                            fontFamily = FigtreeFontFamily,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SpecTextPrimaryDark,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Verified merchant QR is disabled or not bundled.",
                                            fontFamily = FigtreeFontFamily,
                                            fontSize = 12.sp,
                                            color = SpecTextMutedContrast,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        // Static QR mismatch guard + Payee Info
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFFFF8F2))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Enter exactly ₹${order.priceInr} in your UPI app. Do not modify the amount.",
                                fontFamily = FigtreeFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFD54F20)
                            )
                            Text(
                                text = "Payee: ${order.payeeName} · Order: ${order.id}",
                                fontFamily = FigtreeFontFamily,
                                fontSize = 11.sp,
                                color = SpecTextMutedContrast
                            )
                        }

                        // D6: "AFTER PAYING" peach divider (NOT "OR")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                thickness = 1.dp,
                                color = Color(0xFFFAD3C2)
                            )
                            Text(
                                text = "AFTER PAYING",
                                fontFamily = FigtreeFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD94F1B),
                                letterSpacing = 0.8.sp
                            )
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                thickness = 1.dp,
                                color = Color(0xFFFAD3C2)
                            )
                        }

                        // Upload Payment Screenshot Gradient CTA (54dp height, r=15dp)
                        val canUpload = config.qrPaymentEnabled && config.qrAssetPresent
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(
                                    if (canUpload) YukiUploadGradient
                                    else Brush.horizontalGradient(listOf(Color(0xFFD0D2DC), Color(0xFFBDC0CC)))
                                )
                                .clickable(enabled = canUpload) { showProofSheet = true }
                                .testTag("gold_upload_proof_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AppIcon(
                                    name = YukiIconName.UPLOAD_IMAGE_ICON,
                                    contentDescription = null,
                                    tint = Color.White,
                                    size = 20.dp
                                )
                                Text(
                                    text = "Upload Payment Screenshot",
                                    fontFamily = FigtreeFontFamily,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // Peach Instructions Card (#FEF3EF)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFFEF3EF),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "How to Complete Your Order",
                            fontFamily = FigtreeFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFC4604)
                        )
                        InstructionStepRow("1", "Scan the verified QR code using your UPI app and enter ₹${order.priceInr}.")
                        InstructionStepRow("2", "Take a clear screenshot showing the 12-digit UTR / transaction ID.")
                        InstructionStepRow("3", "Upload your screenshot and UTR below. Gold credits only after verification.")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showProofSheet) {
        GoldProofUploadBottomSheet(
            order = order,
            onDismiss = { showProofSheet = false },
            onSubmit = { uri, utr, note, mime, size, confirmed ->
                val res = onSubmitProof(order.id, uri, utr, note, mime, size, confirmed)
                if (res.isSuccess) {
                    showProofSheet = false
                    Toast.makeText(context, "Proof submitted for verification", Toast.LENGTH_SHORT).show()
                }
                res
            }
        )
    }
}

@Composable
private fun InstructionStepRow(step: String, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(Color(0xFFFC4604)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = step,
                fontFamily = FigtreeFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        Text(
            text = text,
            fontFamily = FigtreeFontFamily,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            color = SpecTextPrimaryDark,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun GoldOrderStatusView(
    order: GoldOrder,
    onResubmitProof: () -> Unit,
    onOpenHistory: () -> Unit,
    onBackToShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (icon, tint, bgTint, title, body) = when (order.status) {
        GoldOrderStatus.APPROVED -> Quintuple(
            YukiIconName.CHECK,
            SpecOnlineFg,
            SpecOnlineBg,
            "Payment Verified",
            "${order.totalGold} Gold has been verified for order ${order.id}."
        )
        GoldOrderStatus.SUBMITTED,
        GoldOrderStatus.PENDING -> Quintuple(
            YukiIconName.CLOCK_OUTLINE,
            SpecAmberPending,
            SpecOwnerBg,
            "Pending Verification",
            "Your payment proof is queued for manual verification. Gold will only be credited once approved."
        )
        GoldOrderStatus.NEEDS_INFO -> Quintuple(
            YukiIconName.INFO_CIRCLE,
            SpecMembersFg,
            SpecMembersBg,
            "Additional Proof Needed",
            order.reviewReason ?: "Please upload a clearer payment screenshot showing the full UTR reference."
        )
        GoldOrderStatus.SUBMIT_FAILED -> Quintuple(
            YukiIconName.INFO_CIRCLE,
            SpecBadgeRed,
            SpecFriendsChipBg,
            "Submission Failed",
            "Could not attach proof. This does not tell whether your payment succeeded. Don't pay again."
        )
        GoldOrderStatus.REJECTED,
        GoldOrderStatus.CANCELLED,
        GoldOrderStatus.REFUNDED -> Quintuple(
            YukiIconName.CLOSE_X,
            SpecBadgeRed,
            SpecFriendsChipBg,
            order.status.label,
            order.reviewReason ?: "This order did not pass verification."
        )
        GoldOrderStatus.EXPIRED,
        GoldOrderStatus.CREATED,
        GoldOrderStatus.AWAITING_PAYMENT,
        GoldOrderStatus.UPLOADING -> Quintuple(
            YukiIconName.CLOCK_OUTLINE,
            SpecTextMutedContrast,
            Color(0xFFF2F3F7),
            "Order Expired",
            "The 15-minute payment window elapsed. Start a new order in Gold Shop if you still need Gold."
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp)
            .testTag("gold_order_status_view"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(bgTint),
            contentAlignment = Alignment.Center
        ) {
            AppIcon(
                name = icon,
                contentDescription = title,
                tint = tint,
                size = 34.dp
            )
        }

        Text(
            text = title,
            fontFamily = FigtreeFontFamily,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = SpecTextPrimaryDark,
            textAlign = TextAlign.Center
        )

        Text(
            text = body,
            fontFamily = FigtreeFontFamily,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = SpecTextMutedContrast,
            textAlign = TextAlign.Center
        )

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFF6F7FA),
            border = BorderStroke(1.dp, SpecTaskCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OrderDetailRow("Order ID", order.id)
                OrderDetailRow("Package", "${order.baseGold} + ${order.bonusGold} Gold (${order.totalGold} total)")
                OrderDetailRow("Amount", "₹${order.priceInr}")
                OrderDetailRow("Status", order.status.label)
                if (order.utr.isNotBlank()) {
                    val masked = if (order.utr.length > 4) "••••${order.utr.takeLast(4)}" else order.utr
                    OrderDetailRow("UTR Reference", masked)
                }
            }
        }

        if (order.status == GoldOrderStatus.SUBMIT_FAILED || order.status == GoldOrderStatus.NEEDS_INFO) {
            Button(
                onClick = onResubmitProof,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = SpecPrimaryCyan),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("gold_resubmit_proof_button")
            ) {
                Text(
                    text = "Resubmit Proof",
                    fontFamily = FigtreeFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        OutlinedButton(
            onClick = onOpenHistory,
            shape = CircleShape,
            border = BorderStroke(1.dp, SpecCardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(
                text = "View Order History",
                fontFamily = FigtreeFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = SpecTextPrimaryDark
            )
        }

        TextButton(
            onClick = onBackToShop,
            modifier = Modifier.heightIn(min = 48.dp)
        ) {
            Text(
                text = "Back to Gold Shop",
                fontFamily = FigtreeFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = SpecPrimaryCyan
            )
        }
    }
}

private data class Quintuple<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
)

@Composable
private fun OrderDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = FigtreeFontFamily,
            fontSize = 13.sp,
            color = SpecTextMutedContrast
        )
        Text(
            text = value,
            fontFamily = FigtreeFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = SpecTextPrimaryDark
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GoldProofUploadBottomSheet(
    order: GoldOrder,
    onDismiss: () -> Unit,
    onSubmit: (
        proofUri: String?,
        utr: String,
        paymentDateNote: String,
        mimeType: String?,
        sizeBytes: Long,
        confirmedPaid: Boolean
    ) -> Result<GoldOrder>
) {
    val context = LocalContext.current
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var selectedMime by remember { mutableStateOf<String?>(null) }
    var selectedBytes by remember { mutableLongStateOf(0L) }
    var utrInput by remember { mutableStateOf(order.utr) }
    var dateNote by remember { mutableStateOf(order.paymentDateNote) }
    var confirmedPaid by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri
            selectedMime = context.contentResolver.getType(uri)
            selectedBytes = resolveUriSizeBytes(context, uri)
            errorText = null
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Submit Payment Proof",
                fontFamily = FigtreeFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SpecTextPrimaryDark
            )

            // Screenshot preview or picker button
            if (selectedUri != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF6F7FA),
                    border = BorderStroke(1.dp, SpecTaskCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AsyncImage(
                            model = selectedUri,
                            contentDescription = "Selected payment screenshot",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = {
                                    picker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Replace", color = SpecPrimaryCyan, fontFamily = FigtreeFontFamily)
                            }
                            TextButton(
                                onClick = {
                                    selectedUri = null
                                    selectedMime = null
                                    selectedBytes = 0L
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Remove", color = SpecBadgeRed, fontFamily = FigtreeFontFamily)
                            }
                        }
                    }
                }
            } else {
                OutlinedButton(
                    onClick = {
                        picker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SpecPrimaryCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("gold_proof_pick_image")
                ) {
                    AppIcon(
                        name = YukiIconName.UPLOAD_IMAGE_ICON,
                        contentDescription = null,
                        tint = SpecPrimaryCyan,
                        size = 18.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Choose Payment Screenshot",
                        fontFamily = FigtreeFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SpecPrimaryCyan
                    )
                }
            }

            OutlinedTextField(
                value = utrInput,
                onValueChange = {
                    utrInput = it.take(32)
                    errorText = null
                },
                label = { Text("UTR / Transaction Reference (8–32 chars)", fontFamily = FigtreeFontFamily) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gold_proof_utr_input")
            )

            OutlinedTextField(
                value = dateNote,
                onValueChange = { dateNote = it.take(64) },
                label = { Text("Paid Amount & Date (optional)", fontFamily = FigtreeFontFamily) },
                placeholder = { Text("e.g. ₹${order.priceInr} today", fontFamily = FigtreeFontFamily) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable {
                        confirmedPaid = !confirmedPaid
                        errorText = null
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = confirmedPaid,
                    onCheckedChange = {
                        confirmedPaid = it
                        errorText = null
                    },
                    modifier = Modifier.testTag("gold_proof_confirm_checkbox")
                )
                Text(
                    text = "I paid ₹${order.priceInr} for order ${order.id}",
                    fontFamily = FigtreeFontFamily,
                    fontSize = 13.sp,
                    color = SpecTextPrimaryDark
                )
            }

            errorText?.let { err ->
                Text(
                    text = err,
                    fontFamily = FigtreeFontFamily,
                    fontSize = 12.sp,
                    color = SpecBadgeRed,
                    modifier = Modifier.testTag("gold_proof_error")
                )
            }

            Button(
                onClick = {
                    val res = onSubmit(
                        selectedUri?.toString(),
                        utrInput,
                        dateNote,
                        selectedMime,
                        selectedBytes,
                        confirmedPaid
                    )
                    if (res.isFailure) {
                        errorText = res.exceptionOrNull()?.message ?: "Could not submit proof"
                    }
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = SpecPrimaryCyan),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("gold_proof_submit_button")
            ) {
                Text(
                    text = "Submit for verification",
                    fontFamily = FigtreeFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

private fun resolveUriSizeBytes(context: Context, uri: Uri): Long {
    return runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (idx >= 0 && cursor.moveToFirst()) cursor.getLong(idx) else 0L
        } ?: 0L
    }.getOrDefault(0L)
}

/**
 * Gold Purchase Order History Screen (§8).
 */
@Composable
fun GoldPurchaseHistoryScreen(
    orders: List<GoldOrder>,
    onSelectOrder: (GoldOrder) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val sorted = remember(orders) { orders.sortedByDescending { it.createdAtMs } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("gold_history_screen")
    ) {
        YukiPushedTopBar(title = "Purchase History", onBack = onBack)

        if (sorted.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    AppIcon(
                        name = YukiIconName.GOLD_COIN_SINGLE,
                        contentDescription = null,
                        size = 44.dp
                    )
                    Text(
                        text = "No Gold orders yet",
                        fontFamily = FigtreeFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = SpecTextPrimaryDark
                    )
                    Text(
                        text = "Your Gold purchases and verification statuses will appear here.",
                        fontFamily = FigtreeFontFamily,
                        fontSize = 13.sp,
                        color = SpecTextMutedContrast,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(sorted, key = { it.id }) { order ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFAFAFC),
                        border = BorderStroke(1.dp, SpecTaskCardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectOrder(order) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${order.totalGold} Gold (${order.baseGold} + ${order.bonusGold})",
                                    fontFamily = FigtreeFontFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SpecTextPrimaryDark
                                )
                                Text(
                                    text = "Order ${order.id} · ₹${order.priceInr}",
                                    fontFamily = FigtreeFontFamily,
                                    fontSize = 12.sp,
                                    color = SpecTextMutedContrast
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = when (order.status) {
                                    GoldOrderStatus.APPROVED -> SpecOnlineBg
                                    GoldOrderStatus.PENDING, GoldOrderStatus.SUBMITTED -> SpecOwnerBg
                                    GoldOrderStatus.REJECTED, GoldOrderStatus.SUBMIT_FAILED -> SpecFriendsChipBg
                                    else -> Color(0xFFECEEF3)
                                }
                            ) {
                                Text(
                                    text = order.status.label,
                                    fontFamily = FigtreeFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = when (order.status) {
                                        GoldOrderStatus.APPROVED -> SpecOnlineFg
                                        GoldOrderStatus.PENDING, GoldOrderStatus.SUBMITTED -> SpecMembersFg
                                        GoldOrderStatus.REJECTED, GoldOrderStatus.SUBMIT_FAILED -> SpecBadgeRed
                                        else -> SpecTextMutedContrast
                                    },
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

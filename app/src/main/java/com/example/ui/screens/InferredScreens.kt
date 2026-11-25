package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.Contact
import com.example.model.DailyTaskItem
import com.example.model.RankingEntry
import com.example.model.WalletTransaction
import com.example.model.YukiEvent
import com.example.ui.components.*
import com.example.ui.theme.*

// ============================================================================
// §7.4 INFERRED SCREENS & SHEETS (Navigated from S1, S5 & S9 triggers)
// ============================================================================

// INFERRED: WalletScreen (triggered by CoinPill in S1 Header & Profile Coins row)
@Composable
fun WalletScreen(
    coinBalance: Int,
    transactions: List<WalletTransaction>,
    onRecharge: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val packs = remember { listOf(50 to "₹49", 180 to "₹149", 400 to "₹299", 1000 to "₹699") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpecBgAlt)
    ) {
        YukiPushedTopBar(title = "Wallet & Coins", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(YukiCyanCardGradient)
                            .padding(20.dp)
                    ) {
                        Column {
                            Text(
                                text = "Available Balance",
                                fontFamily = PoppinsFontFamily,
                                fontSize = 13.sp,
                                color = SpecNavy.copy(alpha = 0.75f)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AppIcon(YukiIconName.FEED_COIN, contentDescription = null, size = 28.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = coinBalance.toString(),
                                    fontFamily = NunitoFontFamily,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SpecNavy,
                                    modifier = Modifier.testTag("wallet_coin_balance")
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Quick Recharge",
                    fontFamily = NunitoFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecNavy
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    packs.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { (coins, price) ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, SpecCardBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onRecharge(coins) }
                                        .testTag("wallet_pack_$coins")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            AppIcon(YukiIconName.FEED_COIN, contentDescription = null, size = 20.dp)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "$coins",
                                                fontFamily = PoppinsFontFamily,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = SpecNavy
                                            )
                                        }
                                        Surface(
                                            shape = CircleShape,
                                            color = SpecCyanSoft
                                        ) {
                                            Text(
                                                text = price,
                                                fontFamily = PoppinsFontFamily,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = SpecCyan,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Recent Ledger",
                    fontFamily = NunitoFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecNavy
                )
            }

            items(transactions, key = { it.id }) { tx ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, SpecCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx.title, fontFamily = PoppinsFontFamily, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = SpecNavy)
                            Text("${tx.subtitle} · ${tx.timestampText}", fontFamily = PoppinsFontFamily, fontSize = 12.sp, color = SpecSlate)
                        }
                        Text(
                            text = if (tx.deltaCoins >= 0) "+${tx.deltaCoins}" else "${tx.deltaCoins}",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (tx.deltaCoins >= 0) SpecOnline else SpecRed
                        )
                    }
                }
            }
        }
    }
}

// INFERRED: RankingScreen (triggered by Ranking HexShortcut in S1)
@Composable
fun RankingScreen(
    entries: List<RankingEntry>,
    onUserClick: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var showWeekly by remember { mutableStateOf(true) }
    val filtered = remember(entries, showWeekly) {
        entries.filter { it.isWeekly == showWeekly }.sortedBy { it.rank }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpecBgAlt)
    ) {
        YukiPushedTopBar(title = "Top Ranking", onBack = onBack)

        HeaderTabs(
            tabs = listOf(true to "Weekly", false to "Global"),
            selected = showWeekly,
            onSelect = { showWeekly = it },
            modifier = Modifier
                .background(Color.White)
                .padding(bottom = 8.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { "${it.isWeekly}_${it.rank}_${it.userId}" }) { item ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, if (item.rank == 1) Color(0xFFFFD873) else SpecCardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onUserClick(item.userId) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(
                                    when (item.rank) {
                                        1 -> Color(0xFFFFC107)
                                        2 -> Color(0xFFB0BEC5)
                                        3 -> Color(0xFFCD7F32)
                                        else -> SpecFieldFill
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.rank.toString(),
                                fontFamily = PoppinsFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (item.rank <= 3) Color.White else SpecNavy
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        YukiAvatar(imageUrl = item.avatarUrl, name = item.name, size = 44.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                fontFamily = PoppinsFontFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SpecNavy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                HexLevelBadge(level = item.level, size = 16.dp)
                                MedalRow(medals = item.medals, size = 16.dp)
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AppIcon(YukiIconName.FEED_COIN, contentDescription = null, size = 15.dp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = formatCompactCount(item.score),
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SpecNavy
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// INFERRED: TasksScreen (triggered by Tasks HexShortcut in S1)
@Composable
fun TasksScreen(
    tasks: List<DailyTaskItem>,
    coinBalance: Int,
    onClaimTask: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpecBgAlt)
    ) {
        YukiPushedTopBar(
            title = "Daily Tasks",
            onBack = onBack,
            trailingContent = {
                CoinPill(balance = coinBalance.toString(), onClick = {})
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(tasks, key = { it.id }) { task ->
                val canClaim = !task.claimed && task.progress >= task.target
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, SpecCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIcon(YukiIconName.FEED_TASKS_HEX, contentDescription = null, size = 38.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(task.title, fontFamily = PoppinsFontFamily, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = SpecNavy)
                            Text(task.subtitle, fontFamily = PoppinsFontFamily, fontSize = 12.sp, color = SpecSlate)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Reward: +${task.rewardCoins} Coins · ${task.progress}/${task.target}",
                                fontFamily = PoppinsFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = SpecCyan
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = when {
                                task.claimed -> SpecFieldFill
                                canClaim -> SpecCyan
                                else -> SpecCyanSoft
                            },
                            modifier = Modifier
                                .clickable(enabled = !task.claimed) { onClaimTask(task.id) }
                                .testTag("task_claim_${task.id}")
                        ) {
                            Text(
                                text = when {
                                    task.claimed -> "Claimed"
                                    canClaim -> "Claim"
                                    else -> "Complete"
                                },
                                fontFamily = PoppinsFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = when {
                                    task.claimed -> SpecSlate
                                    canClaim -> Color.White
                                    else -> SpecCyan
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// INFERRED: FriendsScreen (triggered by Friends HexShortcut in S1)
@Composable
fun FriendsScreen(
    contacts: List<Contact>,
    onOpenProfile: (String) -> Unit,
    onMessageContact: (Contact) -> Unit,
    onAddFriend: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpecBg)
    ) {
        YukiPushedTopBar(
            title = "Friends",
            onBack = onBack,
            trailingContent = {
                IconButton(onClick = onAddFriend, modifier = Modifier.size(44.dp)) {
                    AppIcon(YukiIconName.PERSON_ADD, contentDescription = "Add friend", tint = SpecNavy, size = 20.dp)
                }
            }
        )

        if (contacts.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyState(message = "No friends yet", actionLabel = "Add Friend", onAction = onAddFriend)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(contacts, key = { it.id }) { contact ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenProfile(contact.id) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        YukiAvatar(imageUrl = contact.avatarUrl, name = contact.name, size = 48.dp, isOnline = contact.isOnline)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(contact.name, fontFamily = PoppinsFontFamily, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = SpecNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(contact.bio.ifBlank { contact.maskedYukiId }, fontFamily = PoppinsFontFamily, fontSize = 12.sp, color = SpecSlate, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Surface(
                            shape = CircleShape,
                            color = SpecCyanSoft,
                            modifier = Modifier.clickable { onMessageContact(contact) }
                        ) {
                            Text(
                                text = "Chat",
                                fontFamily = PoppinsFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SpecCyan,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                    HorizontalDivider(color = SpecCardBorder, modifier = Modifier.padding(start = 76.dp, end = 16.dp))
                }
            }
        }
    }
}

// INFERRED: EventsScreen (triggered by Events Star in S1 Header & Voice Promo widget)
@Composable
fun EventsScreen(
    events: List<YukiEvent>,
    onToggleJoin: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpecBgAlt)
    ) {
        YukiPushedTopBar(title = "YUKI Events", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Image(
                    painter = painterResource(id = R.drawable.img_banner_robot_mascot),
                    contentDescription = "Featured Events",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
            }
            items(events, key = { it.id }) { ev ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, SpecCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIcon(YukiIconName.FEED_EVENTS_STAR, contentDescription = null, size = 34.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ev.title, fontFamily = NunitoFontFamily, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SpecNavy)
                            Text(ev.subtitle, fontFamily = PoppinsFontFamily, fontSize = 12.sp, color = SpecSlate)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("${ev.timeLabel} · ${ev.participants} joined", fontFamily = PoppinsFontFamily, fontSize = 11.sp, color = SpecCyan)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = if (ev.joined) SpecFieldFill else SpecCyan,
                            modifier = Modifier.clickable { onToggleJoin(ev.id) }
                        ) {
                            Text(
                                text = if (ev.joined) "Joined" else "Join",
                                fontFamily = PoppinsFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (ev.joined) SpecSlate else Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// INFERRED: MysterySocietyScreen (triggered by Mystery Society banner pill in S1 Header)
@Composable
fun MysterySocietyScreen(
    onEnterMysteryRoom: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var revealedClue by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(SpecMysteryBg, Color(0xFF1A1B33), Color(0xFF101122)))
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
                AppIcon(YukiIconName.BACK_CHEVRON, contentDescription = "Back", tint = Color.White, size = 20.dp)
            }
            Text(
                text = "Mystery Society",
                fontFamily = NunitoFontFamily,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_mystery_society_cover),
                contentDescription = "Mystery Society",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, SpecGoldSeat.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF1E203A),
                border = BorderStroke(1.dp, Color(0xFF33365C)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Case #042 · Midnight Masquerade",
                        fontFamily = NunitoFontFamily,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = SpecGoldSeat
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (revealedClue) {
                            "Clue unlocked: Witness heard acoustic chimes near Voice Room #783105 before midnight."
                        } else {
                            "Gather your squad, inspect hidden clues, and unmask the secret guest in live audio!"
                        },
                        fontFamily = PoppinsFontFamily,
                        fontSize = 13.sp,
                        color = Color(0xFFD7DAF0),
                        lineHeight = 19.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF2B2E52),
                        modifier = Modifier.clickable { revealedClue = !revealedClue }
                    ) {
                        Text(
                            text = if (revealedClue) "Hide Clue" else "Inspect Daily Clue",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SpecCyan,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            PrimaryButton(
                text = "Enter Mystery Lounge",
                variant = PrimaryButtonVariant.CYAN,
                onClick = onEnterMysteryRoom
            )
        }
    }
}

// INFERRED: PrivatePhotosSheet (triggered by S5 AttachmentTray -> Private Photos)
@Composable
fun PrivatePhotosSheet(
    onSendPrivatePhoto: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val samples = remember {
        listOf(
            "res://drawable/${R.drawable.img_feed_winking_girl}" to "Selfie Vault",
            "res://drawable/${R.drawable.img_call_neon_girl}" to "Neon Night",
            "res://drawable/${R.drawable.img_avatar_masked_boy}" to "Studio Shot"
        )
    }
    SpecBottomSheet(onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Private Photos", fontFamily = NunitoFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SpecNavy)
            Text("Disappearing vault photos blur after viewing.", fontFamily = PoppinsFontFamily, fontSize = 12.sp, color = SpecSlate)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                samples.forEach { (uri, title) ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SpecFieldFill)
                            .clickable {
                                onSendPrivatePhoto(uri)
                                onDismiss()
                            }
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        YukiCoverImage(imageUrl = uri, contentDescription = title, size = 76.dp, cornerRadius = 10.dp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(title, fontFamily = PoppinsFontFamily, fontSize = 11.sp, color = SpecNavy, maxLines = 1)
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

// INFERRED: GamesSheet (triggered by S5 AttachmentTray -> Games)
@Composable
fun GamesSheet(
    onSelectGame: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val games = remember {
        listOf(
            "Ludo Party" to "2–4 Players · Live board invite",
            "Who Is The Spy" to "Social deduction party game",
            "Mic Karaoke Duel" to "Turn-based singing challenge"
        )
    }
    SpecBottomSheet(onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Invite to Mini-Game", fontFamily = NunitoFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SpecNavy)
            games.forEach { (title, sub) ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SpecFieldFill,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onSelectGame(title)
                            onDismiss()
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIcon(YukiIconName.CHAT_TRAY_GAMES, contentDescription = null, tint = SpecCyan, size = 24.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, fontFamily = PoppinsFontFamily, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = SpecNavy)
                            Text(sub, fontFamily = PoppinsFontFamily, fontSize = 12.sp, color = SpecSlate)
                        }
                        AppIcon(YukiIconName.CHEVRON_RIGHT, contentDescription = null, tint = SpecLavGrey, size = 14.dp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

// INFERRED: RedPacketSheet (triggered by S5 AttachmentTray -> Red Packet)
@Composable
fun RedPacketSheet(
    coinBalance: Int,
    onSendPacket: (amount: Int, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedAmount by remember { mutableIntStateOf(10) }
    var note by remember { mutableStateOf("Best wishes! 🧧") }
    val amounts = remember { listOf(10, 25, 50, 100) }

    SpecBottomSheet(onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Send Red Packet", fontFamily = NunitoFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SpecNavy)
                CoinPill(balance = coinBalance.toString(), onClick = {})
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                amounts.forEach { amt ->
                    val selected = selectedAmount == amt
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) Color(0xFFFFEFEF) else SpecFieldFill,
                        border = BorderStroke(1.dp, if (selected) SpecRed else Color.Transparent),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedAmount = amt }
                    ) {
                        Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = "$amt",
                                fontFamily = PoppinsFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) SpecRed else SpecNavy
                            )
                        }
                    }
                }
            }
            FloatingLabelField(
                value = note,
                onValueChange = { note = it },
                label = "Greeting Note",
                leadingIcon = YukiIconName.CHAT_TRAY_RED_PACKET
            )
            PrimaryButton(
                text = "Send $selectedAmount Coins",
                variant = PrimaryButtonVariant.CYAN,
                enabled = coinBalance >= selectedAmount,
                onClick = {
                    onSendPacket(selectedAmount, note)
                    onDismiss()
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

// INFERRED: AdvancedVoiceRoomSheet (triggered by S9 "Create Advanced Voice Room >")
@Composable
fun AdvancedVoiceRoomSheet(
    highQualityAudio: Boolean,
    onHighQualityChange: (Boolean) -> Unit,
    inviteOnlySeats: Boolean,
    onInviteOnlyChange: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    SpecBottomSheet(onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Advanced Voice Room Options", fontFamily = NunitoFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SpecNavy)
            SettingsRow(
                title = "High-Quality Stereo Audio",
                trailingContent = { Toggle(checked = highQualityAudio, onCheckedChange = onHighQualityChange) },
                showChevron = false
            )
            SettingsRow(
                title = "Invited / Approved Seats Only",
                trailingContent = { Toggle(checked = inviteOnlySeats, onCheckedChange = onInviteOnlyChange) },
                showChevron = false
            )
            Spacer(modifier = Modifier.height(6.dp))
            PrimaryButton(text = "Done", variant = PrimaryButtonVariant.CYAN, onClick = onDismiss)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

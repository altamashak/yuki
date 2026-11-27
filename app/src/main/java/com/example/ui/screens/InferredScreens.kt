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
            .background(Color.White)
    ) {
        YukiPushedTopBar(title = "Wallet & Gold", onBack = onBack)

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
                                fontFamily = FigtreeFontFamily,
                                fontSize = 13.sp,
                                color = SpecTextMutedContrast
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AppIcon(YukiIconName.GOLD_COIN_SINGLE, contentDescription = null, size = 28.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = coinBalance.toString(),
                                    fontFamily = FigtreeFontFamily,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SpecTextPrimaryDark,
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
                    fontFamily = FigtreeFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecTextPrimaryDark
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
                                    border = BorderStroke(1.dp, SpecTaskCardBorder),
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
                                            AppIcon(YukiIconName.GOLD_COIN_SINGLE, contentDescription = null, size = 20.dp)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "$coins",
                                                fontFamily = FigtreeFontFamily,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = SpecTextPrimaryDark
                                            )
                                        }
                                        Surface(
                                            shape = CircleShape,
                                            color = SpecCyanSoft
                                        ) {
                                            Text(
                                                text = price,
                                                fontFamily = FigtreeFontFamily,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = SpecPrimaryCyan,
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
                    fontFamily = FigtreeFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecTextPrimaryDark
                )
            }

            items(transactions, key = { it.id }) { tx ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, SpecTaskCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx.title, fontFamily = FigtreeFontFamily, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = SpecTextPrimaryDark)
                            Text("${tx.subtitle} · ${tx.timestampText}", fontFamily = FigtreeFontFamily, fontSize = 12.sp, color = SpecTextMutedContrast)
                        }
                        Text(
                            text = if (tx.deltaCoins >= 0) "+${tx.deltaCoins}" else "${tx.deltaCoins}",
                            fontFamily = FigtreeFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (tx.deltaCoins >= 0) SpecOnlineFg else SpecBadgeRed
                        )
                    }
                }
            }
        }
    }
}

// §7.4 RankingScreen (triggered by Ranking R08 Entry)
@Composable
fun RankingScreen(
    entries: List<RankingEntry>,
    onUserClick: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    currentUserId: String? = null
) {
    BackHandler(onBack = onBack)
    var showWeekly by remember { mutableStateOf(true) }
    val filtered = remember(entries, showWeekly) {
        entries.filter { it.isWeekly == showWeekly }.sortedBy { it.rank }
    }
    val topThree = remember(filtered) { filtered.take(3) }
    val remaining = remember(filtered) { if (filtered.size > 3) filtered.drop(3) else emptyList() }
    val myRankEntry = remember(filtered, currentUserId) {
        currentUserId?.let { uid -> filtered.find { it.userId == uid } }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            YukiPushedTopBar(title = "Ranking", onBack = onBack)

            // Segmented Tabs (#F6F7FA track, violet accent)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .height(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF6F7FA))
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(true to "Weekly", false to "Global").forEach { (weekly, label) ->
                    val selected = showWeekly == weekly
                    Surface(
                        shape = CircleShape,
                        color = if (selected) Color.White else Color.Transparent,
                        shadowElevation = if (selected) 2.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { showWeekly = weekly }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = label,
                                fontFamily = FigtreeFontFamily,
                                fontSize = 14.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) SpecTextPrimaryDark else Color(0xFF8A8C99)
                            )
                            if (selected) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .size(width = 18.dp, height = 3.dp)
                                        .clip(CircleShape)
                                        .background(YukiR08RankingPurple)
                                )
                            }
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyState(message = "No rankings available yet")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = if (myRankEntry != null) 88.dp else 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Top-3 Compact Avatars (2, 1, 3) without giant pedestals
                    if (topThree.isNotEmpty()) {
                        item(key = "ranking_top3") {
                            val rank1 = topThree.getOrNull(0)
                            val rank2 = topThree.getOrNull(1)
                            val rank3 = topThree.getOrNull(2)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                if (rank2 != null) {
                                    RankingTopCircle(
                                        entry = rank2,
                                        avatarSize = 56.dp,
                                        ringColor = Color(0xFFB0BEC5),
                                        showCrown = false,
                                        onClick = { onUserClick(rank2.userId) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rank1 != null) {
                                    RankingTopCircle(
                                        entry = rank1,
                                        avatarSize = 72.dp,
                                        ringColor = Color(0xFFFDC22B),
                                        showCrown = true,
                                        onClick = { onUserClick(rank1.userId) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rank3 != null) {
                                    RankingTopCircle(
                                        entry = rank3,
                                        avatarSize = 56.dp,
                                        ringColor = Color(0xFFCD7F32),
                                        showCrown = false,
                                        onClick = { onUserClick(rank3.userId) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    // Rank 4+
                    items(remaining, key = { "${it.isWeekly}_${it.rank}_${it.userId}" }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 64.dp)
                                .clickable { onUserClick(item.userId) }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.rank.toString(),
                                fontFamily = FigtreeFontFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = SpecTextMutedContrast,
                                modifier = Modifier.width(28.dp)
                            )
                            YukiAvatar(imageUrl = item.avatarUrl, name = item.name, size = 46.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    fontFamily = FigtreeFontFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SpecTextPrimaryDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Lv.${item.level}",
                                    fontFamily = FigtreeFontFamily,
                                    fontSize = 12.sp,
                                    color = SpecTextMutedContrast
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AppIcon(YukiIconName.GOLD_COIN_SINGLE, contentDescription = null, size = 16.dp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = formatCompactCount(item.score),
                                    style = androidx.compose.ui.text.TextStyle(
                                        fontFamily = FigtreeFontFamily,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SpecTextPrimaryDark,
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                            }
                        }
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = SpecHairlineDivider,
                            modifier = Modifier.padding(start = 86.dp)
                        )
                    }
                }
            }
        }

        // Pinned "My rank" bar at bottom (#F6F1FD)
        if (myRankEntry != null) {
            Surface(
                color = SpecRankingMyCardBg,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "#${myRankEntry.rank}",
                        fontFamily = FigtreeFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = YukiR08RankingPurple,
                        modifier = Modifier.width(34.dp)
                    )
                    YukiAvatar(imageUrl = myRankEntry.avatarUrl, name = myRankEntry.name, size = 40.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "My rank · ${myRankEntry.name}",
                        fontFamily = FigtreeFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SpecTextPrimaryDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    AppIcon(YukiIconName.GOLD_COIN_SINGLE, contentDescription = null, size = 15.dp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = formatCompactCount(myRankEntry.score),
                        style = androidx.compose.ui.text.TextStyle(
                            fontFamily = FigtreeFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = SpecTextPrimaryDark,
                            fontFeatureSettings = "tnum"
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun RankingTopCircle(
    entry: RankingEntry,
    avatarSize: androidx.compose.ui.unit.Dp,
    ringColor: Color,
    showCrown: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (showCrown) {
            AppIcon(YukiIconName.FEED_CROWN, contentDescription = "First place", size = 20.dp)
            Spacer(modifier = Modifier.height(2.dp))
        }
        Box(
            modifier = Modifier
                .size(avatarSize + 4.dp)
                .clip(CircleShape)
                .border(2.dp, ringColor, CircleShape)
                .padding(2.dp),
            contentAlignment = Alignment.Center
        ) {
            YukiAvatar(imageUrl = entry.avatarUrl, name = entry.name, size = avatarSize)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = entry.name,
            fontFamily = FigtreeFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = SpecTextPrimaryDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppIcon(YukiIconName.GOLD_COIN_SINGLE, contentDescription = null, size = 13.dp)
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = formatCompactCount(entry.score),
                style = androidx.compose.ui.text.TextStyle(
                    fontFamily = FigtreeFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecTextMutedContrast,
                    fontFeatureSettings = "tnum"
                )
            )
        }
    }
}

// §7.5 TasksScreen (triggered by Tasks R08 Entry)
@Composable
fun TasksScreen(
    tasks: List<DailyTaskItem>,
    coinBalance: Int,
    onClaimTask: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val completedCount = remember(tasks) { tasks.count { it.claimed || it.progress >= it.target } }
    val summaryFraction = if (tasks.isNotEmpty()) completedCount.toFloat() / tasks.size.toFloat() else 0f

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        YukiPushedTopBar(
            title = "Tasks",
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
            // Optional summary tint card (#EEF5FF)
            if (tasks.isNotEmpty()) {
                item(key = "tasks_summary") {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SpecTaskProgressBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Daily Progress",
                                    fontFamily = FigtreeFontFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SpecTextPrimaryDark
                                )
                                Text(
                                    text = "$completedCount / ${tasks.size} done",
                                    fontFamily = FigtreeFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = YukiR08TasksBlue
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(summaryFraction.coerceIn(0f, 1f))
                                        .clip(CircleShape)
                                        .background(YukiR08TasksBlue)
                                )
                            }
                        }
                    }
                }
            }

            if (tasks.isEmpty()) {
                item {
                    EmptyState(message = "No active tasks right now")
                }
            } else {
                items(tasks, key = { it.id }) { task ->
                    val canClaim = !task.claimed && task.progress >= task.target
                    val progressFraction = if (task.target > 0) {
                        (task.progress.toFloat() / task.target.toFloat()).coerceIn(0f, 1f)
                    } else 0f

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, SpecTaskCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(SpecTaskProgressBg),
                                contentAlignment = Alignment.Center
                            ) {
                                AppIcon(YukiIconName.GOLD_COIN_SINGLE, contentDescription = null, size = 22.dp)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.title,
                                    fontFamily = FigtreeFontFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SpecTextPrimaryDark
                                )
                                Text(
                                    text = task.subtitle,
                                    fontFamily = FigtreeFontFamily,
                                    fontSize = 12.sp,
                                    color = SpecTextMutedContrast
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AppIcon(YukiIconName.GOLD_COIN_SINGLE, contentDescription = null, size = 14.dp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "+${task.rewardCoins} Gold · ${task.progress}/${task.target}",
                                        fontFamily = FigtreeFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SpecGoldPriceText
                                    )
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFF0F2F6))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(progressFraction)
                                            .clip(CircleShape)
                                            .background(if (canClaim || task.claimed) SpecPrimaryCyan else YukiR08TasksBlue)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Surface(
                                shape = CircleShape,
                                color = when {
                                    task.claimed -> Color(0xFFF6F7FA)
                                    canClaim -> SpecPrimaryCyan
                                    else -> Color.White
                                },
                                border = if (!task.claimed && !canClaim) BorderStroke(1.dp, YukiR08TasksBlue) else null,
                                modifier = Modifier
                                    .width(76.dp)
                                    .height(32.dp)
                                    .clickable(enabled = !task.claimed) { onClaimTask(task.id) }
                                    .testTag("task_claim_${task.id}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = when {
                                            task.claimed -> "Claimed"
                                            canClaim -> "Claim"
                                            else -> "Go"
                                        },
                                        fontFamily = FigtreeFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            task.claimed -> Color(0xFF9E9FA8)
                                            canClaim -> Color.White
                                            else -> YukiR08TasksBlue
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// §7.6 FriendsScreen (triggered by Friends R08 Entry)
@Composable
fun FriendsScreen(
    contacts: List<Contact>,
    onOpenProfile: (String) -> Unit,
    onMessageContact: (Contact) -> Unit,
    onAddFriend: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onRemoveContact: (String) -> Unit = {},
    onBlockContact: (Contact) -> Unit = {}
) {
    BackHandler(onBack = onBack)
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Friends, 1=Requests, 2=Following
    var overflowTarget by remember { mutableStateOf<Contact?>(null) }
    var confirmRemoveTarget by remember { mutableStateOf<Contact?>(null) }

    val filteredContacts = remember(contacts, searchQuery, selectedTab) {
        val tabFiltered = when (selectedTab) {
            1 -> contacts.filter { it.relationship == com.example.model.RelationshipStatus.REQUEST_RECEIVED }
            2 -> contacts.filter { it.relationship != com.example.model.RelationshipStatus.NONE }
            else -> contacts
        }
        val q = searchQuery.trim()
        if (q.isEmpty()) tabFiltered
        else tabFiltered.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.username.contains(q, ignoreCase = true) ||
                it.yukiId.contains(q, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        YukiPushedTopBar(
            title = "Friends",
            onBack = onBack,
            trailingContent = {
                IconButton(onClick = onAddFriend, modifier = Modifier.size(48.dp)) {
                    AppIcon(YukiIconName.PERSON_ADD, contentDescription = "Add friend", tint = SpecTextPrimaryDark, size = 20.dp)
                }
            }
        )

        YukiSearchField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = "Search friends",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            listOf("Friends", "Requests", "Following").forEachIndexed { idx, label ->
                val selected = selectedTab == idx
                Column(
                    modifier = Modifier
                        .clickable { selectedTab = idx }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = label,
                        fontFamily = FigtreeFontFamily,
                        fontSize = 14.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) SpecTextPrimaryDark else SpecTextMutedContrast
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .size(width = 24.dp, height = 2.5.dp)
                            .clip(CircleShape)
                            .background(if (selected) YukiR08FriendsTeal else Color.Transparent)
                    )
                }
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = SpecHairlineDivider)

        if (filteredContacts.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyState(
                    message = if (selectedTab == 1) "No pending friend requests" else "No friends yet",
                    actionLabel = "Add Friend",
                    onAction = onAddFriend
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                items(filteredContacts, key = { it.id }) { contact ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .clickable { onOpenProfile(contact.id) }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        YukiAvatar(
                            imageUrl = contact.avatarUrl,
                            name = contact.name,
                            size = 46.dp,
                            isOnline = contact.isOnline
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = contact.name,
                                fontFamily = FigtreeFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SpecTextPrimaryDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = contact.bio.ifBlank { contact.maskedYukiId },
                                fontFamily = FigtreeFontFamily,
                                fontSize = 12.sp,
                                color = SpecTextMutedContrast,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = YukiR08FriendsTeal.copy(alpha = 0.14f),
                            modifier = Modifier
                                .heightIn(min = 30.dp)
                                .clickable { onMessageContact(contact) }
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Message",
                                    fontFamily = FigtreeFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = YukiR08FriendsTeal
                                )
                            }
                        }
                        IconButton(
                            onClick = { overflowTarget = contact },
                            modifier = Modifier.size(40.dp)
                        ) {
                            AppIcon(YukiIconName.KEBAB_VERT, contentDescription = "Friend options", tint = SpecTextMutedContrast, size = 18.dp)
                        }
                    }
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = SpecHairlineDivider,
                        modifier = Modifier.padding(start = 74.dp, end = 16.dp)
                    )
                }
            }
        }
    }

    overflowTarget?.let { target ->
        SpecBottomSheet(onDismiss = { overflowTarget = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp)
            ) {
                YukiSettingsRow(
                    icon = YukiIconName.USER_OUTLINE,
                    label = "View Profile",
                    showChevron = false,
                    onClick = {
                        overflowTarget = null
                        onOpenProfile(target.id)
                    }
                )
                YukiSettingsRow(
                    icon = YukiIconName.PERSON_REMOVE,
                    label = "Remove Friend",
                    labelColor = SpecBadgeRed,
                    showChevron = false,
                    onClick = {
                        overflowTarget = null
                        confirmRemoveTarget = target
                    }
                )
                YukiSettingsRow(
                    icon = YukiIconName.BLOCK_CIRCLE,
                    label = "Block User",
                    labelColor = SpecBadgeRed,
                    showChevron = false,
                    onClick = {
                        overflowTarget = null
                        onBlockContact(target)
                    }
                )
            }
        }
    }

    confirmRemoveTarget?.let { target ->
        YukiDialog(
            onDismissRequest = { confirmRemoveTarget = null },
            title = "Remove ${target.name}?",
            message = "They will be removed from your friends list.",
            confirmText = "Remove",
            cancelText = "Cancel",
            isDestructive = true,
            onConfirm = {
                onRemoveContact(target.id)
                confirmRemoveTarget = null
            }
        )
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

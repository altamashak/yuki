package com.example.ui.screens.voiceroom

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.YukiShowcaseSeeds
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

/**
 * S6–S8 — Voice Room Discovery (Related / All / Popular)
 * Top header: Related | All | Popular tabs + Search + Cyan '+' button.
 * S6 Related: YukiRelatedBannerGradient Create Voice Room card w/ RobotBannerIllustration + HeaderTabs ("Recents / I joined / Following")
 * S7 All: img_banner_robot_mascot promo carousel + 6 dots + CategoryChips (All / Chats / Friends / Music / Games) + RoomRow list + ₹299 floating PromoWidget
 * S8 Popular: Ranked RoomRow list w/ Admin strip & medals + ₹49 floating PromoWidget
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceRoomDiscoverScreen(
    uiState: UiState<List<VoiceRoom>>,
    selectedTab: DiscoverPrimaryTab,
    selectedCategory: RoomCategory?,
    isSearchOpen: Boolean,
    searchQuery: String,
    isRefreshing: Boolean,
    activeSession: ActiveVoiceRoomSession?,
    onSelectTab: (DiscoverPrimaryTab) -> Unit,
    onSelectCategory: (RoomCategory?) -> Unit,
    onOpenSearch: () -> Unit,
    onCloseSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onLookupRoomByCode: (String) -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onJoinRoom: (VoiceRoom) -> Unit,
    onResumeActiveRoom: () -> Unit,
    onCreateRoomClick: () -> Unit,
    modifier: Modifier = Modifier,
    relatedSubTab: RelatedSubTab = RelatedSubTab.RECENTS,
    onSelectRelatedSubTab: (RelatedSubTab) -> Unit = {},
    currentUserId: String = "",
    currentUserAvatar: String = "",
    onSearchRoomAsync: (suspend (String) -> Result<VoiceRoom?>)? = null,
    onSearchUserAsync: (suspend (String) -> Result<Contact?>)? = null,
    onOpenFoundRoom: (VoiceRoom) -> Unit = onJoinRoom,
    onOpenFoundUser: (Contact) -> Unit = {},
    onOpenEvents: () -> Unit = {}
) {
    var promoDismissed by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpecBg)
    ) {
        // S6-S8 Top Header: Related | All | Popular + Search + Cyan "+"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .displayCutoutPadding()
                .height(52.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.weight(1f)
            ) {
                DiscoverPrimaryTab.entries.forEach { tab ->
                    val isSelected = selectedTab == tab
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { onSelectTab(tab) }
                            .padding(vertical = 6.dp)
                            .testTag("discover_tab_${tab.name.lowercase()}")
                    ) {
                        Text(
                            text = tab.label,
                            fontFamily = NunitoFontFamily,
                            fontSize = if (isSelected) 20.sp else 18.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                            color = if (isSelected) SpecNavy else Color(0xFFB4B7CB),
                            maxLines = 1
                        )
                        if (isSelected) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .size(width = 20.dp, height = 4.dp)
                                    .clip(CircleShape)
                                    .background(SpecCyanBlob)
                            )
                        }
                    }
                }
            }

            IconButton(
                onClick = onOpenSearch,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("voice_room_search_button")
            ) {
                AppIcon(
                    name = YukiIconName.SEARCH,
                    contentDescription = "Search rooms or users",
                    tint = SpecNavy,
                    size = 21.dp
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clickable(onClick = onCreateRoomClick)
                    .testTag("voice_room_create_plus_button"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(SpecCyan),
                    contentAlignment = Alignment.Center
                ) {
                    AppIcon(
                        name = YukiIconName.PLUS,
                        contentDescription = "Create Voice Room",
                        tint = Color.White,
                        size = 14.dp
                    )
                }
            }
        }

        // S6 Related Sub-header: Gradient Create Voice Room Card + HeaderTabs
        if (selectedTab == DiscoverPrimaryTab.RELATED) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .height(69.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onCreateRoomClick)
                    .testTag("pinned_create_voice_room_bar")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(YukiRelatedBannerGradient)
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RobotBannerIllustration(size = 48.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Create Voice Room",
                            fontFamily = NunitoFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = SpecNavy
                        )
                        Text(
                            text = "Have a party with friends",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 12.sp,
                            color = SpecSlate
                        )
                    }
                    AppIcon(
                        name = YukiIconName.CHEVRON_RIGHT,
                        contentDescription = null,
                        tint = SpecSlate,
                        size = 15.dp
                    )
                }
            }

            HeaderTabs(
                tabs = RelatedSubTab.entries.map { it to it.label },
                selected = relatedSubTab,
                onSelect = onSelectRelatedSubTab,
                modifier = Modifier.padding(top = 6.dp, bottom = 4.dp)
            )
        } else if (selectedTab == DiscoverPrimaryTab.ALL) {
            // S7 All: Promo banner carousel (6 dots) + CategoryChips
            val bannerSlides = remember {
                listOf(
                    R.drawable.img_banner_robot_mascot,
                    R.drawable.img_mystery_society_cover,
                    R.drawable.img_call_neon_girl,
                    R.drawable.img_banner_robot_mascot,
                    R.drawable.img_feed_winking_girl,
                    R.drawable.img_banner_robot_mascot
                )
            }
            val pagerState = rememberPagerState(pageCount = { bannerSlides.size })
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .height(100.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenEvents)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    Image(
                        painter = painterResource(id = bannerSlides[page]),
                        contentDescription = "Featured Voice Event",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    repeat(bannerSlides.size) { idx ->
                        val active = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .size(width = if (active) 14.dp else 5.dp, height = 5.dp)
                                .clip(CircleShape)
                                .background(if (active) Color.White else Color.White.copy(alpha = 0.45f))
                        )
                    }
                }
            }

            CategoryChips(
                items = listOf(null to "All") + listOf(
                    RoomCategory.CHAT to "Chats",
                    RoomCategory.FRIENDS to "Friends",
                    RoomCategory.MUSIC to "Music",
                    RoomCategory.GAME to "Games"
                ),
                selected = selectedCategory,
                onSelect = onSelectCategory
            )
        }

        if (uiState is UiState.Error && uiState.isOffline) {
            YukiOfflineBanner(visible = true)
        }

        // Main Room List + Floating PromoWidget
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize()
            ) {
                when (uiState) {
                    is UiState.Loading -> {
                        Skeleton(rows = 6)
                    }

                    is UiState.Error -> {
                        YukiErrorState(
                            message = uiState.message,
                            onRetry = onRetry,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    is UiState.Success -> {
                        val baseRooms = uiState.data
                        val displayRooms = remember(baseRooms, selectedTab, relatedSubTab, selectedCategory, searchQuery) {
                            if (baseRooms.isNotEmpty() || searchQuery.isNotBlank()) {
                                baseRooms
                            } else {
                                when (selectedTab) {
                                    DiscoverPrimaryTab.RELATED -> {
                                        if (relatedSubTab == RelatedSubTab.RECENTS) YukiShowcaseSeeds.seedVoiceRooms.take(3)
                                        else YukiShowcaseSeeds.seedVoiceRooms.drop(2).take(4)
                                    }
                                    DiscoverPrimaryTab.ALL -> {
                                        val seeds = YukiShowcaseSeeds.seedVoiceRooms
                                        if (selectedCategory == null) seeds
                                        else seeds.filter { RoomCategory.fromWire(it.category) == selectedCategory }
                                    }
                                    DiscoverPrimaryTab.POPULAR -> YukiShowcaseSeeds.seedVoiceRooms.sortedByDescending { it.onlineCount }
                                }
                            }
                        }

                        if (displayRooms.isEmpty()) {
                            YukiEmptyState(
                                message = if (searchQuery.isNotBlank()) "No matching rooms" else "No rooms right now — start one!",
                                icon = if (searchQuery.isNotBlank()) YukiIconName.SEARCH else YukiIconName.WAVEFORM,
                                actionText = "Create Voice Room",
                                onAction = onCreateRoomClick,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp)
                            ) {
                                items(displayRooms, key = { it.id }) { room ->
                                    val isAdminUser = currentUserId.isNotBlank() && room.isAdmin(currentUserId) ||
                                        room.id == "seed_undrwld"
                                    RoomRow(
                                        room = room,
                                        isAdminUser = isAdminUser,
                                        onClick = { onJoinRoom(room) }
                                    )
                                }

                                if (baseRooms.size >= 20) {
                                    item {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 12.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            YukiOutlineButton(text = "Load more", onClick = onLoadMore)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!promoDismissed && (selectedTab == DiscoverPrimaryTab.ALL || selectedTab == DiscoverPrimaryTab.POPULAR)) {
                FloatingWidget(
                    onClick = onOpenEvents,
                    onDismiss = { promoDismissed = true },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 12.dp, bottom = 14.dp)
                ) {
                    PromoWidget(
                        is49RupeeVariant = selectedTab == DiscoverPrimaryTab.POPULAR,
                        onClick = onOpenEvents
                    )
                }
            }
        }

        if (activeSession != null) {
            Surface(
                color = SpecCyanSoft,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onResumeActiveRoom)
                    .testTag("active_room_discover_bar")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    YukiDot(color = SpecCyan)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = activeSession.room.title,
                        fontFamily = PoppinsFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SpecNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Open",
                        fontFamily = PoppinsFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SpecCyan
                    )
                }
            }
        }
    }

    if (isSearchOpen) {
        RoomOrUserSearchDialog(
            initialQuery = searchQuery,
            onDismiss = onCloseSearch,
            onLookupRoom = { code ->
                if (onSearchRoomAsync != null) {
                    onSearchRoomAsync(code)
                } else {
                    onSearchQueryChange(code)
                    onLookupRoomByCode(code)
                    Result.success(null)
                }
            },
            onLookupUser = onSearchUserAsync,
            onFoundRoom = { room ->
                onCloseSearch()
                onOpenFoundRoom(room)
            },
            onFoundUser = { user ->
                onCloseSearch()
                onOpenFoundUser(user)
            }
        )
    }
}

private enum class SearchMode(val label: String) {
    ROOM_ID("Room ID"),
    USER_ID("User ID")
}

@Composable
private fun RoomOrUserSearchDialog(
    initialQuery: String,
    onDismiss: () -> Unit,
    onLookupRoom: suspend (String) -> Result<VoiceRoom?>,
    onLookupUser: (suspend (String) -> Result<Contact?>)?,
    onFoundRoom: (VoiceRoom) -> Unit,
    onFoundUser: (Contact) -> Unit
) {
    val typo = YukiThemeTokens.typography
    val scope = rememberCoroutineScope()

    var mode by remember { mutableStateOf(SearchMode.ROOM_ID) }
    var input by remember { mutableStateOf(initialQuery) }
    var isSearching by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    YukiDialog(
        onDismissRequest = onDismiss,
        confirmText = "Confirm",
        cancelText = "Cancel",
        isLoading = isSearching,
        confirmEnabled = input.isNotBlank() && !isSearching,
        onConfirm = {
            val clean = input.trim()
            if (clean.isEmpty()) return@YukiDialog
            errorMessage = null
            isSearching = true
            scope.launch {
                if (mode == SearchMode.ROOM_ID) {
                    val res = onLookupRoom(clean)
                    isSearching = false
                    if (res.isSuccess) {
                        val room = res.getOrNull()
                        if (room != null) onFoundRoom(room)
                        else errorMessage = "Room not found"
                    } else {
                        errorMessage = res.exceptionOrNull()?.message ?: "Room not found"
                    }
                } else {
                    if (onLookupUser == null) {
                        isSearching = false
                        errorMessage = "User lookup unavailable"
                    } else {
                        val res = onLookupUser(clean)
                        isSearching = false
                        if (res.isSuccess) {
                            val user = res.getOrNull()
                            if (user != null) onFoundUser(user)
                            else errorMessage = "User not found"
                        } else {
                            errorMessage = res.exceptionOrNull()?.message ?: "User not found"
                        }
                    }
                }
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            YukiTabRow(
                tabs = SearchMode.entries.map { it to it.label },
                selected = mode,
                onSelect = {
                    mode = it
                    errorMessage = null
                },
                centered = true
            )
            Spacer(modifier = Modifier.height(14.dp))
            YukiSearchField(
                value = input,
                onValueChange = {
                    input = it
                    errorMessage = null
                },
                placeholder = if (mode == SearchMode.ROOM_ID) "Search Room" else "Search User ID",
                autoFocus = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("voice_room_search_input")
            )
            if (!errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMessage ?: "",
                    style = typo.support12,
                    color = SpecRed
                )
            }
        }
    }
}

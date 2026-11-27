package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.theme.*

/**
 * §6 Component Gallery & §6A Light/Dark Icon Contact Sheet Screen.
 * Accessible for interactive design QA & Robolectric component verification.
 */
@Composable
fun ComponentGalleryScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var toggleChecked by remember { mutableStateOf(true) }
    var followState by remember { mutableStateOf(false) }
    var selectedMode by remember { mutableStateOf(RoomMode.NORMAL) }
    var selectedSubTab by remember { mutableStateOf("Recents") }
    var selectedCat by remember { mutableStateOf("All") }
    var selectedGender by remember { mutableStateOf("Male") }
    var nameField by remember { mutableStateOf("Altamash") }
    var composerText by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpecBg)
            .statusBarsPadding()
            .testTag("component_gallery_screen")
    ) {
        YukiPushedTopBar(title = "Component Gallery & Icons", onBack = onBack)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("component_gallery_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Text("Buttons, Pills & Toggles", fontFamily = NunitoFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SpecNavy)
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CoinPill(balance = "75", onClick = {})
                    FollowPill(isFollowing = followState, onClick = { followState = !followState })
                    VerifiedBadge()
                    OfficialTag()
                    Toggle(checked = toggleChecked, onCheckedChange = { toggleChecked = it })
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryButton("Confirm", PrimaryButtonVariant.CYAN, onClick = {}, modifier = Modifier.weight(1f))
                    PrimaryButton("Continue", PrimaryButtonVariant.PURPLE, onClick = {}, trailingIcon = YukiIconName.ARROW_RIGHT, modifier = Modifier.weight(1f))
                }
            }

            item {
                Text("HeaderTabs & CategoryChips", fontFamily = NunitoFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SpecNavy)
                HeaderTabs(
                    tabs = listOf("Recents" to "Recents", "I joined" to "I joined", "Following" to "Following"),
                    selected = selectedSubTab,
                    onSelect = { selectedSubTab = it }
                )
                CategoryChips(
                    items = listOf("All" to "All", "Friends" to "Friends", "PK" to "PK", "Music" to "Music", "Game" to "Game"),
                    selected = selectedCat,
                    onSelect = { selectedCat = it }
                )
            }

            item {
                Text("ModeCard & TagPill", fontFamily = NunitoFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SpecNavy)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RoomMode.gridModes.take(3).forEach { mode ->
                        ModeCard(
                            mode = mode,
                            selected = selectedMode == mode,
                            onClick = { selectedMode = mode },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TagPill("Friends", selected = true, onClick = {})
                    TagPill("Music", selected = false, onClick = {})
                    RoomTag("Friends")
                    RoomTag("Music")
                    RoomTag("Chats")
                    RoomTag("Official")
                }
            }

            item {
                Text("Onboarding Inputs & GenderCard", fontFamily = NunitoFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SpecNavy)
                Spacer(Modifier.height(6.dp))
                FloatingLabelField(
                    value = nameField,
                    onValueChange = { nameField = it },
                    label = "Your Name",
                    leadingIcon = YukiIconName.USER_OUTLINE
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Male", "Female", "Other").forEach { g ->
                        GenderCard(
                            label = g,
                            selected = selectedGender == g,
                            onClick = { selectedGender = g },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                SelectField(value = "18+", onClick = {})
            }

            item {
                Text("Chats & In-Room Previews", fontFamily = NunitoFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SpecNavy)
                Spacer(Modifier.height(6.dp))
                DateChip("Today, 9:24 PM")
                Spacer(Modifier.height(6.dp))
                SystemChip("You are now friends. Say hello! 💙")
                Spacer(Modifier.height(8.dp))
                Composer(
                    text = composerText,
                    onTextChange = { composerText = it },
                    onSend = { composerText = "" },
                    onMicClick = {},
                    onEmojiClick = {},
                    onGiftClick = {},
                    onToggleTray = {},
                    trayOpen = false
                )
            }

            item {
                Text("Dark In-Room Surface Preview", fontFamily = NunitoFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SpecNavy)
                Spacer(Modifier.height(6.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SpecRoomBg, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HostSeat(name = "ᶻ®Crocodile", avatarUrl = "", onClick = {})
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        SeatCircle(seat = VoiceRoomSeat(id = "0", seatIndex = 0), onClick = {})
                        SeatCircle(seat = VoiceRoomSeat(id = "1", seatIndex = 1, locked = true), onClick = {})
                    }
                    SystemNotice(text = "Welcome to 雪 YUKI Voice Room.")
                    LevelBadge(level = 2, starLevel = 3, vipTier = "V1", familyName = "FAMILY")
                }
            }

            item {
                Text("Icons Contact Sheet (Light & Dark)", fontFamily = NunitoFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SpecNavy)
                Spacer(Modifier.height(8.dp))
                val icons = YukiIconName.entries
                // Light sheet
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SpecBg,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SpecCardBorder),
                    modifier = Modifier.fillMaxWidth().testTag("icons_contact_sheet_light")
                ) {
                    FlowIconGrid(icons = icons, tintFallback = SpecNavy)
                }
                Spacer(Modifier.height(10.dp))
                // Dark sheet
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SpecRoomBg,
                    modifier = Modifier.fillMaxWidth().testTag("icons_contact_sheet_dark")
                ) {
                    FlowIconGrid(icons = icons, tintFallback = Color.White)
                }
            }
        }
    }
}

@Composable
private fun FlowIconGrid(
    icons: List<YukiIconName>,
    tintFallback: Color
) {
    val chunked = icons.chunked(8)
    Column(
        modifier = Modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        chunked.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                row.forEach { icon ->
                    AppIcon(
                        name = icon,
                        contentDescription = icon.name,
                        tint = tintFallback,
                        size = 24.dp
                    )
                }
                repeat(8 - row.size) {
                    Spacer(Modifier.size(24.dp))
                }
            }
        }
    }
}

package com.example.ui.screens.voiceroom

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*

enum class MemberListTab {
    ONLINE,
    MEMBERS
}

/**
 * R01–R03 Room Info Sheet + Tabbed Member List Sheet + Share Sheet (§3C, §6).
 * - Top-left 77×77dp cover protruding ~28dp above white 20dp-radius sheet.
 * - Category chip (Friends/Chats) + Advanced Room chip + ID + Copy icon + right Exp Today panel.
 * - Flat horizontal Owner/Admin strip (46dp circles, zero cards/borders, 68dp pitch).
 * - Side-by-side Online (n) & Members (n) stat cards opening the tabbed list sheet.
 * - Fans, Region (no horizontal dividers), Announcement, and pinned Follow/+ Join / Joined footer.
 */
@Composable
fun RoomInfoSheet(
    room: VoiceRoom,
    members: List<VoiceRoomMember>,
    seats: List<VoiceRoomSeat>,
    currentUserId: String,
    conversations: List<Conversation>,
    isFollowingRoom: Boolean = false,
    isJoinedMember: Boolean = false,
    onToggleFollowRoom: () -> Unit = {},
    onJoinMembership: () -> Unit = {},
    onLeaveMembership: () -> Unit = {},
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenUserProfile: (userId: String, displayName: String, avatarUrl: String) -> Unit,
    onShareToChat: (conversation: Conversation) -> Unit,
    onAdminInviteToSeat: (targetUid: String, targetName: String) -> Unit,
    onAdminMuteMember: (seatIndex: Int, muted: Boolean, targetName: String) -> Unit,
    onAdminRemoveFromSeat: (seatIndex: Int, targetName: String) -> Unit,
    onAdminToggleRole: (targetUid: String, makeAdmin: Boolean) -> Unit,
    onAdminKickBan: (targetUid: String, targetName: String, seatIndex: Int?) -> Unit,
    startWithMembersSheet: Boolean = false,
    initialMemberTab: MemberListTab = MemberListTab.ONLINE
) {
    val context = LocalContext.current
    val isAdmin = room.isAdmin(currentUserId)
    val isOwner = room.isOwner(currentUserId)
    val canEditRoom = isOwner || room.hasAdminPermission(currentUserId, AdminPermission.EDIT_ROOM)
    var showOnlineUsersSheet by remember(startWithMembersSheet) { mutableStateOf(startWithMembersSheet) }
    var activeMemberTab by remember(initialMemberTab) { mutableStateOf(initialMemberTab) }
    var showSharePicker by remember { mutableStateOf(false) }

    val onlineCount = members.size.coerceAtLeast(1)
    val persistentMemberCount = room.membersCount.coerceAtLeast(onlineCount)

    if (!showOnlineUsersSheet) {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                        color = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 28.dp)
                            .clickable(enabled = false) {}
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f, fill = false)
                                    .heightIn(max = 520.dp)
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 16.dp)
                                    .padding(top = 12.dp, bottom = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Top-right 34dp Gear (permission-gated) + Share buttons (48dp touch area)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Spacer(modifier = Modifier.width(92.dp))
                                    Spacer(modifier = Modifier.weight(1f))
                                    if (canEditRoom) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clickable {
                                                    onDismiss()
                                                    onOpenSettings()
                                                }
                                                .testTag("room_info_settings_button"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFFFAFAFB)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                AppIcon(
                                                    name = YukiIconName.SETTINGS_GEAR,
                                                    contentDescription = "Room Settings",
                                                    tint = SpecTextPrimaryDark,
                                                    size = 18.dp
                                                )
                                            }
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clickable { showSharePicker = true }
                                            .testTag("room_info_share_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFFAFAFB)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            AppIcon(
                                                name = YukiIconName.EXPORT_SHARE,
                                                contentDescription = "Share room",
                                                tint = SpecTextPrimaryDark,
                                                size = 18.dp
                                            )
                                        }
                                    }
                                }

                                // Title + Category Chip + Advanced Room + ID + Right-aligned Exp Today panel
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = room.title,
                                            fontFamily = FigtreeFontFamily,
                                            fontSize = 20.sp,
                                            lineHeight = 26.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = SpecTextPrimaryDark,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            val cat = room.categoryEnum()
                                            val chipBg = if (cat == RoomCategory.FRIENDS) SpecFriendsChipBg else SpecChatsChipBg
                                            val chipFg = if (cat == RoomCategory.FRIENDS) SpecFriendsChipFg else SpecChatsChipFg
                                            Surface(
                                                color = chipBg,
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = cat.displayLabel,
                                                    fontFamily = FigtreeFontFamily,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = chipFg,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                            Surface(
                                                color = Color(0xFFF8F9F9),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = "Advanced Room",
                                                    fontFamily = FigtreeFontFamily,
                                                    fontSize = 11.sp,
                                                    color = SpecTextMutedContrast,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .clickable {
                                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                    cm.setPrimaryClip(ClipData.newPlainText("Room ID", room.publicRoomId))
                                                    Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                                                }
                                                .padding(vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "ID: ${room.publicRoomId}",
                                                fontFamily = FigtreeFontFamily,
                                                fontSize = 11.sp,
                                                color = SpecTextMutedContrast
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            AppIcon(
                                                name = YukiIconName.COPY_OUTLINE,
                                                contentDescription = "Copy room ID",
                                                tint = SpecTextMutedContrast,
                                                size = 12.dp
                                            )
                                        }
                                    }

                                    // Right-aligned Level / Exp Today Panel (#F7FAFB)
                                    Surface(
                                        color = SpecExpPanelBg,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.width(102.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                CyanLevelDiamond(level = room.roomLevel, size = 18.dp)
                                                Text(
                                                    text = "Exp Today",
                                                    fontFamily = FigtreeFontFamily,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = SpecTextPrimaryDark
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(5.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFFE3EEF2))
                                            ) {
                                                val progress = (room.expToday.coerceIn(0, 1000) / 1000f).coerceAtLeast(0.18f)
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(progress)
                                                        .fillMaxHeight()
                                                        .clip(CircleShape)
                                                        .background(SpecPrimaryCyan)
                                                )
                                            }
                                        }
                                    }
                                }

                                // Flat horizontal Owner/Admin strip (§6: 46dp circles, NO wrapper cards/borders, 68dp pitch)
                                val rolePeople = remember(room.ownerId, room.ownerName, room.ownerAvatar, room.adminUids, members) {
                                    val list = mutableListOf<Triple<String, String, String>>()
                                    list += Triple(room.ownerId, room.ownerName.ifBlank { "Owner" }, room.ownerAvatar)
                                    room.adminUids.filter { it != room.ownerId }.forEach { uid ->
                                        val m = members.find { it.userId == uid }
                                        list += Triple(uid, m?.name ?: "Admin", m?.avatarUrl.orEmpty())
                                    }
                                    list
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rolePeople.forEachIndexed { idx, (uid, name, avatar) ->
                                        val itemIsOwner = idx == 0
                                        Column(
                                            modifier = Modifier
                                                .width(64.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable {
                                                    onDismiss()
                                                    onOpenUserProfile(uid, name, avatar)
                                                }
                                                .padding(vertical = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            YukiAvatar(
                                                imageUrl = avatar,
                                                name = name,
                                                size = 46.dp
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = name,
                                                fontFamily = FigtreeFontFamily,
                                                fontSize = 11.sp,
                                                color = SpecTextPrimaryDark,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Surface(
                                                color = if (itemIsOwner) SpecOwnerBg else SpecAdminBg,
                                                shape = CircleShape
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                ) {
                                                    if (itemIsOwner) {
                                                        AppIcon(
                                                            name = YukiIconName.OWNER_PERSON_KEY,
                                                            contentDescription = null,
                                                            tint = SpecOwnerFg,
                                                            size = 9.dp
                                                        )
                                                    }
                                                    Text(
                                                        text = if (itemIsOwner) "Owner" else "Admin",
                                                        fontFamily = FigtreeFontFamily,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = if (itemIsOwner) SpecOwnerFg else SpecAdminFg
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Side-by-side Online (n) & Members (n) stat cards (equal weight, 9.dp gap)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                                ) {
                                    // Online card (#F1FBF0 -> #2EA874)
                                    Surface(
                                        color = SpecOnlineBg,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                activeMemberTab = MemberListTab.ONLINE
                                                showOnlineUsersSheet = true
                                            }
                                            .testTag("room_info_online_row")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Online ($onlineCount)",
                                                fontFamily = FigtreeFontFamily,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = SpecOnlineFg,
                                                modifier = Modifier.weight(1f)
                                            )
                                            AppIcon(
                                                name = YukiIconName.CHEVRON_RIGHT,
                                                contentDescription = "Open Online members",
                                                tint = SpecOnlineFg,
                                                size = 13.dp
                                            )
                                        }
                                    }

                                    // Members card (#FFF6ED -> #D9812F)
                                    Surface(
                                        color = SpecMembersBg,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                activeMemberTab = MemberListTab.MEMBERS
                                                showOnlineUsersSheet = true
                                            }
                                            .testTag("room_info_members_row")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Members ($persistentMemberCount)",
                                                fontFamily = FigtreeFontFamily,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = SpecMembersFg,
                                                modifier = Modifier.weight(1f)
                                            )
                                            AppIcon(
                                                name = YukiIconName.CHEVRON_RIGHT,
                                                contentDescription = "Open Room members",
                                                tint = SpecMembersFg,
                                                size = 13.dp
                                            )
                                        }
                                    }
                                }

                                // Fans & Region (no horizontal dividers)
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Fans",
                                            fontFamily = FigtreeFontFamily,
                                            fontSize = 13.sp,
                                            color = SpecTextMutedContrast,
                                            modifier = Modifier.width(86.dp)
                                        )
                                        Text(
                                            text = room.fansCount.toString(),
                                            fontFamily = FigtreeFontFamily,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFF2E2D36)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Region",
                                            fontFamily = FigtreeFontFamily,
                                            fontSize = 13.sp,
                                            color = SpecTextMutedContrast,
                                            modifier = Modifier.width(86.dp)
                                        )
                                        Text(
                                            text = room.region.ifBlank { "Global" },
                                            fontFamily = FigtreeFontFamily,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFF2E2D36)
                                        )
                                    }
                                }

                                // Announcement
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Announcement",
                                        fontFamily = FigtreeFontFamily,
                                        fontSize = 13.sp,
                                        color = SpecTextMutedContrast
                                    )
                                    Text(
                                        text = room.announcement.ifBlank { "No announcement yet." },
                                        fontFamily = FigtreeFontFamily,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp,
                                        color = Color(0xFF2E2D36)
                                    )
                                }
                            }

                            // Pinned Footer Action Bar (h=39dp + safe padding)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isJoinedMember || isOwner) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFF6F7FA))
                                            .clickable(enabled = !isOwner, onClick = onLeaveMembership)
                                            .testTag("room_info_joined_footer"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Joined",
                                            fontFamily = FigtreeFontFamily,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF66666F)
                                        )
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = onToggleFollowRoom,
                                        shape = CircleShape,
                                        border = BorderStroke(1.5.dp, SpecPrimaryCyan),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .testTag("room_info_follow_button")
                                    ) {
                                        Text(
                                            text = if (isFollowingRoom) "Following" else "Follow",
                                            fontFamily = FigtreeFontFamily,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SpecPrimaryCyan
                                        )
                                    }
                                    Button(
                                        onClick = onJoinMembership,
                                        shape = CircleShape,
                                        colors = ButtonDefaults.buttonColors(containerColor = SpecPrimaryCyan),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .testTag("room_info_join_button")
                                    ) {
                                        Text(
                                            text = "+ Join",
                                            fontFamily = FigtreeFontFamily,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Overlapping 77×77dp square rounded-14dp cover protruding ~28dp above sheet edge
                    Box(
                        modifier = Modifier
                            .padding(start = 18.dp)
                            .size(77.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .border(2.dp, Color.White, RoundedCornerShape(14.dp))
                    ) {
                        YukiCoverImage(
                            imageUrl = room.coverUrl,
                            contentDescription = "${room.title} cover",
                            size = 77.dp,
                            cornerRadius = 14.dp
                        )
                    }
                }
            }
        }
    }

    if (showOnlineUsersSheet) {
        OnlineUsersSheet(
            room = room,
            members = members,
            seats = seats,
            currentUserId = currentUserId,
            isAdmin = isAdmin,
            isOwner = isOwner,
            initialTab = activeMemberTab,
            onDismiss = {
                showOnlineUsersSheet = false
                if (startWithMembersSheet) onDismiss()
            },
            onOpenProfile = { m ->
                showOnlineUsersSheet = false
                onDismiss()
                onOpenUserProfile(m.userId, m.name, m.avatarUrl)
            },
            onInviteToSeat = onAdminInviteToSeat,
            onMuteSpeaker = onAdminMuteMember,
            onRemoveFromSeat = onAdminRemoveFromSeat,
            onToggleAdmin = onAdminToggleRole,
            onKickBan = onAdminKickBan
        )
    }

    if (showSharePicker) {
        SpecBottomSheet(onDismiss = { showSharePicker = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Share Voice Room",
                    fontFamily = FigtreeFontFamily,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecTextPrimaryDark
                )
                PrimaryButton(
                    text = "Share via System Sheet",
                    variant = PrimaryButtonVariant.CYAN,
                    trailingIcon = YukiIconName.EXPORT_SHARE,
                    onClick = {
                        val shareText = "Join me in \"${room.title}\" on 雪 YUKI Voice Rooms!\nRoom ID: ${room.publicRoomId}\nyuki://voiceroom/${room.id}"
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share Voice Room"))
                        showSharePicker = false
                    }
                )
                HorizontalDivider(color = SpecDivider, thickness = 0.5.dp)
                Text(
                    text = "Send to a YUKI Chat",
                    fontFamily = FigtreeFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SpecTextPrimaryDark
                )
                if (conversations.isEmpty()) {
                    Text(
                        text = "No active chats yet. Start a chat to invite friends in-app.",
                        fontFamily = FigtreeFontFamily,
                        fontSize = 12.sp,
                        color = SpecTextMutedContrast
                    )
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 220.dp)) {
                        items(conversations, key = { it.id }) { conv ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onShareToChat(conv)
                                        showSharePicker = false
                                    }
                                    .padding(vertical = 6.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                YukiAvatar(imageUrl = conv.avatarUrl, name = conv.title, size = 38.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = conv.title,
                                    fontFamily = FigtreeFontFamily,
                                    fontSize = 15.sp,
                                    color = SpecTextPrimaryDark,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Send",
                                    fontFamily = FigtreeFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SpecPrimaryCyan
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnlineUsersSheet(
    room: VoiceRoom,
    members: List<VoiceRoomMember>,
    seats: List<VoiceRoomSeat>,
    currentUserId: String,
    isAdmin: Boolean,
    isOwner: Boolean,
    initialTab: MemberListTab,
    onDismiss: () -> Unit,
    onOpenProfile: (VoiceRoomMember) -> Unit,
    onInviteToSeat: (String, String) -> Unit,
    onMuteSpeaker: (Int, Boolean, String) -> Unit,
    onRemoveFromSeat: (Int, String) -> Unit,
    onToggleAdmin: (String, Boolean) -> Unit,
    onKickBan: (String, String, Int?) -> Unit
) {
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
    var searchQuery by remember { mutableStateOf("") }
    var adminFilterMode by remember { mutableStateOf(false) }
    var selectedManageMember by remember { mutableStateOf<VoiceRoomMember?>(null) }

    val filteredMembers = remember(members, searchQuery, adminFilterMode, room.ownerId, room.adminUids, selectedTab) {
        val q = searchQuery.trim()
        members.filter { m ->
            val matchesTab = if (selectedTab == MemberListTab.ONLINE) m.active else true
            val matchesQuery = q.isBlank() ||
                m.name.contains(q, ignoreCase = true) ||
                m.userId.contains(q, ignoreCase = true)
            val matchesAdminFilter = !adminFilterMode ||
                m.userId == room.ownerId ||
                m.userId in room.adminUids
            matchesTab && matchesQuery && matchesAdminFilter
        }
    }

    SpecBottomSheet(onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val onlineCount = members.count { it.active }
                    val totalCount = room.membersCount.coerceAtLeast(members.size)
                    listOf(
                        MemberListTab.ONLINE to "Online ($onlineCount)",
                        MemberListTab.MEMBERS to "Members ($totalCount)"
                    ).forEach { (tab, label) ->
                        val active = selectedTab == tab
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedTab = tab }
                                .padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = label,
                                fontFamily = FigtreeFontFamily,
                                fontSize = 17.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) SpecTextPrimaryDark else SpecTextMutedContrast
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .width(36.dp)
                                    .height(2.5.dp)
                                    .background(if (active) SpecPrimaryCyan else Color.Transparent, CircleShape)
                            )
                        }
                    }
                }
                if (isAdmin) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { adminFilterMode = !adminFilterMode },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (adminFilterMode) SpecCyanSoft else SpecBgAlt),
                            contentAlignment = Alignment.Center
                        ) {
                            AppIcon(
                                name = YukiIconName.ADMIN_PERSON_GEAR,
                                contentDescription = "Filter or manage admins",
                                tint = if (adminFilterMode) SpecPrimaryCyan else SpecTextPrimaryDark,
                                size = 18.dp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            YukiSearchField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = "Search Nickname or ID"
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredMembers.isEmpty()) {
                YukiEmptyState(
                    message = "No results",
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                ) {
                    items(filteredMembers, key = { it.userId }) { member ->
                        val seat = seats.find { it.occupantId == member.userId }
                        val memberIsOwner = member.userId == room.ownerId
                        val memberIsAdmin = member.userId in room.adminUids
                        val canManage = isAdmin && !memberIsOwner && member.userId != currentUserId

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 60.dp)
                                .clickable {
                                    if (canManage) selectedManageMember = member else onOpenProfile(member)
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            YukiAvatar(
                                imageUrl = member.avatarUrl,
                                name = member.name,
                                size = 44.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = member.name,
                                        fontFamily = FigtreeFontFamily,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = SpecTextPrimaryDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (memberIsOwner) {
                                        Surface(color = SpecOwnerBg, shape = CircleShape) {
                                            Text(
                                                text = "Owner",
                                                fontFamily = FigtreeFontFamily,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = SpecOwnerFg,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    } else if (memberIsAdmin) {
                                        Surface(color = SpecAdminBg, shape = CircleShape) {
                                            Text(
                                                text = "Admin",
                                                fontFamily = FigtreeFontFamily,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = SpecAdminFg,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = if (seat != null) "Speaking on stage" else "Listener",
                                    fontFamily = FigtreeFontFamily,
                                    fontSize = 12.sp,
                                    color = SpecTextMutedContrast
                                )
                            }
                            if (canManage) {
                                AppIcon(
                                    name = YukiIconName.MORE_HORIZ,
                                    contentDescription = "Manage member",
                                    tint = SpecTextMutedContrast,
                                    size = 20.dp
                                )
                            }
                        }
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = SpecDivider,
                            modifier = Modifier.padding(start = 56.dp)
                        )
                    }
                }
            }
        }
    }

    selectedManageMember?.let { target ->
        val seat = seats.find { it.occupantId == target.userId }
        val targetIsAdmin = target.userId in room.adminUids
        SpecBottomSheet(onDismiss = { selectedManageMember = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    YukiAvatar(imageUrl = target.avatarUrl, name = target.name, size = 44.dp)
                    Column {
                        Text(
                            text = target.name,
                            fontFamily = FigtreeFontFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = SpecTextPrimaryDark
                        )
                        Text(
                            text = if (seat != null) "Speaking on stage" else "In audience",
                            fontFamily = FigtreeFontFamily,
                            fontSize = 12.sp,
                            color = SpecTextMutedContrast
                        )
                    }
                }

                YukiSettingsGroup {
                    YukiSettingsRow(
                        label = "View Profile",
                        icon = YukiIconName.USER_OUTLINE,
                        showDivider = true,
                        onClick = {
                            selectedManageMember = null
                            onOpenProfile(target)
                        }
                    )
                    if (seat == null) {
                        YukiSettingsRow(
                            label = "Invite to Speaker Seat",
                            icon = YukiIconName.MIC_FILLED,
                            labelColor = SpecPrimaryCyan,
                            showDivider = true,
                            onClick = {
                                onInviteToSeat(target.userId, target.name)
                                selectedManageMember = null
                            }
                        )
                    } else {
                        YukiSettingsRow(
                            label = if (seat.mutedByAdmin) "Unmute Speaker" else "Mute Speaker",
                            icon = if (seat.mutedByAdmin) YukiIconName.MIC_FILLED else YukiIconName.MIC_OFF,
                            showDivider = true,
                            onClick = {
                                onMuteSpeaker(seat.seatIndex, !seat.mutedByAdmin, target.name)
                                selectedManageMember = null
                            }
                        )
                        YukiSettingsRow(
                            label = "Move to Listener",
                            icon = YukiIconName.PERSON_REMOVE,
                            labelColor = SpecMembersFg,
                            showDivider = true,
                            onClick = {
                                onRemoveFromSeat(seat.seatIndex, target.name)
                                selectedManageMember = null
                            }
                        )
                    }
                    if (isOwner) {
                        YukiSettingsRow(
                            label = if (targetIsAdmin) "Remove Room Admin" else "Grant Room Admin",
                            icon = YukiIconName.ADMIN_PERSON_GEAR,
                            labelColor = SpecPrimaryCyan,
                            showDivider = true,
                            onClick = {
                                onToggleAdmin(target.userId, !targetIsAdmin)
                                selectedManageMember = null
                            }
                        )
                    }
                    YukiSettingsRow(
                        label = "Kick & Ban from Room",
                        icon = YukiIconName.BLOCK_CIRCLE,
                        labelColor = SpecBadgeRed,
                        showChevron = false,
                        onClick = {
                            onKickBan(target.userId, target.name, seat?.seatIndex)
                            selectedManageMember = null
                        }
                    )
                }
            }
        }
    }
}

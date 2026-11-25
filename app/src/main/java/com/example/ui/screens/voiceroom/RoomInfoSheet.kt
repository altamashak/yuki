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
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*

/**
 * S11 (Light Bottom Sheet with overlapping 76dp cover) + Online Users Sheet + Share Sheet
 */
@Composable
fun RoomInfoSheet(
    room: VoiceRoom,
    members: List<VoiceRoomMember>,
    seats: List<VoiceRoomSeat>,
    currentUserId: String,
    conversations: List<Conversation>,
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenUserProfile: (userId: String, displayName: String, avatarUrl: String) -> Unit,
    onShareToChat: (conversation: Conversation) -> Unit,
    onAdminInviteToSeat: (targetUid: String, targetName: String) -> Unit,
    onAdminMuteMember: (seatIndex: Int, muted: Boolean, targetName: String) -> Unit,
    onAdminRemoveFromSeat: (seatIndex: Int, targetName: String) -> Unit,
    onAdminToggleRole: (targetUid: String, makeAdmin: Boolean) -> Unit,
    onAdminKickBan: (targetUid: String, targetName: String, seatIndex: Int?) -> Unit,
    startWithMembersSheet: Boolean = false
) {
    val context = LocalContext.current
    val isAdmin = room.isAdmin(currentUserId)
    val isOwner = room.isOwner(currentUserId)
    var showOnlineUsersSheet by remember(startWithMembersSheet) {
        mutableStateOf(startWithMembersSheet)
    }
    var showSharePicker by remember { mutableStateOf(false) }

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
                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                        color = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 25.dp)
                            .clickable(enabled = false) {}
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp)
                                .padding(top = 12.dp, bottom = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Top-right 40dp circular Shell buttons (Settings + Share)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Spacer(modifier = Modifier.width(88.dp))
                                Spacer(modifier = Modifier.weight(1f))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isAdmin) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .clickable {
                                                    onDismiss()
                                                    onOpenSettings()
                                                }
                                                .testTag("room_info_settings_button"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(SpecBgAlt),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                AppIcon(
                                                    name = YukiIconName.SETTINGS_GEAR,
                                                    contentDescription = "Room Settings",
                                                    tint = SpecNavy,
                                                    size = 18.dp
                                                )
                                            }
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .clickable { showSharePicker = true }
                                            .testTag("room_info_share_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(SpecBgAlt),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            AppIcon(
                                                name = YukiIconName.EXPORT_SHARE,
                                                contentDescription = "Share room",
                                                tint = SpecNavy,
                                                size = 18.dp
                                            )
                                        }
                                    }
                                }
                            }

                            // Title + ID + Copy
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = room.title,
                                    fontFamily = NunitoFontFamily,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SpecNavy,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText("Room ID", room.publicRoomId))
                                            Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                                        }
                                        .padding(vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "ID: ${room.publicRoomId}",
                                        fontFamily = PoppinsFontFamily,
                                        fontSize = 12.sp,
                                        color = SpecSlate
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    AppIcon(
                                        name = YukiIconName.COPY_OUTLINE,
                                        contentDescription = "Copy room ID",
                                        tint = SpecCyan,
                                        size = 14.dp
                                    )
                                }
                            }

                            // Owner Row with LaurelWingAvatarFrame
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        onDismiss()
                                        onOpenUserProfile(room.ownerId, room.ownerName, room.ownerAvatar)
                                    }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LaurelWingAvatarFrame(
                                    avatarUrl = room.ownerAvatar,
                                    name = room.ownerName,
                                    avatarSize = 40.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = room.ownerName,
                                        fontFamily = PoppinsFontFamily,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SpecNavy,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Room Owner",
                                        fontFamily = PoppinsFontFamily,
                                        fontSize = 12.sp,
                                        color = SpecSlate
                                    )
                                }
                                Surface(
                                    color = Color(0x1FFF9500),
                                    shape = CircleShape
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        AppIcon(
                                            name = YukiIconName.USER_OUTLINE,
                                            contentDescription = null,
                                            tint = SpecOrange,
                                            size = 12.dp
                                        )
                                        Text(
                                            text = "Owner",
                                            fontFamily = PoppinsFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = SpecOrange
                                        )
                                    }
                                }
                            }

                            // S11 Mint-to-white Online Card (#EEF9F1)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(SpecOnlineCardGradient)
                                    .border(1.dp, Color(0xFFD5EEDD), RoundedCornerShape(14.dp))
                                    .clickable { showOnlineUsersSheet = true }
                                    .padding(horizontal = 14.dp, vertical = 14.dp)
                                    .testTag("room_info_online_row")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Online",
                                        fontFamily = PoppinsFontFamily,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SpecNavy,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${members.size.coerceAtLeast(1)}",
                                        fontFamily = NunitoFontFamily,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SpecOnline
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    AppIcon(
                                        name = YukiIconName.CHEVRON_RIGHT,
                                        contentDescription = "View online users",
                                        tint = SpecSlate,
                                        size = 14.dp
                                    )
                                }
                            }

                            // Announcement Section
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SpecBgAlt,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Announcement",
                                        fontFamily = PoppinsFontFamily,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SpecNavy
                                    )
                                    if (room.announcement.isBlank()) {
                                        Text(
                                            text = "No announcement yet",
                                            fontFamily = PoppinsFontFamily,
                                            fontSize = 13.sp,
                                            color = SpecSlate
                                        )
                                        if (isAdmin) {
                                            Text(
                                                text = "Add announcement",
                                                fontFamily = PoppinsFontFamily,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = SpecCyan,
                                                modifier = Modifier
                                                    .clickable {
                                                        onDismiss()
                                                        onOpenSettings()
                                                    }
                                                    .padding(vertical = 2.dp)
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = room.announcement,
                                            fontFamily = PoppinsFontFamily,
                                            fontSize = 13.sp,
                                            color = SpecNavy
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Overlapping 76dp cover protruding -25dp above sheet edge
                    Box(
                        modifier = Modifier
                            .padding(start = 18.dp)
                            .size(76.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .border(2.dp, Color.White, RoundedCornerShape(16.dp))
                    ) {
                        YukiCoverImage(
                            imageUrl = room.coverUrl,
                            contentDescription = "${room.title} cover",
                            size = 76.dp,
                            cornerRadius = 16.dp
                        )
                    }
                }
            }
        }
    }

    // Online Users Sheet
    if (showOnlineUsersSheet) {
        OnlineUsersSheet(
            room = room,
            members = members,
            seats = seats,
            currentUserId = currentUserId,
            isAdmin = isAdmin,
            isOwner = isOwner,
            onDismiss = {
                showOnlineUsersSheet = false
                if (startWithMembersSheet) {
                    onDismiss()
                }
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

    // Share Sheet (System Share + In-app Share to YUKI Chats)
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
                    fontFamily = NunitoFontFamily,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecNavy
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
                    fontFamily = PoppinsFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SpecNavy
                )
                if (conversations.isEmpty()) {
                    Text(
                        text = "No active chats yet. Start a chat to invite friends in-app.",
                        fontFamily = PoppinsFontFamily,
                        fontSize = 12.sp,
                        color = SpecSlate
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
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 15.sp,
                                    color = SpecNavy,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Send",
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SpecCyan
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
    onDismiss: () -> Unit,
    onOpenProfile: (VoiceRoomMember) -> Unit,
    onInviteToSeat: (String, String) -> Unit,
    onMuteSpeaker: (Int, Boolean, String) -> Unit,
    onRemoveFromSeat: (Int, String) -> Unit,
    onToggleAdmin: (String, Boolean) -> Unit,
    onKickBan: (String, String, Int?) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var adminFilterMode by remember { mutableStateOf(false) }
    var selectedManageMember by remember { mutableStateOf<VoiceRoomMember?>(null) }

    val filteredMembers = remember(members, searchQuery, adminFilterMode, room.ownerId, room.adminUids) {
        val q = searchQuery.trim()
        members.filter { m ->
            val matchesQuery = q.isBlank() ||
                m.name.contains(q, ignoreCase = true) ||
                m.userId.contains(q, ignoreCase = true)
            val matchesAdminFilter = !adminFilterMode ||
                m.userId == room.ownerId ||
                m.userId in room.adminUids
            matchesQuery && matchesAdminFilter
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
                Text(
                    text = "Online ${members.size}",
                    fontFamily = NunitoFontFamily,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecNavy,
                    modifier = Modifier.weight(1f)
                )
                if (isAdmin) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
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
                                tint = if (adminFilterMode) SpecCyan else SpecNavy,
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
                                    if (canManage) {
                                        selectedManageMember = member
                                    } else {
                                        onOpenProfile(member)
                                    }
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
                                        fontFamily = PoppinsFontFamily,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = SpecNavy,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (memberIsOwner) {
                                        Surface(
                                            color = Color(0x1FFF9500),
                                            shape = CircleShape
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                AppIcon(
                                                    name = YukiIconName.MIC_FILLED,
                                                    contentDescription = null,
                                                    tint = SpecOrange,
                                                    size = 10.dp
                                                )
                                                Text(
                                                    text = "Owner",
                                                    fontFamily = PoppinsFontFamily,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = SpecOrange
                                                )
                                            }
                                        }
                                    } else if (memberIsAdmin) {
                                        Surface(
                                            color = SpecCyanSoft,
                                            shape = CircleShape
                                        ) {
                                            Text(
                                                text = "Admin",
                                                fontFamily = PoppinsFontFamily,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = SpecCyan,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = if (seat != null) "Seat #${seat.seatIndex + 1}" else "Listener",
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 12.sp,
                                    color = SpecSlate
                                )
                            }
                            if (canManage) {
                                AppIcon(
                                    name = YukiIconName.MORE_HORIZ,
                                    contentDescription = "Manage member",
                                    tint = SpecSlate,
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
                            fontFamily = NunitoFontFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = SpecNavy
                        )
                        Text(
                            text = if (seat != null) "Speaking on Seat #${seat.seatIndex + 1}" else "In audience",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 12.sp,
                            color = SpecSlate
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
                            labelColor = SpecCyan,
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
                            labelColor = SpecOrange,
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
                            labelColor = SpecCyan,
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
                        labelColor = SpecRed,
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

package com.example.ui.screens.voiceroom

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.YukiShowcaseSeeds
import com.example.model.AdminPermission
import com.example.model.VoiceRoom
import com.example.model.VoiceRoomMember
import com.example.ui.components.*
import com.example.ui.theme.*

/**
 * S13 — Admins Management Screen ("Admins (4/4)" + "ADD" action + Admin pill + badge rows)
 * S14 — Select Admin Modal/Sheet ("Cancel | Select Admin | Confirm", search field, radio select list)
 */
@Composable
fun AdminsScreen(
    room: VoiceRoom,
    members: List<VoiceRoomMember>,
    isOwner: Boolean,
    onToggleAdmin: (uid: String, makeAdmin: Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onUpdateAdminPermissions: (uid: String, Set<AdminPermission>) -> Unit = { _, _ -> }
) {
    BackHandler(onBack = onBack)

    var showSelectAdminSheet by remember { mutableStateOf(false) }
    var removedSeedIds by remember { mutableStateOf(setOf<String>()) }
    var addedSeedCandidates by remember { mutableStateOf(listOf<YukiShowcaseSeeds.AdminCandidateSeed>()) }
    var menuTarget by remember { mutableStateOf<YukiShowcaseSeeds.AdminCandidateSeed?>(null) }
    var permissionEditTarget by remember { mutableStateOf<YukiShowcaseSeeds.AdminCandidateSeed?>(null) }

    val liveAdmins = remember(members, room.adminUids) {
        members.filter { it.userId in room.adminUids }.map { m ->
            YukiShowcaseSeeds.AdminCandidateSeed(
                id = m.userId,
                name = m.name,
                avatarUrl = m.avatarUrl,
                gender = "Male",
                level = 4,
                starLevel = 3,
                vipTier = "V1",
                medals = listOf(0, 1),
                hasGoldFrame = m.userId in room.invitedSeatUids
            )
        }
    }

    val displayedAdmins = remember(liveAdmins, addedSeedCandidates, removedSeedIds) {
        val base = if (liveAdmins.isNotEmpty()) {
            liveAdmins + addedSeedCandidates
        } else {
            (YukiShowcaseSeeds.seedAdminsCurrent + addedSeedCandidates)
                .distinctBy { it.id }
                .filterNot { it.id in removedSeedIds }
        }
        base.take(4)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpecBg)
            .navigationBarsPadding()
    ) {
        YukiPushedTopBar(
            title = "Admins (${displayedAdmins.size}/4)",
            onBack = onBack,
            trailingContent = {
                Text(
                    text = "ADD",
                    fontFamily = PoppinsFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = SpecCyan,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { showSelectAdminSheet = true }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("admins_add_button")
                )
            }
        )

        if (displayedAdmins.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                EmptyState(
                    message = "No room admins assigned yet",
                    actionLabel = "Add Admin",
                    onAction = { showSelectAdminSheet = true }
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(displayedAdmins, key = { it.id }) { admin ->
                    Box {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 68.dp)
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .testTag("admin_row_${admin.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (admin.hasGoldFrame) {
                                    LaurelWingAvatarFrame(
                                        avatarUrl = admin.avatarUrl,
                                        name = admin.name,
                                        avatarSize = 46.dp
                                    )
                                } else {
                                    YukiAvatar(
                                        imageUrl = admin.avatarUrl,
                                        name = admin.name,
                                        size = 46.dp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = SpecAdminAmber
                                    ) {
                                        Text(
                                            text = "ADMIN",
                                            fontFamily = PoppinsFontFamily,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                    Text(
                                        text = admin.name,
                                        fontFamily = PoppinsFontFamily,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = SpecNavy,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    AppIcon(
                                        name = if (admin.gender.equals("Female", ignoreCase = true)) {
                                            YukiIconName.GENDER_FEMALE
                                        } else {
                                            YukiIconName.GENDER_MALE
                                        },
                                        contentDescription = admin.gender,
                                        tint = if (admin.gender.equals("Female", ignoreCase = true)) {
                                            Color(0xFFF472B6)
                                        } else {
                                            Color(0xFF3B82F6)
                                        },
                                        size = 14.dp
                                    )
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    HexLevelBadge(level = admin.level, size = 18.dp)
                                    StarLevelBadge(star = admin.starLevel)
                                    MedalRow(medals = admin.medals, size = 18.dp)
                                }
                            }

                            IconButton(
                                onClick = { menuTarget = admin },
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("admin_more_${admin.id}")
                            ) {
                                AppIcon(
                                    name = YukiIconName.MORE_HORIZ,
                                    contentDescription = "Admin actions",
                                    tint = SpecLavGrey,
                                    size = 18.dp
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = menuTarget?.id == admin.id,
                            onDismissRequest = { menuTarget = null },
                            containerColor = Color.White
                        ) {
                            if (isOwner) {
                                DropdownMenuItem(
                                    text = { Text("Permissions", fontFamily = FigtreeFontFamily, color = SpecTextPrimaryDark) },
                                    leadingIcon = {
                                        AppIcon(YukiIconName.ADMIN_PERSON_GEAR, contentDescription = null, tint = SpecPrimaryCyan, size = 18.dp)
                                    },
                                    onClick = {
                                        menuTarget = null
                                        permissionEditTarget = admin
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Remove Admin", fontFamily = FigtreeFontFamily, color = SpecBadgeRed) },
                                    leadingIcon = {
                                        AppIcon(YukiIconName.PERSON_REMOVE, contentDescription = null, tint = SpecBadgeRed, size = 18.dp)
                                    },
                                    onClick = {
                                        menuTarget = null
                                        if (admin.id.startsWith("adm_") || admin.id.startsWith("cand_")) {
                                            removedSeedIds = removedSeedIds + admin.id
                                            addedSeedCandidates = addedSeedCandidates.filterNot { it.id == admin.id }
                                        } else {
                                            onToggleAdmin(admin.id, false)
                                        }
                                    }
                                )
                            }
                        }
                    }
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = SpecCardBorder,
                        modifier = Modifier.padding(start = 74.dp, end = 16.dp)
                    )
                }
            }
        }
    }

    if (showSelectAdminSheet) {
        val candidatePool = remember(members, displayedAdmins) {
            val existingIds = displayedAdmins.map { it.id }.toSet()
            val liveCandidates = members
                .filter { it.userId !in existingIds && it.userId != room.ownerId }
                .map { m ->
                    YukiShowcaseSeeds.AdminCandidateSeed(
                        id = m.userId,
                        name = m.name,
                        avatarUrl = m.avatarUrl,
                        gender = "Male",
                        level = 3,
                        starLevel = 2,
                        vipTier = "V1",
                        medals = listOf(0)
                    )
                }
            val seedCandidates = YukiShowcaseSeeds.seedAdminCandidates.filterNot { it.id in existingIds }
            (liveCandidates + seedCandidates).distinctBy { it.id }
        }

        SelectAdminSheet(
            candidates = candidatePool,
            onConfirm = { chosen ->
                if (!chosen.id.startsWith("cand_") && !chosen.id.startsWith("adm_")) {
                    onToggleAdmin(chosen.id, true)
                } else {
                    addedSeedCandidates = addedSeedCandidates + chosen
                    removedSeedIds = removedSeedIds - chosen.id
                }
                showSelectAdminSheet = false
            },
            onDismiss = { showSelectAdminSheet = false }
        )
    }

    permissionEditTarget?.let { target ->
        var currentPerms by remember(target.id, room.adminPermissions) {
            mutableStateOf(room.permissionsFor(target.id))
        }
        SpecBottomSheet(onDismiss = { permissionEditTarget = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${target.name} Permissions",
                    fontFamily = FigtreeFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecTextPrimaryDark
                )
                AdminPermission.entries.forEach { perm ->
                    val enabled = perm in currentPerms
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable {
                                currentPerms = if (enabled) currentPerms - perm else currentPerms + perm
                                onUpdateAdminPermissions(target.id, currentPerms)
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = perm.label,
                            fontFamily = FigtreeFontFamily,
                            fontSize = 14.sp,
                            color = SpecTextPrimaryDark,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = enabled,
                            onCheckedChange = { checked ->
                                currentPerms = if (checked) currentPerms + perm else currentPerms - perm
                                onUpdateAdminPermissions(target.id, currentPerms)
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = SpecPrimaryCyan)
                        )
                    }
                }
            }
        }
    }
}

/**
 * S14 — Select Admin Sheet/Dialog
 * White sheet: Cancel | Select Admin | Confirm (#B8BDC9 disabled -> SpecCyan active),
 * #F6F6FB search pill, candidate rows with 48dp avatar + VIP shield + level + star + medals + 20dp radio circle.
 */
@Composable
fun SelectAdminSheet(
    candidates: List<YukiShowcaseSeeds.AdminCandidateSeed>,
    onConfirm: (YukiShowcaseSeeds.AdminCandidateSeed) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCandidateId by remember { mutableStateOf<String?>(null) }

    val filtered = remember(candidates, query) {
        val q = query.trim()
        if (q.isBlank()) candidates
        else candidates.filter { it.name.contains(q, ignoreCase = true) || it.id.contains(q, ignoreCase = true) }
    }
    val chosen = filtered.find { it.id == selectedCandidateId } ?: candidates.find { it.id == selectedCandidateId }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Scrim)
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                color = SpecBg,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(0.88f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                ) {
                    // Header: Cancel | Select Admin | Confirm
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Cancel",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 15.sp,
                            color = SpecNavy,
                            modifier = Modifier
                                .clickable(onClick = onDismiss)
                                .padding(vertical = 6.dp)
                                .testTag("select_admin_cancel")
                        )
                        Text(
                            text = "Select Admin",
                            fontFamily = NunitoFontFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = SpecNavy
                        )
                        Text(
                            text = "Confirm",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (chosen != null) SpecCyan else Color(0xFFB8BDC9),
                            modifier = Modifier
                                .clickable(enabled = chosen != null) {
                                    chosen?.let(onConfirm)
                                }
                                .padding(vertical = 6.dp)
                                .testTag("select_admin_confirm")
                        )
                    }

                    // #F6F6FB search pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .height(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFF6F6FB))
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIcon(
                            name = YukiIconName.SEARCH,
                            contentDescription = null,
                            tint = Color(0xFFC5C7D4),
                            size = 18.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (query.isEmpty()) {
                                Text(
                                    text = "Search Nickname or ID",
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 14.sp,
                                    color = SpecLavGrey
                                )
                            }
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                textStyle = YukiThemeTokens.typography.body14.copy(color = SpecNavy),
                                cursorBrush = SolidColor(SpecCyan),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("select_admin_search_input")
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(filtered, key = { it.id }) { candidate ->
                            val isSelected = selectedCandidateId == candidate.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 66.dp)
                                    .clickable { selectedCandidateId = candidate.id }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .testTag("select_admin_candidate_${candidate.id}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                YukiAvatar(
                                    imageUrl = candidate.avatarUrl,
                                    name = candidate.name,
                                    size = 48.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = candidate.name,
                                        fontFamily = PoppinsFontFamily,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = SpecNavy,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        VipShieldBadge(tier = candidate.vipTier)
                                        HexLevelBadge(level = candidate.level, size = 18.dp)
                                        StarLevelBadge(star = candidate.starLevel)
                                        MedalRow(medals = candidate.medals, size = 18.dp)
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                AppIcon(
                                    name = if (isSelected) YukiIconName.RADIO_CHECKED else YukiIconName.RADIO_UNCHECKED,
                                    contentDescription = if (isSelected) "Selected" else "Select",
                                    tint = if (isSelected) SpecCyan else Color(0xFF9EA2B8),
                                    size = 20.dp
                                )
                            }
                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = SpecCardBorder,
                                modifier = Modifier.padding(start = 76.dp, end = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class YukiDimens(
    val screenMargin: Dp = 16.dp,
    val feedCardMargin: Dp = 11.dp,
    val sectionGap: Dp = 16.dp,
    val groupedGap: Dp = 12.dp,
    val appBarHeight: Dp = 56.dp,
    val topBarActionTouch: Dp = 44.dp,
    val minTouchTarget: Dp = 44.dp,
    val settingsRowHeight: Dp = 55.dp,
    val voiceRoomRowPitch: Dp = 80.dp,
    val voiceRoomCoverSize: Dp = 61.dp,
    val chatRowPitch: Dp = 70.dp,
    val chatAvatarSize: Dp = 52.dp,
    val contactRowHeight: Dp = 64.dp,
    val contactAvatarSize: Dp = 42.dp,
    val createBannerHeight: Dp = 102.dp,
    val primaryButtonHeight: Dp = 48.dp,
    val confirmButtonHeight: Dp = 46.dp,
    val inputFieldHeight: Dp = 45.dp,
    val selectFieldHeight: Dp = 40.dp,
    val dialogMaxWidth: Dp = 360.dp,
    val sheetMaxWidth: Dp = 600.dp,
    val formMaxWidth: Dp = 600.dp,
    val dialogInnerPadding: Dp = 20.dp,
    val dialogButtonHeight: Dp = 48.dp,
    val chipHeight: Dp = 32.dp,
    val chipHorizontalPadding: Dp = 14.dp,
    val searchFieldHeight: Dp = 40.dp,
    val bottomNavHeight: Dp = 54.dp,
    val bottomNavIconSize: Dp = 24.dp,
    val seatSize: Dp = 51.dp,
    val hostAvatarSize: Dp = 73.dp,
    val roomControlCircle: Dp = 31.dp,
    val badgeCountSize: Dp = 15.dp,
    val badgeDotSize: Dp = 8.dp,
    val sheetDragHandleWidth: Dp = 22.dp,
    val sheetDragHandleHeight: Dp = 3.dp,
    val miniPlayerHeight: Dp = 56.dp,
    val miniPlayerWidth: Dp = 300.dp
)

val DefaultYukiDimens = YukiDimens()

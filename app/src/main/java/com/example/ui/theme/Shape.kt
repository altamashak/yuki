package com.example.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.dp

@Immutable
data class YukiShapes(
    val card: RoundedCornerShape = RoundedCornerShape(16.dp),
    val banner: RoundedCornerShape = RoundedCornerShape(18.dp),
    val roomCover: RoundedCornerShape = RoundedCornerShape(15.dp),
    val largeCover: RoundedCornerShape = RoundedCornerShape(16.dp),
    val profileAvatar: RoundedCornerShape = RoundedCornerShape(14.dp),
    val inputField: RoundedCornerShape = RoundedCornerShape(12.dp),
    val modeCard: RoundedCornerShape = RoundedCornerShape(8.dp),
    val chip: RoundedCornerShape = RoundedCornerShape(10.dp),
    val popup: RoundedCornerShape = RoundedCornerShape(12.dp),
    val pinBox: RoundedCornerShape = RoundedCornerShape(12.dp),
    val pill: RoundedCornerShape = CircleShape,
    val dialog: RoundedCornerShape = RoundedCornerShape(16.dp),
    val bottomSheetTop: RoundedCornerShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
    val topSheetBottom: RoundedCornerShape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
    val bubbleCard: RoundedCornerShape = RoundedCornerShape(16.dp),
    val popupMenu: RoundedCornerShape = RoundedCornerShape(12.dp)
)

val DefaultYukiShapes = YukiShapes()

val MaterialYukiShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = CircleShape
)

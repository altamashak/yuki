package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.RoomMode
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ============================================================================
// Procedural & Bundled Illustrations (§7.2 A1–A27)
// ============================================================================

/** A1: Rounded-square purple gradient tile + yellow cartoon cat head & small pink paw */
@Composable
fun YukiMascotTileIllustration(
    size: Dp = 70.dp,
    cornerRadius: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFFA855F7), SpecPurple)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            // Cat ears
            val leftEar = Path().apply {
                moveTo(w * 0.25f, h * 0.42f)
                lineTo(w * 0.24f, h * 0.20f)
                lineTo(w * 0.42f, h * 0.30f)
                close()
            }
            val rightEar = Path().apply {
                moveTo(w * 0.75f, h * 0.42f)
                lineTo(w * 0.76f, h * 0.20f)
                lineTo(w * 0.58f, h * 0.30f)
                close()
            }
            val catGold = Color(0xFFFFD84D)
            val earPink = Color(0xFFFF93B8)
            drawPath(leftEar, catGold)
            drawPath(rightEar, catGold)

            // Inner ear triangles
            drawCircle(earPink, radius = w * 0.045f, center = Offset(w * 0.30f, h * 0.28f))
            drawCircle(earPink, radius = w * 0.045f, center = Offset(w * 0.70f, h * 0.28f))

            // Cat head oval
            drawOval(
                color = catGold,
                topLeft = Offset(w * 0.20f, h * 0.27f),
                size = Size(w * 0.60f, h * 0.48f)
            )

            // Big round eyes + white highlights
            val eyeColor = SpecNavy
            drawCircle(eyeColor, radius = w * 0.068f, center = Offset(w * 0.38f, h * 0.48f))
            drawCircle(eyeColor, radius = w * 0.068f, center = Offset(w * 0.62f, h * 0.48f))
            drawCircle(Color.White, radius = w * 0.025f, center = Offset(w * 0.36f, h * 0.46f))
            drawCircle(Color.White, radius = w * 0.025f, center = Offset(w * 0.60f, h * 0.46f))

            // Pink nose & mouth
            drawCircle(Color(0xFFFF6B9E), radius = w * 0.032f, center = Offset(w * 0.50f, h * 0.55f))
            val mouth = Path().apply {
                moveTo(w * 0.43f, h * 0.60f)
                quadraticTo(w * 0.465f, h * 0.64f, w * 0.50f, h * 0.59f)
                quadraticTo(w * 0.535f, h * 0.64f, w * 0.57f, h * 0.60f)
            }
            drawPath(mouth, color = eyeColor, style = Stroke(w * 0.025f, cap = StrokeCap.Round))

            // Whiskers
            val wStroke = w * 0.02f
            drawLine(eyeColor.copy(alpha = 0.6f), Offset(w * 0.14f, h * 0.49f), Offset(w * 0.24f, h * 0.51f), wStroke, StrokeCap.Round)
            drawLine(eyeColor.copy(alpha = 0.6f), Offset(w * 0.14f, h * 0.57f), Offset(w * 0.24f, h * 0.56f), wStroke, StrokeCap.Round)
            drawLine(eyeColor.copy(alpha = 0.6f), Offset(w * 0.76f, h * 0.51f), Offset(w * 0.86f, h * 0.49f), wStroke, StrokeCap.Round)
            drawLine(eyeColor.copy(alpha = 0.6f), Offset(w * 0.76f, h * 0.56f), Offset(w * 0.86f, h * 0.57f), wStroke, StrokeCap.Round)

            // Cute pink waving paw bottom-right
            drawCircle(Color(0xFFFFD84D), radius = w * 0.11f, center = Offset(w * 0.73f, h * 0.78f))
            drawCircle(Color(0xFFFF8DB8), radius = w * 0.055f, center = Offset(w * 0.73f, h * 0.78f))
        }
    }
}

/** A2: Chibi gender heads (Male / Female / Other) */
@Composable
fun GenderAvatarIllustration(
    gender: String,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f

        // Light halo circle backdrop
        drawCircle(
            color = when (gender) {
                "Male" -> Color(0xFFE7F0FF)
                "Female" -> Color(0xFFFFEBF2)
                else -> Color(0xFFF0ECFE)
            },
            radius = w * 0.46f,
            center = Offset(cx, cy)
        )

        // Neck & shoulders
        drawRoundRect(
            color = when (gender) {
                "Male" -> Color(0xFF4F8DF5)
                "Female" -> Color(0xFFF472B6)
                else -> SpecPurple
            },
            topLeft = Offset(w * 0.28f, h * 0.70f),
            size = Size(w * 0.44f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.14f)
        )

        // Hair back for Female
        if (gender == "Female") {
            drawOval(
                color = Color(0xFF28243E),
                topLeft = Offset(w * 0.18f, h * 0.18f),
                size = Size(w * 0.64f, h * 0.64f)
            )
        }

        // Face
        drawCircle(
            color = Color(0xFFFFE2C8),
            radius = w * 0.24f,
            center = Offset(cx, h * 0.48f)
        )

        // Hair top
        val hair = Path().apply {
            moveTo(w * 0.24f, h * 0.46f)
            quadraticTo(w * 0.28f, h * 0.18f, cx, h * 0.18f)
            quadraticTo(w * 0.72f, h * 0.18f, w * 0.76f, h * 0.46f)
            lineTo(w * 0.64f, h * 0.34f)
            lineTo(cx, h * 0.38f)
            lineTo(w * 0.36f, h * 0.34f)
            close()
        }
        drawPath(
            hair,
            color = when (gender) {
                "Male" -> Color(0xFF1F223A)
                "Female" -> Color(0xFF28243E)
                else -> Color(0xFF3E3B5C)
            }
        )

        // Eyes + wink for female
        val eyeY = h * 0.49f
        drawCircle(SpecNavy, radius = w * 0.032f, center = Offset(w * 0.42f, eyeY))
        if (gender == "Female") {
            drawLine(SpecNavy, Offset(w * 0.54f, eyeY), Offset(w * 0.61f, eyeY - h * 0.02f), w * 0.03f, StrokeCap.Round)
            // Pink hairclip
            drawRoundRect(
                color = Color(0xFFFF5C93),
                topLeft = Offset(w * 0.62f, h * 0.27f),
                size = Size(w * 0.11f, h * 0.045f),
                cornerRadius = CornerRadius(4f)
            )
        } else {
            drawCircle(SpecNavy, radius = w * 0.032f, center = Offset(w * 0.58f, eyeY))
        }

        // Smile
        val smile = Path().apply {
            moveTo(w * 0.44f, h * 0.58f)
            quadraticTo(cx, h * 0.63f, w * 0.56f, h * 0.58f)
        }
        drawPath(smile, color = Color(0xFFD96B6B), style = Stroke(w * 0.026f, cap = StrokeCap.Round))
    }
}

/** A4: Waving cyan robot mascot with white sparkle, controller outline & mic outline for S6–S7 banner */
@Composable
fun RobotBannerIllustration(
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Sparkle & decorative outline accents around robot
        val sparkle = Path().apply {
            val sx = w * 0.18f
            val sy = h * 0.24f
            moveTo(sx, sy - h * 0.11f)
            lineTo(sx + w * 0.025f, sy - h * 0.025f)
            lineTo(sx + w * 0.085f, sy)
            lineTo(sx + w * 0.025f, sy + h * 0.025f)
            lineTo(sx, sy + h * 0.11f)
            lineTo(sx - w * 0.025f, sy + h * 0.025f)
            lineTo(sx - w * 0.085f, sy)
            lineTo(sx - w * 0.025f, sy - h * 0.025f)
            close()
        }
        drawPath(sparkle, color = Color.White.copy(alpha = 0.9f))

        // Decorative mic outline left
        drawCircle(
            color = SpecCyan.copy(alpha = 0.45f),
            radius = h * 0.08f,
            center = Offset(w * 0.16f, h * 0.68f),
            style = Stroke(2.4f)
        )

        // Waving arm
        drawRoundRect(
            color = SpecCyan,
            topLeft = Offset(w * 0.22f, h * 0.42f),
            size = Size(w * 0.18f, h * 0.13f),
            cornerRadius = CornerRadius(20f)
        )

        // Antenna
        drawLine(
            color = Color(0xFF00A7D4),
            start = Offset(w * 0.56f, h * 0.10f),
            end = Offset(w * 0.56f, h * 0.22f),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )
        drawCircle(Color(0xFFFFC93C), radius = h * 0.06f, center = Offset(w * 0.56f, h * 0.10f))

        // Rounded cyan body + head
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF4AE4FF), SpecCyan)),
            topLeft = Offset(w * 0.34f, h * 0.20f),
            size = Size(w * 0.44f, h * 0.58f),
            cornerRadius = CornerRadius(h * 0.22f)
        )
        // Gloss highlight
        drawOval(
            color = Color.White.copy(alpha = 0.35f),
            topLeft = Offset(w * 0.40f, h * 0.23f),
            size = Size(w * 0.26f, h * 0.08f)
        )
        // Dark visor face with 2 bright white eyes
        drawRoundRect(
            color = Color(0xFF151B3A),
            topLeft = Offset(w * 0.40f, h * 0.32f),
            size = Size(w * 0.32f, h * 0.22f),
            cornerRadius = CornerRadius(h * 0.10f)
        )
        drawCircle(Color.White, radius = h * 0.045f, center = Offset(w * 0.49f, h * 0.43f))
        drawCircle(Color.White, radius = h * 0.045f, center = Offset(w * 0.63f, h * 0.43f))

        // Tiny controller outline top-right
        drawRoundRect(
            color = Color(0xFF00A7D4).copy(alpha = 0.45f),
            topLeft = Offset(w * 0.80f, h * 0.24f),
            size = Size(w * 0.14f, h * 0.14f),
            cornerRadius = CornerRadius(10f),
            style = Stroke(2.4f)
        )
    }
}

/** A5: Glossy 3-D Room Mode icons (Normal, Acquaint, Auction, Video, Games) */
@Composable
fun RoomModeIllustration(
    mode: RoomMode,
    size: Dp = 30.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        when (mode) {
            RoomMode.NORMAL, RoomMode.MUSIC -> {
                // Blue rounded house with yellow chat dot
                val house = Path().apply {
                    moveTo(w * 0.50f, h * 0.14f)
                    lineTo(w * 0.86f, h * 0.44f)
                    lineTo(w * 0.78f, h * 0.44f)
                    lineTo(w * 0.78f, h * 0.84f)
                    lineTo(w * 0.22f, h * 0.84f)
                    lineTo(w * 0.22f, h * 0.44f)
                    lineTo(w * 0.14f, h * 0.44f)
                    close()
                }
                drawPath(
                    house,
                    brush = Brush.verticalGradient(listOf(Color(0xFF60B8FF), Color(0xFF1F7AE8)))
                )
                drawCircle(Color(0xFFFFD036), radius = w * 0.14f, center = Offset(w * 0.50f, h * 0.58f))
            }
            RoomMode.ACQUAINT -> {
                // Two overlapping glossy pink hearts
                val h1 = Path().apply {
                    moveTo(w * 0.42f, h * 0.78f)
                    cubicTo(w * 0.12f, h * 0.56f, w * 0.10f, h * 0.28f, w * 0.26f, h * 0.20f)
                    cubicTo(w * 0.36f, h * 0.14f, w * 0.42f, h * 0.24f, w * 0.42f, h * 0.28f)
                    cubicTo(w * 0.42f, h * 0.24f, w * 0.48f, h * 0.14f, w * 0.58f, h * 0.20f)
                    cubicTo(w * 0.74f, h * 0.28f, w * 0.72f, h * 0.56f, w * 0.42f, h * 0.78f)
                    close()
                }
                drawPath(h1, Brush.linearGradient(listOf(Color(0xFFFF8BB3), Color(0xFFFF4D8D))))
                drawCircle(Color(0xFFFFB2CE), radius = w * 0.15f, center = Offset(w * 0.68f, h * 0.60f))
            }
            RoomMode.AUCTION -> {
                // Purple auction gavel
                rotate(-32f, pivot = Offset(w * 0.50f, h * 0.50f)) {
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFFC084FC), SpecPurple)),
                        topLeft = Offset(w * 0.26f, h * 0.20f),
                        size = Size(w * 0.48f, h * 0.26f),
                        cornerRadius = CornerRadius(w * 0.08f)
                    )
                    drawRoundRect(
                        color = Color(0xFF9366E8),
                        topLeft = Offset(w * 0.45f, h * 0.46f),
                        size = Size(w * 0.10f, h * 0.36f),
                        cornerRadius = CornerRadius(w * 0.04f)
                    )
                }
                drawRoundRect(
                    color = Color(0xFFE5DBFF),
                    topLeft = Offset(w * 0.24f, h * 0.78f),
                    size = Size(w * 0.52f, h * 0.10f),
                    cornerRadius = CornerRadius(6f)
                )
            }
            RoomMode.VIDEO -> {
                // Orange TV with play triangle
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFB347), Color(0xFFF97316))),
                    topLeft = Offset(w * 0.14f, h * 0.26f),
                    size = Size(w * 0.72f, h * 0.56f),
                    cornerRadius = CornerRadius(w * 0.14f)
                )
                val tri = Path().apply {
                    moveTo(w * 0.42f, h * 0.42f)
                    lineTo(w * 0.64f, h * 0.54f)
                    lineTo(w * 0.42f, h * 0.66f)
                    close()
                }
                drawPath(tri, color = Color.White)
            }
            RoomMode.GAMES -> {
                // Blue glossy gamepad
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF5AC8FA), Color(0xFF2563EB))),
                    topLeft = Offset(w * 0.14f, h * 0.30f),
                    size = Size(w * 0.72f, h * 0.46f),
                    cornerRadius = CornerRadius(w * 0.22f)
                )
                drawLine(Color.White, Offset(w * 0.28f, h * 0.53f), Offset(w * 0.40f, h * 0.53f), 3f, StrokeCap.Round)
                drawLine(Color.White, Offset(w * 0.34f, h * 0.47f), Offset(w * 0.34f, h * 0.59f), 3f, StrokeCap.Round)
                drawCircle(Color(0xFFFFD036), radius = w * 0.05f, center = Offset(w * 0.66f, h * 0.48f))
                drawCircle(Color(0xFFFF6B9E), radius = w * 0.05f, center = Offset(w * 0.73f, h * 0.56f))
            }
        }
    }
}

/** A6: Pink #FF4D8D "NEW" ribbon */
@Composable
fun NewRibbonTag(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(topEnd = 8.dp, bottomStart = 8.dp))
            .background(SpecNewRibbon)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "NEW",
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = PoppinsFontFamily,
            lineHeight = 11.sp
        )
    }
}

/** A7: Hexagon Medal badge (0=Gold crown, 1=Blue mic, 2=Bronze-red house, 3=Silver star) */
@Composable
fun HexMedalBadge(
    variant: Int,
    size: Dp = 20.dp,
    modifier: Modifier = Modifier
) {
    val colors = when (variant % 4) {
        0 -> Color(0xFFFFE066) to Color(0xFFE59500)
        1 -> Color(0xFF7AD7FF) to Color(0xFF2563EB)
        2 -> Color(0xFFFF9671) to Color(0xFFD9381E)
        else -> Color(0xFFE5E7EB) to Color(0xFF9CA3AF)
    }
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val r = this.size.minDimension * 0.46f
        val hex = hexagonPath(cx, cy, r)
        drawPath(hex, Brush.verticalGradient(listOf(colors.first, colors.second)))
        drawPath(hex, Color.White.copy(alpha = 0.55f), style = Stroke(1.4f))
        // Inner glyph
        when (variant % 4) {
            0 -> {
                val cr = Path().apply {
                    moveTo(cx - r * 0.40f, cy + r * 0.25f)
                    lineTo(cx - r * 0.42f, cy - r * 0.22f)
                    lineTo(cx - r * 0.14f, cy)
                    lineTo(cx, cy - r * 0.34f)
                    lineTo(cx + r * 0.14f, cy)
                    lineTo(cx + r * 0.42f, cy - r * 0.22f)
                    lineTo(cx + r * 0.40f, cy + r * 0.25f)
                    close()
                }
                drawPath(cr, Color.White)
            }
            1 -> {
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(cx - r * 0.16f, cy - r * 0.38f),
                    size = Size(r * 0.32f, r * 0.52f),
                    cornerRadius = CornerRadius(r * 0.16f)
                )
            }
            2 -> {
                val h = Path().apply {
                    moveTo(cx, cy - r * 0.34f)
                    lineTo(cx + r * 0.38f, cy + r * 0.04f)
                    lineTo(cx + r * 0.28f, cy + r * 0.04f)
                    lineTo(cx + r * 0.28f, cy + r * 0.34f)
                    lineTo(cx - r * 0.28f, cy + r * 0.34f)
                    lineTo(cx - r * 0.28f, cy + r * 0.04f)
                    lineTo(cx - r * 0.38f, cy + r * 0.04f)
                    close()
                }
                drawPath(h, Color.White)
            }
            else -> {
                drawCircle(Color.White, radius = r * 0.24f, center = Offset(cx, cy))
            }
        }
    }
}

private fun hexagonPath(cx: Float, cy: Float, r: Float): Path = Path().apply {
    for (i in 0 until 6) {
        val angle = (PI / 3.0) * i - PI / 2.0
        val x = cx + (r * cos(angle)).toFloat()
        val y = cy + (r * sin(angle)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/** A8: Green/Diamond/Star/VIP/Family level badges */
@Composable
fun HexLevelBadge(
    level: Int,
    isDiamond: Boolean = false,
    size: Dp = 18.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val r = this.size.minDimension * 0.46f
            val path = if (isDiamond) {
                Path().apply {
                    moveTo(cx, cy - r)
                    lineTo(cx + r, cy)
                    lineTo(cx, cy + r)
                    lineTo(cx - r, cy)
                    close()
                }
            } else {
                hexagonPath(cx, cy, r)
            }
            val grad = if (isDiamond) {
                listOf(Color(0xFF42E2B8), Color(0xFF16A34A))
            } else {
                listOf(Color(0xFF4ADE80), Color(0xFF15803D))
            }
            drawPath(path, Brush.verticalGradient(grad))
        }
        Text(
            text = level.toString(),
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = PoppinsFontFamily,
            lineHeight = 10.sp
        )
    }
}

@Composable
fun StarLevelBadge(
    star: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Canvas(modifier = Modifier.size(15.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val outer = size.minDimension * 0.48f
            val inner = outer * 0.46f
            val p = Path()
            for (i in 0 until 10) {
                val r = if (i % 2 == 0) outer else inner
                val angle = (PI / 5.0) * i - PI / 2.0
                val x = cx + (r * cos(angle)).toFloat()
                val y = cy + (r * sin(angle)).toFloat()
                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            p.close()
            drawPath(p, Brush.verticalGradient(listOf(Color(0xFFFFD84D), Color(0xFFF59E0B))))
        }
        Text(
            text = star.toString(),
            color = Color(0xFFE59500),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = PoppinsFontFamily
        )
    }
}

@Composable
fun VipShieldBadge(
    tier: String = "V1",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(5.dp))
            .background(Color(0xFF71758A))
            .padding(horizontal = 5.dp, vertical = 1.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = tier,
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = PoppinsFontFamily
        )
    }
}

@Composable
fun FamilyRibbonBadge(
    familyName: String = "FAMILY",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.horizontalGradient(listOf(Color(0xFF7A2E1D), Color(0xFFC0392B)))
            )
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = familyName.ifBlank { "FAMILY" },
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = PoppinsFontFamily,
            maxLines = 1
        )
    }
}

/** A18: Gold Laurel Wing Avatar Frame & Flame Variant (used on S10/S11/S15/S13) */
@Composable
fun LaurelWingAvatarFrame(
    avatarUrl: String,
    name: String,
    avatarSize: Dp = 73.dp,
    isFlame: Boolean = false,
    modifier: Modifier = Modifier
) {
    val frameSize = avatarSize * 1.44f
    Box(
        modifier = modifier.size(frameSize),
        contentAlignment = Alignment.Center
    ) {
        YukiAvatar(
            imageUrl = avatarUrl,
            name = name,
            size = avatarSize
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val ringR = (avatarSize.toPx() / 2f) + 3.dp.toPx()
            val primaryGold = if (isFlame) Color(0xFFFF7A2F) else Color(0xFFF5C542)
            val secondaryGold = if (isFlame) Color(0xFFFFB347) else Color(0xFFC9A24B)

            // Ornamental ring
            drawCircle(
                brush = Brush.sweepGradient(listOf(primaryGold, secondaryGold, Color(0xFFFFEB99), primaryGold)),
                radius = ringR,
                center = Offset(cx, cy),
                style = Stroke(width = 3.dp.toPx())
            )

            // Wing-like laurel arcs top-left & top-right
            for (side in listOf(-1f, 1f)) {
                for (feather in 0..2) {
                    val wingPath = Path().apply {
                        val baseAngle = -PI * 0.50 + side * (0.42 + feather * 0.24)
                        val sx = cx + (ringR * cos(baseAngle)).toFloat()
                        val sy = cy + (ringR * sin(baseAngle)).toFloat()
                        val ex = cx + ((ringR + 12.dp.toPx()) * cos(baseAngle + side * 0.14)).toFloat()
                        val ey = cy + ((ringR + 12.dp.toPx()) * sin(baseAngle + side * 0.14)).toFloat()
                        moveTo(sx, sy)
                        quadraticTo(
                            (sx + ex) / 2f,
                            minOf(sy, ey) - 4.dp.toPx(),
                            ex,
                            ey
                        )
                    }
                    drawPath(
                        wingPath,
                        color = primaryGold,
                        style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }

            // Bottom gemstone/ribbon ornament
            val gem = Path().apply {
                val gy = cy + ringR + 2.dp.toPx()
                moveTo(cx - 10.dp.toPx(), gy - 2.dp.toPx())
                lineTo(cx, gy + 5.dp.toPx())
                lineTo(cx + 10.dp.toPx(), gy - 2.dp.toPx())
                lineTo(cx, gy - 6.dp.toPx())
                close()
            }
            drawPath(gem, color = if (isFlame) Color(0xFFFF4D4F) else primaryGold)
        }
    }
}

/** A15: PK Fun Clash gold glossy floating widget */
@Composable
fun PkFunClashArt(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.verticalGradient(listOf(Color(0xFFFFDF6D), Color(0xFFF97316)))
                )
                .border(1.5.dp, Color(0xFFFFF4B8), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "PK",
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = NunitoFontFamily
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .background(SpecNewRibbon, RoundedCornerShape(4.dp))
                    .padding(horizontal = 3.dp)
            ) {
                Text("NEW", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "PK Fun Clash Mode",
            color = Color.White.copy(alpha = 0.92f),
            fontSize = 8.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = PoppinsFontFamily,
            maxLines = 1
        )
    }
}

/** A16: Glassy teal skyscraper tower with gold coins */
@Composable
fun TealTowerWidgetArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(48.dp)) {
        val w = size.width
        val h = size.height
        val tower = Path().apply {
            moveTo(w * 0.48f, h * 0.08f)
            lineTo(w * 0.66f, h * 0.28f)
            lineTo(w * 0.72f, h * 0.88f)
            lineTo(w * 0.26f, h * 0.88f)
            lineTo(w * 0.34f, h * 0.28f)
            close()
        }
        drawPath(
            tower,
            brush = Brush.verticalGradient(listOf(Color(0xFF67E8F9), Color(0xFF0E7490)))
        )
        drawPath(tower, Color.White.copy(alpha = 0.6f), style = Stroke(1.6f))
        // Floating gold coins around tower
        drawCircle(SpecGoldCoin, radius = w * 0.11f, center = Offset(w * 0.24f, h * 0.64f))
        drawCircle(SpecGoldCoin, radius = w * 0.10f, center = Offset(w * 0.78f, h * 0.56f))
        drawCircle(Color(0xFFFFE066), radius = w * 0.06f, center = Offset(w * 0.78f, h * 0.56f))
    }
}

/** A17: Navy envelope with red wax seal (S15 promo widget) */
@Composable
fun NavyEnvelopePromoArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(50.dp)) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF28346B), Color(0xFF141838))),
            topLeft = Offset(w * 0.10f, h * 0.22f),
            size = Size(w * 0.80f, h * 0.58f),
            cornerRadius = CornerRadius(w * 0.12f)
        )
        val flap = Path().apply {
            moveTo(w * 0.12f, h * 0.24f)
            lineTo(w * 0.50f, h * 0.54f)
            lineTo(w * 0.88f, h * 0.24f)
        }
        drawPath(flap, Color(0xFF4C5DA6), style = Stroke(2.2f, cap = StrokeCap.Round))
        drawCircle(SpecRed, radius = w * 0.12f, center = Offset(w * 0.50f, h * 0.52f))
        drawCircle(Color(0xFFFFC1C1), radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.52f))
    }
}

/** A26: Cartoon 3-D boy over lavender-to-blue gradient for S15 Profile Popup header */
@Composable
fun PopupCartoonHeaderArt(
    avatarUrl: String,
    name: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(104.dp)
            .background(
                Brush.horizontalGradient(listOf(Color(0xFFE6E3FA), Color(0xFFC9D3F5)))
            ),
        contentAlignment = Alignment.Center
    ) {
        val bundled = parseBundledDrawableRes(avatarUrl)
        if (bundled != null) {
            Image(
                painter = painterResource(id = bundled),
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxHeight()
                    .width(120.dp)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            )
        } else {
            // Stylized 3-D cartoon boy illustration
            Canvas(modifier = Modifier.size(88.dp)) {
                val w = size.width
                val h = size.height
                drawCircle(Color(0xFFFFD9B8), radius = w * 0.28f, center = Offset(w * 0.50f, h * 0.44f))
                drawRoundRect(
                    Color.White,
                    topLeft = Offset(w * 0.26f, h * 0.70f),
                    size = Size(w * 0.48f, h * 0.28f),
                    cornerRadius = CornerRadius(22f)
                )
                drawCircle(SpecNavy, radius = w * 0.04f, center = Offset(w * 0.42f, h * 0.44f))
                drawCircle(SpecNavy, radius = w * 0.04f, center = Offset(w * 0.58f, h * 0.44f))
            }
        }
    }
}

/** A27: Decorative Lavender Paw prints in 3 sizes for S2 onboarding */
@Composable
fun DecorativeLavenderPaws(
    tint: Color = SpecPurpleSoft,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        fun drawPaw(center: Offset, scale: Float, angleDeg: Float) {
            rotate(degrees = angleDeg, pivot = center) {
                drawOval(
                    color = tint,
                    topLeft = center - Offset(18f * scale, 13f * scale),
                    size = Size(36f * scale, 26f * scale)
                )
                val toes = listOf(
                    Offset(-18f * scale, -18f * scale),
                    Offset(-6f * scale, -26f * scale),
                    Offset(7f * scale, -26f * scale),
                    Offset(19f * scale, -18f * scale)
                )
                toes.forEach { offset ->
                    drawCircle(
                        color = tint,
                        radius = 7.5f * scale,
                        center = center + offset
                    )
                }
            }
        }
        drawPaw(Offset(size.width * 0.94f, size.height * 0.14f), 1.35f, -20f)
        drawPaw(Offset(size.width * 0.05f, size.height * 0.43f), 1.55f, 22f)
        drawPaw(Offset(size.width * 0.93f, size.height * 0.58f), 1.15f, -15f)
    }
}

/** Drawable helper for S1 Shortcut Hexagons (A9) */
@Composable
fun HexShortcutFrame(
    ringBrush: Brush,
    backgroundColor: Color = Color.White,
    size: Dp = 50.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val rOuter = this.size.minDimension * 0.47f
            val rInner = this.size.minDimension * 0.41f
            drawPath(hexagonPath(cx, cy, rOuter), ringBrush)
            drawPath(hexagonPath(cx, cy, rInner), backgroundColor)
        }
        content()
    }
}

/** R08: Cohesive rounded-blob Ranking trophy illustration (68×64dp container) */
@Composable
fun RankingEntryBlobArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 68.dp, height = 64.dp)) {
        val w = size.width
        val h = size.height
        // Soft rounded purple blob
        val blob = Path().apply {
            moveTo(w * 0.20f, h * 0.24f)
            cubicTo(w * 0.36f, h * 0.08f, w * 0.72f, h * 0.08f, w * 0.84f, h * 0.28f)
            cubicTo(w * 0.94f, h * 0.46f, w * 0.86f, h * 0.82f, w * 0.64f, h * 0.88f)
            cubicTo(w * 0.38f, h * 0.94f, w * 0.12f, h * 0.80f, w * 0.12f, h * 0.56f)
            cubicTo(w * 0.12f, h * 0.38f, w * 0.14f, h * 0.30f, w * 0.20f, h * 0.24f)
            close()
        }
        drawPath(
            blob,
            brush = Brush.linearGradient(listOf(Color(0xFFAA73FF), YukiR08RankingPurple))
        )
        // Sparkle accents
        drawCircle(Color(0xFFFFEA94), radius = w * 0.036f, center = Offset(w * 0.22f, h * 0.24f))
        drawCircle(Color.White.copy(alpha = 0.7f), radius = w * 0.024f, center = Offset(w * 0.80f, h * 0.24f))
        // Gold trophy cup
        val cup = Path().apply {
            moveTo(w * 0.34f, h * 0.28f)
            lineTo(w * 0.66f, h * 0.28f)
            lineTo(w * 0.62f, h * 0.54f)
            quadraticTo(w * 0.50f, h * 0.64f, w * 0.38f, h * 0.54f)
            close()
        }
        drawPath(cup, brush = Brush.verticalGradient(listOf(Color(0xFFFFEA8A), Color(0xFFF5A623))))
        // Trophy handles
        drawArc(
            color = Color(0xFFFFD966),
            startAngle = 90f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.26f, h * 0.31f),
            size = Size(w * 0.14f, h * 0.18f),
            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
        )
        drawArc(
            color = Color(0xFFFFD966),
            startAngle = -90f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.60f, h * 0.31f),
            size = Size(w * 0.14f, h * 0.18f),
            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
        )
        // Stem + pedestal
        drawRect(Color(0xFFF5A623), topLeft = Offset(w * 0.46f, h * 0.58f), size = Size(w * 0.08f, h * 0.12f))
        drawRoundRect(
            color = Color(0xFFFFD966),
            topLeft = Offset(w * 0.36f, h * 0.69f),
            size = Size(w * 0.28f, h * 0.09f),
            cornerRadius = CornerRadius(4.dp.toPx())
        )
    }
}

/** R08: Cohesive rounded-blob Tasks clipboard illustration (NO baked red dot — badge dot is separate live UI!) */
@Composable
fun TasksEntryBlobArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 68.dp, height = 64.dp)) {
        val w = size.width
        val h = size.height
        val blob = Path().apply {
            moveTo(w * 0.18f, h * 0.24f)
            cubicTo(w * 0.38f, h * 0.08f, w * 0.72f, h * 0.10f, w * 0.85f, h * 0.30f)
            cubicTo(w * 0.94f, h * 0.48f, w * 0.88f, h * 0.84f, w * 0.62f, h * 0.88f)
            cubicTo(w * 0.34f, h * 0.94f, w * 0.10f, h * 0.76f, w * 0.12f, h * 0.50f)
            cubicTo(w * 0.13f, h * 0.34f, w * 0.14f, h * 0.28f, w * 0.18f, h * 0.24f)
            close()
        }
        drawPath(
            blob,
            brush = Brush.linearGradient(listOf(Color(0xFF75ACFF), YukiR08TasksBlue))
        )
        // Clipboard body
        drawRoundRect(
            color = Color(0xFFF4F8FF),
            topLeft = Offset(w * 0.31f, h * 0.24f),
            size = Size(w * 0.38f, h * 0.54f),
            cornerRadius = CornerRadius(6.dp.toPx())
        )
        // Blue clip header
        drawRoundRect(
            color = Color(0xFF285EC7),
            topLeft = Offset(w * 0.41f, h * 0.19f),
            size = Size(w * 0.18f, h * 0.09f),
            cornerRadius = CornerRadius(4.dp.toPx())
        )
        // 3 dot + line checklist rows
        val lineYs = listOf(0.41f, 0.53f, 0.65f)
        lineYs.forEachIndexed { idx, yf ->
            drawCircle(Color(0xFF6B93E6), radius = w * 0.025f, center = Offset(w * 0.39f, h * yf))
            drawLine(
                color = Color(0xFF9BB8F2),
                start = Offset(w * 0.45f, h * yf),
                end = Offset(w * if (idx == 2) 0.55f else 0.62f, h * yf),
                strokeWidth = 2.2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        // Bright red tick in lower-right of clipboard
        val tick = Path().apply {
            moveTo(w * 0.56f, h * 0.64f)
            lineTo(w * 0.62f, h * 0.70f)
            lineTo(w * 0.72f, h * 0.57f)
        }
        drawPath(
            tick,
            color = SpecHomeLiveDotRed,
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/** R08: Cohesive rounded-blob Friends dual-smiling avatars illustration */
@Composable
fun FriendsEntryBlobArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 68.dp, height = 64.dp)) {
        val w = size.width
        val h = size.height
        val blob = Path().apply {
            moveTo(w * 0.18f, h * 0.24f)
            cubicTo(w * 0.40f, h * 0.08f, w * 0.76f, h * 0.10f, w * 0.86f, h * 0.30f)
            cubicTo(w * 0.94f, h * 0.50f, w * 0.86f, h * 0.84f, w * 0.60f, h * 0.88f)
            cubicTo(w * 0.32f, h * 0.92f, w * 0.10f, h * 0.76f, w * 0.12f, h * 0.52f)
            close()
        }
        drawPath(
            blob,
            brush = Brush.linearGradient(listOf(Color(0xFF5CE7E8), YukiR08FriendsTeal))
        )
        // Rear avatar (warm coral)
        drawCircle(Color(0xFFFFD8C4), radius = w * 0.11f, center = Offset(w * 0.60f, h * 0.42f))
        drawRoundRect(
            color = Color(0xFFFF8F75),
            topLeft = Offset(w * 0.46f, h * 0.54f),
            size = Size(w * 0.26f, h * 0.18f),
            cornerRadius = CornerRadius(10.dp.toPx())
        )
        // Front smiling avatar (bright white/cream)
        drawCircle(Color(0xFFFFE5D0), radius = w * 0.13f, center = Offset(w * 0.41f, h * 0.45f))
        drawCircle(SpecNavy, radius = w * 0.018f, center = Offset(w * 0.37f, h * 0.44f))
        drawCircle(SpecNavy, radius = w * 0.018f, center = Offset(w * 0.45f, h * 0.44f))
        val smile = Path().apply {
            moveTo(w * 0.37f, h * 0.49f)
            quadraticTo(w * 0.41f, h * 0.53f, w * 0.45f, h * 0.49f)
        }
        drawPath(smile, SpecNavy, style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round))
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.24f, h * 0.58f),
            size = Size(w * 0.34f, h * 0.21f),
            cornerRadius = CornerRadius(12.dp.toPx())
        )
    }
}

/** R11: Gold Shop growing coin stack art per tier (1..6), optional chest on Tier 6, NO "$" */
@Composable
fun GoldTierCoinArt(
    tier: Int,
    hasChest: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(width = 58.dp, height = 46.dp)) {
        val w = size.width
        val h = size.height

        fun drawSingleCoin(cx: Float, cy: Float, r: Float) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF199), Color(0xFFF6A71B)),
                    center = Offset(cx - r * 0.2f, cy - r * 0.2f),
                    radius = r * 1.1f
                ),
                radius = r,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = Color(0xFFD9840B),
                radius = r * 0.76f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.3.dp.toPx())
            )
            val star = Path().apply {
                val sr = r * 0.40f
                val ir = sr * 0.36f
                moveTo(cx, cy - sr)
                lineTo(cx + ir, cy - ir)
                lineTo(cx + sr, cy)
                lineTo(cx + ir, cy + ir)
                lineTo(cx, cy + sr)
                lineTo(cx - ir, cy + ir)
                lineTo(cx - sr, cy)
                lineTo(cx - ir, cy - ir)
                close()
            }
            drawPath(star, color = Color(0xFFFFF8D6))
        }

        val clamped = tier.coerceIn(1, 6)
        when (clamped) {
            1 -> drawSingleCoin(w * 0.50f, h * 0.52f, h * 0.34f)
            2 -> {
                drawSingleCoin(w * 0.39f, h * 0.56f, h * 0.28f)
                drawSingleCoin(w * 0.61f, h * 0.45f, h * 0.30f)
            }
            3 -> {
                drawSingleCoin(w * 0.32f, h * 0.60f, h * 0.24f)
                drawSingleCoin(w * 0.68f, h * 0.60f, h * 0.24f)
                drawSingleCoin(w * 0.50f, h * 0.42f, h * 0.28f)
            }
            4 -> {
                drawSingleCoin(w * 0.30f, h * 0.64f, h * 0.22f)
                drawSingleCoin(w * 0.70f, h * 0.64f, h * 0.22f)
                drawSingleCoin(w * 0.42f, h * 0.42f, h * 0.24f)
                drawSingleCoin(w * 0.58f, h * 0.46f, h * 0.24f)
            }
            5 -> {
                drawSingleCoin(w * 0.24f, h * 0.66f, h * 0.20f)
                drawSingleCoin(w * 0.76f, h * 0.66f, h * 0.20f)
                drawSingleCoin(w * 0.42f, h * 0.64f, h * 0.22f)
                drawSingleCoin(w * 0.58f, h * 0.64f, h * 0.22f)
                drawSingleCoin(w * 0.50f, h * 0.38f, h * 0.25f)
            }
            else -> {
                // Tier 6 full coin pile + optional treasure chest
                if (hasChest) {
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFF9C4D17), Color(0xFF6B310B))),
                        topLeft = Offset(w * 0.32f, h * 0.22f),
                        size = Size(w * 0.46f, h * 0.46f),
                        cornerRadius = CornerRadius(6.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color(0xFFFFD44D),
                        topLeft = Offset(w * 0.32f, h * 0.40f),
                        size = Size(w * 0.46f, h * 0.08f),
                        cornerRadius = CornerRadius(2.dp.toPx())
                    )
                }
                drawSingleCoin(w * 0.24f, h * 0.68f, h * 0.19f)
                drawSingleCoin(w * 0.44f, h * 0.72f, h * 0.20f)
                drawSingleCoin(w * 0.66f, h * 0.70f, h * 0.20f)
                drawSingleCoin(w * 0.80f, h * 0.60f, h * 0.17f)
            }
        }
    }
}

/** R05–R07: Static 34×22dp heartbeat polyline connector between paired seats */
@Composable
fun HeartbeatWaveformConnector(
    modifier: Modifier = Modifier,
    color: Color = Color.White.copy(alpha = 0.60f)
) {
    Canvas(modifier = modifier.size(width = 34.dp, height = 22.dp)) {
        val w = size.width
        val h = size.height
        val midY = h * 0.52f
        val path = Path().apply {
            moveTo(0f, midY)
            lineTo(w * 0.24f, midY)
            lineTo(w * 0.34f, h * 0.22f)
            lineTo(w * 0.46f, h * 0.80f)
            lineTo(w * 0.58f, h * 0.16f)
            lineTo(w * 0.70f, h * 0.72f)
            lineTo(w * 0.78f, midY)
            lineTo(w, midY)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/** R01–R07: 18dp Cyan diamond level badge for Room Header & Info Sheet */
@Composable
fun CyanLevelDiamond(
    level: Int,
    size: Dp = 18.dp,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val r = this.size.minDimension * 0.46f
            val diamond = Path().apply {
                moveTo(cx, cy - r)
                lineTo(cx + r, cy)
                lineTo(cx, cy + r)
                lineTo(cx - r, cy)
                close()
            }
            drawPath(
                diamond,
                brush = Brush.verticalGradient(listOf(Color(0xFF4CF0FF), SpecPrimaryCyan))
            )
            drawPath(diamond, color = Color.White.copy(alpha = 0.75f), style = Stroke(1.dp.toPx()))
        }
        Text(
            text = level.toString(),
            color = Color.White,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FigtreeFontFamily,
            lineHeight = 9.sp
        )
    }
}


package com.example.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val LocalYukiColors = staticCompositionLocalOf { LightYukiColors }
val LocalYukiTypography = staticCompositionLocalOf { DefaultYukiTypography }
val LocalYukiDimens = staticCompositionLocalOf { DefaultYukiDimens }
val LocalYukiShapes = staticCompositionLocalOf { DefaultYukiShapes }

object YukiThemeTokens {
    val colors: YukiColorPalette
        @Composable get() = LocalYukiColors.current
    val typography: YukiTypography
        @Composable get() = LocalYukiTypography.current
    val dimens: YukiDimens
        @Composable get() = LocalYukiDimens.current
    val shapes: YukiShapes
        @Composable get() = LocalYukiShapes.current
}

private val YukiLightColorScheme = lightColorScheme(
    primary = SpecCyan,
    onPrimary = SpecBg,
    primaryContainer = SpecCyanSoft,
    onPrimaryContainer = SpecNavy,
    secondary = SpecPurple,
    onSecondary = SpecBg,
    secondaryContainer = SpecPurpleSoft,
    onSecondaryContainer = SpecNavy,
    tertiary = SpecGoldCoin,
    onTertiary = SpecNavy,
    tertiaryContainer = SpecOwnerTagBg,
    onTertiaryContainer = SpecOwnerTagText,
    background = SpecBg,
    onBackground = SpecNavy,
    surface = SpecBg,
    onSurface = SpecNavy,
    surfaceVariant = SpecFieldFill,
    onSurfaceVariant = SpecSlate,
    outline = SpecCardBorder,
    outlineVariant = SpecTrayBorder,
    error = SpecRed,
    onError = SpecBg
)

private val YukiRoomDarkColorScheme = lightColorScheme(
    primary = SpecCyan,
    onPrimary = SpecBg,
    primaryContainer = SpecRoomNoticeBg,
    onPrimaryContainer = Color.White,
    secondary = SpecGoldSeat,
    onSecondary = SpecRoomBg,
    secondaryContainer = SpecRoomPillBg,
    onSecondaryContainer = Color.White,
    background = SpecRoomBg,
    onBackground = Color.White,
    surface = SpecRoomNoticeBg,
    onSurface = Color.White,
    surfaceVariant = SpecRoomBubbleBg,
    onSurfaceVariant = OnDarkSecondary,
    outline = DarkOutline,
    outlineVariant = DarkOutline,
    error = SpecRed,
    onError = SpecBg
)

@Composable
fun YukiTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val yukiColors = if (darkTheme) DarkYukiColors else LightYukiColors
    val colorScheme = if (darkTheme) YukiRoomDarkColorScheme else YukiLightColorScheme

    SystemBarsEffect(darkIcons = !darkTheme)

    CompositionLocalProvider(
        LocalYukiColors provides yukiColors,
        LocalYukiTypography provides DefaultYukiTypography,
        LocalYukiDimens provides DefaultYukiDimens,
        LocalYukiShapes provides DefaultYukiShapes
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = MaterialYukiShapes,
            content = content
        )
    }
}

@Composable
fun SystemBarsEffect(darkIcons: Boolean) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context.findActivity() ?: return@SideEffect
            val window = activity.window
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = darkIcons
            controller.isAppearanceLightNavigationBars = darkIcons
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

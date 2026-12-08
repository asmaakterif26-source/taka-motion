package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class TakaPalette(
    val isDark: Boolean,
    val backgroundStart: Color,
    val backgroundGlowTop: Color,
    val glassSurface: Color,
    val glassSurfaceElevated: Color,
    val glassBorder: Color,
    val navBackground: Color,
    val sheetBackground: Color,
    val goldPrimary: Color,
    val goldBright: Color,
    val goldMuted: Color,
    val goldButtonStart: Color,
    val goldButtonEnd: Color,
    val onGold: Color,
    val goldGlow: Color,
    val incomeGreen: Color,
    val incomeBg: Color,
    val expenseRed: Color,
    val expenseBg: Color,
    val warningAmber: Color,
    val transferBlue: Color,
    val textMuted: Color
)

private val DarkTakaPalette = TakaPalette(
    isDark = true,
    backgroundStart = NavyVoid,
    backgroundGlowTop = NavyDeep,
    glassSurface = Color(0x12FFFFFF), // 7% white
    glassSurfaceElevated = Color(0x21FFFFFF), // 13% white
    glassBorder = NavyGlassStroke,
    navBackground = Color(0xE8070F24),
    sheetBackground = NavySurface,
    goldPrimary = GoldSovereign,
    goldBright = GoldBright,
    goldMuted = GoldAmber,
    goldButtonStart = GoldBright,
    goldButtonEnd = GoldButtonEnd,
    onGold = GoldDeepBronze,
    goldGlow = Color(0x40F5C542),
    incomeGreen = EmeraldGlow,
    incomeBg = EmeraldContainerDark,
    expenseRed = CrimsonGlow,
    expenseBg = CrimsonContainerDark,
    warningAmber = WarningAmberDark,
    transferBlue = CyanAccent,
    textMuted = TextSecondaryDark
)

private val LightTakaPalette = TakaPalette(
    isDark = false,
    backgroundStart = IvoryBackground,
    backgroundGlowTop = IvoryBackgroundGlow,
    glassSurface = Color(0xBFFFFFFF), // 75% white
    glassSurfaceElevated = Color(0xF5FFFFFF),
    glassBorder = IvoryStroke,
    navBackground = Color(0xEBFFFDF6),
    sheetBackground = IvorySurface,
    goldPrimary = GoldRoyalLight,
    goldBright = GoldBrightLight,
    goldMuted = GoldAmberLight,
    goldButtonStart = GoldBright,
    goldButtonEnd = GoldRoyalLight,
    onGold = GoldDeepBronze,
    goldGlow = Color(0x3DC98A0A),
    incomeGreen = EmeraldLight,
    incomeBg = EmeraldContainerLight,
    expenseRed = CrimsonLight,
    expenseBg = CrimsonContainerLight,
    warningAmber = WarningAmberLight,
    transferBlue = Color(0xFF2563EB),
    textMuted = TextSecondaryLight
)

val LocalTakaPalette = staticCompositionLocalOf { DarkTakaPalette }

private val DarkColorScheme = darkColorScheme(
    primary = GoldSovereign,
    onPrimary = GoldDeepBronze,
    primaryContainer = GoldAmber,
    onPrimaryContainer = GoldBright,
    secondary = EmeraldGlow,
    onSecondary = NavyVoid,
    secondaryContainer = EmeraldContainerDark,
    onSecondaryContainer = EmeraldGlow,
    tertiary = CrimsonGlow,
    onTertiary = Color.White,
    tertiaryContainer = CrimsonContainerDark,
    onTertiaryContainer = CrimsonGlow,
    background = NavyVoid,
    onBackground = TextPrimaryDark,
    surface = NavySurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = NavyElevated,
    onSurfaceVariant = TextSecondaryDark,
    outline = NavyGlassStroke
)

private val LightColorScheme = lightColorScheme(
    primary = GoldRoyalLight,
    onPrimary = Color.White,
    primaryContainer = GoldContainerLight,
    onPrimaryContainer = GoldDeepBronze,
    secondary = EmeraldLight,
    onSecondary = Color.White,
    secondaryContainer = EmeraldContainerLight,
    onSecondaryContainer = EmeraldLight,
    tertiary = CrimsonLight,
    onTertiary = Color.White,
    tertiaryContainer = CrimsonContainerLight,
    onTertiaryContainer = CrimsonLight,
    background = IvoryBackground,
    onBackground = TextPrimaryLight,
    surface = IvorySurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = IvoryElevated,
    onSurfaceVariant = TextSecondaryLight,
    outline = IvoryStroke
)

val TakaShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun TakaMotionTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val takaPalette = if (darkTheme) DarkTakaPalette else LightTakaPalette

    CompositionLocalProvider(LocalTakaPalette provides takaPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = TakaShapes,
            content = content
        )
    }
}

package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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

private val LightColorScheme = lightColorScheme(
    primary = JuniperPrimary,
    onPrimary = OnJuniperPrimary,
    primaryContainer = JuniperContainer,
    onPrimaryContainer = OnJuniperContainer,
    secondary = SageSecondary,
    onSecondary = OnSageSecondary,
    secondaryContainer = SageContainer,
    onSecondaryContainer = OnSageContainer,
    tertiary = SiennaTertiary,
    onTertiary = OnSiennaTertiary,
    tertiaryContainer = SiennaContainer,
    onTertiaryContainer = OnSiennaContainer,
    background = AlabasterBackground,
    onBackground = InkOnBackground,
    surface = CrispSurface,
    onSurface = InkOnSurface,
    surfaceVariant = StoneSurfaceVariant,
    onSurfaceVariant = SlateOnSurfaceVariant,
    outline = HairlineOutline,
    outlineVariant = HairlineBorderLight
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkMintPrimary,
    onPrimary = DarkOnMintPrimary,
    primaryContainer = DarkMintContainer,
    onPrimaryContainer = DarkOnMintContainer,
    secondary = DarkSageSecondary,
    onSecondary = DarkOnSageSecondary,
    secondaryContainer = DarkSageContainer,
    onSecondaryContainer = DarkOnSageContainer,
    tertiary = DarkSiennaTertiary,
    onTertiary = DarkOnSiennaTertiary,
    tertiaryContainer = DarkSiennaContainer,
    onTertiaryContainer = DarkOnSiennaContainer,
    background = ObsidianBackground,
    onBackground = ChalkOnBackground,
    surface = CharcoalSurface,
    onSurface = ChalkOnSurface,
    surfaceVariant = CharcoalVariant,
    onSurfaceVariant = MistOnSurfaceVariant,
    outline = DarkHairlineOutline,
    outlineVariant = HairlineBorderDark
)

@Immutable
data class PuffLessExtendedColors(
    val gold: Color,
    val goldSoft: Color,
    val vitality: Color,
    val deepBanner: Color,
    val hairline: Color,
    val craving: Color,
    val convenience: Color,
    val social: Color,
    val stress: Color
)

private val LightExtendedColors = PuffLessExtendedColors(
    gold = BurnishedGold,
    goldSoft = BurnishedGoldSoft,
    vitality = VitalityEmerald,
    deepBanner = HeroObsidianCard,
    hairline = HairlineBorderLight,
    craving = TriggerCravingColor,
    convenience = TriggerConvenienceColor,
    social = TriggerSocialColor,
    stress = TriggerStressColor
)

private val DarkExtendedColors = PuffLessExtendedColors(
    gold = Color(0xFFE5A93B),
    goldSoft = Color(0xFF34270D),
    vitality = Color(0xFF45D1A1),
    deepBanner = Color(0xFF0E1B18),
    hairline = HairlineBorderDark,
    craving = Color(0xFFE87A5D),
    convenience = Color(0xFF60A5FA),
    social = Color(0xFFC084FC),
    stress = Color(0xFFE5A93B)
)

val LocalPuffLessColors = staticCompositionLocalOf { LightExtendedColors }

val PuffLessShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PuffLessTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalPuffLessColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PuffLessTypography,
            shapes = PuffLessShapes,
            content = content
        )
    }
}

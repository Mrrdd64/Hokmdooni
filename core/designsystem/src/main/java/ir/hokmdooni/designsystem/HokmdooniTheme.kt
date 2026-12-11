package ir.hokmdooni.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/**
 * یک پالت یکدست برای کل حکم‌دونی (تم شب بنفش).
 * همهٔ صفحه‌ها باید از همین رنگ‌ها استفاده کنند تا هویت بصری یکسان بماند.
 */
object HokmPalette {
    val Night = Color(0xFF140726)
    val NightDeep = Color(0xFF0E0519)
    val Panel = Color(0xFF241242)
    val PanelRaised = Color(0xFF2F1854)

    val Gold = Color(0xFFFFC94A)
    val GoldSoft = Color(0xFFFFE98A)
    val Purple = Color(0xFFA855F7)
    val PurpleDeep = Color(0xFF7A24C9)

    val Blue = Color(0xFF4AA8FF)
    val BlueDeep = Color(0xFF2563EB)
    val Orange = Color(0xFFFF9A3D)
    val OrangeDeep = Color(0xFFEA7317)
    val Mint = Color(0xFF34D399)
    val Coral = Color(0xFFFB7185)

    val Ink = Color(0xFFF6F1FF)
    val Muted = Color(0xFFB6A3D6)
    val Outline = Color(0xFF8A5EAA)

    val CardWhite = Color(0xFFFFFBF2)
}

private val GameColors = darkColorScheme(
    primary = HokmPalette.Gold,
    onPrimary = Color(0xFF34230A),
    primaryContainer = Color(0xFF60491D),
    onPrimaryContainer = HokmPalette.GoldSoft,
    secondary = HokmPalette.Purple,
    onSecondary = Color(0xFF2A063F),
    secondaryContainer = Color(0xFF632080),
    onSecondaryContainer = Color(0xFFFFDFFF),
    tertiary = HokmPalette.Orange,
    onTertiary = Color(0xFF06382D),
    tertiaryContainer = Color(0xFF7A3A13),
    onTertiaryContainer = Color(0xFFFFE0B8),
    background = HokmPalette.Night,
    onBackground = HokmPalette.Ink,
    surface = HokmPalette.Panel,
    onSurface = HokmPalette.Ink,
    surfaceVariant = HokmPalette.PanelRaised,
    onSurfaceVariant = HokmPalette.Muted,
    outline = HokmPalette.Outline,
    error = HokmPalette.Coral,
    onError = Color(0xFF3B100A)
)

private val GameShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun HokmdooniTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GameColors,
        shapes = GameShapes,
        content = content
    )
}

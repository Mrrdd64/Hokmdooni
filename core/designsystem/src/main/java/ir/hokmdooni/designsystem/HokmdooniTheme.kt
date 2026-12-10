package ir.hokmdooni.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val Night = Color(0xFF18052F)
private val Panel = Color(0xFF2A1048)
private val PanelRaised = Color(0xFF3B195F)
private val Gold = Color(0xFFFFD21F)
private val GoldSoft = Color(0xFFFFE98A)
private val Mint = Color(0xFFFF8B24)
private val Coral = Color(0xFFFF6B32)
private val Ink = Color(0xFFFFF8EE)
private val Muted = Color(0xFFD4C1E8)

private val GameColors = darkColorScheme(
    primary = Gold,
    onPrimary = Color(0xFF34230A),
    primaryContainer = Color(0xFF60491D),
    onPrimaryContainer = GoldSoft,
    secondary = Color(0xFFD34BFF),
    onSecondary = Color(0xFF2A063F),
    secondaryContainer = Color(0xFF632080),
    onSecondaryContainer = Color(0xFFFFDFFF),
    tertiary = Mint,
    onTertiary = Color(0xFF06382D),
    tertiaryContainer = Color(0xFF7A3A13),
    onTertiaryContainer = Color(0xFFFFE0B8),
    background = Night,
    onBackground = Ink,
    surface = Panel,
    onSurface = Ink,
    surfaceVariant = PanelRaised,
    onSurfaceVariant = Muted,
    outline = Color(0xFF8A5EAA),
    error = Coral,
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

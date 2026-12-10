package ir.hokmdooni.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val Night = Color(0xFF101A2D)
private val Panel = Color(0xFF1B2942)
private val PanelRaised = Color(0xFF263753)
private val Gold = Color(0xFFFFC857)
private val GoldSoft = Color(0xFFFFE3A0)
private val Mint = Color(0xFF57D6B0)
private val Coral = Color(0xFFFF806B)
private val Ink = Color(0xFFF5F2EA)
private val Muted = Color(0xFFB4C0D3)

private val GameColors = darkColorScheme(
    primary = Gold,
    onPrimary = Color(0xFF34230A),
    primaryContainer = Color(0xFF60491D),
    onPrimaryContainer = GoldSoft,
    secondary = Color(0xFF78B8FF),
    onSecondary = Color(0xFF092747),
    secondaryContainer = Color(0xFF244B70),
    onSecondaryContainer = Color(0xFFD8EAFF),
    tertiary = Mint,
    onTertiary = Color(0xFF06382D),
    tertiaryContainer = Color(0xFF145545),
    onTertiaryContainer = Color(0xFFBDF7E7),
    background = Night,
    onBackground = Ink,
    surface = Panel,
    onSurface = Ink,
    surfaceVariant = PanelRaised,
    onSurfaceVariant = Muted,
    outline = Color(0xFF536681),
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

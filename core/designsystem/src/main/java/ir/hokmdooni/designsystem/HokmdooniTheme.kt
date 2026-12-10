package ir.hokmdooni.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val Cream = Color(0xFFFFF4DE)
private val White = Color(0xFFFFFEFA)
private val Navy = Color(0xFF34405C)
private val Coral = Color(0xFFFF6B81)
private val Purple = Color(0xFF9875E8)
private val Mint = Color(0xFF66DDAA)

private val GameColors = lightColorScheme(
    primary = Coral, onPrimary = White,
    primaryContainer = Color(0xFFFFDCE2), onPrimaryContainer = Color(0xFF702C3B),
    secondary = Purple, onSecondary = White,
    secondaryContainer = Color(0xFFE8DEFF), onSecondaryContainer = Color(0xFF40316E),
    tertiary = Mint, onTertiary = Color(0xFF174B3C),
    tertiaryContainer = Color(0xFFD9F8E9), onTertiaryContainer = Color(0xFF245A48),
    background = Cream, onBackground = Navy,
    surface = White, onSurface = Navy,
    surfaceVariant = Color(0xFFFFEBD0), onSurfaceVariant = Color(0xFF68718A),
    outline = Color(0xFFE5CBA9), error = Color(0xFFBA344F), onError = White
)

private val GameShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp), small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp), large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun HokmdooniTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = GameColors, shapes = GameShapes, content = content)
}

package ir.hokmdooni.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CandyCream = Color(0xFFFFF3FB)
private val CandyWhite = Color(0xFFFFFEFF)
private val CandyInk = Color(0xFF49305F)
private val CandyPink = Color(0xFFFF5D9E)
private val CandyPurple = Color(0xFF9A5BEE)
private val CandyBlue = Color(0xFF4BBDF2)
private val CandyMint = Color(0xFF48D5B0)

private val CandyColors = lightColorScheme(
    primary = CandyPink,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFD8EA),
    onPrimaryContainer = Color(0xFF76264C),
    secondary = CandyPurple,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEBDDFF),
    onSecondaryContainer = Color(0xFF4B2879),
    tertiary = CandyBlue,
    onTertiary = Color(0xFF123E62),
    tertiaryContainer = Color(0xFFD8F4FF),
    onTertiaryContainer = Color(0xFF16496A),
    background = CandyCream,
    onBackground = CandyInk,
    surface = CandyWhite,
    onSurface = CandyInk,
    surfaceVariant = Color(0xFFFFE5F1),
    onSurfaceVariant = Color(0xFF896A91),
    outline = Color(0xFFECC4D9),
    error = Color(0xFFBC3159),
    onError = Color.White
)

private val CandyShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(17.dp),
    medium = RoundedCornerShape(23.dp),
    large = RoundedCornerShape(29.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun HokmdooniTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = CandyColors, shapes = CandyShapes, content = content)
}

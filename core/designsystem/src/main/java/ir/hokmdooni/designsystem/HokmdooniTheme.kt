package ir.hokmdooni.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Orange = Color(0xFFFF6B35)
private val Purple = Color(0xFF7057E8)
private val Teal = Color(0xFF16B8A6)

private val LightColors = lightColorScheme(
    primary = Orange, onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE2D6), onPrimaryContainer = Color(0xFF64220B),
    secondary = Purple, onSecondary = Color.White,
    secondaryContainer = Color(0xFFE9E2FF), onSecondaryContainer = Color(0xFF29166F),
    tertiary = Teal, onTertiary = Color.White,
    background = Color(0xFFFFF8F2), onBackground = Color(0xFF282333),
    surface = Color.White, onSurface = Color(0xFF282333),
    surfaceVariant = Color(0xFFF3EDF5), onSurfaceVariant = Color(0xFF716879),
    outline = Color(0xFFE5DCE7)
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF9A73), onPrimary = Color(0xFF4A1605),
    primaryContainer = Color(0xFF743016), onPrimaryContainer = Color(0xFFFFDBCC),
    secondary = Color(0xFFC5B8FF), onSecondary = Color(0xFF30206D),
    tertiary = Color(0xFF72DCCB),
    background = Color(0xFF191522), surface = Color(0xFF241F2E),
    surfaceVariant = Color(0xFF342D40), onSurface = Color(0xFFF8F1FA),
    onSurfaceVariant = Color(0xFFC2B8CB), outline = Color(0xFF51475D)
)

@Composable
fun HokmdooniTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors, content = content)
}

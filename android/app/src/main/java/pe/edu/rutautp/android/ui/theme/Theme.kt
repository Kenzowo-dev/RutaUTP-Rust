package pe.edu.rutautp.android.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LightColors = lightColorScheme(
    primary = RutaColors.primary,
    onPrimary = Color.White,
    primaryContainer = RutaColors.primaryContainer,
    onPrimaryContainer = Color(0xFFFFE8E8),
    secondary = RutaColors.secondary,
    onSecondary = Color.White,
    tertiary = RutaColors.tertiary,
    onTertiary = Color.White,
    background = RutaColors.lightBackground,
    onBackground = RutaColors.lightOnSurface,
    surface = RutaColors.lightSurface,
    onSurface = RutaColors.lightOnSurface,
    surfaceVariant = RutaColors.lightSurfaceContainer,
    onSurfaceVariant = RutaColors.lightOnSurfaceVariant,
    outline = RutaColors.lightOutline,
    error = RutaColors.error,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFB2B7),
    onPrimary = Color(0xFF65001B),
    primaryContainer = Color(0xFF8C0027),
    onPrimaryContainer = Color(0xFFFFDADB),
    secondary = Color(0xFFB4C7FF),
    onSecondary = Color(0xFF1D376A),
    tertiary = Color(0xFF82D3E9),
    onTertiary = Color(0xFF003640),
    background = RutaColors.darkBackground,
    onBackground = RutaColors.darkOnSurface,
    surface = RutaColors.darkSurface,
    onSurface = RutaColors.darkOnSurface,
    surfaceVariant = RutaColors.darkSurfaceContainer,
    onSurfaceVariant = RutaColors.darkOnSurfaceVariant,
    outline = RutaColors.darkOutline,
    error = RutaColors.darkError,
)

private val RutaShapes = Shapes(
    small = androidx.compose.foundation.shape.RoundedCornerShape(RutaShape.small.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(RutaShape.medium.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(RutaShape.large.dp),
)

@Composable
fun RutaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = MaterialTheme.typography.copy(
            headlineLarge = MaterialTheme.typography.headlineLarge.copy(fontSize = 32.sp),
            headlineMedium = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp),
            titleLarge = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
            bodyLarge = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
            bodyMedium = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
            labelMedium = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.4.sp),
        ),
        shapes = RutaShapes,
        content = content,
    )
}

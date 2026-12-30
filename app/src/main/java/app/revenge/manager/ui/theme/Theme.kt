package app.revenge.manager.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Barecord is dark brown. No theme picker, no dynamic color.
private val BarecordColors = darkColorScheme(
    primary = Color(0xFFD8B496),
    onPrimary = Color(0xFF3E2723),
    primaryContainer = Color(0xFF795548),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFFBCAAA4),
    onSecondary = Color(0xFF3E2723),
    secondaryContainer = Color(0xFF4E342E),
    onSecondaryContainer = Color(0xFFD8B496),
    tertiary = Color(0xFFD8B496),
    onTertiary = Color(0xFF3E2723),
    tertiaryContainer = Color(0xFF4E342E),
    onTertiaryContainer = Color(0xFFF5F0EB),
    background = Color(0xFF120C0A),
    onBackground = Color(0xFFF5F0EB),
    surface = Color(0xFF1E1512),
    onSurface = Color(0xFFF5F0EB),
    surfaceVariant = Color(0xFF2A1D18),
    onSurfaceVariant = Color(0xFFB4A59B),
    outline = Color(0xFF5D4037),
    error = Color(0xFFD8B496),
    onError = Color(0xFF3E2723),
    errorContainer = Color(0xFF3E2723),
    onErrorContainer = Color(0xFFF5F0EB),
)

@Composable
fun RevengeManagerTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BarecordColors,
        typography = Typography,
        content = content
    )
}

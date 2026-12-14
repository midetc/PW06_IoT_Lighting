package ua.kpi.pw06.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DeepTeal = Color(0xFF0F3D3E)
private val SoftGold = Color(0xFFE8B86D)
private val Mint = Color(0xFF7BC8A4)
private val Cream = Color(0xFFF8F4EC)

private val LightColors = lightColorScheme(
    primary = DeepTeal,
    onPrimary = Color.White,
    secondary = SoftGold,
    tertiary = Mint,
    background = Cream,
    surface = Color.White,
    onBackground = DeepTeal,
    onSurface = DeepTeal
)

private val DarkColors = darkColorScheme(
    primary = Mint,
    onPrimary = DeepTeal,
    secondary = SoftGold,
    background = Color(0xFF102126),
    surface = Color(0xFF1A3036),
    onBackground = Color(0xFFF2F7F5),
    onSurface = Color(0xFFF2F7F5)
)

@Composable
fun PW06Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}

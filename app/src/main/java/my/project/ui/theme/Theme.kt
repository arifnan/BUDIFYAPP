package my.project.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Ini adalah palet warna untuk Material 3
private val LightColorScheme = lightColorScheme(
    primary = Blue,
    //primary = Orange,
    secondary = DarkBlue,
    background = White,
    surface = White,
    onPrimary = White,
    onSecondary = White,
    onBackground = Black,
    onSurface = Black
)

// Palet warna gelap bisa ditambahkan di sini nanti jika diperlukan
// private val DarkColorScheme = darkColorScheme(...)

@Composable
fun BudifyAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme // Kita fokus pada tema terang
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Mengatur warna status bar agar sesuai dengan warna utama
            window.statusBarColor = DarkOrange.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme, // Parameter di M3 adalah 'colorScheme', bukan 'colors'
        typography = Typography,
        content = content
    )
}
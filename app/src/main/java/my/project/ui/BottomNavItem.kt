package my.project.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

// Sealed class untuk mendefinisikan setiap item di Bottom Navigation Bar
sealed class BottomNavItem(val route: String, val icon: ImageVector, val title: String) {
    object Dashboard : BottomNavItem("dashboard", Icons.Default.Home, "Dasbor")
    object History : BottomNavItem("transaction_history", Icons.Default.List, "Riwayat")
    object Kalender : BottomNavItem("calendar_screen", Icons.Default.CalendarToday, "Kalender")
    object Statistik : BottomNavItem("chart_screen", Icons.Default.BarChart, "Statistik")
    object Profile : BottomNavItem("profile", Icons.Default.Person, "Profil")
}

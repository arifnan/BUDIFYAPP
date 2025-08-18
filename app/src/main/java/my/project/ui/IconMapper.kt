package my.project.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

// Objek ini berfungsi sebagai "kamus" untuk menerjemahkan nama ikon dari API
// menjadi objek ImageVector yang bisa ditampilkan di UI.
object IconMapper {
    private val iconMap = mapOf(
        // Needs
        "home" to Icons.Default.Home,
        "fastfood" to Icons.Default.Fastfood,
        "commute" to Icons.Default.Commute,
        "school" to Icons.Default.School,
        "signal_cellular_alt" to Icons.Default.SignalCellularAlt,
        // Wants
        "local_cafe" to Icons.Default.LocalCafe,
        "movie" to Icons.Default.Movie,
        "sports_esports" to Icons.Default.SportsEsports,
        "checkroom" to Icons.Default.Checkroom,
        "subscriptions" to Icons.Default.Subscriptions,
        // Savings
        "savings" to Icons.Default.Savings,
        "health_and_safety" to Icons.Default.HealthAndSafety,
        "account_balance" to Icons.Default.AccountBalance,
        "flight" to Icons.Default.Flight
    )

    // Fungsi untuk mendapatkan ikon. Jika nama tidak ditemukan,
    // akan mengembalikan ikon default (misalnya, ikon tag).
    fun getIcon(name: String): ImageVector {
        return iconMap[name.lowercase()] ?: Icons.Default.Label
    }
}

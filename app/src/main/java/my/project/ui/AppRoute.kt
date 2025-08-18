package my.project.ui

sealed class AppRoute(val route: String) {
    object Splash : AppRoute("splash_screen")
    object Onboarding : AppRoute("onboarding_screen")
    object Login : AppRoute("login_screen")
    object Register : AppRoute("register_screen")

    // Rute-rute ini sekarang akan menjadi bagian dari MainScreen
    // object Dashboard: AppRoute("dashboard")
    // object Profile : AppRoute("profile_screen")
    // object AddTransaction : AppRoute("add_transaction_screen")
    // object TransactionHistory : AppRoute("transaction_history_screen")

    // Rute yang bisa diakses dari dalam MainScreen
    object Settings : AppRoute("settings")
    object AddTransaction : AppRoute("add_transaction_screen")
    object Chart : AppRoute("chart_screen")
    object Achievement : AppRoute("achievement_screen")

    // Rute baru untuk menampung semua layar utama dengan navbar
    object Main : AppRoute("main")

}

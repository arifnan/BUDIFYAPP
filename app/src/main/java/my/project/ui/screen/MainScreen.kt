package my.project.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import my.project.ui.AppRoute
import my.project.ui.BottomNavItem
import my.project.ui.viewmodel.*

@Composable
fun MainScreen(onLogout: () -> Unit, initialNavigateTo: String? = null) {
    val navController = rememberNavController()   // hanya ini saja
    var handled by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(initialNavigateTo, handled) {
        if (!handled && initialNavigateTo == "notifications") {
            handled = true
            navController.navigate("notifications") // pakai navController yang sama
        }
    }

    Scaffold(
        bottomBar = { BottomNavigationBar(navController = navController) }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            MainNavigationGraph(
                navController = navController,
                onLogout = onLogout
            )
        }
    }
}


@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val items = listOf(
        BottomNavItem.Dashboard,
        BottomNavItem.History,
        BottomNavItem.Kalender, // <-- Diubah
        BottomNavItem.Statistik,
        BottomNavItem.Profile
    )
    NavigationBar {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination

        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.title) },
                label = { Text(item.title) },
                selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

@Composable
fun MainNavigationGraph(navController: NavHostController, onLogout: () -> Unit) {
    val context = LocalContext.current.applicationContext
    NavHost(navController, startDestination = BottomNavItem.Dashboard.route) {
        composable(BottomNavItem.Dashboard.route) {
            val dashboardViewModel: DashboardViewModel = viewModel(factory = DashboardViewModelFactory(context))
            DashboardScreen(
                dashboardViewModel = dashboardViewModel,
                onProfileClick = { navController.navigate(BottomNavItem.Profile.route) },
                onAddTransactionClick = { navController.navigate(AppRoute.AddTransaction.route) },
                onNavigateToHistory = { navController.navigate(BottomNavItem.History.route) },
                onNavigateToNotifications = { navController.navigate("notifications") }
            )
        }
        composable(BottomNavItem.History.route) {
            val historyViewModel: TransactionHistoryViewModel = viewModel(factory = TransactionHistoryViewModelFactory(context))
            TransactionHistoryScreen(
                viewModel = historyViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(BottomNavItem.Kalender.route) {
            val calendarViewModel: CalendarViewModel = viewModel(factory = CalendarViewModelFactory(context))
            CalendarScreen(viewModel = calendarViewModel, onAddTransactionClick = { navController.navigate(AppRoute.AddTransaction.route) },)
        }
        composable(BottomNavItem.Statistik.route) {
            val chartViewModel: ChartViewModel = viewModel(factory = ChartViewModelFactory(context))
            ChartScreen(
                viewModel = chartViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("notifications") {
            NotificationScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(BottomNavItem.Profile.route) {
            val profileViewModel: ProfileViewModel = viewModel(
                factory = ProfileViewModelFactory(LocalContext.current)
            )
            ProfileScreen(
                profileViewModel = profileViewModel,
                onNavigateBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate("login") {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                onNavigateToSettings = { /* Aksi ke halaman setting */ },
                // HUBUNGKAN TOMBOL KE RUTE BARU
                onNavigateToAchievement = {
                    navController.navigate("achievement")
                }
            )
        }

        // --- TAMBAHKAN BLOK INI ---
        // Mendaftarkan layar achievement
        composable("achievement") {
            AchievementScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        // -------------------------

        // --- SCREEN BARU (MASIH KOSONG) DIDAFTARKAN DI SINI ---
        composable(AppRoute.Achievement.route) {
            // Nanti kita akan buat AchievementScreen di sini
            // Untuk sementara, kita bisa tampilkan placeholder
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Halaman Achievement (Segera Hadir)")
            }
        }

        // Layar yang diakses dari dalam, bukan dari navbar
        composable(AppRoute.AddTransaction.route) {
            val addTransactionViewModel: AddTransactionViewModel = viewModel(factory = AddTransactionViewModelFactory(context))
            AddTransactionScreen(
                viewModel = addTransactionViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(AppRoute.Settings.route) {
            val settingsViewModel: SettingsViewModel = viewModel(factory = SettingsViewModelFactory(context))
            SettingsScreen(
                viewModel = settingsViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

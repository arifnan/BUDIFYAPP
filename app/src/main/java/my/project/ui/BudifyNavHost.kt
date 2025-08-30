package my.project.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import my.project.data.local.SessionManager
import my.project.ui.screen.*
import my.project.ui.viewmodel.*

@Composable
fun BudifyNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    launchNavigateTo: String? = null
) {
    val context = LocalContext.current.applicationContext

    NavHost(
        navController = navController,
        startDestination = AppRoute.Splash.route,
        modifier = modifier
    ) {
        composable(AppRoute.Splash.route) {
            val sessionManager = SessionManager(context)
            val token by sessionManager.authToken.collectAsState(initial = null)
            var hasNavigated by remember { mutableStateOf(false) }

            val navigate: (String) -> Unit = { route ->
                if (!hasNavigated) {
                    navController.navigate(route) {
                        popUpTo(AppRoute.Splash.route) { inclusive = true }
                    }
                    hasNavigated = true
                }
            }

            LaunchedEffect(token) {
                if (token != null) { // Berjalan saat DataStore selesai memuat
                    val nextRoute = if (token.isNullOrBlank()) AppRoute.Onboarding.route else AppRoute.Main.route
                    navigate(nextRoute)
                }
            }

            SplashScreen(onTimeout = {
                // Fallback jika DataStore sangat lambat atau tidak mengembalikan nilai
                val nextRoute = if (token.isNullOrBlank()) AppRoute.Onboarding.route else AppRoute.Main.route
                navigate(nextRoute)
            })
        }

        // ... (sisa kode NavHost Anda tetap sama)
        composable(AppRoute.Onboarding.route) {
            OnboardingScreen(onFinish = {
                navController.navigate(AppRoute.Register.route) { popUpTo(AppRoute.Onboarding.route) { inclusive = true } }
            })
        }

        val onAuthSuccess: () -> Unit = {
            navController.navigate(AppRoute.Main.route) {
                popUpTo(navController.graph.startDestinationId) { inclusive = true }
            }
        }

        composable(AppRoute.Register.route) {
            val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(context))
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = onAuthSuccess,
                onNavigateToLogin = { navController.navigate(AppRoute.Login.route) }
            )
        }

        composable(AppRoute.Login.route) {
            val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(context))
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = onAuthSuccess,
                onNavigateToRegister = {
                    navController.navigate(AppRoute.Register.route) { popUpTo(AppRoute.Login.route) { inclusive = true } }
                }
            )
        }

        composable(AppRoute.Main.route) {
            MainScreen(
                initialNavigateTo = launchNavigateTo,  // ⬅️ cukup diteruskan
                onLogout = {
                    navController.navigate(AppRoute.Login.route) {
                        popUpTo(AppRoute.Main.route) { inclusive = true }
                    }
                }
            )
        }
    }
}

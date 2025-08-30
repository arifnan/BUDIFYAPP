package my.project.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import my.project.data.network.ApiClient
import my.project.data.network.DashboardResponse
import my.project.data.network.ApiService
import my.project.util.maybeShowNotification

data class Reward(
    val title: String,
    val quote: String,
    val isGrandCelebration: Boolean
)

class DashboardViewModel(private val apiService: ApiService) : ViewModel() {

    private val _dashboardState = MutableStateFlow<DashboardResponse?>(null)
    val dashboardState = _dashboardState.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    private val _reward = MutableStateFlow<Reward?>(null)
    val reward = _reward.asStateFlow()

    private var achievementShown = false

    fun fetchDashboardData() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = apiService.getDashboard()
                if (response.isSuccessful) {
                    val body = response.body()
                    _dashboardState.value = body

                    if (body != null && body.hasNewAchievement && !achievementShown) {
                        val quote = body.newAchievement?.quote

                        _reward.value = Reward(
                            title = "Selamat! 🎉",
                            quote = quote?.text ?: "Kamu telah mempertahankan tabunganmu dengan baik!",
                            isGrandCelebration = true
                        )
                        achievementShown = true
                    }
                }
            } catch (e: Exception) {
                // TODO: Tambahkan error handling jika perlu
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun dismissReward() {
        _reward.value = null
    }
    fun sendNotification(context: Context, title: String, body: String, category: String) {
        viewModelScope.launch {
            try {
                val api = apiService
                maybeShowNotification(context, api, category, title, body)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

}

class DashboardViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            val apiService = ApiClient.getApiService(context)
            @Suppress("UNCHECKED_CAST")
            return DashboardViewModel(apiService) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

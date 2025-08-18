package my.project.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
// Import ini sekarang menjadi kurang penting karena kita akan menggunakan nama lengkap
import my.project.data.network.ApiClient
import my.project.data.network.ApiService

class AchievementViewModel(private val apiService: ApiService) : ViewModel() {

    // REVISI: Gunakan nama path lengkap untuk List
    private val _achievements = MutableStateFlow<List<my.project.data.model.Achievement>>(emptyList())
    val achievements = _achievements.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    init {
        fetchAchievements()
    }

    private fun fetchAchievements() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = apiService.getAchievements()
                if (response.isSuccessful) {
                    // Berikan nilai default jika body null
                    _achievements.value = response.body() ?: emptyList()
                }
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun markAsViewed() {
        viewModelScope.launch {
            try {
                apiService.markAchievementsAsViewed()
            } catch (e: Exception) {
                // Gagal menandai, tidak apa-apa
            }
        }
    }
}

class AchievementViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AchievementViewModel::class.java)) {
            val apiService = ApiClient.getApiService(context)
            @Suppress("UNCHECKED_CAST")
            return AchievementViewModel(apiService) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
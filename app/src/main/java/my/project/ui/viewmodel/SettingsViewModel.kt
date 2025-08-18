package my.project.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import my.project.data.model.User
import my.project.data.network.ApiClient
import my.project.data.network.ApiService

class SettingsViewModel(private val apiService: ApiService) : ViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user = _user.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage = _toastMessage.asStateFlow()

    init {
        // Ambil data user saat ini untuk mengetahui siklus yang sedang aktif
        getCurrentUser()
    }

    private fun getCurrentUser() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = apiService.getUser()
                if (response.isSuccessful) {
                    _user.value = response.body()
                }
            } catch (e: Exception) {
                _toastMessage.value = "Gagal memuat data pengaturan"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateCycle(newCycle: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = apiService.updateBudgetCycle(newCycle)
                if (response.isSuccessful) {
                    _user.value = response.body() // Perbarui data user dengan siklus baru
                    _toastMessage.value = "Siklus berhasil diubah!"
                } else {
                    _toastMessage.value = "Gagal mengubah siklus"
                }
            } catch (e: Exception) {
                _toastMessage.value = "Terjadi kesalahan jaringan"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun onToastShown() {
        _toastMessage.value = null
    }
}

class SettingsViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            val apiService = ApiClient.getApiService(context)
            @Suppress("UNCHECKED_CAST")
            return SettingsViewModel(apiService) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

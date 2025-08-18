package my.project.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import my.project.data.model.Notification
import my.project.data.network.ApiClient
import my.project.data.network.ApiService

class NotificationViewModel(private val apiService: ApiService) : ViewModel() {

    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications = _notifications.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    init {
        fetchNotifications()
    }

    private fun fetchNotifications() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = apiService.getNotifications()
                if (response.isSuccessful) {
                    _notifications.value = response.body() ?: emptyList()
                }
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteNotification(notification: Notification) {
        // Hapus dari UI secara langsung untuk respons cepat
        _notifications.update { currentList ->
            currentList.filter { it.id != notification.id }
        }

        // Kirim permintaan hapus ke server di background
        viewModelScope.launch {
            try {
                apiService.deleteNotification(notification.id)
            } catch (e: Exception) {
                // Jika gagal, muat ulang daftar dari server untuk sinkronisasi
                fetchNotifications()
            }
        }
    }
}

class NotificationViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NotificationViewModel::class.java)) {
            val apiService = ApiClient.getApiService(context)
            @Suppress("UNCHECKED_CAST")
            return NotificationViewModel(apiService) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
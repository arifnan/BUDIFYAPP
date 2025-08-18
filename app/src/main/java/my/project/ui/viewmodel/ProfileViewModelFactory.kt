package my.project.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import my.project.data.local.SessionManager
import my.project.data.network.ApiClient
import my.project.data.network.ApiService

class ProfileViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            // Membuat ApiService & SessionManager di dalam Factory
            val apiService = ApiClient.getApiService(context)
            val sessionManager = SessionManager(context)
            @Suppress("UNCHECKED_CAST")
            return ProfileViewModel(apiService, sessionManager, context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
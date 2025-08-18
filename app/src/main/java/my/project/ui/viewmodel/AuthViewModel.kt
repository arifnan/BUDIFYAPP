package my.project.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import my.project.data.local.SessionManager
import my.project.data.network.ApiClient
import my.project.data.network.ApiService

enum class AuthState { IDLE, LOADING, SUCCESS, FAILED, LOGGED_IN }

data class ValidationErrorResponse(
    val message: String,
    val errors: Map<String, List<String>>
)

class AuthViewModel(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) : ViewModel() {

    var name by mutableStateOf("")
    var email by mutableStateOf("")
    var password by mutableStateOf("")

    private val _authState = MutableStateFlow(AuthState.IDLE)
    val authState = _authState.asStateFlow()

    private val _errorMessage = MutableStateFlow("")
    val errorMessage = _errorMessage.asStateFlow()

    init {
        checkIfAlreadyLoggedIn()
    }

    private fun checkIfAlreadyLoggedIn() {
        viewModelScope.launch {
            sessionManager.authToken.collect { token ->
                if (!token.isNullOrEmpty()) {
                    Log.d("AuthViewModel", "Token ditemukan, user sudah login: $token")
                    _authState.value = AuthState.LOGGED_IN
                } else {
                    Log.d("AuthViewModel", "Token kosong, user belum login.")
                }
            }
        }
    }

    fun register() {
        _authState.value = AuthState.LOADING
        viewModelScope.launch {
            try {
                val response = apiService.register(name, email, password)
                if (response.isSuccessful) {
                    login(isAfterRegister = true)
                } else {
                    handleValidationError(response.errorBody()?.string())
                }
            } catch (e: Exception) {
                _errorMessage.value = "Terjadi kesalahan jaringan: ${e.message}"
                _authState.value = AuthState.FAILED
            }
        }
    }

    fun login(isAfterRegister: Boolean = false) {
        if (!isAfterRegister) _authState.value = AuthState.LOADING

        viewModelScope.launch {
            try {
                val response = apiService.login(email, password)
                if (response.isSuccessful && response.body() != null) {
                    val token = response.body()?.accessToken

                    if (!token.isNullOrEmpty()) {
                        Log.d("AuthViewModel", "Token login diterima: $token")
                        sessionManager.saveAuthToken(token)
                        sendFcmTokenToServer()
                        _authState.value = AuthState.SUCCESS
                    } else {
                        Log.e("AuthViewModel", "Token kosong dari server")
                        _errorMessage.value = "Token tidak ditemukan di respon server."
                        _authState.value = AuthState.FAILED
                    }
                } else {
                    _errorMessage.value = "Login gagal. Periksa email dan password Anda."
                    _authState.value = AuthState.FAILED
                }
            } catch (e: Exception) {
                _errorMessage.value = "Terjadi kesalahan jaringan: ${e.message}"
                _authState.value = AuthState.FAILED
            }
        }
    }

    private fun handleValidationError(errorBody: String?) {
        val gson = Gson()
        val errorResponseType = object : TypeToken<ValidationErrorResponse>() {}.type
        val errorResponse: ValidationErrorResponse? = gson.fromJson(errorBody, errorResponseType)
        val firstError = errorResponse?.errors?.entries?.firstOrNull()?.value?.firstOrNull()
        _errorMessage.value = firstError ?: "Terjadi kesalahan validasi."
        _authState.value = AuthState.FAILED
    }

    private fun sendFcmTokenToServer() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("FCM", "Gagal mendapatkan token FCM", task.exception)
                return@addOnCompleteListener
            }

            val token = task.result
            Log.d("FCM", "Token FCM: $token")

            viewModelScope.launch {
                try {
                    apiService.registerDeviceToken(token)
                    Log.d("FCM", "Token FCM dikirim ke server.")
                } catch (e: Exception) {
                    Log.e("FCM", "Gagal mengirim token FCM", e)
                }
            }
        }
    }

    fun resetState() {
        _authState.value = AuthState.IDLE
        _errorMessage.value = ""
    }
}

class AuthViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            val apiService = ApiClient.getApiService(context.applicationContext)
            val sessionManager = SessionManager(context.applicationContext)
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(apiService, sessionManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

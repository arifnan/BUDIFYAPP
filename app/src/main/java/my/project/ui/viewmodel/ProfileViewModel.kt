package my.project.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import my.project.data.local.SessionManager
import my.project.data.model.User
import my.project.data.network.ApiClient
import my.project.data.network.ApiService
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

enum class ProfileUiState { IDLE, LOADING, SUCCESS, FAILED }

class ProfileViewModel(
    private val apiService: ApiService,
    private val sessionManager: SessionManager,
    private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState.IDLE)
    val uiState = _uiState.asStateFlow()

    private val _user = MutableStateFlow<User?>(null)
    val user = _user.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage = _toastMessage.asStateFlow()

    private val _profileImageCacheKey = MutableStateFlow(0)
    val profileImageCacheKey = _profileImageCacheKey.asStateFlow()

    init {
        loadUserProfile()
    }

    fun loadUserProfile() {
        _uiState.value = ProfileUiState.LOADING
        viewModelScope.launch {
            try {
                val response = apiService.getUser()
                if (response.isSuccessful) {
                    _user.value = response.body()
                    _uiState.value = ProfileUiState.SUCCESS
                } else {
                    _uiState.value = ProfileUiState.FAILED
                    _toastMessage.value = "Gagal memuat profil"
                }
            } catch (e: Exception) {
                _uiState.value = ProfileUiState.FAILED
                _toastMessage.value = "Kesalahan jaringan"
            }
        }
    }

    fun updateUserName(newName: String) {
        if (newName.isBlank()) {
            _toastMessage.value = "Nama tidak boleh kosong"
            return
        }
        _uiState.value = ProfileUiState.LOADING
        viewModelScope.launch {
            try {
                val response = apiService.updateName(newName)
                if (response.isSuccessful) {
                    _toastMessage.value = "Nama berhasil diperbarui"
                    loadUserProfile()
                } else {
                    _uiState.value = ProfileUiState.FAILED
                    _toastMessage.value = "Gagal memperbarui nama"
                }
            } catch (e: Exception) {
                _uiState.value = ProfileUiState.FAILED
                _toastMessage.value = "Kesalahan jaringan"
            }
        }
    }

    fun uploadProfileImage(imageUri: Uri) {
        _uiState.value = ProfileUiState.LOADING
        viewModelScope.launch {
            try {
                context.contentResolver.openInputStream(imageUri)?.use { inputStream ->
                    val file = File(context.cacheDir, "profile_image_temp.jpg")
                    file.outputStream().use { outputStream ->
                        inputStream.copyTo(outputStream)
                    }
                    val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                    val body = MultipartBody.Part.createFormData("photo", file.name, requestFile)
                    val response = apiService.updatePhoto(body)
                    if (response.isSuccessful) {
                        _toastMessage.value = response.body()?.message ?: "Foto berhasil diunggah"
                        _profileImageCacheKey.update { it + 1 }
                        loadUserProfile()
                    } else {
                        _uiState.value = ProfileUiState.FAILED
                        _toastMessage.value = "Gagal mengunggah foto"
                    }
                }
            } catch (e: Exception) {
                _uiState.value = ProfileUiState.FAILED
                _toastMessage.value = "Kesalahan jaringan: ${e.message}"
            }
        }
    }

    fun deleteProfileImage() {
        _uiState.value = ProfileUiState.LOADING
        viewModelScope.launch {
            try {
                val response = apiService.deletePhoto()
                if (response.isSuccessful) {
                    _toastMessage.value = response.body()?.message ?: "Foto berhasil dihapus"
                    _profileImageCacheKey.update { it + 1 }
                    loadUserProfile()
                } else {
                    _uiState.value = ProfileUiState.FAILED
                    _toastMessage.value = "Gagal menghapus foto"
                }
            } catch (e: Exception) {
                _uiState.value = ProfileUiState.FAILED
                _toastMessage.value = "Kesalahan jaringan"
            }
        }
    }

    fun onToastShown() {
        _toastMessage.value = null
    }

    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                apiService.logout()
            } catch (e: Exception) {
                // Tidak perlu menampilkan error jika logout gagal
            } finally {
                sessionManager.clearAuthToken()
                onSuccess()
            }
        }
    }
}
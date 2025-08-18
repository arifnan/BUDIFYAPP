package my.project.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import my.project.data.model.Transaction
import my.project.data.network.ApiClient
import my.project.data.network.ApiService

class TransactionHistoryViewModel(private val apiService: ApiService) : ViewModel() {

    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions = _transactions.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    init {
        fetchTransactions()
    }

    fun fetchTransactions() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = apiService.getTransactions()
                if (response.isSuccessful) {
                    _transactions.value = response.body() ?: emptyList()
                } else {
                    _errorMessage.value = "Gagal memuat riwayat transaksi"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Terjadi kesalahan jaringan"
            } finally {
                _isLoading.value = false
            }
        }
    }
}

class TransactionHistoryViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TransactionHistoryViewModel::class.java)) {
            val apiService = ApiClient.getApiService(context)
            @Suppress("UNCHECKED_CAST")
            return TransactionHistoryViewModel(apiService) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

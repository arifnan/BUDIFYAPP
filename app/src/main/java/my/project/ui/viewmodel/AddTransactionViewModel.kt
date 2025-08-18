package my.project.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import my.project.data.model.Category
import my.project.data.network.ApiClient
import my.project.data.network.ApiService
import java.text.DecimalFormat
import java.text.NumberFormat

data class ErrorResponse(
    @SerializedName("message")
    val message: String?
)

class AddTransactionViewModel(private val apiService: ApiService) : ViewModel() {

    var amount by mutableStateOf("")
    var note by mutableStateOf("")
    var transactionType by mutableStateOf("expense")
    var selectedCategory by mutableStateOf<Category?>(null)

    var manualCategoryName by mutableStateOf("") // untuk input manual jika "Lainnya"

    private val _needsCategories = MutableStateFlow<List<Category>>(emptyList())
    val needsCategories = _needsCategories.asStateFlow()

    private val _wantsCategories = MutableStateFlow<List<Category>>(emptyList())
    val wantsCategories = _wantsCategories.asStateFlow()

    private val _isLoadingCategories = MutableStateFlow(false)
    val isLoadingCategories = _isLoadingCategories.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage = _toastMessage.asStateFlow()

    private val _showCategorySheet = MutableStateFlow(false)
    val showCategorySheet = _showCategorySheet.asStateFlow()

    private val formatter: NumberFormat = DecimalFormat("#,###")

    init {
        fetchCategories()
    }

    fun openCategorySheet() {
        _showCategorySheet.value = true
    }

    fun closeCategorySheet() {
        _showCategorySheet.value = false
    }

    fun selectCategory(category: Category) {
        selectedCategory = category
        manualCategoryName = "" // reset ketika memilih kategori baru
        closeCategorySheet()
    }

    private fun fetchCategories() {
        _isLoadingCategories.value = true
        viewModelScope.launch {
            try {
                val response = apiService.getCategories()
                if (response.isSuccessful) {
                    response.body()?.let {
                        _needsCategories.value = it.needs
                        _wantsCategories.value = it.wants
                    }
                } else {
                    _toastMessage.value = "Gagal mengambil kategori"
                }
            } catch (e: Exception) {
                _toastMessage.value = "Kesalahan jaringan saat mengambil kategori"
            } finally {
                _isLoadingCategories.value = false
            }
        }
    }

    fun onAmountChange(newAmount: String) {
        val clean = newAmount.replace(".", "")
        if (clean.isEmpty()) {
            amount = ""
            return
        }

        try {
            val parsed = clean.toLong()
            amount = formatter.format(parsed)
        } catch (e: NumberFormatException) {
            // ignore
        }
    }

    val rawAmount: Long
        get() = amount.replace(".", "").toLongOrNull() ?: 0L

    fun saveTransaction(onSuccess: () -> Unit) {
        Log.d("SubmitTransaction", "Mulai menyimpan transaksi...")

        val amountDouble = rawAmount.toDouble()
        if (amountDouble <= 0) {
            _toastMessage.value = "Jumlah transaksi tidak valid"
            return
        }

        if (transactionType == "expense" && selectedCategory == null) {
            _toastMessage.value = "Silakan pilih kategori pengeluaran"
            return
        }

        // Validasi nama kategori manual jika user memilih "Lainnya"
        if (transactionType == "expense" && selectedCategory?.name == "Lainnya" && manualCategoryName.isBlank()) {
            _toastMessage.value = "Silakan isi nama kategori lainnya"
            return
        }

        viewModelScope.launch {
            try {
                val categoryIdToSend = if (transactionType == "expense") {
                    selectedCategory!!.id
                } else {
                    null
                }

                // Catatan diisi nama kategori manual jika "Lainnya", atau pakai note biasa
                val finalNote = if (selectedCategory?.name == "Lainnya") {
                    manualCategoryName
                } else {
                    note.ifBlank { selectedCategory?.name }
                }

                val response = apiService.addTransaction(
                    amount = amountDouble,
                    type = transactionType,
                    categoryId = categoryIdToSend,
                    note = finalNote
                )

                if (response.isSuccessful) {
                    onSuccess()
                } else {
                    val errorBody = response.errorBody()?.string()
                    if (errorBody != null) {
                        try {
                            val errorResponse = Gson().fromJson(errorBody, ErrorResponse::class.java)
                            _toastMessage.value = errorResponse.message ?: "Gagal menyimpan transaksi"
                        } catch (e: Exception) {
                            _toastMessage.value = "Gagal menyimpan transaksi"
                        }
                    } else {
                        _toastMessage.value = "Gagal menyimpan transaksi"
                    }
                }
            } catch (e: Exception) {
                _toastMessage.value = "Terjadi kesalahan jaringan"
            }
        }
    }

    fun onToastShown() {
        _toastMessage.value = null
    }
}

class AddTransactionViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddTransactionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            val apiService = ApiClient.getApiService(context)
            return AddTransactionViewModel(apiService) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

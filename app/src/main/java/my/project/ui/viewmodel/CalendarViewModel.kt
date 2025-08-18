package my.project.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import my.project.data.model.CalendarDaySummary
import my.project.data.model.Transaction
import my.project.data.network.ApiClient
import my.project.data.network.ApiService
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

class CalendarViewModel(private val apiService: ApiService) : ViewModel() {

    private val _monthlySummary = MutableStateFlow<Map<String, CalendarDaySummary>>(emptyMap())
    val monthlySummary = _monthlySummary.asStateFlow()

    private val _selectedDate = MutableStateFlow<LocalDate?>(null)
    val selectedDate = _selectedDate.asStateFlow()

    private val _selectedDateTransactions = MutableStateFlow<List<Transaction>>(emptyList())
    val selectedDateTransactions = _selectedDateTransactions.asStateFlow()

    private val _isDetailLoading = MutableStateFlow(false)
    val isDetailLoading = _isDetailLoading.asStateFlow()

    fun fetchMonthlySummary(yearMonth: YearMonth) {
        viewModelScope.launch {
            try {
                val response = apiService.getCalendarData(yearMonth.year, yearMonth.monthValue)
                if (response.isSuccessful) {
                    val newSummary = response.body() ?: emptyMap()
                    _monthlySummary.update { it + newSummary }
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        _isDetailLoading.value = true
        viewModelScope.launch {
            try {
                val dateString = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
                val response = apiService.getTransactionsByDate(dateString)
                if (response.isSuccessful) {
                    _selectedDateTransactions.value = response.body() ?: emptyList()
                }
            } catch (e: Exception) {
                _selectedDateTransactions.value = emptyList()
            } finally {
                _isDetailLoading.value = false
            }
        }
    }

    fun clearSelectedDate() {
        _selectedDate.value = null
    }
}

class CalendarViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CalendarViewModel::class.java)) {
            val apiService = ApiClient.getApiService(context)
            @Suppress("UNCHECKED_CAST")
            return CalendarViewModel(apiService) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
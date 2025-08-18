package my.project.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import my.project.data.model.ChartDataPoint
import my.project.data.model.ChartSummary
import my.project.data.model.PieChartDataPoint
import my.project.data.network.ApiClient
import my.project.data.network.ApiService

enum class ChartType { LINE, PIE }
enum class LineChartRange(val value: String) {
    WEEKLY("weekly"),
    MONTHLY("monthly"),
    YEARLY("yearly")
}

class ChartViewModel(private val apiService: ApiService) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _selectedChartType = MutableStateFlow(ChartType.LINE)
    val selectedChartType = _selectedChartType.asStateFlow()

    private val _selectedLineChartRange = MutableStateFlow(LineChartRange.WEEKLY)
    val selectedLineChartRange = _selectedLineChartRange.asStateFlow()

    private val _lineChartData = MutableStateFlow<List<ChartDataPoint>>(emptyList())
    val lineChartData = _lineChartData.asStateFlow()

    private val _lineChartSummary = MutableStateFlow<ChartSummary?>(null)
    val lineChartSummary = _lineChartSummary.asStateFlow()

    private val _pieChartData = MutableStateFlow<List<PieChartDataPoint>>(emptyList())
    val pieChartData = _pieChartData.asStateFlow()

    init {
        fetchLineChartData(LineChartRange.WEEKLY)
    }

    fun selectChartType(type: ChartType) {
        _selectedChartType.value = type
        if (type == ChartType.PIE) {
            fetchPieChartData()
        }
    }

    fun selectLineChartRange(range: LineChartRange) {
        _selectedLineChartRange.value = range
        fetchLineChartData(range)
    }

    private fun fetchLineChartData(range: LineChartRange) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = apiService.getLineChartData(range.value)
                if (response.isSuccessful) {
                    _lineChartData.value = response.body()?.chartData ?: emptyList()
                    _lineChartSummary.value = response.body()?.summary
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun fetchPieChartData() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = apiService.getPieChartData()
                if (response.isSuccessful) {
                    _pieChartData.value = response.body() ?: emptyList()
                }
            } finally {
                _isLoading.value = false
            }
        }
    }
}

class ChartViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChartViewModel::class.java)) {
            val apiService = ApiClient.getApiService(context)
            @Suppress("UNCHECKED_CAST")
            return ChartViewModel(apiService) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

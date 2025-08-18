package my.project.data.model

import com.google.gson.annotations.SerializedName

data class ChartSummary(
    @SerializedName("total_income")
    val totalIncome: Double,
    @SerializedName("total_expense")
    val totalExpense: Double,
    @SerializedName("average_expense")
    val averageExpense: Double
)

data class LineChartResponse(
    val summary: ChartSummary,
    @SerializedName("chart_data")
    val chartData: List<ChartDataPoint>
)
    
package my.project.data.model

import com.google.gson.annotations.SerializedName

data class CalendarDaySummary(
    val date: String,
    @SerializedName("total_income")
    val totalIncome: Double,
    @SerializedName("total_expense")
    val totalExpense: Double
)
    
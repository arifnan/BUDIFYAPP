package my.project.data.model

import com.google.gson.annotations.SerializedName

data class PieChartDataPoint(
    @SerializedName("category_name")
    val categoryName: String,
    val total: Double,
    val icon: String?,
    val percentage: Double// <-- Properti baru
)
    
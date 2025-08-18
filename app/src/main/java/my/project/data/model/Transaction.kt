package my.project.data.model

import com.google.gson.annotations.SerializedName

data class Transaction(
    val id: Int,
    @SerializedName("user_id")
    val userId: Int,
    val amount: Double,
    val type: String,
    val note: String?,
    @SerializedName("created_at")
    val createdAt: String,
    val category: Category? // <-- Fix: jadi nullable object
)



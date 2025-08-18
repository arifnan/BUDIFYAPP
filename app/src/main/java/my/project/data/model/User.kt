package my.project.data.model

import com.google.gson.annotations.SerializedName

data class User(
    val id: Int,
    val name: String,
    val email: String,
    @SerializedName("profile_photo_url")
    val profileImageUrl: String?, // Diubah dari profilePhotoPath dan tidak ada lagi 'get()'
    @SerializedName("streak_count")
    val streakCount: Int?,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String,
    @SerializedName("budget_cycle")
    val budgetCycle: String? // "weekly" atau "monthly"
)

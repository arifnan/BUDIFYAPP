package my.project.data.model

import com.google.gson.annotations.SerializedName

data class Achievement(
    val id: Int,
    @SerializedName("user_id")
    val userId: Int,
    @SerializedName("streak_milestone")
    val streakMilestone: Int,
    @SerializedName("is_viewed")
    val isViewed: Boolean,
    val quote: Quote? // Quote bisa null jika ada masalah
)
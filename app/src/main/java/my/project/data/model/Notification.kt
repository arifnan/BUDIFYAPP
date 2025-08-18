package my.project.data.model

import com.google.gson.annotations.SerializedName

data class Notification(
    val id: Int,
    val title: String,
    val body: String,
    @SerializedName("created_at")
    val createdAt: String
)
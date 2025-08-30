package my.project.data.model

import com.google.gson.annotations.SerializedName

data class Notification(
    val id: Int,
    val title: String,
    val body: String,
    val is_read: Boolean,
    val category: String?, // tambahkan ini agar sinkron
    @SerializedName("created_at")
    val createdAt: String
)
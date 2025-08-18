package my.project.data.network

import com.google.gson.annotations.SerializedName
import my.project.data.model.User
import my.project.data.model.Transaction

data class AuthResponse(
    val message: String,
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("token_type")
    val tokenType: String,
    val user: User
)

data class MessageResponse(
    val message: String
)


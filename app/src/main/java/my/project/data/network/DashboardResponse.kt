package my.project.data.network

import com.google.gson.annotations.SerializedName

// Kelas utama yang mewakili seluruh respons JSON dari /api/dashboard
data class DashboardResponse(
    // Kunci-kunci ini berada di level atas JSON
    @SerializedName("total_income")
    val total_income: Double,

    @SerializedName("total_expense")
    val total_expense: Double,

    @SerializedName("remaining_balance")
    val remaining_balance: Double,

    // PERBAIKAN UTAMA DI SINI: Menggunakan "budgets"
    @SerializedName("budgets")
    val budgets: FinancialSummary,

    @SerializedName("user")
    val user: UserData,

    // streakCount tidak ada di JSON yang Anda berikan, jadi kita buat nullable
    @SerializedName("streakCount")
    val streakCount: Int? = 0,

    @SerializedName("has_new_achievement")
    val hasNewAchievement: Boolean = false,

    @SerializedName("new_achievement")
    val newAchievement: AchievementData? = null
)

// Kelas untuk bagian "budgets"
data class FinancialSummary(
    @SerializedName("needs")
    val needs: FinancialPost?,

    @SerializedName("wants")
    val wants: FinancialPost?,

    @SerializedName("savings")
    val savings: FinancialPost?
)

// Kelas untuk setiap pos keuangan (Needs, Wants, Savings)
// PERBAIKAN: Menyesuaikan nama field dengan JSON dari server
data class FinancialPost(
    @SerializedName("spent")
    val spent: Double,

    @SerializedName("budget")
    val budget: Double,

    @SerializedName("remaining")
    val remaining: Double
)

// Kelas untuk data pengguna
data class UserData(
    @SerializedName("name")
    val name: String,

    // PERBAIKAN: Menggunakan "profile_photo_url" sesuai JSON
    @SerializedName("profile_photo_url")
    val profile_photo_url: String?
)

data class AchievementData(
    @SerializedName("id")
    val id: Long,

    @SerializedName("streak_milestone")
    val streakMilestone: Int,

    @SerializedName("quote")
    val quote: QuoteData?
)

data class QuoteData(
    @SerializedName("text")
    val text: String,

    @SerializedName("author")
    val author: String?
)

package my.project.data.model

import com.google.gson.annotations.SerializedName

data class Category(
    val id: Long,
    val name: String,
    val type: String, // "Needs", "Wants", atau "Savings"
    val icon: String? // <-- Properti baru untuk nama ikon
)

// Kelas ini untuk menangani struktur JSON { "Needs": [...], "Wants": [...] }
data class CategorizedResponse(
    @SerializedName("Needs")
    val needs: List<Category>,
    @SerializedName("Wants")
    val wants: List<Category>,
    @SerializedName("Savings")
    val savings: List<Category>
)

package my.project.data.network

import my.project.data.model.Achievement
import my.project.data.model.CalendarDaySummary
import my.project.data.model.CategorizedResponse
import my.project.data.model.ChartDataPoint
import my.project.data.model.LineChartResponse
import my.project.data.model.Notification
import my.project.data.model.PieChartDataPoint
import my.project.data.model.Quote
import my.project.data.model.Transaction
import my.project.data.model.User
import my.project.ui.AppRoute
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query


interface ApiService {

    @FormUrlEncoded
    @POST("api/register")
    suspend fun register(
        @Field("name") name: String,
        @Field("email") email: String,
        @Field("password") password: String
    ): Response<MessageResponse>

    @FormUrlEncoded
    @POST("api/login")
    suspend fun login(
        @Field("email") email: String,
        @Field("password") password: String
    ): Response<AuthResponse>

    @POST("api/logout")
    suspend fun logout(): Response<MessageResponse>

    @GET("api/dashboard") // Pastikan ini mengarah ke "api/dashboard"
    suspend fun getDashboard(): Response<DashboardResponse>

    @GET("api/transactions")
    suspend fun getTransactions(): Response<List<Transaction>>

    @FormUrlEncoded
    @POST("api/transactions")
    suspend fun addTransaction(
        @Field("amount") amount: Double,
        @Field("type") type: String,
        @Field("category_id") categoryId: Long?, // Diubah dari 'category' menjadi 'category_id'
        @Field("note") note: String?
    ): Response<Transaction>

    @GET("api/user")
    suspend fun getUser(): Response<User>


    @FormUrlEncoded
    @POST("api/profile/update-name")
    suspend fun updateName(
        @Field("name") newName: String
    ): Response<User> // Kita harapkan respons berupa data user yang sudah diupdate

    @Multipart
    @POST("api/profile/update-photo")
    suspend fun updatePhoto(
        @Part photo: MultipartBody.Part
    ): Response<MessageResponse> // Atau sesuaikan dengan respons API Anda

    @DELETE("/api/profile/delete-photo")
    suspend fun deletePhoto(): retrofit2.Response<MessageResponse>

    @FormUrlEncoded
    @POST("api/settings/update-cycle")
    suspend fun updateBudgetCycle(
        @Field("cycle") newCycle: String // "weekly" atau "monthly"
    ): Response<User>

    @GET("api/quotes/random")
    suspend fun getRandomQuote(): Response<Quote>

    @GET("api/categories")
    suspend fun getCategories(): Response<CategorizedResponse>

    @GET("api/chart-data")
    suspend fun getChartData(): Response<List<ChartDataPoint>>

    // --- FUNGSI BARU UNTUK MENDAFTARKAN TOKEN ---
    @FormUrlEncoded
    @POST("api/devices/register")
    suspend fun registerDeviceToken(
        @Field("fcm_token") fcmToken: String
    ): Response<MessageResponse>

    @GET("api/calendar-data")
    suspend fun getCalendarData(
        @Query("year") year: Int,
        @Query("month") month: Int
    ): Response<Map<String, CalendarDaySummary>>


    @GET("api/transactions/by-date")
    suspend fun getTransactionsByDate(@Query("date") date: String): Response<List<Transaction>>

    @GET("api/chart-data/line")
    suspend fun getLineChartData(
        @Query("range") range: String
    ): Response<LineChartResponse> // <-- Tipe diubah

    @GET("api/chart-data/pie")
    suspend fun getPieChartData(): Response<List<PieChartDataPoint>>

    @GET("api/achievements")
    suspend fun getAchievements(): Response<List<Achievement>> // Pastikan ini menggunakan Achievement dari data.model

    @POST("api/achievements/mark-as-viewed")
    suspend fun markAchievementsAsViewed(): Response<MessageResponse>
    // --- AKHIR FUNGSI PENTING ---

    @GET("api/notifications")
    suspend fun getNotifications(): Response<List<Notification>>

    @DELETE("api/notifications/{id}")
    suspend fun deleteNotification(@Path("id") notificationId: Int): Response<MessageResponse>

    @FormUrlEncoded
    @POST("api/notifications")
    suspend fun createNotification(
        @Field("title") title: String,
        @Field("body") body: String,
        @Field("category") category: String
    ): Response<Notification>

    @POST("api/notifications/{id}/read")
    suspend fun markAsRead(
        @Path("id") notificationId: Int
    ): Response<MessageResponse>

    @FormUrlEncoded
    @POST("api/notifications")
    suspend fun addNotification(
        @Field("title") title: String,
        @Field("body") body: String
    ): Response<MessageResponse>
}

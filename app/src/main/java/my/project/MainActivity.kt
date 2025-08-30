package my.project

import android.app.NotificationManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import my.project.ui.BudifyNavHost
import my.project.ui.theme.BudifyAppTheme
import my.project.worker.DailyTransactionCheckWorker
import java.util.Calendar
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // bersihkan notifikasi ketika app dibuka
        clearAllNotifications(this)

        // 📌 BACA extra dari PendingIntent notifikasi
        val launchNavigateTo: String? = intent.getStringExtra("navigate_to")

        setContent {
            BudifyAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // ⬇️ kirim ke BudifyNavHost (opsional, aman kalau null)
                    BudifyNavHost(launchNavigateTo = launchNavigateTo)
                }
            }
        }

        // jadwalkan worker jam 01:00
        scheduleDailyCheck(this)
    }

    private fun scheduleDailyCheck(context: Context) {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 16)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            if (before(now)) add(Calendar.DAY_OF_MONTH, 1)
        }
        val delay = target.timeInMillis - now.timeInMillis
        val request = OneTimeWorkRequestBuilder<DailyTransactionCheckWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "DailyTransactionCheck",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    private fun clearAllNotifications(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancelAll()
    }
}

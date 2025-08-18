package my.project.data.network

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import my.project.data.local.SessionManager

class FirebaseService : FirebaseMessagingService() {

    /**
     * Dipanggil saat token FCM baru dibuat atau diperbarui.
     * Di sinilah kita mengirim token ke server Laravel kita.
     */
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM", "New token received: $token")

        // Kirim token ke server jika pengguna sudah login
        // Kita perlu cara untuk mendapatkan ApiService di sini,
        // atau kita bisa menyimpan token dan mengirimkannya saat login/buka aplikasi.
        // Untuk kesederhanaan, kita akan simpan dan kirim saat login.
    }

    /**
     * Dipanggil saat notifikasi diterima ketika aplikasi berada di foreground.
     */
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        remoteMessage.notification?.let {
            Log.d("FCM", "Message Notification Title: ${it.title}")
            Log.d("FCM", "Message Notification Body: ${it.body}")
            // Di sini Anda bisa membuat notifikasi kustom jika diperlukan
        }
    }
}

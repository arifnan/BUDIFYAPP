package my.project.ui.screen

import androidx.annotation.DrawableRes
import my.project.R

data class OnboardingItem(
    @DrawableRes val image: Int,
    val title: String,
    val description: String
) {
    // Di sini kita definisikan data untuk 3 halaman onboarding
    companion object {
        fun getData(): List<OnboardingItem> {
            return listOf(
                OnboardingItem(
                    image = R.drawable.onboardin1,
                    title = "Catat Setiap Transaksi",
                    description = "Mulai kelola keuanganmu dengan mencatat setiap pemasukan dan pengeluaran dengan mudah."
                ),
                OnboardingItem(
                    image = R.drawable.onboarding2,
                    title = "Alokasi Dana Otomatis",
                    description = "Biarkan Budify membagi danamu ke pos Kebutuhan (40%), Keinginan (30%), dan Tabungan (30%) secara otomatis."
                ),
                OnboardingItem(
                    image = R.drawable.onboarding3,
                    title = "Wujudkan Mimpimu",
                    description = "Dengan fitur 'Jejak Impian', pertahankan tabunganmu dan raih motivasi untuk mencapai tujuan finansialmu."
                )
            )
        }
    }
}
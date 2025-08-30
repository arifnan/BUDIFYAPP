package my.project.ui.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import my.project.R
import my.project.data.network.DashboardResponse
import my.project.ui.theme.Blue
import my.project.ui.theme.DangerRed
import my.project.ui.theme.SuccessGreen
import my.project.ui.theme.WarningYellow
import my.project.ui.viewmodel.DashboardViewModel
import my.project.ui.viewmodel.Reward
import my.project.util.NotificationHelper
import java.text.NumberFormat
import java.util.*
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

private data class Particle(val x: Float, var y: Float, val color: Color, val initialSize: Float, val velocityY: Float, val rotation: Float, var alpha: Float)
private data class Balloon(val initialX: Float, var currentY: Float, val color: Color, val size: Float, val swayFactor: Float, val swaySpeed: Float)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    dashboardViewModel: DashboardViewModel,
    onProfileClick: () -> Unit,
    onAddTransactionClick: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToNotifications: () -> Unit
) {
    val isLoading by dashboardViewModel.isLoading.collectAsState()
    val dashboardState by dashboardViewModel.dashboardState.collectAsState()
    val reward by dashboardViewModel.reward.collectAsState()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                dashboardViewModel.fetchDashboardData()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    reward?.let {
        RewardDialog(
            reward = it,
            onDismiss = { dashboardViewModel.dismissReward() }
        )
    }

    Scaffold(
        topBar = {
            HomeTopBar(
                userName = dashboardState?.user?.name ?: "...",
                profileImageUrl = dashboardState?.user?.profile_photo_url,
                onProfileClick = onProfileClick,
                onNotificationClick = onNavigateToNotifications
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddTransactionClick,
                containerColor = Blue,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Transaksi")
            }
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                dashboardState?.let { data ->
                    SummaryCard(data = data,dashboardViewModel = dashboardViewModel)
                    Spacer(modifier = Modifier.height(24.dp))
                } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Gagal memuat data. Coba lagi.")
                }
            }
        }
    }
}

@Composable
fun SummaryCard(
    data: DashboardResponse,
    dashboardViewModel: DashboardViewModel // ✅ tambahin parameter
) {
    val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply {
        maximumFractionDigits = 0
    }

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Total Saldo Tersisa",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                formatter.format(data.remaining_balance),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(24.dp))
            Divider()
            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                data.budgets.needs?.let {
                    BalanceIndicator(
                        remaining = max(0.0, it.remaining),
                        budget = it.budget,
                        name = "Needs",
                        dashboardViewModel = dashboardViewModel // ✅ teruskan ke sini
                    )
                }
                data.budgets.wants?.let {
                    BalanceIndicator(
                        remaining = max(0.0, it.remaining),
                        budget = it.budget,
                        name = "Wants",
                        dashboardViewModel = dashboardViewModel
                    )
                }
                data.budgets.savings?.let {
                    BalanceIndicator(
                        remaining = it.remaining,
                        budget = it.budget,
                        name = "Savings",
                        streakCount = data.streakCount,
                        dashboardViewModel = dashboardViewModel
                    )
                }
            }
        }
    }
}


@Composable
fun HomeTopBar(userName: String, profileImageUrl: String?, onProfileClick: () -> Unit, onNotificationClick: () -> Unit) {
    val cacheBustKey = remember(profileImageUrl) { System.currentTimeMillis().toString() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .clickable { onProfileClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(profileImageUrl) // pakai parameter dari fungsi HomeTopBar
                .memoryCachePolicy(CachePolicy.DISABLED)
                .diskCachePolicy(CachePolicy.DISABLED)
                .crossfade(true)
                .build(),
            contentDescription = "Foto Profil",
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
            contentScale = ContentScale.Crop,
            error = painterResource(id = R.drawable.ic_profile_placeholder)
        )


        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Hello,",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f)
            )
            Text(
                text = userName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        IconButton(onClick = onNotificationClick) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = "Notifications",
                modifier = Modifier.size(28.dp),
                tint = Color.White
            )
        }
    }
}

@Composable
fun BalanceIndicator(
    remaining: Double,
    budget: Double,
    name: String,
    streakCount: Int? = null,
    dashboardViewModel: DashboardViewModel
) {
    val context = LocalContext.current

    val progress = if (budget > 0) {
        (remaining / budget).toFloat().coerceIn(0f, 1f)
    } else 0f
    val percentageRemaining = (progress * 100).toInt()

    // kategori saldo
    val currentCategory = when {
        percentageRemaining >= 50 -> "GREEN"
        percentageRemaining >= 25 -> "YELLOW"
        else -> "RED"
    }

    // 🔥 pakai LaunchedEffect untuk trigger notifikasi berdasarkan kategori
    LaunchedEffect(currentCategory) {
        when (currentCategory) {
            "YELLOW" -> dashboardViewModel.sendNotification(
                context,
                "Saldo $name mulai menipis",
                "Sisa saldo $name tinggal $percentageRemaining%. Harap hati-hati.",
                "low_balance_$name" // kategori unik per balance
            )
            "RED" -> dashboardViewModel.sendNotification(
                context,
                "Saldo $name kritis!",
                "Saldo $name hanya $percentageRemaining%. Segera atur ulang pengeluaran!",
                "critical_balance_$name"
            )
        }
    }

    // --- UI tetap sama ---
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.size(90.dp),
                color = when (currentCategory) {
                    "GREEN" -> SuccessGreen
                    "YELLOW" -> WarningYellow
                    else -> DangerRed
                },
                strokeWidth = 8.dp,
                trackColor = Color.Gray.copy(alpha = 0.2f),
                strokeCap = StrokeCap.Round
            )
            if (streakCount != null) {
                Text("🔥$streakCount", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Blue)
            } else {
                Text("$percentageRemaining%", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(name, fontWeight = FontWeight.Bold)
        Text(
            NumberFormat.getCurrencyInstance(Locale("in", "ID"))
                .apply { maximumFractionDigits = 0 }
                .format(max(0.0, remaining)),
            fontSize = 12.sp
        )
    }
}


@Composable
fun RewardDialog(reward: Reward, onDismiss: () -> Unit) {
    Box(contentAlignment = Alignment.Center) {
        if (reward.isGrandCelebration) {
            CelebrationCanvas()
        }

        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(reward.title, fontWeight = FontWeight.Bold) },
            text = { Text(reward.quote, fontStyle = FontStyle.Italic) },
            confirmButton = {
                Button(onClick = onDismiss) {
                    Text("Lanjutkan!")
                }
            }
        )
    }
}

@Composable
fun CelebrationCanvas() {
    val confettiColors = listOf(Color(0xFFfce18a), Color(0xFFff726d), Color(0xFFb48def), Color(0xFFf4306d), Color(0xFFaacf53))
    val balloonColors = listOf(Color(0xFFff6b6b), Color(0xFFf9d423), Color(0xFF48cae4), Color(0xFF560bad))

    val particles = remember { mutableStateListOf<Particle>() }
    val balloons = remember { mutableStateListOf<Balloon>() }
    val animationProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        particles.addAll(
            (1..150).map {
                Particle(
                    x = Random.nextFloat(),
                    y = -Random.nextFloat() * 0.2f,
                    color = confettiColors.random(),
                    initialSize = Random.nextFloat() * 12f + 8f,
                    velocityY = Random.nextFloat() * 0.3f + 0.2f,
                    rotation = Random.nextFloat() * 360f,
                    alpha = 1f
                )
            }
        )
        balloons.addAll(
            (1..7).map {
                Balloon(
                    initialX = Random.nextFloat(),
                    currentY = 1.1f,
                    color = balloonColors.random(),
                    size = Random.nextFloat() * 30f + 40f,
                    swayFactor = Random.nextFloat() * 20f + 10f,
                    swaySpeed = Random.nextFloat() * 0.5f + 0.5f
                )
            }
        )

        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 5000, easing = LinearEasing)
        )
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val progress = animationProgress.value

        balloons.forEach { balloon ->
            balloon.currentY = 1.1f - (progress * 1.3f)
            val sway = sin(progress * Math.PI * 2 * balloon.swaySpeed) * balloon.swayFactor
            val currentX = balloon.initialX * canvasWidth + sway.toFloat()

            drawLine(
                color = Color.Gray,
                start = Offset(currentX, balloon.currentY * canvasHeight + balloon.size),
                end = Offset(currentX, balloon.currentY * canvasHeight + balloon.size + 100f),
                strokeWidth = 2f
            )
            drawOval(
                color = balloon.color,
                topLeft = Offset(currentX - balloon.size / 2, balloon.currentY * canvasHeight),
                size = Size(balloon.size, balloon.size * 1.2f)
            )
        }

        particles.forEach { particle ->
            particle.y += particle.velocityY * progress * 0.1f
            particle.alpha = 1f - progress

            if (particle.y < 1.1f) {
                withTransform({
                    translate(
                        left = particle.x * canvasWidth,
                        top = particle.y * canvasHeight
                    )
                    rotate(degrees = particle.rotation * progress * 360)
                }) {
                    drawRect(
                        color = particle.color,
                        size = Size(particle.initialSize, particle.initialSize / 2),
                        alpha = particle.alpha
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CelebrationCanvasPreview() {
    MaterialTheme {
        CelebrationCanvas()
    }
}

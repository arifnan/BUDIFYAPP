package my.project.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import my.project.data.model.Achievement
import my.project.ui.viewmodel.AchievementViewModel
import my.project.ui.viewmodel.AchievementViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementScreen(
    onNavigateBack: () -> Unit,
    viewModel: AchievementViewModel = viewModel(factory = AchievementViewModelFactory(LocalContext.current))
) {
    val achievements by viewModel.achievements.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var selectedAchievement by remember { mutableStateOf<Achievement?>(null) }

    // Tandai achievement sebagai sudah dilihat saat layar pertama kali dibuka
    LaunchedEffect(Unit) {
        viewModel.markAsViewed()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pencapaian Saya") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (achievements.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("Anda belum memiliki pencapaian.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentPadding = PaddingValues(16.dp)
            ) {
                items(achievements) { achievement ->
                    AchievementCard(
                        achievement = achievement,
                        onClick = { selectedAchievement = achievement }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }

    // Dialog untuk menampilkan quote lengkap
    selectedAchievement?.let { achievement ->
        AlertDialog(
            onDismissRequest = { selectedAchievement = null },
            title = { Text("Streak ${achievement.streakMilestone} Hari!") },
            text = {
                Column {
                    Text("\"${achievement.quote?.text}\"", fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("– ${achievement.quote?.author}", textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = { selectedAchievement = null }) {
                    Text("Luar Biasa!")
                }
            }
        )
    }
}

@Composable
fun AchievementCard(achievement: Achievement, onClick: () -> Unit) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = "Trophy",
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = "Selamat! Streak ${achievement.streakMilestone} hari menabung",
                    fontWeight = FontWeight.Bold
                )
                achievement.quote?.let {
                    Text(
                        text = "\"${it.text.take(40)}...\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}
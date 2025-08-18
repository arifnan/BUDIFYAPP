package my.project.ui.screen

import android.Manifest
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import my.project.R
import my.project.ui.viewmodel.ProfileUiState
import my.project.ui.viewmodel.ProfileViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profileViewModel: ProfileViewModel,
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAchievement: () -> Unit
) {
    val user by profileViewModel.user.collectAsState()
    val uiState by profileViewModel.uiState.collectAsState()
    val toastMessage by profileViewModel.toastMessage.collectAsState()
    val imageCacheKey by profileViewModel.profileImageCacheKey.collectAsState()
    val context = LocalContext.current

    var showEditNameDialog by remember { mutableStateOf(false) }
    var isInEditMode by remember { mutableStateOf(false) }
    var showImageSourceSheet by remember { mutableStateOf(false) }
    var tempImageUri by remember { mutableStateOf<Uri?>(null) }

    // --- Launcher untuk Galeri ---
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { profileViewModel.uploadProfileImage(it) }
        showImageSourceSheet = false
    }

    // --- Launcher untuk Kamera ---
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success) {
            tempImageUri?.let { profileViewModel.uploadProfileImage(it) }
        }
        showImageSourceSheet = false
    }

    // --- Launcher untuk meminta izin Kamera ---
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            val file = File(context.cacheDir, "camera_photo_${System.currentTimeMillis()}.jpg")
            val newUri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
            tempImageUri = newUri
            cameraLauncher.launch(newUri) // <-- PERBAIKAN: Gunakan variabel lokal 'newUri'
        } else {
            Toast.makeText(context, "Izin kamera ditolak", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            profileViewModel.onToastShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profil Saya") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                ProfileImageSection(
                    imageUrl = user?.profileImageUrl,
                    imageCacheKey = imageCacheKey,
                    isInEditMode = isInEditMode,
                    onEditClick = { showImageSourceSheet = true }
                )

                Spacer(modifier = Modifier.height(16.dp))

                UsernameSection(
                    name = user?.name ?: "Memuat...",
                    isInEditMode = isInEditMode,
                    onEditClick = { showEditNameDialog = true }
                )

                Text(
                    text = user?.email ?: "...",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.weight(1f))

                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column {
                        MenuItem(
                            icon = if (isInEditMode) Icons.Default.Close else Icons.Default.Edit,
                            title = if (isInEditMode) "Batal Mengedit" else "Edit Profil",
                            onClick = { isInEditMode = !isInEditMode }
                        )
                        Divider(modifier = Modifier.padding(horizontal = 16.dp))
                        MenuItem(icon = Icons.Default.EmojiEvents, title = "Pencapaian", onClick = onNavigateToAchievement)
                        Divider(modifier = Modifier.padding(horizontal = 16.dp))
                        MenuItem(icon = Icons.Default.Settings, title = "Pengaturan", onClick = onNavigateToSettings)
                        Divider(modifier = Modifier.padding(horizontal = 16.dp))
                        MenuItem(icon = Icons.AutoMirrored.Filled.ExitToApp, title = "Logout", onClick = { profileViewModel.logout(onLogout) }, isDestructive = true)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (uiState == ProfileUiState.LOADING) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }

            if (showEditNameDialog) {
                EditNameDialog(
                    currentName = user?.name ?: "",
                    onDismiss = { showEditNameDialog = false },
                    onConfirm = { newName ->
                        profileViewModel.updateUserName(newName)
                        showEditNameDialog = false
                    }
                )
            }

            if (showImageSourceSheet) {
                ImageSourceBottomSheet(
                    onDismiss = { showImageSourceSheet = false },
                    onCameraClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    onGalleryClick = { galleryLauncher.launch("image/*") },
                    onDeleteClick = if (user?.profileImageUrl?.contains("ui-avatars") == false) {
                        {
                            profileViewModel.deleteProfileImage()
                            showImageSourceSheet = false
                        }
                    } else null
                )
            }
        }
    }
}

@Composable
fun ProfileImageSection(
    imageUrl: String?,
    imageCacheKey: Int,
    isInEditMode: Boolean,
    onEditClick: () -> Unit
) {
    Box(contentAlignment = Alignment.BottomEnd) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data("$imageUrl?v=$imageCacheKey")
                .diskCachePolicy(CachePolicy.DISABLED)  // Matikan cache disk
                .memoryCachePolicy(CachePolicy.DISABLED) // Matikan cache memory
                .crossfade(true)
                .build(),
            contentDescription = "Foto Profil",
            modifier = Modifier
                .size(240.dp)
                .clip(CircleShape)
                .border(4.dp, MaterialTheme.colorScheme.primary, CircleShape),
            contentScale = ContentScale.Crop,
            error = painterResource(id = R.drawable.ic_profile_placeholder)
        )


        AnimatedVisibility(
            visible = isInEditMode,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            IconButton(
                onClick = onEditClick,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Icon(Icons.Default.CameraAlt, "Ubah Foto", tint = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }
    }
}

@Composable
fun UsernameSection(
    name: String,
    isInEditMode: Boolean,
    onEditClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = if (isInEditMode) Modifier.clickable(onClick = onEditClick) else Modifier
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        AnimatedVisibility(
            visible = isInEditMode,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Icon(
                Icons.Default.Edit,
                "Edit Nama",
                modifier = Modifier.padding(start = 8.dp).size(20.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ImageSourceBottomSheet(
    onDismiss: () -> Unit,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onDeleteClick: (() -> Unit)?
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Foto Profil", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                OptionItem(icon = Icons.Default.PhotoCamera, text = "Kamera", onClick = onCameraClick)
                OptionItem(icon = Icons.Default.PhotoLibrary, text = "Galeri", onClick = onGalleryClick)
                if (onDeleteClick != null) {
                    OptionItem(icon = Icons.Default.Delete, text = "Hapus", onClick = onDeleteClick, isDestructive = true)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun OptionItem(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    val color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .border(1.dp, color, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = text, tint = color)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text, color = color)
    }
}

@Composable
private fun MenuItem(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (isDestructive) MaterialTheme.colorScheme.error else LocalContentColor.current
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = if (isDestructive) MaterialTheme.colorScheme.error else LocalContentColor.current
        )
    }
}

@Composable
fun EditNameDialog(currentName: String, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var text by remember { mutableStateOf(currentName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ubah Nama Anda") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Nama Baru") },
                singleLine = true
            )
        },
        confirmButton = {
            Button(onClick = { onConfirm(text) }) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

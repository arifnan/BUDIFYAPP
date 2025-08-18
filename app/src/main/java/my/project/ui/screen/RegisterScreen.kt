package my.project.ui.screen

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import my.project.R
import my.project.ui.theme.Blue
import my.project.ui.viewmodel.AuthState
import my.project.ui.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    authViewModel: AuthViewModel,
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    val authState by authViewModel.authState.collectAsState()
    val errorMessage by authViewModel.errorMessage.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(authState) {
        if (authState == AuthState.SUCCESS) {
            onRegisterSuccess()
            authViewModel.resetState() // Reset state setelah sukses
        }
    }

    LaunchedEffect(errorMessage) {
        if (errorMessage.isNotBlank()) {
            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
            authViewModel.resetState() // Reset state setelah error ditampilkan
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Buat Akun Baru", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(16.dp))
        Image(
            painter = painterResource(id = R.drawable.onboardin1),
            contentDescription = "Gambar Login",
            modifier = Modifier
                .height(180.dp) // atur ukuran sesuai kebutuhan
                .fillMaxWidth()
        )

        Spacer(Modifier.height(32.dp))
        OutlinedTextField(
            value = authViewModel.name,
            // --- PERBAIKAN DI SINI ---
            onValueChange = { authViewModel.name = it },
            label = { Text("Nama") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = authViewModel.email,
            // --- PERBAIKAN DI SINI ---
            onValueChange = { authViewModel.email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = authViewModel.password,
            // --- PERBAIKAN DI SINI ---
            onValueChange = { authViewModel.password = it },
            label = { Text("Password (min. 8 karakter)") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )
        Spacer(Modifier.height(32.dp))

        if (authState == AuthState.LOADING) {
            CircularProgressIndicator()
        } else {
            Button(onClick = { authViewModel.register() }, modifier = Modifier.fillMaxWidth()) {
                Text("Daftar")
            }
        }
        Spacer(Modifier.height(16.dp))
        ClickableText(
            text = AnnotatedString("Sudah punya akun? Masuk di sini"),
            onClick = { onNavigateToLogin() },
            style = TextStyle(color = Blue)
        )
    }
}

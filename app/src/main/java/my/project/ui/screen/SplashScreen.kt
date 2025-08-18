package my.project.ui.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import my.project.R

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    val alphaAnim = remember { Animatable(0f) }
    val offsetAnim = remember { Animatable(30f) }

    LaunchedEffect(key1 = true) {
        val alphaAnimation = async {
            alphaAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 300) // <-- UBAH INI (Lebih Cepat)
            )
        }
        val offsetAnimation = async {
            offsetAnim.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 300) // <-- UBAH INI (Lebih Cepat)
            )
        }

        alphaAnimation.await()
        offsetAnimation.await()

        delay(1000) // <-- UBAH INI (Lebih Lama)

        onTimeout()
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.logo_),
                contentDescription = "Logo BM",
                modifier = Modifier.size(80.dp)
            )
            Image(
                painter = painterResource(id = R.drawable.logo_bm),
                contentDescription = "Budify Text",
                modifier = Modifier
                    .size(150.dp, 80.dp)
                    .alpha(alphaAnim.value)
                    .offset(x = offsetAnim.value.dp)
            )
        }
    }
}
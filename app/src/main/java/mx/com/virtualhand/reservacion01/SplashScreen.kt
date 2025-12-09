package mx.com.virtualhand.reservacion01

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(nav: NavController) {
    Surface(
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo), // tu logo en drawable
                contentDescription = "App Logo",
                modifier = Modifier.size(180.dp)
            )
        }
    }
    // Aquí metemos la lógica de navegación tras 4s
    LaunchedEffect(Unit) {
        delay(4000) // 4 segundos
        val user = FirebaseAuth.getInstance().currentUser
        nav.navigate(if (user == null) "login" else "home") {
            popUpTo("splash") { inclusive = true }
        }
    }
}
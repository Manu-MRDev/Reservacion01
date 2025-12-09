package mx.com.virtualhand.reservacion01

import androidx.compose.foundation.layout.*
import androidx.compose.material3. Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun PostSplashPreview(){
    Box(Modifier.fillMaxSize(),contentAlignment = Alignment.Center){
        Text(text = "Bienvenido a la app")
    }
}
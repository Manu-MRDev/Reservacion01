package mx.com.virtualhand.reservacion01

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EstadioTenisScreen(nav: androidx.navigation.NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Estadio Tenis") },
                navigationIcon = {
                    TextButton(onClick = { nav.popBackStack() }) { Text("Atrás") }
                }
            )
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Pantalla de Estadio Tenis (1 cancha)")
        }
    }
}

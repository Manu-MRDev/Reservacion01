package mx.com.virtualhand.reservacion01

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth

// Ahora la categoría incluye la ruta a la que navega
data class CategoryUI(val title: String, val subtitle: String, val route: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(nav: NavController) {
    val ctx = LocalContext.current

    val cats = listOf(
        CategoryUI("Pádel",        "2 canchas", Routes.Padel),
        CategoryUI("Tenis",        "6 canchas", Routes.Tenis),
        CategoryUI("Básquetbol",   "1 cancha",  Routes.Basquet),
        CategoryUI("Squash",       "2 canchas", Routes.Squash),
        CategoryUI("Vóleybol",     "1 cancha",  Routes.Voleybol),
        CategoryUI("Estadio Tenis","1 cancha",  Routes.EstadioTenis),
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reservas del Club") },
                actions = {
                    TextButton(onClick = { signOutAndBackToLogin(nav, ctx) }) {
                        Text("Cerrar sesión")
                    }
                }
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            modifier = Modifier.padding(padding).padding(16.dp),
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(cats) { c ->
                CategoryCard(c) {
                    nav.navigate(c.route)
                }
            }
        }
    }
}

@Composable
private fun CategoryCard(c: CategoryUI, onClick: () -> Unit) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clickable { onClick() }
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(c.title, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(c.subtitle)
            Spacer(Modifier.weight(1f))
            Text("Entrar →")
        }
    }
}

/**
 * Cierra sesión de Firebase y de GoogleSignIn.
 * Luego navega a Login y limpia el back stack.
 */
fun signOutAndBackToLogin(nav: NavController, ctx: Context) {
    FirebaseAuth.getInstance().signOut()

    val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestIdToken(ctx.getString(R.string.default_web_client_id))
        .requestEmail()
        .build()
    val googleClient = GoogleSignIn.getClient(ctx, gso)

    googleClient.signOut().addOnCompleteListener {
        nav.navigate(Routes.Login) {
            popUpTo(Routes.Home) { inclusive = true }
        }
    }
}


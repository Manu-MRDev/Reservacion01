package mx.com.virtualhand.reservacion01

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider

@Composable
fun LoginScreen(nav: NavController) {
    val ctx = LocalContext.current
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    // Google login
    val webClientId = ctx.getString(R.string.default_web_client_id)
    val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestIdToken(webClientId)
        .requestEmail()
        .build()
    val googleClient = GoogleSignIn.getClient(ctx, gso)
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                val credential = GoogleAuthProvider.getCredential(account.idToken, null)
                loading = true
                FirebaseAuth.getInstance().signInWithCredential(credential)
                    .addOnCompleteListener { t ->
                        loading = false
                        if (t.isSuccessful) {
                            nav.navigate("home") { popUpTo("login") { inclusive = true } }
                        } else {
                            error = t.exception?.localizedMessage ?: "Error al iniciar sesión"
                        }
                    }
            } catch (e: ApiException) {
                loading = false
                error = e.localizedMessage ?: "Cancelado"
            }
        } else {
            loading = false
            error = "Inicio de sesión cancelado"
        }
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Reservación Club", style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(24.dp))

            // Botón Google
            Button(enabled = !loading, onClick = {
                error = null
                launcher.launch(googleClient.signInIntent)
            }) {
                Text(if (loading) "Ingresando…" else "Continuar con Google")
            }

            Spacer(Modifier.height(12.dp))

            // Botón GitHub
            /*Button(enabled = !loading, onClick = {
                error = null
                loading = true

                val provider = OAuthProvider.newBuilder("github.com")
                provider.addCustomParameter("allow_signup", "true")

                FirebaseAuth.getInstance()
                    .startActivityForSignInWithProvider(ctx as Activity, provider.build())
                    .addOnSuccessListener { authResult ->
                        loading = false
                        nav.navigate("home") { popUpTo("login") { inclusive = true } }
                    }
                    .addOnFailureListener { e ->
                        loading = false
                        error = e.localizedMessage ?: "Error al iniciar sesión con GitHub"
                    }
            }) {
                Text(if (loading) "Ingresando…" else "Continuar con GitHub")
            }*/

            // Mostrar error
            error?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
            }
        }
    }
}





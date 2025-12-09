package mx.com.virtualhand.reservacion01

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import mx.com.virtualhand.reservacion01.ui.theme.Reservacion01Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen()

        setContent {
            Reservacion01Theme {
                val nav = rememberNavController()
                NavHost(navController = nav, startDestination = Routes.Splash) {
                    composable(Routes.Splash) { SplashScreen(nav) }
                    composable(Routes.Login)  { LoginScreen(nav) }
                    composable(Routes.Home)   { HomeScreen(nav) }

                    // ← NUEVO: registrar las pantallas de deportes
                    composable(Routes.Padel)       { PadelScreen(nav) }
                    composable(Routes.Tenis)       { TenisScreen(nav) }
                    composable(Routes.Basquet)     { BasquetScreen(nav) }
                    composable(Routes.Squash)      { SquashScreen(nav) }
                    composable(Routes.Voleybol)    { VoleybolScreen(nav) }
                    composable(Routes.EstadioTenis){ EstadioTenisScreen(nav) }
                }
            }
        }
    }
}






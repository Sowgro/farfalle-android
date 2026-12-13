package net.sowgro.farfalle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import net.sowgro.farfalle.ui.theme.FarfalleTheme
import net.sowgro.farfalle.ui.theme.SettingsScreen

enum class Screen {
    Browser,
    Settings
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FarfalleTheme {
                Scaffold( modifier = Modifier.fillMaxSize() ) { innerPadding ->
                    Main(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun Main(modifier: Modifier) {
    val controller = rememberNavController()

    NavHost(
        navController = controller,
        startDestination = Screen.Browser.name
    ) {
        composable(Screen.Browser.name) {
            BrowserScreen(modifier, navController = controller)
        }
        composable(Screen.Settings.name) {
            SettingsScreen(modifier)
        }
    }
}

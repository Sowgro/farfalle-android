package net.sowgro.farfalle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import net.sowgro.farfalle.ui.theme.FarfalleTheme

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
fun Main(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    val tabs = remember(context) {
        mutableListOf(
            TabContentViewModel(context),
            TabContentViewModel(context, "https://sowgro.net/")
        )
    }
    var selectedTab by remember {
        mutableStateOf(tabs[0]);
    }

    Column(modifier) {
        TabContent(selectedTab)
        Drawer(tabs, selectedTab, setSelectedTab = { selectedTab = it })
    }
}

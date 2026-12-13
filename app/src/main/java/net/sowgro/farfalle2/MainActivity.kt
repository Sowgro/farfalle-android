package net.sowgro.farfalle2

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asExecutor
import net.sowgro.farfalle2.ui.theme.FarfalleTheme
import net.sowgro.farfalle2.ui.theme.SettingsScreen

enum class Screen {
    Browser,
    Bookmarks,
    Settings
}

class MainActivity : ComponentActivity() {
    private val profile: WebViewProfile = DefaultWebViewProfile

    override fun onStop() {
        super.onStop()
        // CookieManager.flush() blocks on disk I/O.
        Dispatchers.IO.asExecutor().execute(profile::flushCookies)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FarfalleTheme {
                Scaffold( modifier = Modifier.fillMaxSize() ) { innerPadding ->
                    Main(modifier = Modifier.padding(innerPadding), profile = profile)
                }
            }
        }
    }
}

@Composable
fun Main(modifier: Modifier, profile: WebViewProfile = DefaultWebViewProfile) {
    val controller = rememberNavController()
    val context = LocalContext.current
    val store = remember(context) {
        SettingsStore(context.getSharedPreferences("settings", Context.MODE_PRIVATE))
    }
    var settings by remember(store) { mutableStateOf(store.load()) }
    val browser = remember(context, profile) { BrowserState(context, settings.homepage, profile) }

    NavHost(
        navController = controller,
        startDestination = Screen.Browser.name,
        enterTransition = { SystemIshTransition.enterTransition },
        exitTransition = { SystemIshTransition.exitTransition },
        popEnterTransition = { SystemIshTransition.popEnterTransition },
        popExitTransition = { SystemIshTransition.popExitTransition }
    ) {
        composable(Screen.Browser.name) {
            BrowserScreen(
                modifier = modifier,
                navController = controller,
                browser = browser,
                onNewTab = { browser.openTab(settings.newTabPage) }
            )
        }
        composable(Screen.Bookmarks.name) {
            val bookmarks = remember(context) {
                BookmarkStore(context.getSharedPreferences("bookmarks", Context.MODE_PRIVATE))
            }
            BookmarksScreen(
                modifier = modifier,
                store = bookmarks,
                currentUrl = browser.selectedTab.url,
                currentTitle = browser.selectedTab.title,
                onOpen = { url ->
                    browser.openTab(url)
                    controller.popBackStack()
                },
                onBack = { controller.popBackStack() }
            )
        }
        composable(Screen.Settings.name) {
            SettingsScreen(
                modifier = modifier,
                settings = settings,
                onSave = {
                    store.save(it)
                    settings = it
                },
                onBack = { controller.popBackStack() }
            )
        }
    }
}

// https://www.reddit.com/r/JetpackCompose/s/7Q5dvCvnSq
object SystemIshTransition {
    val slideTime = 400
    // https://cubic-bezier.com/#.55,0,0,1
    // val easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f) -> md.sys.motion.easing.emphasized.decelerate
    val easing = CubicBezierEasing(0.55f, 0.0f, 0.0f, 1f)

    val enterTransition = slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(slideTime, easing = easing)) + fadeIn(animationSpec = tween(slideTime, easing = easing))
    val exitTransition = slideOutHorizontally(targetOffsetX = { -it }, animationSpec = tween(slideTime, easing = easing)) + fadeOut(animationSpec = tween(slideTime, easing = easing))

    val popExitTransition = slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(slideTime, easing = easing)) + fadeOut(animationSpec = tween(slideTime, easing = easing))
    val popEnterTransition = slideInHorizontally(initialOffsetX = { -it }, animationSpec = tween(slideTime, easing = easing)) + fadeIn(animationSpec = tween(slideTime, easing = easing))
}

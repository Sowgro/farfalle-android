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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import net.sowgro.farfalle2.ui.theme.FarfalleTheme

enum class Screen {
    Browser,
    Bookmarks,
    Profiles,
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
    val context = LocalContext.current
    val sessions = remember(context) { BrowserSessions(context) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(sessions, lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) sessions.flushCookies()
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            sessions.destroy()
        }
    }
    val controller = rememberNavController()
    val profiles = remember(context) {
        ProfileStore(context.getSharedPreferences("profiles", Context.MODE_PRIVATE))
    }
    val active = profiles.active
    val supported = remember { supportsWebViewProfiles() }
    if (!supported && !active.isDefault) {
        ProfilesScreen(
            modifier, profiles,
            onBack = { profiles.select(profiles.profiles.first()) },
            supported = false
        )
        return
    }
    val store = remember(context, active) { active.settingsStore(context) }
    var settings by remember(store) { mutableStateOf(store.load()) }
    val browser = sessions.browserFor(active, settings.homepage)

    NavHost(
        navController = controller,
        startDestination = Screen.Browser.name,
        enterTransition = { SystemIshTransition.enterTransition },
        exitTransition = { SystemIshTransition.exitTransition },
        popEnterTransition = { SystemIshTransition.popEnterTransition },
        popExitTransition = { SystemIshTransition.popExitTransition }
    ) {
        composable(Screen.Browser.name) {
            key(browser) {
                BrowserScreen(
                    modifier = modifier,
                    navController = controller,
                    browser = browser,
                    onNewTab = { browser.openTab(settings.newTabPage) }
                )
            }
        }
        composable(Screen.Profiles.name) {
            ProfilesScreen(modifier, profiles, onBack = { controller.popBackStack() }, supported = supported)
        }
        composable(Screen.Bookmarks.name) {
            val bookmarks = remember(context, active) {
                active.bookmarkStore(context)
            }
            BookmarksScreen(
                modifier = modifier,
                store = bookmarks,
                profileName = active.name,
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

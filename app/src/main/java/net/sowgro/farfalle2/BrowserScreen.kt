package net.sowgro.farfalle2

import android.content.Context
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.AnchoredDraggableDefaults
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asExecutor
import kotlinx.coroutines.launch

class BrowserState(
    private val context: Context,
    homepage: String,
    private val profile: WebViewProfile
) {
    private fun createTab(url: String) = TabContentViewModel(profile.createWebView(context), url)

    val tabs = mutableStateListOf(createTab(homepage))
    var selectedTab by mutableStateOf(tabs.first())

    fun flushCookies() {
        Dispatchers.IO.asExecutor().execute(profile::flushCookies)
    }

    fun openTab(url: String) {
        val tab = createTab(url)
        tabs.add(tab)
        selectedTab = tab
    }

    fun removeTab(t: TabContentViewModel) {
        if (tabs.size <= 1) {
            return
        }
        val prevIndex = tabs.indexOf(t)
        tabs.remove(t)
        selectedTab = tabs.getOrNull(prevIndex - 1) ?: tabs[0]
    }
}

private enum class DrawerPosition { Closed, Open }

private val drawerTapAnimation = tween<Float>(durationMillis = 250)
private val drawerFlingAnimation = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = 400f
)

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun BrowserScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    browser: BrowserState,
    onNewTab: () -> Unit
) {
    val drawer = rememberSaveable(saver = AnchoredDraggableState.Saver<DrawerPosition>()) {
        AnchoredDraggableState(DrawerPosition.Closed)
    }
    val scope = rememberCoroutineScope()
    val peekHeight = 48.dp

    fun moveDrawer(position: DrawerPosition) {
        scope.launch { drawer.animateTo(position, drawerTapAnimation) }
    }

    LaunchedEffect(drawer) {
        snapshotFlow { drawer.offset < 0f }.collect { lifted ->
            if (lifted) browser.selectedTab.updatePreview()
        }
    }

    Box(modifier.fillMaxSize().clipToBounds()) {
        TabContent(
            browser.selectedTab,
            onOpenLink = browser::openTab,
            modifier = Modifier
                .offset { IntOffset(0, drawer.requireOffset().roundToInt()) }
                .padding(bottom = peekHeight)
                .fillMaxSize()
        )
        Surface(
            color = BottomSheetDefaults.ContainerColor,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = BottomSheetDefaults.SheetMaxWidth)
                .fillMaxWidth()
                .layout { measurable, constraints ->
                    val sheet = measurable.measure(constraints)
                    val travel = (sheet.height - peekHeight.roundToPx()).coerceAtLeast(0)
                    // Both the page and drawer move up from the collapsed position.
                    drawer.updateAnchors(DraggableAnchors {
                        DrawerPosition.Closed at 0f
                        if (travel > 0) DrawerPosition.Open at -travel.toFloat()
                    })
                    layout(sheet.width, sheet.height) {
                        sheet.placeRelative(0, travel + drawer.requireOffset().roundToInt())
                    }
                }
                .anchoredDraggable(
                    state = drawer,
                    orientation = Orientation.Vertical,
                    // Keep tab buttons tappable while the drawer opens.
                    enabled = !(drawer.isAnimationRunning && drawer.targetValue == DrawerPosition.Open),
                    flingBehavior = AnchoredDraggableDefaults.flingBehavior(
                        state = drawer,
                        animationSpec = drawerFlingAnimation
                    )
                )
        ) {
            Drawer(
                tabs = browser.tabs,
                onNewTab = {
                    onNewTab()
                    moveDrawer(DrawerPosition.Closed)
                },
                onRemoveTab = {
                    browser.removeTab(it)
                },
                selectedTab = browser.selectedTab,
                setSelectedTab = {
                    browser.selectedTab = it
                    moveDrawer(DrawerPosition.Closed)
                },
                onShowTabs = { moveDrawer(DrawerPosition.Open) },
                navController = navController
            )
        }
    }
}

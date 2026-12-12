package net.sowgro.farfalle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import net.sowgro.farfalle.ui.theme.FarfalleTheme
import kotlin.math.roundToInt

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
@OptIn(ExperimentalMaterial3Api::class)
fun Main(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val sheetState = rememberBottomSheetScaffoldState()
    val bottomSheetState = sheetState.bottomSheetState
    val scope = rememberCoroutineScope()

    val tabs = remember(context) {
        mutableStateListOf(
            TabContentViewModel(context),
            TabContentViewModel(context, "https://sowgro.net/")
        )
    }
    var selectedTab by remember {
        mutableStateOf(tabs[0]);
    }

    val sheetPeekHeight = 48.dp
    val sheetPeekHeightPx = with(LocalDensity.current) { sheetPeekHeight.toPx() }
    var scaffoldHeight by remember { mutableIntStateOf(0) }

    LaunchedEffect(bottomSheetState, sheetPeekHeightPx) {
        snapshotFlow {
            // The sheet can move before its target changes to Expanded.
            scaffoldHeight > 0 &&
                bottomSheetState.requireOffset() < scaffoldHeight - sheetPeekHeightPx
        }.collect { drawerLifted ->
            if (drawerLifted) selectedTab.updatePreview()
        }
    }

    BottomSheetScaffold(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { scaffoldHeight = it.height },
        scaffoldState = sheetState,
        sheetPeekHeight = sheetPeekHeight,
        sheetDragHandle = null,
        sheetShape = RectangleShape,
        sheetShadowElevation = 0.dp,
        // The sheet's drag handler captures touches immediately during an animation.
        sheetSwipeEnabled = !(bottomSheetState.isAnimationRunning &&
            bottomSheetState.targetValue == SheetValue.Expanded),
        sheetContent = {
            Drawer(
                tabs = tabs,
                selectedTab = selectedTab,
                setSelectedTab = {
                    selectedTab = it
                    scope.launch { bottomSheetState.partialExpand() }
                },
                onShowTabs = { scope.launch { bottomSheetState.expand() } },
            )
        }
    ) { contentPadding ->
        TabContent(
            selectedTab,
            Modifier
                .clipToBounds()
                .layout { measurable, constraints ->
                    val content = measurable.measure(constraints)
                    val collapsedSheetTop = content.height - contentPadding.calculateBottomPadding().toPx()
                    layout(content.width, content.height) {
                        val sheetTop = bottomSheetState.requireOffset()
                        content.placeRelative(0, (sheetTop - collapsedSheetTop).roundToInt())
                    }
                }
                .padding(contentPadding)
                .fillMaxSize()
        )
    }
}

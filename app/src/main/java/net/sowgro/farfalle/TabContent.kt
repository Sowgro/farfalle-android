package net.sowgro.farfalle

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex

@Composable
fun TabContent(viewModel: TabContentViewModel, modifier: Modifier = Modifier) {
    val urlTextStyle = TextStyle(fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground)
    Column(modifier) {
        BasicTextField(
            value = viewModel.url ?: "",
            onValueChange = {},
            singleLine = true,
            textStyle = urlTextStyle,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, top = 7.5.dp, end = 10.dp, bottom = 7.5.dp)
                .focusRequester(viewModel.urlFocusRequester),
            decorationBox = { innerTextField ->
                Box {
                    if (viewModel.url.isNullOrEmpty()) {
                        Text("Enter URL or search")
                    }
                    innerTextField()
                }
            },
        )
        if (viewModel.loadingProgress < 100) {
            LinearProgressIndicator(
                gapSize = 0.dp,
                drawStopIndicator = {},
                progress = { viewModel.loadingProgress.toFloat() / 100 },
                strokeCap = StrokeCap.Butt,
                modifier = Modifier
                    .height(2.dp)
                    .fillMaxWidth()
                    .zIndex(1f) // Ensures Item 2 draws on top of Item 3
                    .layout { measurable, constraints ->
                        // Measure the item normally so it renders at full size
                        val placeable = measurable.measure(constraints)

                        // Report height = 0 to the parent Column
                        layout(width = placeable.width, height = 0) {
                            placeable.placeRelative(x = 0, y = -2)
                        }
                    },
            )
        }
        key(viewModel) {
            AndroidView(
                factory = { viewModel.webView },
                modifier = Modifier.fillMaxWidth().weight(1f)
            )
        }
    }
}

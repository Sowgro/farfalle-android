package net.sowgro.farfalle2

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex

@Composable
fun TabContent(
    viewModel: TabContentViewModel,
    onOpenLink: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val urlTextStyle = TextStyle(fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground)
    var userText: TextFieldValue? by remember {
        mutableStateOf(null)
    }

    Column(modifier) {
        BasicTextField(
            value = userText ?: TextFieldValue(viewModel.url ?: ""),
            onValueChange = {
                userText = it
            },
            singleLine = true,
            textStyle = urlTextStyle,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, top = 7.5.dp, end = 10.dp, bottom = 7.5.dp)
                .onFocusChanged {
                    if (it.isFocused) {
                        val text = userText?.text ?: viewModel.url.orEmpty()
                        userText = TextFieldValue(
                            text = text,
                            selection = TextRange(0, text.length),
                        )
                    } else if (!it.hasFocus) {
                        userText = null
                    }
                }
                .focusRequester(viewModel.urlFocusRequester),
            keyboardActions = KeyboardActions(
                onAny = {
                    viewModel.webView.loadUrl(navOrSearch(userText!!.text))
                }
            ),
            decorationBox = { innerTextField ->
                Box {
                    if (viewModel.url.isNullOrEmpty()) {
                        Text("Enter URL or search")
                    }
                    innerTextField()
                }
            },
            cursorBrush = SolidColor(MaterialTheme.colorScheme.onBackground),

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
            LinkContextMenu(viewModel.webView, onOpenLink)
            AndroidView(
                factory = { viewModel.webView },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        }
    }
}
const val SEARCH_ENGINE = "https://google.com/search?q="

fun navOrSearch(s: String): String {
    if (!s.contains(" ") && s.contains(".")) {
        if (s.contains("://")) {
            return s
        } else {
            return "http://" + s
        }
    } else {
        return SEARCH_ENGINE + s.replace(" ", "%20")
    }
}

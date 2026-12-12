package net.sowgro.farfalle

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

@Composable
fun TabSelector(
    tabs: MutableList<TabContentViewModel>,
    selectedTab: TabContentViewModel,
    setSelectedTab: (TabContentViewModel) -> Unit,
) {
    val context = LocalContext.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.horizontalScroll(
            state = rememberScrollState()
        )
    ) {
        tabs.forEach {
            TabItem(
                title = it.title ?: "NO TITLE",
                preview = it.preview,
                onClick = { setSelectedTab(it) },
                isSelected = it == selectedTab
            )
        }
        IconButton(
            onClick = { tabs.add(TabContentViewModel(context)) },
            colors = IconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                disabledContainerColor = Color.Black,
                disabledContentColor = Color.Black
            )
        ) {
            Icon(
                painter = painterResource(R.drawable.add_24px),
                contentDescription = "New"
            )
        }
    }
}

@Composable
private fun TabItem(title: String, preview: ImageBitmap?, onClick: () -> Unit, isSelected: Boolean) {
    Card(
        onClick = onClick,
        elevation = CardDefaults.cardElevation(2.dp),
        border = if (isSelected) {
            BorderStroke(
                width = 3.dp,
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            null
        },
        modifier = Modifier
            .width(200.dp)
            .height(200.dp)
            .padding(10.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp)
        ) {
            if (preview != null) {
                Image(
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopStart,
                    bitmap = preview,
                    contentDescription = "Screenshot of Tab",
                    modifier = Modifier.weight(2f).fillMaxWidth()
                )
            }
            Text(title)
        }
    }
}
package net.sowgro.farfalle

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

@Composable
fun TabSelector(title: String, preview: ImageBitmap?, onClick: () -> Unit) {
    Card(onClick = onClick) {
        Text("Tab")
        Column() {
//            Image(bitmap = preview!!, contentDescription = "Screenshot of Tab")
            Text(title)
        }
    }
}
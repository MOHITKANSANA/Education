package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.util.ImageDataUtils

/**
 * Renders either a standard HTTPS image URL via Coil or an inline Base64 JPEG data URI
 * created from the zero-permission Android Photo Picker.
 */
@Composable
fun SmartImage(
    model: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    if (ImageDataUtils.isDataUri(model)) {
        val bitmap = remember(model) { ImageDataUtils.decodeDataUri(model) }
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
    } else if (model.isNotBlank()) {
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

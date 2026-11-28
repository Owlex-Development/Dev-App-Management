package com.owlex.devmanager.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import android.graphics.BitmapFactory
import com.owlex.devmanager.R
import com.owlex.devmanager.ui.theme.AppTheme
import com.owlex.devmanager.ui.theme.IconSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Loads an image from an internal file path without any image library.
 * Falls back to [fallback] icon when the path is null or unreadable.
 */
@Composable
fun LocalImage(
    path: String?,
    modifier: Modifier = Modifier,
    @DrawableRes fallback: Int = R.drawable.ix_linear_box,
) {
    val p = AppTheme.palette
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = path) {
        value = if (path.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching { BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull()
            }
        }
    }
    val image = bitmap
    if (image != null) {
        Image(bitmap = image, contentDescription = null, modifier = modifier, contentScale = ContentScale.Crop)
    } else {
        Box(modifier.background(p.line), contentAlignment = Alignment.Center) {
            Icon(painterResource(fallback), contentDescription = null, tint = p.muted, modifier = Modifier.size(IconSize.lg))
        }
    }
}

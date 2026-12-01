package pl.szkic.trening.platform

import android.content.ActivityNotFoundException
import android.content.Context
import android.net.Uri
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.res.ResourcesCompat
import pl.szkic.trening.R
import pl.szkic.trening.ui.theme.Ink

/**
 * Returns a launcher that takes a photo with the system camera app (no CAMERA permission needed)
 * and falls back to the photo picker when no camera app is installed.
 */
@Composable
fun rememberPhotoCapture(onPhoto: (front: Boolean, Bitmap) -> Unit): (front: Boolean) -> Unit {
    val context = LocalContext.current
    val pending = remember { booleanArrayOf(true) }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) runCatching { decodeScaled(context, uri) }.getOrNull()?.let { onPhoto(pending[0], it) }
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp -> if (bmp != null) onPhoto(pending[0], bmp) }
    return { front ->
        pending[0] = front
        try {
            camera.launch(null)
        } catch (_: ActivityNotFoundException) {
            gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
    }
}

/**
 * Decodes a gallery photo downsampled to at most ~[maxSide] px on the longer side.
 * Full-resolution phone photos (50+ MP) would otherwise need hundreds of MB and crash with OOM.
 */
private fun decodeScaled(context: Context, uri: Uri, maxSide: Int = 1600): Bitmap? {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxSide) sample *= 2
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
}

/** Barlow 10-unit label paint for chart axes drawn inside a scaled view box. */
@Composable
fun rememberLabelPaint(): Any {
    val context = LocalContext.current
    return remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 10f
            color = Ink.neutral700.toArgb()
            typeface = ResourcesCompat.getFont(context, R.font.barlow_regular)
        }
    }
}

/** Draws [text] at view-box coordinates; [align] −1 left, 0 centre, 1 right. */
fun DrawScope.drawLabel(paint: Any, text: String, x: Float, y: Float, align: Int) {
    val p = paint as Paint
    p.textAlign = when (align) { -1 -> Paint.Align.LEFT; 1 -> Paint.Align.RIGHT; else -> Paint.Align.CENTER }
    drawIntoCanvas { it.nativeCanvas.drawText(text, x, y, p) }
}

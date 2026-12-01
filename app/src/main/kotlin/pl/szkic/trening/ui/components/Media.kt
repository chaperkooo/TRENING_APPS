package pl.szkic.trening.ui.components

import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import android.view.TextureView
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.exoplayer.ExoPlayer
import pl.szkic.trening.ui.theme.Ink
import kotlin.math.max

/**
 * The design's `.duotone` + `filter:grayscale(1)` treatment: the image is turned grey and then
 * blended with the accent colour in `mix-blend-mode: color`. Colour blending keeps the luminance of
 * the backdrop and takes hue/saturation from the accent, which for a grey backdrop is the affine
 * map  out = L + (accent − Lum(accent)), expressible as a single colour matrix.
 */
fun duotoneMatrix(accent: Color = Ink.accent): FloatArray {
    // CSS grayscale(1) luminance weights
    val r = 0.2126f; val g = 0.7152f; val b = 0.0722f
    // W3C compositing Lum() of the accent
    val lumA = 0.3f * accent.red + 0.59f * accent.green + 0.11f * accent.blue
    val or = (accent.red - lumA) * 255f
    val og = (accent.green - lumA) * 255f
    val ob = (accent.blue - lumA) * 255f
    return floatArrayOf(
        r, g, b, 0f, or,
        r, g, b, 0f, og,
        r, g, b, 0f, ob,
        0f, 0f, 0f, 1f, 0f,
    )
}

private val duotoneFilter = ColorFilter.colorMatrix(ColorMatrix(duotoneMatrix()))

@Composable
fun DuotoneImage(res: Int, modifier: Modifier = Modifier, contentScale: ContentScale = ContentScale.Fit) {
    Image(painterResource(res), null, modifier, contentScale = contentScale, colorFilter = duotoneFilter)
}

@Composable
fun DuotoneBitmap(bitmap: ImageBitmap, modifier: Modifier = Modifier) {
    Image(bitmap, null, modifier, contentScale = ContentScale.Crop, colorFilter = duotoneFilter)
}

/**
 * Muted, looping 3D animation (`<video autoplay loop muted playsinline>` with a poster).
 * Rendered into a TextureView so the duotone colour matrix can be applied to the video layer;
 * the poster stays visible until the first frame is drawn. Pauses with the lifecycle.
 */
@Composable
fun LoopingVideo(videoRes: Int, posterRes: Int, modifier: Modifier = Modifier, duotone: Boolean = true) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var firstFrame by remember(videoRes) { mutableStateOf(false) }
    val player = remember(videoRes) {
        ExoPlayer.Builder(context).build().apply {
            volume = 0f
            repeatMode = Player.REPEAT_MODE_ALL
            setMediaItem(MediaItem.fromUri(Uri.parse("android.resource://${context.packageName}/$videoRes")))
            playWhenReady = true
            prepare()
        }
    }
    val texture = remember(videoRes) {
        TextureView(context).apply {
            isOpaque = false
            if (duotone) setLayerPaint(Paint().apply { colorFilter = ColorMatrixColorFilter(duotoneMatrix()) })
        }
    }
    DisposableEffect(player, texture) {
        fun fitCover(v: VideoSize) {
            val vw = texture.width.toFloat(); val vh = texture.height.toFloat()
            if (v.width == 0 || v.height == 0 || vw == 0f || vh == 0f) return
            val s = max(vw / v.width, vh / v.height)
            texture.setTransform(Matrix().apply { setScale(v.width * s / vw, v.height * s / vh, vw / 2, vh / 2) })
        }
        val listener = object : Player.Listener {
            override fun onVideoSizeChanged(videoSize: VideoSize) = fitCover(videoSize)
            override fun onRenderedFirstFrame() { firstFrame = true }
        }
        val layout = android.view.View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> fitCover(player.videoSize) }
        texture.addOnLayoutChangeListener(layout)
        player.addListener(listener)
        player.setVideoTextureView(texture)
        val observer = LifecycleEventObserver { _, e ->
            when (e) {
                Lifecycle.Event.ON_STOP -> player.pause()
                Lifecycle.Event.ON_START -> player.play()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            texture.removeOnLayoutChangeListener(layout)
            player.removeListener(listener)
            player.release()
        }
    }
    Box(modifier) {
        if (duotone) DuotoneImage(posterRes, Modifier.fillMaxSize().alpha(if (firstFrame) 0f else 1f), ContentScale.Crop)
        else Image(painterResource(posterRes), null, Modifier.fillMaxSize().alpha(if (firstFrame) 0f else 1f), contentScale = ContentScale.Crop)
        AndroidView({ texture }, Modifier.fillMaxSize())
    }
}

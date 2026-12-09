package com.expressive.keyboard

import android.media.MediaPlayer
import android.os.Build
import android.view.Surface
import android.view.TextureView
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class PhotoFit { COVER, FIT, STRETCH }

data class PhotoFrame(
    val mode: PhotoFit = PhotoFit.COVER,
    val zoom: Float = 1f,
    val width: Float = 1f,
    val height: Float = 1f,
    val x: Float = 0f,
    val y: Float = 0f
)

@Composable
internal fun KeyboardMediaBackground(
    settings: KeyboardSettings,
    image: ImageBitmap?,
    modifier: Modifier,
    alpha: Float = 1f
) {
    val context = LocalContext.current
    when (settings.bgMediaKind) {
        "VIDEO" -> {
            val file = remember(settings.bgImageVersion) {
                KeyboardPrefs.backgroundMediaFile(context, "VIDEO").takeIf { it.exists() }
            }
            if (file != null) KeyboardVideoBackground(file, settings, modifier, alpha)
            else if (image != null) KeyboardPhoto(image, settings, modifier, alpha)
        }
        "GIF" -> {
            val file = remember(settings.bgImageVersion) {
                KeyboardPrefs.backgroundMediaFile(context, "GIF").takeIf { it.exists() }
            }
            if (file != null) KeyboardAnimatedMedia(file, settings, modifier, alpha)
            else if (image != null) KeyboardPhoto(image, settings, modifier, alpha)
        }
        else -> {
            if (image != null) KeyboardPhoto(image, settings, modifier, alpha)
        }
    }
}

@Composable
internal fun KeyboardAnimatedMedia(
    file: java.io.File,
    settings: KeyboardSettings,
    modifier: Modifier,
    alpha: Float = 1f
) {
    val context = LocalContext.current
    val loader = remember { GifImageLoader.get(context) }
    val frame = settings.photoFrame
    val scaleType = when (frame.mode) {
        PhotoFit.COVER -> ContentScale.Crop
        PhotoFit.FIT -> ContentScale.Fit
        PhotoFit.STRETCH -> ContentScale.FillBounds
    }
    val blur = settings.bgBlurDp
    val blurMod = if (blur > 0f && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Modifier.blur(blur.dp) else Modifier
    AsyncImage(
        model = remember(file, settings.bgImageVersion) {
            ImageRequest.Builder(context)
                .data(file)
                .setParameter("v", settings.bgImageVersion)
                .build()
        },
        imageLoader = loader,
        contentDescription = null,
        contentScale = scaleType,
        modifier = modifier
            .clipToBounds()
            .then(blurMod)
            .graphicsLayer {
                this.alpha = alpha
                scaleX = frame.zoom * frame.width
                scaleY = frame.zoom * frame.height
                translationX = size.width * frame.x * 0.5f
                translationY = size.height * frame.y * 0.5f
            }
    )
}

@Composable
internal fun KeyboardVideoBackground(
    file: java.io.File,
    settings: KeyboardSettings,
    modifier: Modifier,
    alpha: Float = 1f
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    DisposableEffect(lifecycle, player) {
        val obs = LifecycleEventObserver { _, ev ->
            val p = player ?: return@LifecycleEventObserver
            runCatching {
                when (ev) {
                    Lifecycle.Event.ON_RESUME -> if (!p.isPlaying) p.start()
                    Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> if (p.isPlaying) p.pause()
                    else -> Unit
                }
            }
        }
        lifecycle.addObserver(obs)
        onDispose { lifecycle.removeObserver(obs) }
    }
    val blur = settings.bgBlurDp
    val blurMod = if (blur > 0f && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Modifier.blur(blur.dp) else Modifier
    val frame = settings.photoFrame
    AndroidView(
        modifier = modifier
            .clipToBounds()
            .then(blurMod)
            .graphicsLayer {
                this.alpha = alpha
                scaleX = frame.zoom * frame.width
                scaleY = frame.zoom * frame.height
                translationX = size.width * frame.x * 0.5f
                translationY = size.height * frame.y * 0.5f
            },
        factory = { ctx ->
            TextureView(ctx).apply {
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(st: android.graphics.SurfaceTexture, w: Int, h: Int) {
                        val s = Surface(st)
                        runCatching {
                            val mp = MediaPlayer().apply {
                                setDataSource(file.absolutePath)
                                setSurface(s)
                                isLooping = true
                                setVolume(0f, 0f)
                                setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING)
                                setOnPreparedListener { it.start() }
                                prepareAsync()
                            }
                            player = mp
                        }
                    }
                    override fun onSurfaceTextureSizeChanged(st: android.graphics.SurfaceTexture, w: Int, h: Int) = Unit
                    override fun onSurfaceTextureDestroyed(st: android.graphics.SurfaceTexture): Boolean {
                        runCatching { player?.release() }
                        player = null
                        return true
                    }
                    override fun onSurfaceTextureUpdated(st: android.graphics.SurfaceTexture) = Unit
                }
            }
        },
        update = { tv ->
            val mp = player ?: return@AndroidView
            if (tv.tag != file.absolutePath to settings.bgImageVersion) {
                tv.tag = file.absolutePath to settings.bgImageVersion
                runCatching {
                    mp.reset()
                    mp.setDataSource(file.absolutePath)
                    mp.isLooping = true
                    mp.setVolume(0f, 0f)
                    mp.setOnPreparedListener { it.start() }
                    mp.prepareAsync()
                }
            }
        }
    )
}

@Composable
internal fun KeyboardPhoto(image: ImageBitmap, settings: KeyboardSettings, modifier: Modifier, alpha: Float = 1f) {
    val blur = settings.bgBlurDp
    val frozen = settings.staticPhotoBlur && blur > 0f
    val frosted by produceState<ImageBitmap?>(null, image, blur, frozen) {
        value = if (frozen) withContext(Dispatchers.Default) { blurPhotoOnce(image, blur) } else null
    }
    Canvas(modifier.then(
        if (!frozen && blur > 0f && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Modifier.blur(blur.dp) else Modifier
    )) {
        drawKeyboardPhoto(if (frozen) frosted ?: image else image, size, settings.photoFrame, alpha)
    }
}

private fun blurPhotoOnce(image: ImageBitmap, strength: Float): ImageBitmap {
    val bitmap = image.asAndroidBitmap()
    val scale = (144f / max(bitmap.width, bitmap.height)).coerceAtMost(1f)
    val width = (bitmap.width * scale).roundToInt().coerceAtLeast(1)
    val height = (bitmap.height * scale).roundToInt().coerceAtLeast(1)
    val sampled = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
    val readable = if (bitmap.config == android.graphics.Bitmap.Config.HARDWARE) {
        bitmap.copy(android.graphics.Bitmap.Config.ARGB_8888, false) ?: return image
    } else bitmap
    android.graphics.Canvas(sampled).drawBitmap(readable, null, android.graphics.Rect(0, 0, width, height),
        android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG))
    val pixels = IntArray(width * height)
    val scratch = IntArray(pixels.size)
    sampled.getPixels(pixels, 0, width, 0, 0, width, height)
    val radius = (strength / 24f * 9f).roundToInt().coerceAtLeast(1)
    val count = 2 * radius + 1
    fun pass(source: IntArray, target: IntArray, horizontal: Boolean) {
        for (y in 0 until height) for (x in 0 until width) {
            var a = 0
            var r = 0
            var g = 0
            var b = 0
            for (offset in -radius..radius) {
                val sx = if (horizontal) (x + offset).coerceIn(0, width - 1) else x
                val sy = if (horizontal) y else (y + offset).coerceIn(0, height - 1)
                val color = source[sy * width + sx]
                a += color ushr 24
                r += (color ushr 16) and 255
                g += (color ushr 8) and 255
                b += color and 255
            }
            target[y * width + x] = (a / count shl 24) or (r / count shl 16) or (g / count shl 8) or (b / count)
        }
    }
    repeat(2) {
        pass(pixels, scratch, horizontal = true)
        pass(scratch, pixels, horizontal = false)
    }
    sampled.setPixels(pixels, 0, width, 0, 0, width, height)
    return sampled.asImageBitmap()
}

internal fun backgroundFrame(source: Size, area: Size, frame: PhotoFrame): Rect {
    val scaleX = area.width / source.width
    val scaleY = area.height / source.height
    val scale = when (frame.mode) {
        PhotoFit.COVER -> max(scaleX, scaleY)
        PhotoFit.FIT -> min(scaleX, scaleY)
        PhotoFit.STRETCH -> 1f
    }
    val width = (if (frame.mode == PhotoFit.STRETCH) area.width else source.width * scale) * frame.zoom * frame.width
    val height = (if (frame.mode == PhotoFit.STRETCH) area.height else source.height * scale) * frame.zoom * frame.height
    val left = (area.width - width + area.width * frame.x) / 2f
    val top = (area.height - height + area.height * frame.y) / 2f
    return Rect(left, top, left + width, top + height)
}

internal fun DrawScope.drawKeyboardPhoto(image: ImageBitmap, area: Size, frame: PhotoFrame, alpha: Float = 1f) {
    val bounds = backgroundFrame(Size(image.width.toFloat(), image.height.toFloat()), area, frame)
    clipRect(right = area.width, bottom = area.height) {
        drawImage(
            image,
            dstOffset = IntOffset(bounds.left.roundToInt(), bounds.top.roundToInt()),
            dstSize = IntSize(bounds.width.roundToInt().coerceAtLeast(1), bounds.height.roundToInt().coerceAtLeast(1)),
            alpha = alpha,
            filterQuality = FilterQuality.Medium
        )
    }
}

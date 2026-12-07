package com.expressive.keyboard

import android.content.Context
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal object AnimatedBgStyles {
    const val PETALS = "PETALS"
    const val RAIN = "RAIN"
    const val MOON = "MOON"
    const val INK = "INK"
}

private class ParticleTable(count: Int, seed: Int) {
    val x = FloatArray(count)
    val y = FloatArray(count)
    val speed = FloatArray(count)
    val size = FloatArray(count)
    val phase = FloatArray(count)

    init {
        var s = seed.toLong()
        fun next(): Float {
            s = (s * 1103515245L + 12345L) and 0x7fffffffL
            return s.toFloat() / 0x7fffffffL.toFloat()
        }
        for (i in 0 until count) {
            x[i] = next()
            y[i] = next()
            speed[i] = 0.5f + next() * 0.9f
            size[i] = 0.4f + next() * 0.9f
            phase[i] = next() * (2f * PI.toFloat())
        }
    }
}

private fun animationsPaused(context: Context): Boolean {
    val powerSave = (context.getSystemService(Context.POWER_SERVICE) as? PowerManager)?.isPowerSaveMode == true
    val animScale = runCatching {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }.getOrDefault(1f)
    return powerSave || animScale <= 0f
}

/**
 * Спокойные анимированные фоны на Compose Canvas (до 30 fps, без аллокаций в цикле рисования).
 * Останавливаются при скрытии клавиатуры, в режиме энергосбережения и при отключённых системных анимациях.
 */
@Composable
internal fun AnimatedKeyboardBackground(
    style: String,
    intensity: Float,
    palette: KeyPalette,
    modifier: Modifier = Modifier,
    active: Boolean = true
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var started by remember(lifecycleOwner) {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, _ ->
            started = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var timeSec by remember { mutableFloatStateOf(0f) }
    val shouldAnimate = active && started && !animationsPaused(context)
    LaunchedEffect(shouldAnimate, style) {
        if (!shouldAnimate) return@LaunchedEffect
        var last = System.nanoTime()
        while (true) {
            delay(33L) // ~30 fps cap
            val now = System.nanoTime()
            val dt = ((now - last) / 1_000_000_000f).coerceIn(0f, 0.1f)
            last = now
            timeSec = (timeSec + dt) % 600f
        }
    }

    val particles = remember { ParticleTable(24, 2026) }
    val path = remember { Path() }
    val dark = palette.background.luminance() < 0.4f
    val level = intensity.coerceIn(0.15f, 1f)

    Canvas(modifier) {
        when (style) {
            AnimatedBgStyles.RAIN -> drawRain(timeSec, level, dark, palette, particles)
            AnimatedBgStyles.MOON -> drawMoonAndStars(timeSec, level, dark, palette, particles, path)
            AnimatedBgStyles.INK -> drawFloatingInk(timeSec, level, dark, palette, particles)
            else -> drawPetals(timeSec, level, dark, palette, particles, path)
        }
    }
}

private fun DrawScope.drawPetals(
    t: Float,
    level: Float,
    dark: Boolean,
    palette: KeyPalette,
    p: ParticleTable,
    path: Path
) {
    val baseColor = if (dark) Color(0xFFE7B8C8) else palette.accent
    val altColor = if (dark) palette.accent else Color(0xFFD68A9E)
    val maxAlpha = (if (dark) 0.24f else 0.18f) * level
    val count = 18
    for (i in 0 until count) {
        val spd = p.speed[i] * 0.045f
        val py = ((p.y[i] + t * spd) % 1.15f) - 0.08f
        val drift = sin(t * 0.9f * p.speed[i] + p.phase[i]) * 0.04f
        val px = ((p.x[i] + t * spd * 0.4f + drift) % 1.1f + 1.1f) % 1.1f - 0.05f
        val cx = px * size.width
        val cy = py * size.height
        val r = (5f + p.size[i] * 5f) * density
        val angle = (t * 24f * p.speed[i] + p.phase[i] * 57f) % 360f
        val col = (if (i % 3 == 0) altColor else baseColor).copy(alpha = maxAlpha * (0.55f + 0.45f * p.size[i]))
        path.reset()
        path.moveTo(cx, cy - r)
        path.cubicTo(cx + r * 0.85f, cy - r * 0.35f, cx + r * 0.65f, cy + r * 0.85f, cx, cy + r)
        path.cubicTo(cx - r * 0.65f, cy + r * 0.85f, cx - r * 0.85f, cy - r * 0.35f, cx, cy - r)
        path.close()
        rotate(angle, pivot = Offset(cx, cy)) {
            drawPath(path, col)
        }
    }
}

private fun DrawScope.drawRain(
    t: Float,
    level: Float,
    dark: Boolean,
    palette: KeyPalette,
    p: ParticleTable
) {
    val dropColor = (if (dark) palette.accent else palette.muted).copy(alpha = (if (dark) 0.28f else 0.22f) * level)
    val strokeW = 1.2f * density
    for (i in 0 until 22) {
        val spd = 0.32f * p.speed[i]
        val py = ((p.y[i] + t * spd) % 1.2f) - 0.1f
        val px = ((p.x[i] - py * 0.12f) % 1.1f + 1.1f) % 1.1f - 0.05f
        val x1 = px * size.width
        val y1 = py * size.height
        val len = (10f + p.size[i] * 14f) * density
        drawLine(
            color = dropColor,
            start = Offset(x1, y1),
            end = Offset(x1 - len * 0.16f, y1 + len),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
    }
    // Subtle glass ripples
    for (i in 0 until 4) {
        val cycle = (t * 0.45f * p.speed[i] + p.phase[i]) % 1f
        val cx = p.x[i] * size.width
        val cy = (0.2f + 0.65f * p.y[i]) * size.height
        val rad = (4f + cycle * 18f) * density
        val a = (1f - cycle) * 0.16f * level
        drawCircle(
            color = palette.accent.copy(alpha = a),
            radius = rad,
            center = Offset(cx, cy),
            style = Stroke(width = 1f * density)
        )
    }
}

private fun DrawScope.drawMoonAndStars(
    t: Float,
    level: Float,
    dark: Boolean,
    palette: KeyPalette,
    p: ParticleTable,
    path: Path
) {
    val moonCenter = Offset(size.width * 0.84f, size.height * 0.24f)
    val moonR = 20f * density
    val moonColor = (if (dark) Color(0xFFF2EBDD) else palette.accent).copy(alpha = (if (dark) 0.22f else 0.16f) * level)
    drawCircle(color = moonColor.copy(alpha = moonColor.alpha * 0.35f), radius = moonR * 1.65f, center = moonCenter)
    path.reset()
    path.addOval(androidx.compose.ui.geometry.Rect(moonCenter.x - moonR, moonCenter.y - moonR, moonCenter.x + moonR, moonCenter.y + moonR))
    drawPath(path, moonColor)
    // Crescent cutout
    val cut = Offset(moonCenter.x - moonR * 0.38f, moonCenter.y - moonR * 0.2f)
    drawCircle(color = palette.background.copy(alpha = 0.85f), radius = moonR * 0.85f, center = cut)

    val starBase = if (dark) Color(0xFFF2EBDD) else palette.accent
    for (i in 0 until 20) {
        val twinkle = 0.35f + 0.65f * (0.5f + 0.5f * sin(t * 1.6f * p.speed[i] + p.phase[i]))
        val cx = p.x[i] * size.width
        val cy = p.y[i] * size.height * 0.85f
        val r = (1.1f + p.size[i] * 1.6f) * density
        drawCircle(
            color = starBase.copy(alpha = twinkle * (if (dark) 0.30f else 0.20f) * level),
            radius = r,
            center = Offset(cx, cy)
        )
    }
}

private fun DrawScope.drawFloatingInk(
    t: Float,
    level: Float,
    dark: Boolean,
    palette: KeyPalette,
    p: ParticleTable
) {
    val inkA = (if (dark) palette.accent else palette.onLetter).copy(alpha = (if (dark) 0.14f else 0.08f) * level)
    val inkB = palette.accent.copy(alpha = (if (dark) 0.10f else 0.11f) * level)
    for (i in 0 until 8) {
        val sx = p.x[i] + 0.08f * sin(t * 0.25f * p.speed[i] + p.phase[i])
        val sy = p.y[i] + 0.10f * cos(t * 0.22f * p.speed[i] + p.phase[i] * 1.3f)
        val cx = sx * size.width
        val cy = sy * size.height
        val rad = (26f + p.size[i] * 34f) * density
        drawCircle(
            color = if (i % 2 == 0) inkA else inkB,
            radius = rad,
            center = Offset(cx, cy)
        )
    }
}

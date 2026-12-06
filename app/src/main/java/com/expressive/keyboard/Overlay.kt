package com.expressive.keyboard

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.Density
import kotlin.math.max

/**
 * Положение [child] в координатах этого слоя — или null, если один из них уже не на экране или они из разных
 * окон. Окно клавиатуры Android пересоздаёт (поворот, смена темы), и на мгновение старые и новые клавиши
 * живут одновременно: localPositionOf между ними бросает «layouts are not part of the same hierarchy».
 */
internal fun LayoutCoordinates.safePositionOf(child: LayoutCoordinates): Offset? {
    if (!isAttached || !child.isAttached) return null
    return try {
        localPositionOf(child, Offset.Zero)
    } catch (_: RuntimeException) {
        null
    }
}

/** Клавиша на экране: модель, подпись и место; pulse() проигрывает анимацию нажатия. */
class KeyHandle(val key: KeyModel, val label: String, val holder: CoordsHolder, val pulse: () -> Unit)

/** Где сейчас клавиатура и её клавиши. Заполняется из композиции. */
object KeyboardGeometry {
    @Volatile var layer: CoordsHolder? = null
    @Volatile var density: Density? = null
    @Volatile var actions: KeyboardActions? = null
    @Volatile var palette: KeyPalette? = null
    val keys = ArrayList<KeyHandle>()

    fun register(h: KeyHandle) = synchronized(keys) { keys += h }
    fun unregister(h: KeyHandle) = synchronized(keys) { keys.remove(h) }

    /** Прямоугольник клавиши в dp относительно клавиатуры. */
    fun rectOf(h: KeyHandle): Rect? {
        val k = h.holder.coords ?: return null
        val l = layer?.coords ?: return null
        val d = density?.density ?: return null
        val p = l.safePositionOf(k) ?: return null
        return Rect(p.x / d, p.y / d, (p.x + k.size.width) / d, (p.y + k.size.height) / d)
    }

    fun size(): Size? {
        val l = layer?.coords?.takeIf { it.isAttached } ?: return null
        val d = density?.density ?: return null
        return Size(l.size.width / d, l.size.height / d)
    }

    fun snapshot(): List<KeyHandle> = synchronized(keys) { keys.toList() }

    /** Клавиши, которые сейчас на экране: без старых, оставшихся от прошлого окна или уходящей панели. */
    fun visible(): List<Pair<KeyHandle, Rect>> = snapshot().mapNotNull { h -> rectOf(h)?.let { h to it } }

    /** Подпись клавиши: буква или имя служебной клавиши. */
    fun nameOf(h: KeyHandle): String = nameOf(h.key, h.label)

    fun nameOf(key: KeyModel, label: String = key.label): String = when (key.type) {
        KeyType.CHARACTER -> label
        KeyType.SHIFT -> "shift"
        KeyType.BACKSPACE -> "backspace"
        KeyType.MODE_SYMBOLS -> "symbols"
        KeyType.SYMBOLS_PAGE -> "page"
        KeyType.GLOBE -> "globe"
        KeyType.STICKERS -> "emoji"
        KeyType.SPACE -> "space"
        KeyType.ENTER -> "enter"
        KeyType.SPACER -> ""
    }

    /** Буквенная клавиша, ближайшая к точке p (px в координатах клавиатуры), — не дальше ширины клавиши от центра. */
    fun charKeyNear(p: Offset): KeyHandle? {
        val l = layer?.coords ?: return null
        var best: KeyHandle? = null
        var bestD = Float.MAX_VALUE
        for (h in snapshot()) {
            if (h.key.type != KeyType.CHARACTER) continue
            val k = h.holder.coords ?: continue
            val pos = l.safePositionOf(k) ?: continue
            val dx = (p.x - (pos.x + k.size.width / 2f)) / k.size.width.coerceAtLeast(1)
            val dy = (p.y - (pos.y + k.size.height / 2f)) / k.size.height.coerceAtLeast(1)
            val d = dx * dx + dy * dy
            if (d < bestD) {
                bestD = d
                best = h
            }
        }
        return best?.takeIf { bestD < 1f }
    }

    fun find(name: String): KeyHandle? {
        val all = visible().map { it.first }
        return all.firstOrNull { nameOf(it) == name } ?: all.firstOrNull { nameOf(it).equals(name, ignoreCase = true) }
    }
}

@Immutable
sealed interface OverlayItem {
    val alpha: Float
    val rotation: Float

    data class GlSurface(
        val x: Float, val y: Float, val w: Float, val h: Float, val frag: String, val vert: String,
        val uniforms: Map<String, Any?>, val mesh: GlMesh?, val scale: Float, val fps: Int,
        val depth: Boolean, val clear: Color, override val alpha: Float, override val rotation: Float,
        val id: String? = null, val pluginId: String = "", val blend: Boolean = false,
        val feedback: Boolean = false, val auto: Boolean = true, val minScale: Float = 0.4f,
        val textures: List<GlTexSpec> = emptyList(), val sensors: Boolean = false
    ) : OverlayItem {
        val liveKey: String? get() = id?.let { GlSupport.liveKey(pluginId, it) }
    }
}

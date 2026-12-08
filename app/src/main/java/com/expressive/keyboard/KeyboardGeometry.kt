package com.expressive.keyboard

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.Density

/**
 * Safe coordinate lookup between [this] and [child], returning null if either is detached
 * or belongs to a different window hierarchy during keyboard recreation.
 */
internal fun LayoutCoordinates.safePositionOf(child: LayoutCoordinates): Offset? {
    if (!isAttached || !child.isAttached) return null
    return try {
        localPositionOf(child, Offset.Zero)
    } catch (_: RuntimeException) {
        null
    }
}

/** On-screen key handle: model, label, coordinates holder, and press pulse callback. */
class KeyHandle(val key: KeyModel, val label: String, val holder: CoordsHolder, val pulse: () -> Unit)

/** Current keyboard layer and visible key geometry populated from composition. */
object KeyboardGeometry {
    @Volatile var layer: CoordsHolder? = null
    @Volatile var density: Density? = null
    @Volatile var actions: KeyboardActions? = null
    @Volatile var palette: KeyPalette? = null
    val keys = ArrayList<KeyHandle>()

    fun register(h: KeyHandle) = synchronized(keys) { keys += h }
    fun unregister(h: KeyHandle) = synchronized(keys) { keys.remove(h) }

    /** Key bounds in dp relative to the keyboard layer. */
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

    /** Currently visible keys on screen. */
    fun visible(): List<Pair<KeyHandle, Rect>> = snapshot().mapNotNull { h -> rectOf(h)?.let { h to it } }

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

    /** Nearest character key to [p] (px in keyboard coordinates), within one key width. */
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

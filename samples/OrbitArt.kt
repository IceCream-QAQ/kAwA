package samples

import awaui.kotlin.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal data class Palette(val name: String, val light: Color, val mid: Color, val shade: Color, val ring: Color)

internal val palettes = listOf(
    Palette("杏子橙", Color("#ffe5ad"), Color("#ffa979"), Color("#e66457"), Color("#baffe0")),
    Palette("浅湾绿", Color("#c5ffe3"), Color("#65dcc5"), Color("#208c98"), Color("#ffe4a6")),
    Palette("鸢尾紫", Color("#f4dbff"), Color("#c5adff"), Color("#7b69d6"), Color("#ffb392"))
)

internal val sky = Color("#102f32")
internal val mint = Color("#baffe0")

// Draw locally in two passes so the back of the tilted ring disappears behind the planet.
private fun CanvasScope.arc(cx: Float, cy: Float, rx: Float, ry: Float, front: Boolean, color: Color, weight: Float) {
    stroke(color, weight) {
        for (i in 0..72) {
            val t = PI * (i / 72.0 + if (front) 0.0 else 1.0)
            val x = cx + cos(t).toFloat() * rx
            val y = cy + sin(t).toFloat() * ry - (x - cx) * 0.28f
            if (i == 0) MoveTo(x, y) else LineTo(x, y)
        }
    }
}

internal fun CanvasScope.planet(p: Palette) {
    val x = width / 2f
    val y = height / 2f
    val r = minOf(width, height) / 4.1f
    arc(x, y, r * 1.76f, r * .43f, false, p.ring, r * .10f)
    arc(x, y, r * 1.91f, r * .53f, false, p.light, r * .024f)
    circle(x, y, r, p.light)
    clipCircle(x, y, r) {
        for (band in 0..1) {
            fill(if (band == 0) p.mid else p.shade) {
                MoveTo(x - r, y + r)
                for (i in -40..40) {
                    val u = i / 40f
                    LineTo(x + r * u, y + r * (-.26f - .28f * u + .21f * u * u + .7f * band))
                }
                LineTo(x + r, y + r)
                Close()
            }
        }
    }
    circle(x - r * .37f, y - r * .53f, r * .11f, p.mid)
    circle(x + r * .27f, y - r * .12f, r * .065f, p.light)
    arc(x, y, r * 1.76f, r * .43f, true, p.ring, r * .10f)
    arc(x, y, r * 1.91f, r * .53f, true, p.light, r * .024f)
    circle(x + r * 1.22f, y - r * 1.1f, r * .16f, p.ring)
    circle(x - r * 1.14f, y + r * 1.08f, r * .09f, p.mid)
}

internal fun CanvasScope.stars() {
    for (i in 1..90) {
        val x = ((i * 431 + i * i * 73) % 991) / 991f * width
        val y = ((i * 997 + i * i * 17) % 619) / 619f * height
        if (i % 13 == 0) {
            line(x - 4, y, x + 4, y, mint, 1.2f)
            line(x, y - 4, x, y + 4, mint, 1.2f)
        } else {
            circle(x, y, if (i % 5 == 0) 1.6f else .85f, Color("#69928d"))
        }
    }
}

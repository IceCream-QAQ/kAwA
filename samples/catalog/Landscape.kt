package samples.catalog

import awaui.kotlin.*
import awaui.kotlin.controls.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal val landscapes = listOf("mist", "forest", "ocean", "dusk")

/** The editor and both window previews repaint from the same scene inputs. */
internal class LandscapePreview(initial: CatalogState) : KComponent<CatalogState>(initial) {
    override fun body() = ui {
        val night = props.night
        val birds = props.birds
        val height = props.altitude.toInt()
        val palette = props.palette
        val version = palette * 1000 + height + (if (night) 200 else 0) + (if (birds) 400 else 0)
        Canvas(version) { valley(palette, height, night, birds) }.fillWidth().expanded()
    }
}

internal class LandscapePage(initial: CatalogState) : KComponent<CatalogState>(initial) {
    override fun body() = ui {
        val m = props
        VStack(spacing = 16) {
            HStack(spacing = 16) {
                VStack(spacing = 16) {
                    HStack {
                        Text(m.t("live")).fontSize(18).bold()
                        Spacer()
                        Text { m.t(landscapes[m.palette]) + "  ·  " + m.t(if (m.night) "nightLabel" else "day") }
                            .classes("pill").id("scene-caption")
                    }
                    LandscapePreview(m).id("landscape").cornerRadius(8).css("overflow:hidden")
                }.classes("panel").fillHeight().expanded()

                VStack(spacing = 18) {
                    Text(m.t("scene")).fontSize(18).bold()
                    Form {
                        VStack(spacing = 17) {
                            HStack {
                                Toggle(m.t("night"), m::night).id("night")
                                Spacer()
                                CheckBox(m.t("birds"), m::birds).id("birds")
                            }
                            VStack {}.classes("divider")
                            VStack(spacing = 6) {
                                HStack {
                                    Text { m.t(if (m.night) "moon" else "sun") }.id("altitude-title")
                                    Spacer()
                                    Text { "${m.altitude.toInt()}%" }.classes("pill").id("percent")
                                }
                                Slider(m::altitude, range = 0.0..100.0).fillWidth().id("altitude")
                            }
                            VStack(spacing = 8) {
                                Text(m.t("palette"))
                                Picker(m.t("palette"), m::palette) {
                                    for (i in landscapes.indices) option(i, m.t(landscapes[i]))
                                }.fillWidth().id("palette")
                            }
                        }
                    }.fillWidth()
                }.classes("panel").fillHeight().width(336)
            }.height(340)
            VStack(spacing = 6) {
                HStack {
                    Text(m.t("code")).classes("code-title")
                    Spacer()
                    Text("Kotlin").classes("mono code-title")
                }
                for ((name, args) in listOf(
                    "Toggle" to "(\"${m.t("night")}\", ::night)",
                    "CheckBox" to "(\"${m.t("birds")}\", ::birds)",
                    "Slider" to "(::altitude, range = 0.0..100.0)",
                    "Picker" to "(\"${m.t("palette")}\", ::palette) { labels.forEachIndexed { i, s -> option(i, s) } }"
                )) {
                    HStack {
                        Text(name).classes("mono code-name")
                        Text(args).classes("mono")
                    }
                }
            }.classes("code")
        }
    }
}

private val skies = listOf(
    listOf("#adadad", "#f5f5f5", "#b9b9b9", "#858585", "#505050", "#171717"),
    listOf("#96d8d2", "#fcebb4", "#90bfa1", "#519783", "#286d62", "#103f3d"),
    listOf("#7eb8ea", "#e3f2fb", "#a0cede", "#609bc5", "#3c6c99", "#203353"),
    listOf("#ed999c", "#ffe4ac", "#d89282", "#ad646f", "#744966", "#422e4d")
)

private val afterDark = listOf(
    listOf("#0a0a0a", "#737373", "#525252", "#393939", "#262626", "#111111"),
    listOf("#132a38", "#86abab", "#50797d", "#31585c", "#1b4049", "#0d2830"),
    listOf("#12223e", "#7e92b3", "#536988", "#394b70", "#253855", "#122338"),
    listOf("#261f43", "#bc839b", "#855271", "#5d405f", "#3e3151", "#211e36")
)

// Draw at the current content size. The same seed keeps stars and trees stable between slider updates.
internal fun CanvasScope.valley(index: Int, altitude: Int, night: Boolean, birds: Boolean) {
    val tones = if (night) afterDark[index] else skies[index]
    val w = width
    val h = height
    val top = AwAUI.Color.Parse(tones[0])
    val horizon = AwAUI.Color.Parse(tones[1])
    for (i in 0..63) {
        val color = AwAUI.Color.Lerp(top, horizon, (i / 40f).coerceAtMost(1f))
        context.FillRect(AwAUI.Rect(0f, h * i / 64f, w, h / 64f + 1f), color)
    }
    if (night) {
        for (i in 1..48) {
            circle(w * (i * i * 13 % 107) / 107f, h * (i * 23 % 53) / 104f, if (i % 3 == 0) 1.2f else .7f, Color.white)
        }
    }
    val sx = w * .68f
    val sy = h * (.53f - altitude * .0037f)
    circle(sx, sy, h * .122f, if (index == 0) Color.white else Color(if (night) "#f2f7ff" else "#fff8dc"))
    for (layer in 0..2) {
        fill(Color(tones[layer + 2])) {
            MoveTo(0f, h)
            for (i in 0..100) {
                val t = i / 100.0
                val y = .47 + .113 * layer + .095 * sin(7 * t + layer * 2.1) +
                    .048 * cos(12 * t + layer) + .007 * sin(i * .79)
                LineTo(w * t.toFloat(), h * y.toFloat())
            }
            LineTo(w, h)
            Close()
        }
    }
    val dark = Color(tones[5])
    rect(0f, h * .75f, w, h * .25f, Color(tones[3]))
    for (i in 1..25) {
        val y = h * (.75f + .01f * i)
        val x = sx + (sin(i * 32.0) * .09).toFloat() * w
        line(x, y, x + w * .048f, y, Color(tones[2]), 1.5f)
    }
    fun pine(x: Float, base: Float, size: Float) {
        line(x, base, x, base - size, dark, 2f)
        for (level in 1..4) {
            val radius = size * (.05f + level * .035f)
            val y = base - size * (1.2f - level * .21f)
            fill(dark) {
                MoveTo(x, y)
                LineTo(x - radius, y + size * .32f)
                LineTo(x + radius, y + size * .32f)
                Close()
            }
        }
    }
    fill(dark) {
        MoveTo(0f, h * .72f)
        QuadTo(AwAUI.Point(w * .35f, h * .84f), AwAUI.Point(w * .56f, h))
        LineTo(0f, h)
        Close()
    }
    for (i in 0..17) {
        val x = i * .024f
        pine(w * x, h * (.79f + .45f * x), h * (.12f + (i * 17 % 13) / 70f) * (1.5f - 2 * x))
    }
    pine(w * .94f, h, h * .34f)
    pine(w * .99f, h, h * .51f)
    if (birds) {
        for (i in 0..4) {
            val x = w * (.21f + i * .061f)
            val y = h * (.24f + cos(PI * i / 3).toFloat() * .077f)
            val span = if (i % 2 == 0) 6f else 4f
            stroke(if (night) Color.white else dark, 1.6f) {
                MoveTo(x - span, y - 3)
                LineTo(x, y)
                LineTo(x + span, y - 3)
            }
        }
    }
}

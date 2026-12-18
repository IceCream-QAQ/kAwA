package awaui.kotlin

import AwAUI.UI.ClassValue
import AwAUI.UI.ElementNode
import AwAUI.UI.Node
import AwAUI.UI.StyleValue

data class Color(val css: String) {
    companion object {
        val white = Color("#ffffff")
        val gray = Color("#808080")
        val secondary = Color("#546b65")
        val green = Color("#126757")
        val blue = Color("#007aff")
        val red = Color("#b43e33")
    }
}

enum class Font(val size: Int) {
    largeTitle(34), title(25), body(15), caption(14)
}

/** Preserve the concrete receiver type. Views replay these edits on each new body. */
fun <N : Node> N.configureElement(edit: (ElementNode) -> Unit): N {
    when (this) {
        is ElementNode -> edit(this)
        is View -> editRoot(edit)
        else -> error("Element properties need an element or a View. Wrap other nodes in a stack.")
    }
    return this
}

fun <N : Node> N.key(value: Any): N {
    Key = value
    return this
}

fun <N : Node> N.id(value: String): N = configureElement { it.Id = value }

private fun joinClasses(base: String?, names: String?): String = when {
    base.isNullOrEmpty() -> names.orEmpty()
    names.isNullOrEmpty() -> base
    else -> "$base $names"
}

fun <N : Node> N.classes(names: String): N = configureElement { element ->
    val before = element.BindClass
    if (before == null) element.Class = ClassValue(joinClasses(element.Class.Text, names))
    else element.BindClass = { joinClasses(before.invoke(), names) }
}

fun <N : Node> N.classes(names: () -> String?): N = configureElement { element ->
    val before = element.BindClass
    val base = element.Class.Text
    element.BindClass = { joinClasses(if (before == null) base else before.invoke(), names()) }
}

private fun appendCss(base: String?, declarations: String): String {
    val existing = base.orEmpty()
    val separator = if (existing.isEmpty() || existing.endsWith(';')) "" else ";"
    val end = if (declarations.endsWith(';')) "" else ";"
    return existing + separator + declarations + end
}

/** BindStyle replaces Style in AwAUI. Keep the full declaration order across either kind of call. */
fun <N : Node> N.css(declarations: String): N = configureElement { element ->
    val before = element.BindStyle
    if (before == null) element.Style = StyleValue(appendCss(element.Style.Text, declarations))
    else element.BindStyle = { appendCss(before.invoke(), declarations) }
}

fun <N : Node> N.css(declarations: () -> String): N = configureElement { element ->
    val before = element.BindStyle
    val base = element.Style.Text
    element.BindStyle = { appendCss(if (before == null) base else before.invoke(), declarations()) }
}

fun <N : Node> N.width(px: Int): N = css("width:${px}px")
fun <N : Node> N.height(px: Int): N = css("height:${px}px")
fun <N : Node> N.size(px: Int): N = width(px).height(px)
fun <N : Node> N.fillWidth(): N = css("width:100%")
fun <N : Node> N.fillHeight(): N = css("height:100%")
fun <N : Node> N.expanded(): N = css("flex:1")
fun <N : Node> N.padding(all: Int): N = css("padding:${all}px")

fun <N : Node> N.padding(horizontal: Int? = null, vertical: Int? = null): N {
    if (horizontal == null && vertical == null) return padding(16)
    if (horizontal != null) css("padding-left:${horizontal}px;padding-right:${horizontal}px")
    if (vertical != null) css("padding-top:${vertical}px;padding-bottom:${vertical}px")
    return this
}

fun <N : Node> N.font(font: Font): N = fontSize(font.size)
fun <N : Node> N.fontSize(px: Int): N = css("font-size:${px}px")
fun <N : Node> N.bold(): N = css("font-weight:700")
fun <N : Node> N.foregroundColor(color: Color): N = css("color:${color.css}")
fun <N : Node> N.foregroundColor(color: () -> Color): N = css { "color:${color().css}" }
fun <N : Node> N.background(color: Color): N = css("background-color:${color.css}")
fun <N : Node> N.background(color: () -> Color): N = css { "background-color:${color().css}" }
fun <N : Node> N.cornerRadius(px: Int): N = css("border-radius:${px}px")
fun <N : Node> N.border(color: Color, width: Int = 1): N = css("border:${width}px solid ${color.css}")
fun <N : Node> N.opacity(value: Double): N = css("opacity:$value")
fun <N : Node> N.opacity(value: () -> Double): N = css { "opacity:${value()}" }

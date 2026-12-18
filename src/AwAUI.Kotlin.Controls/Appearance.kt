package awaui.kotlin.controls

import AwAUI.Controls.Control
import AwAUI.UI.ClassValue
import AwAUI.UI.Element
import AwAUI.UI.Ref
import AwAUI.UI.StyleValue
import awaui.kotlin.Color
import awaui.kotlin.Font

// Control derives from Component. Its own public props participate in native
// reconciliation, so a styled control needs no intermediary Div.
fun <C : Control> C.id(value: String): C {
    Id = value
    return this
}

fun <C : Control> C.classes(names: String): C {
    Class = ClassValue((Class.Text.orEmpty() + " " + names).trim())
    return this
}

fun <C : Control> C.ref(target: Ref<Element>): C {
    Ref = target
    return this
}

fun <C : Control> C.accessibilityLabel(label: String): C {
    AriaLabel = label
    return this
}

fun <C : Control> C.css(declarations: String): C {
    val base = Style.Text.orEmpty()
    val separator = if (base.isEmpty() || base.endsWith(';')) "" else ";"
    Style = StyleValue(base + separator + declarations.trimEnd(';') + ";")
    return this
}

fun <C : Control> C.css(declarations: () -> String): C = css(declarations())
fun <C : Control> C.classes(names: () -> String?): C = classes(names().orEmpty())
fun <C : Control> C.width(px: Int): C = css("width:${px}px")
fun <C : Control> C.height(px: Int): C = css("height:${px}px")
fun <C : Control> C.size(px: Int): C = width(px).height(px)
fun <C : Control> C.fillWidth(): C = css("width:100%")
fun <C : Control> C.fillHeight(): C = css("height:100%")
fun <C : Control> C.expanded(): C = css("flex:1")
fun <C : Control> C.padding(all: Int): C = css("padding:${all}px")
fun <C : Control> C.padding(horizontal: Int? = null, vertical: Int? = null): C {
    if (horizontal == null && vertical == null) return padding(16)
    if (horizontal != null) css("padding-left:${horizontal}px;padding-right:${horizontal}px")
    if (vertical != null) css("padding-top:${vertical}px;padding-bottom:${vertical}px")
    return this
}

fun <C : Control> C.font(font: Font): C = fontSize(font.size)
fun <C : Control> C.fontSize(px: Int): C = css("font-size:${px}px")
fun <C : Control> C.bold(): C = css("font-weight:700")
fun <C : Control> C.foregroundColor(color: Color): C = css("color:${color.css}")
fun <C : Control> C.foregroundColor(color: () -> Color): C = foregroundColor(color())
fun <C : Control> C.background(color: Color): C = css("background-color:${color.css}")
fun <C : Control> C.background(color: () -> Color): C = background(color())
fun <C : Control> C.cornerRadius(px: Int): C = css("border-radius:${px}px")
fun <C : Control> C.border(color: Color, width: Int = 1): C = css("border:${width}px solid ${color.css}")
fun <C : Control> C.opacity(value: Double): C = css("opacity:$value")
fun <C : Control> C.opacity(value: () -> Double): C = opacity(value())

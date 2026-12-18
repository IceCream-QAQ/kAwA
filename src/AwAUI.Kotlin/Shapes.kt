package awaui.kotlin

import AwAUI.UI.Div
import AwAUI.UI.Node

/** A circle uses the same element box for clipping, the fill and the border. */
object Circle

fun UiScope.Circle(): Div = node(Div()).clipShape(Circle)

@Suppress("UNUSED_PARAMETER")
fun <N : Node> N.clipShape(shape: Circle): N = css("overflow:hidden;border-radius:50%")

fun <N : Node> N.fill(color: Color): N = background(color)
fun <N : Node> N.fill(color: () -> Color): N = background(color)

package awaui.kotlin

import AwAUI.UI.ClassValue
import AwAUI.UI.ElementNode
import AwAUI.UI.StyleValue

/** The layout helpers prepend their defaults. Caller CSS wins. */
data class Modifier(
    val id: String? = null,
    val key: Any? = null,
    val classes: String? = null,
    val css: String = ""
) {
    internal fun applyTo(node: ElementNode, defaults: String = "") {
        node.Id = id
        node.Key = key
        node.Class = ClassValue(classes)
        node.Style = StyleValue(defaults + css)
    }
}

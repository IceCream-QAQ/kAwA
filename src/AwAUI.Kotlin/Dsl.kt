package awaui.kotlin

import AwAUI.UI.Button
import AwAUI.UI.Div
import AwAUI.UI.Fragment
import AwAUI.UI.Input
import AwAUI.UI.Node
import AwAUI.UI.NodeList
import AwAUI.UI.Text

@DslMarker
annotation class UiDsl

/** Each scope writes into its parent's native list, including multi-root fragments. */
@UiDsl
class UiScope internal constructor(private val children: NodeList) {
    fun node(child: Node) {
        children.Add(child)
    }

    fun column(modifier: Modifier = Modifier(), content: UiScope.() -> Unit) {
        box("column", modifier, content)
    }

    fun row(modifier: Modifier = Modifier(), content: UiScope.() -> Unit) {
        box("row", modifier, content)
    }

    private fun box(direction: String, modifier: Modifier, content: UiScope.() -> Unit) {
        val div = Div()
        modifier.applyTo(div, "display:flex;flex-direction:$direction;")
        UiScope(div.Children).content()
        node(div)
    }

    fun spacer(modifier: Modifier = Modifier()) {
        val space = Div()
        modifier.applyTo(space, "flex:1;")
        node(space)
    }

    fun text(value: String, modifier: Modifier = Modifier()) {
        val label = Text(value)
        modifier.applyTo(label)
        node(label)
    }

    fun text(modifier: Modifier = Modifier(), value: () -> String) {
        val label = Text.Bind { value() }
        modifier.applyTo(label)
        node(label)
    }

    fun button(label: String, modifier: Modifier = Modifier(), onClick: () -> Unit) {
        val button = Button(label)
        modifier.applyTo(button)
        button.OnClick = { _ -> onClick() }
        node(button)
    }

    fun input(value: String, placeholder: String, modifier: Modifier = Modifier(), onInput: (String) -> Unit) {
        val field = Input()
        modifier.applyTo(field)
        field.Value = value
        field.Placeholder = placeholder
        field.OnInput = { event -> onInput(event.Value) }
        node(field)
    }

    /** Keys must be stable and unique among siblings. Matching belongs to AwAUI. */
    fun <T> keyed(items: Iterable<T>, key: (T) -> Any, render: (T) -> Node) {
        for (item in items) {
            val child = render(item)
            child.Key = key(item)
            node(child)
        }
    }
}

fun ui(content: UiScope.() -> Unit): Node {
    val children = NodeList()
    UiScope(children).content()
    return Fragment(children)
}

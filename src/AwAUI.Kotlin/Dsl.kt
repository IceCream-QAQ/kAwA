package awaui.kotlin

import AwAUI.UI.Button as NativeButton
import AwAUI.UI.Div
import AwAUI.UI.ElementNode
import AwAUI.UI.Fragment
import AwAUI.UI.Image as NativeImage
import AwAUI.UI.ImageSource
import AwAUI.UI.Input
import AwAUI.UI.Node
import AwAUI.UI.NodeList
import AwAUI.UI.Paragraph
import AwAUI.UI.SelectableTextBlock
import AwAUI.UI.Span as NativeSpan
import AwAUI.UI.Text as NativeText
import AwAUI.UI.TextArea
import System.Text.Encoding
import System.Threading.ThreadLocal
import kotlin.reflect.KMutableProperty0

@DslMarker
annotation class UiDsl

// Constructors have no UiScope receiver. Keep the current native destination local to
// this thread, and restore the enclosing destination even if a child builder throws.
internal val currentScope = ThreadLocal<UiScope?>()

internal fun NodeList.populate(content: UiScope.() -> Unit) {
    val previous = currentScope.Value
    val scope = UiScope(this)
    currentScope.Value = scope
    try {
        scope.content()
    } finally {
        currentScope.Value = previous
    }
}

enum class Alignment(internal val placement: String) {
    topStart("start start"), top("start center"), topEnd("start end"),
    start("center start"), center("center center"), end("center end"),
    bottomStart("end start"), bottom("end center"), bottomEnd("end end")
}

@UiDsl
class UiScope internal constructor(private val children: NodeList) {
    /** Accept native nodes and prebuilt views. An explicit node(Child()) emits only once. */
    fun <N : Node> node(child: N): N {
        if (child !is View || children.Count == 0 || children[children.Count - 1] !== child) {
            children.Add(child)
        }
        return child
    }

    private fun <N : ElementNode> container(parent: N, content: UiScope.() -> Unit): N {
        parent.Children.populate(content)
        return node(parent)
    }

    fun VStack(spacing: Int = 0, content: UiScope.() -> Unit): Div =
        container(Div().css("display:flex;flex-direction:column;gap:${spacing}px"), content)

    fun HStack(spacing: Int = 0, content: UiScope.() -> Unit): Div =
        container(Div().css("display:flex;flex-direction:row;align-items:center;gap:${spacing}px"), content)

    fun ZStack(alignment: Alignment = Alignment.center, content: UiScope.() -> Unit): Div {
        val stack = container(Div().css("display:grid;grid-template-columns:1fr;" +
            "grid-template-rows:1fr;place-items:${alignment.placement}"), content)
        for (index in 0 until stack.Children.Count) {
            stack.Children[index].css("grid-column:1;grid-row:1")
        }
        return stack
    }

    fun Grid(columns: Int, spacing: Int = 0, content: UiScope.() -> Unit): Div {
        require(columns > 0) { "Grid needs at least one column" }
        return container(Div().css("display:grid;grid-template-columns:repeat($columns,1fr);gap:${spacing}px"), content)
    }

    fun ScrollView(spacing: Int = 0, content: UiScope.() -> Unit): Div =
        VStack(spacing, content).css("overflow-y:auto")

    fun Spacer(): Div = node(Div().expanded())

    fun Text(value: String): NativeText = node(NativeText(value))

    /** AwAUI tracks these reads on the label, keeping its enclosing view intact. */
    fun Text(value: () -> String): NativeText = node(NativeText.Bind { value() })

    fun SelectableText(value: String): SelectableTextBlock = node(SelectableTextBlock(value))

    fun RichText(content: UiScope.() -> Unit): Paragraph = container(Paragraph(), content)

    fun Span(value: String): NativeSpan = node(NativeSpan(value))

    fun Button(label: String, action: () -> Unit): NativeButton {
        val button = NativeButton(label)
        button.OnClick = { _ -> action() }
        return node(button)
    }

    fun Button(action: () -> Unit, content: UiScope.() -> Unit): NativeButton {
        val button = NativeButton()
        button.OnClick = { _ -> action() }
        return container(button, content)
    }

    private fun <F : Input> field(field: F, placeholder: String, value: String, onInput: (String) -> Unit): F {
        field.Placeholder = placeholder
        field.Value = value
        field.OnInput = { event -> onInput(event.Value) }
        return node(field)
    }

    fun TextField(placeholder: String, value: String, onInput: (String) -> Unit): Input =
        field(Input(), placeholder, value, onInput)

    fun TextField(placeholder: String, text: KMutableProperty0<String>): Input =
        TextField(placeholder, text.get()) { text.set(it) }

    fun TextEditor(placeholder: String, text: KMutableProperty0<String>): TextArea =
        field(TextArea(), placeholder, text.get()) { text.set(it) }

    fun SecureField(placeholder: String, text: KMutableProperty0<String>): Input {
        val field = TextField(placeholder, text)
        field.InputType = "password"
        field.IsSensitive = true
        return field
    }

    fun Image(path: String): NativeImage = Image(ImageSource.FromFile(path))

    /** Inline SVG uses AwAUI's image loader and can be sized just like a file image. */
    fun Svg(markup: String): NativeImage = Image(ImageSource.FromBytes(Encoding.UTF8.GetBytes(markup), "svg:$markup"))

    fun Image(source: ImageSource): NativeImage {
        val image = NativeImage()
        image.Source = source
        return node(image)
    }

    /** Each item returns one root. The key stays on the component across moves. */
    fun <T> ForEach(items: Iterable<T>, key: (T) -> Any, content: UiScope.(T) -> Node) {
        for (item in items) {
            val start = children.Count
            val child = content(item)
            if (children.Count == start) node(child)
            require(children.Count == start + 1 && children[start] === child) {
                "ForEach needs one root per item. Group siblings in a stack or ui { ... }."
            }
            child.Key = key(item)
        }
    }
}

fun ui(content: UiScope.() -> Unit): Node {
    val children = NodeList()
    children.populate(content)
    return Fragment(children)
}

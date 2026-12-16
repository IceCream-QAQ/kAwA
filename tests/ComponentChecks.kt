package checks

import AwAUI.UI.*
import System.Action
import awaui.kotlin.KComponent
import awaui.kotlin.Modifier
import awaui.kotlin.ui

private data class Props(val title: String, val onClick: () -> Unit)

private class Child(initial: Props) : KComponent<Props>(initial) {
    val local = State<Int>(0)
    var builds = 0
    var log = ""

    override fun OnMount() { log += "mount " }
    override fun OnUnmount() { log += "unmount " }

    override fun Build(): Node {
        builds++
        val title = props.title
        UseEffect({
            log += "effect($title) "
            Action { log += "cleanup($title) " }
        }, title)
        return ui {
            column(Modifier("child")) {
                text(title, Modifier("title"))
                text(Modifier("local")) { "${local.Value}" }
                button("Call", Modifier("call"), props.onClick)
            }
        }
    }
}

private class Parent : Component() {
    val version = State<Int>(0)
    var clicks = ""
    private val first: () -> Unit = { clicks += "a" }
    private val second: () -> Unit = { clicks += "b" }

    override fun Build(): Node = ui {
        val n = version.Value
        if (n < 4) {
            node(Child(Props(if (n < 3) "before" else "after", if (n < 2) first else second)))
        }
    }
}

fun carriersAndEffects() {
    val parent = Parent()
    val root = UIRoot()
    root.Mount(parent)
    val element = root.element("child")
    val child = element.Owner as Child
    val call = root.element("call")
    check(child.log == "mount effect(before) ")
    child.local.Value = 42
    root.click("call")
    check(parent.clicks == "a" && child.builds == 1)

    parent.version.Value = 1 // Different carrier, equal props
    root.RunFrame()
    check(child.builds == 1 && element.Owner === child)
    parent.version.Value = 2 // Only the callback changed
    root.RunFrame()
    check(child.builds == 2 && child.log == "mount effect(before) ")
    check(root.element("call") === call)
    root.click("call")
    check(parent.clicks == "ab")

    parent.version.Value = 3 // Only the title changed
    root.RunFrame()
    check(child.builds == 3 && element === root.element("child") && element.Owner === child)
    check(root.element("title").TextContent == "after" && root.element("local").TextContent == "42")
    check(child.log == "mount effect(before) cleanup(before) effect(after) ")

    parent.version.Value = 4
    root.RunFrame()
    check(!element.IsAttached && root.RootElement.FirstChild == null)
    check(child.log == "mount effect(before) cleanup(before) effect(after) cleanup(after) unmount ")
    child.local.Value = 99
    check(!root.NeedsFrame)
    root.Unmount()
    parent.version.Value = 0
    check(!root.NeedsFrame)
}

fun nativeNodes() {
    val raw = Div()
    val active = State<Boolean>(false)
    raw.BindStyle = { if (active.Value) "width:20px" else "width:10px" }
    raw.BindClass = { if (active.Value) "active" else null }
    val fragment = ui {
        node(raw)
        row(Modifier(key = "row", css = "gap:10px;")) {
            text("A")
            spacer()
            button("B") {}
        }
    } as Fragment
    check(fragment.Children.Count == 2 && fragment.Children[0] === raw)
    val row = fragment.Children[1] as Div
    check(row.Key == "row" && row.Children.Count == 3)
    check(row.Children[0] is Text && row.Children[1] is Div && row.Children[2] is Button)
    val root = UIRoot()
    root.Mount(fragment)
    val el = root.RootElement.FirstChild!!
    check(el.Id == null && el.InlineStyle == "width:10px" && !el.HasClass("active"))
    active.Value = true
    root.RunFrame()
    check(el === root.RootElement.FirstChild && el.HasClass("active") && el.InlineStyle == "width:20px")
    root.Unmount()
    active.Value = false
    check(!root.NeedsFrame)
}

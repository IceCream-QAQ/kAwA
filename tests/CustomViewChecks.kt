package checks

import AwAUI.Headless.HeadlessWindow
import AwAUI.Size
import AwAUI.UI.Div
import AwAUI.UI.Fragment
import AwAUI.UI.InputElement
import AwAUI.UI.UIRoot
import awaui.kotlin.*
import awaui.kotlin.hosting.headless

private class Badge(title: String) : KComponent<String>(title) {
    var local by state(0)
    var mounts = 0

    override fun onAppear() { mounts++ }

    override fun body() = ui {
        Text { "$props $local" }.id("base").classes("badge").bold()
    }
}

private class PairView : View() {
    override fun body() = ui {
        Text("one")
        Text("two")
    }
}

fun viewScopes() {
    val existing = Badge("cached")
    val fragment = ui {
        Badge("first")
        VStack {
            node(Badge("explicit"))
            try {
                HStack {
                    Badge("abandoned")
                    error("stop building")
                }
            } catch (_: IllegalStateException) {
                Badge("recovered")
            }
            node(existing)
            ForEach(listOf("a", "b"), key = { it }) {
                Badge(it).padding(4)
            }
        }
        PairView().id("group").padding(8)
    } as Fragment
    check(fragment.Children.Count == 3 && fragment.Children[0] is Badge)
    val stack = fragment.Children[1] as Div
    check(stack.Children.Count == 5 && stack.Children[2] === existing)
    check((stack.Children[1] as Badge).props == "recovered")
    check(stack.Children[3].Key == "a" && stack.Children[4].Key == "b")
    Badge("outside")
    check(fragment.Children.Count == 3)
    val root = UIRoot()
    root.Mount(fragment)
    val group = root.element("group")
    check(group.ChildCount == 2 && group.InlineStyle!!.contains("padding:8px"))
    root.Unmount()
}

private class BadgeParent : View() {
    var version by state(0)
    var clicks = ""

    override fun body() = ui {
        val n = version
        val badge = Badge(if (n < 2) "first" else "second").key("stable")
        if (n < 3) {
            badge.id("current").classes("external").padding(4 + n)
                .onTapGesture { clicks += "$n" }
        }
    }
}

fun styledAdoption() {
    val root = UIRoot()
    val parent = BadgeParent()
    root.Mount(parent)
    val label = root.element("current")
    val badge = label.Owner as Badge
    check(root.RootElement.ChildCount == 1 && label.HasClass("badge") && label.HasClass("external"))
    check(label.InlineStyle == "font-weight:700;padding:4px;")
    badge.local = 42
    root.click("current")
    for (n in 1..2) {
        parent.version = n
        root.RunFrame()
        check(root.element("current") === label && label.Owner === badge)
        check(label.InlineStyle == "font-weight:700;padding:${4 + n}px;")
        root.click("current")
    }
    check(parent.clicks == "012" && label.TextContent == "second 42" && badge.mounts == 1)
    parent.version = 3
    root.RunFrame()
    check(root.element("base") === label && !label.HasClass("external"))
    check(label.InlineStyle == "font-weight:700;")
    root.click("base")
    check(parent.clicks == "012")
    root.Unmount()
}

private class Meter : View() {
    var level by state(0)
    val active by computed { level > 0 }
    var builds = 0

    override fun body() = ui {
        builds++
        Badge("meter")
            .id("meter")
            .classes { if (active) "on" else null }
            .classes("last")
            .background { if (active) Color.green else Color.gray }
            .padding(8)
            .foregroundColor { if (active) Color.white else Color.red }
            .opacity { if (active) 1.0 else 0.5 }
            .height(40)
    }
}

fun dynamicStyles() {
    val root = UIRoot()
    val meter = Meter()
    root.Mount(meter)
    val el = root.element("meter")
    check(!el.HasClass("on") && el.HasClass("badge") && el.HasClass("last"))
    check(el.InlineStyle!!.contains("opacity:0.5;"))
    meter.level = 1
    root.RunFrame()
    check(el === root.element("meter") && el.HasClass("on") && el.HasClass("last"))
    val style = el.InlineStyle!!
    check(style.startsWith("font-weight:700;background-color:#126757;padding:8px;color:#ffffff;"))
    check(style.endsWith("height:40px;") && meter.builds == 1)
    root.Unmount()
    meter.level = 0
    check(!root.NeedsFrame)
}

private class Layout : View() {
    var draft by state("")
    val editor = ref()
    var focused = false
    var clicks = 0

    override fun body() = ui {
        VStack {
            Grid(columns = 2, spacing = 10) {
                ZStack(Alignment.bottomEnd) {
                    Text("Back").size(60).id("back")
                    Badge("A").size(30).id("front")
                }.height(80)
                Button(action = { clicks++ }) {
                    HStack { Text("Tap").id("inside") }
                }.id("press").height(80)
            }.width(210)
            TextEditor("Notes", ::draft)
                .height(60)
                .ref(editor)
                .onFocusChange { focused = it }
        }
    }
}

fun composedLayout() {
    val layout = Layout()
    headless(layout, Size(240f, 180f), "") { host, platform ->
        val window = host.Window as HeadlessWindow
        val root = host.Root
        val front = root.element("front").BoundingRect
        val back = root.element("back").BoundingRect
        val button = root.element("press").BoundingRect
        check(front.Width == 30f && front.Right == back.Right && front.Bottom == back.Bottom)
        check(button.Width == 100f && front.Right + 10f == button.Left)
        val field = layout.editor.Current as InputElement
        check(field.IsMultiline && field.Focus() && layout.focused)
        window.SendText("First\nSecond")
        platform.RunFrame()
        check(layout.draft == "First\nSecond")
        pointerClick(window, root.element("inside"))
        platform.RunFrame()
        check(layout.clicks == 1 && !layout.focused)
    }
    check(layout.editor.Current == null)
}

private class SearchBox : View() {
    var query by state("")
    var submits = 0

    override fun body() = ui {
        TextField("Search", ::query).onSubmit { submits++ }
    }
}

private class SearchButton : View() {
    override fun body() = ui { Button("Go") {} }
}

fun wrappedControls() {
    val busy = state(true)
    val input = ref()
    var onSubmitCalls = 0
    val content = ui {
        VStack {
            SearchBox().ref(input).onSubmit { onSubmitCalls++ }
            SearchButton().id("go").disabled { busy.Value }
            RichText {
                Span("Hello ")
                Span("world").bold()
            }.id("rich")
            SelectableText("Copy").id("copy")
            Svg("""<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16">
                <rect width="16" height="16" fill="#126757"/></svg>""").size(16).id("svg")
        }
    }
    headless(content, Size(240f, 200f), "") { host, platform ->
        val root = host.Root
        val field = input.Current as InputElement
        check(field.Focus())
        root.pressEnter()
        check((field.Owner as SearchBox).submits == 1 && onSubmitCalls == 1)
        val go = root.element("go")
        check(go.IsDisabled)
        busy.Value = false
        platform.RunFrame()
        check(go === root.element("go") && !go.IsDisabled)
        check(root.element("rich").TextContent == "Hello world")
        check(root.element("copy").TextContent == "Copy")
        val icon = root.element("svg").BoundingRect
        check(icon.Width == 16f && icon.Height == 16f)
    }
}

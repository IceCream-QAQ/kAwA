package checks

import AwAUI.Headless.HeadlessWindow
import AwAUI.Size
import AwAUI.UI.Button
import AwAUI.UI.Div
import AwAUI.UI.Fragment
import AwAUI.UI.InputElement
import AwAUI.UI.StyleValue
import AwAUI.UI.UIRoot
import awaui.kotlin.*
import awaui.kotlin.hosting.headless

fun chainedNodes() {
    val raw = Div()
    raw.Style = StyleValue("height:24px")
    val fragment = ui {
        node(raw).id("raw").padding(horizontal = 6).background(Color.white)
        ScrollView(spacing = 8) {
            ForEach(listOf("a", "b"), key = { it }) { item ->
                HStack(spacing = 12) {
                    Text(item).font(Font.title).bold()
                    val button: Button = Button("Select") {}
                        .classes("button").classes("accent").width(40).cornerRadius(8)
                    button.id("select-$item")
                }.id("row-$item")
            }
        }.expanded()
    } as Fragment
    check(fragment.Children.Count == 2 && fragment.Children[0] === raw)
    check(raw.Style.Text == "height:24px;padding-left:6px;padding-right:6px;background-color:#ffffff;")
    val list = fragment.Children[1] as Div
    check(list.Children.Count == 2 && list.Children[0].Key == "a" && list.Children[1].Key == "b")
    val root = UIRoot()
    root.Mount(fragment)
    val row = root.element("row-a")
    check(row.ChildCount == 2 && row.InlineStyle!!.contains("gap:12px;"))
    check(row.FirstChild!!.InlineStyle == "font-size:25px;font-weight:700;")
    val button = root.element("select-a")
    check(button.HasClass("button") && button.HasClass("accent"))
    check(button.InlineStyle == "width:40px;border-radius:8px;")
    root.Unmount()

    var events = ""
    val content = ui {
        VStack { Text("Tap") }
            .id("target")
            .size(40)
            .width(80)
            .onTapGesture { events += "tap " }
        Button("Tap") { events += "button " }
            .id("button")
            .height(40)
            .onTapGesture { events += "extra" }
    }
    headless(content, Size(120f, 100f), "") { host, platform ->
        val target = host.Root.element("target")
        check(target.BoundingRect.Width == 80f && target.BoundingRect.Height == 40f)
        pointerClick(host.Window as HeadlessWindow, target)
        platform.RunFrame()
        check(events == "tap ")
        pointerClick(host.Window as HeadlessWindow, host.Root.element("button"))
        platform.RunFrame()
        check(events == "tap button extra")
    }
}

private class Form : View() {
    var value by state("before")

    override fun body() = ui {
        TextField("Title", ::value).id("title")
        SecureField("Secret", ::value).id("secret")
        Text { value }.id("mirror")
    }
}

fun fieldBindings() {
    val form = Form()
    val root = UIRoot()
    root.Mount(form)
    val title = root.element("title") as InputElement
    val secret = root.element("secret") as InputElement
    check(!title.IsPassword && secret.IsPassword && secret.IsSensitive)
    check(title.Value == "before" && secret.Value == "before")
    form.value = ""
    root.RunFrame()
    check(title.Value == "" && secret.Value == "")
    check(secret.Focus())
    root.Input.DispatchTextInput("after")
    root.RunFrame()
    check(form.value == "after" && title.Value == "after")
    check(root.element("mirror").TextContent == "after")
    check(root.element("secret") === secret && secret.IsFocused)
    root.Unmount()
}

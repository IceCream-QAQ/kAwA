package checks

import AwAUI.Controls.Primitives.PopperAlign
import AwAUI.Headless.HeadlessWindow
import AwAUI.Platform.PhysicalKey
import AwAUI.Rect
import AwAUI.Size
import AwAUI.UI.InputElement
import AwAUI.UI.Shortcuts
import AwAUI.UI.TextElement
import awaui.kotlin.*
import awaui.kotlin.controls.Popup
import awaui.kotlin.controls.id
import awaui.kotlin.hosting.headless

private class Field : View() {
    var value by state("hello")
    var submitted = false
    var composingKey = false
    val events = mutableListOf<String>()
    val input = ref()

    override fun body() = ui {
        TextField("words", ::value).id("field").ref(input).size(120)
            .highlight(0, 2, Color.green)
            .onCopy { events.add("copy " + it.Text) }
            .onCut { events.add("cut " + it.Text) }
            .onPaste { events.add("paste") }
            .onPaste { it.PreventDefault(); events.add("blocked") }
            .onCompositionStart { events.add("start") }
            .onCompositionUpdate { events.add(it.Data) }
            .onCompositionEnd { events.add("end") }
            .onKeyDown { composingKey = it.IsComposing }
            .onSubmit { submitted = true }
    }
}

fun textEditingEvents() {
    val field = Field()
    headless(field, Size(240f, 140f), "") { host, platform ->
        val window = host.Window as HeadlessWindow
        val input = host.Root.element("field") as InputElement
        check(input.HighlightSpans!!.Count == 1)
        check(field.input.select(0, 2) && input.SelectedText == "he")
        platform.RunFrame()
        check(field.input.caretRect() != null)
        window.TypeKey(PhysicalKey.KeyC, Shortcuts.PrimaryModifier)
        window.TypeKey(PhysicalKey.KeyX, Shortcuts.PrimaryModifier)
        platform.RunFrame()
        check(platform.HeadlessClipboard.Text == "he" && field.value == "llo")
        window.TypeKey(PhysicalKey.KeyV, Shortcuts.PrimaryModifier)
        platform.RunFrame()
        check(field.events == listOf("copy he", "cut he", "paste", "blocked")) { field.events.toString() }
        check(field.value == "llo")
        field.input.select(0, 0)
        window.HeadlessTextInput.Compose("ni")
        window.HeadlessTextInput.Compose("nihao")
        window.TypeKey(PhysicalKey.Enter)
        platform.RunFrame()
        check(field.composingKey && !field.submitted && field.value == "llo")
        window.HeadlessTextInput.CommitComposition("你好")
        platform.RunFrame()
        check(field.events.takeLast(4) == listOf("start", "ni", "nihao", "end")) { field.events.toString() }
        check(field.value == "你好llo" && input === field.input.Current)
        window.TypeKey(PhysicalKey.Enter)
        check(field.submitted)
    }
    check(!field.input.select(0, 1) && field.input.caretRect() == null)
}

private class Selections : View() {
    val a = ref()
    val b = ref()
    var open by state(false)

    override fun body() = ui {
        VStack {
            SelectableText("one").ref(a).highlight(0, 2, Color.green, Color.white)
            SelectableText("two").ref(b)
            Popup(::open, Rect(64f, 72f, 0f, 0f), align = PopperAlign.Start) {
                Text("popup").id("tip-body")
            }.id("tip")
        }
    }
}

fun selectionAndPopup() {
    val pair = Selections()
    headless(pair, Size(300f, 220f), "") { host, platform ->
        val selection = host.Root.Selection
        check(pair.a.select(1, pair.b, 2))
        check(selection.SelectedText.contains("ne") && selection.SelectedText.contains("tw"))
        check(selection.GetSelectionBounds() != null)
        selection.Clear()
        check((pair.a.Current as TextElement).HighlightSpans!!.Count == 1)
        pair.open = true
        repeat(3) { platform.RunFrame() }
        val rect = host.Root.element("tip").BoundingRect
        check(rect.Top >= 72f && rect.Width > 0f) { "Popup bounds: $rect" }
        (host.Window as HeadlessWindow).TypeKey(PhysicalKey.Escape)
        platform.RunFrame()
        check(!pair.open)
    }
}

fun catalogEditor() = gallery { root, window, frame ->
    root.click("nav-text")
    frame()
    val input = root.element("editor") as InputElement
    check(root.element("match-count").TextContent == "2")
    root.click("select-all")
    frame()
    check(input.SelectedText == input.Value && input.SelectedText.isNotEmpty())
    check(root.element("selection-length").TextContent == input.Value.length.toString())
    root.click("caret-popup")
    frame()
    check(root.element("text-popup").TextContent.contains("光标位置"))
    window.TypeKey(PhysicalKey.Escape)
    frame()
    root.click("first-match")
    frame()
    check(root.Selection.SelectedText == "山谷")
    check(root.element("text-popup").TextContent.contains("山谷"))
    check(root.Selection.Select(root.element("preview-text"), 0, 2))
    frame()
    check(root.element("text-popup").TextContent.contains("清晨"))
    root.Selection.Clear()
    frame()
    check((root.element("preview-text") as TextElement).HighlightSpans!!.Count == 2)
    root.click("select-all")
    window.HeadlessTextInput.Compose("shan")
    frame()
    check(root.element("ime").TextContent == "shan")
    window.HeadlessTextInput.CommitComposition("高山")
    frame()
    check(root.element("preview-text").TextContent == "高山" && root.element("first-match").IsDisabled)
    root.click("language")
    frame()
    check(root.element("page-title").TextContent == "Text editing" && input.Value == "高山")
    root.click("reset-text")
    frame()
    check(root.element("match-count").TextContent == "2")
}

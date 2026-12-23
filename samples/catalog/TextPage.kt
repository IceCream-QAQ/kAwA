package samples.catalog

import AwAUI.Controls.Primitives.Side
import awaui.kotlin.*
import awaui.kotlin.controls.*
import awaui.kotlin.icons.*
import awaui.kotlin.themes.Theme

private fun matches(text: String, query: String, theme: Theme): List<Highlight> {
    if (query.isBlank()) return emptyList()
    val background = when (theme) {
        Theme.dark -> Color("#e5e5e5")
        Theme.highContrast -> Color("#ffff00")
        Theme.light -> Color("#262626")
        Theme.system -> Color("#656565")
    }
    val foreground = if (theme == Theme.dark || theme == Theme.highContrast) Color("#0a0a0a") else Color.white
    val result = mutableListOf<Highlight>()
    var start = text.indexOf(query, ignoreCase = true)
    while (start >= 0) {
        val end = start + query.length
        result.add(Highlight(start, end, background, foreground))
        start = text.indexOf(query, end, ignoreCase = true)
    }
    return result
}

internal class TextPage(initial: CatalogState) : KComponent<CatalogState>(initial) {
    private val editor = ref()
    private val preview = ref()
    private var draft by state(initial.t("passage"))
    private var query by state(initial.t("keyword"))
    private var start by state(0)
    private var end by state(0)
    private var composition by state("")
    private var event by state("waiting")
    private var atCaret by state(false)
    private var excerpt by state("")
    private var showPopup by state(false)

    private fun UiScope.Metric(label: String, id: String, value: () -> String) {
        HStack(spacing = 12) {
            Text(props.t(label)).classes("subtle")
            Spacer()
            Text(value).id(id).classes("metricValue")
        }.height(28)
    }

    private fun UiScope.EditorPanel() {
        val m = props
        VStack(spacing = 14) {
            HStack(spacing = 8) {
                Icon(Icons.PencilLine).size(18)
                Text(m.t("editor")).fontSize(17).bold()
                Spacer()
                Button(m.t("reset")) {
                    draft = m.t("passage")
                    query = m.t("keyword")
                    showPopup = false
                    Root?.Selection?.Clear()
                    editor.select(0, 0)
                    event = "waiting"
                }.classes("plain").id("reset-text")
            }
            TextEditor(m.t("writeHere"), ::draft)
                .id("editor").ref(editor).classes("writing").fillWidth().expanded()
                .accessibilityLabel(m.t("editor"))
                .onSelectionChange { start = it.SelectionStart; end = it.SelectionEnd }
                .onCompositionStart { event = "composing" }
                .onCompositionUpdate { composition = it.Data; event = "composing" }
                .onCompositionEnd { composition = ""; event = "composed" }
                .onCopy { event = "copied" }
                .onCut { event = "cut" }
                .onPaste { event = "pasted" }
                .onDoubleClick { event = "doubleClick" }
            HStack(spacing = 8) {
                Button(m.t("selectAll")) { editor.select(0, draft.length) }
                    .classes("secondary").id("select-all")
                Button(action = {
                    atCaret = true
                    showPopup = editor.select(end, end)
                }) {
                    HStack(spacing = 6) {
                        Icon(Icons.TextCursor).size(15)
                        Text(m.t("caretPopup"))
                    }
                }.classes("secondary").id("caret-popup")
                Spacer()
                Text { m.t("length") + "  " + draft.length }.classes("tiny")
            }
        }.classes("panel").fillHeight().expanded()
    }

    private fun UiScope.InputStatus() {
        val m = props
        VStack(spacing = 13) {
            HStack(spacing = 8) {
                Icon(Icons.Keyboard).size(18)
                Text(m.t("inputStatus")).fontSize(17).bold()
            }.height(32)
            VStack {}.classes("divider")
            Metric("range", "range") { "$start – $end" }
            Metric("selectionLength", "selection-length") { (end - start).toString() }
            Metric("ime", "ime") { composition.ifEmpty { m.t("idle") } }
            Metric("latestEvent", "latest-event") { m.t(event) }
        }.classes("panel").width(278).fillHeight()
    }

    private fun UiScope.HighlightPreview() {
        val m = props
        val spans = matches(draft, query, m.appearance)
        VStack(spacing = 16) {
            HStack(spacing = 10) {
                Icon(Icons.Highlighter).size(18)
                Text(m.t("highlightPreview")).fontSize(17).bold()
                Spacer()
                HStack(spacing = 8) {
                    Icon(Icons.Search).size(16).classes("subtle")
                    TextField(m.t("findText"), ::query).id("find-text")
                        .classes("bareInput").expanded().accessibilityLabel(m.t("findText"))
                    Text(spans.size.toString()).classes("pill").id("match-count")
                }.classes("searchField").width(207)
                Button(m.t("firstMatch")) {
                    spans.firstOrNull()?.let { preview.select(it.start, it.end) }
                }.classes("solid").disabled { spans.isEmpty() }.id("first-match")
            }
            ScrollView {
                SelectableText(draft).id("preview-text").ref(preview)
                    .highlights(spans).classes("reading").fillWidth()
            }.classes("reader").expanded()
            Text(m.t("selectionHint")).classes("tiny")
        }.classes("panel").expanded()
    }

    override fun body() = ui {
        val m = props
        val selection = Root!!.Selection
        effect(selection) {
            val subscription = selection.SelectionChanged.subscribe {
                if (selection.AnchorElement === preview.Current && selection.HasSelection) {
                    excerpt = selection.SelectedText.take(18).replace('\n', ' ')
                    atCaret = false
                    showPopup = true
                } else if (!atCaret) showPopup = false
            }
            onDispose { subscription.close() }
        }
        VStack(spacing = 16) {
            HStack(spacing = 16) {
                EditorPanel()
                InputStatus()
            }.height(274)
            HighlightPreview()
            Popup(::showPopup, anchor = {
                if (atCaret) editor.caretRect() else selection.GetSelectionBounds()
            }, side = Side.Top) {
                Text { if (atCaret) m.t("cursor") + "  " + end else m.t("selected") + "  " + excerpt }
            }.classes("selectionPopup").id("text-popup")
        }.expanded().css("min-height:0")
    }
}

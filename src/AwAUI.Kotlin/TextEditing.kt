package awaui.kotlin

import AwAUI.Rect
import AwAUI.UI.ClipboardEvent
import AwAUI.UI.CompositionEvent
import AwAUI.UI.Element
import AwAUI.UI.Event
import AwAUI.UI.Input
import AwAUI.UI.InputElement
import AwAUI.UI.InputHighlightSpan
import AwAUI.UI.Node
import AwAUI.UI.PointerEvent
import AwAUI.UI.Ref
import AwAUI.UI.Text
import AwAUI.UI.TextBlock
import AwAUI.UI.TextHighlightSpan
import AwAUI.UI.TextSelectionEvent
import System.Action1
import System.Collections.Generic.List as ClrList

private fun <E : Event> chain(previous: Action1<E>?, handler: (E) -> Unit) = Action1<E> { event ->
    previous?.invoke(event)
    if (!event.IsImmediatePropagationStopped) handler(event)
}

/** Mouse double-click. Independent of the touch gesture recognizer in onDoubleTapGesture. */
fun <N : Node> N.onDoubleClick(handler: (PointerEvent) -> Unit): N =
    configureElement { it.OnDoubleClick = chain(it.OnDoubleClick, handler) }

fun <N : Node> N.onSelectionChange(handler: (TextSelectionEvent) -> Unit): N =
    configureElement { it.OnSelectionChange = chain(it.OnSelectionChange, handler) }

fun <N : Node> N.onCopy(handler: (ClipboardEvent) -> Unit): N =
    configureElement { it.OnCopy = chain(it.OnCopy, handler) }

fun <N : Node> N.onCut(handler: (ClipboardEvent) -> Unit): N =
    configureElement { it.OnCut = chain(it.OnCut, handler) }

fun <N : Node> N.onPaste(handler: (ClipboardEvent) -> Unit): N =
    configureElement { it.OnPaste = chain(it.OnPaste, handler) }

fun <N : Node> N.onCompositionStart(handler: (CompositionEvent) -> Unit): N =
    configureElement { it.OnCompositionStart = chain(it.OnCompositionStart, handler) }

fun <N : Node> N.onCompositionUpdate(handler: (CompositionEvent) -> Unit): N =
    configureElement { it.OnCompositionUpdate = chain(it.OnCompositionUpdate, handler) }

fun <N : Node> N.onCompositionEnd(handler: (CompositionEvent) -> Unit): N =
    configureElement { it.OnCompositionEnd = chain(it.OnCompositionEnd, handler) }

/** Half-open UTF-16 offsets. AwAUI paints these literal colors independently of the active selection. */
data class Highlight(val start: Int, val end: Int, val background: Color, val foreground: Color? = null) {
    init { require(start >= 0 && end > start) { "Expected a nonempty text range" } }
}

fun <N : Node> N.highlight(start: Int, end: Int, background: Color, foreground: Color? = null): N =
    highlights(listOf(Highlight(start, end, background, foreground)))

/** Replace the persistent highlights of a text label, a paragraph or an input. */
fun <N : Node> N.highlights(spans: List<Highlight>): N = configureElement { element ->
    if (element is Input) {
        val list = ClrList<InputHighlightSpan>()
        for (span in spans) list.Add(InputHighlightSpan(span.start, span.end,
            AwAUI.Color.Parse(span.background.css), span.foreground?.let { AwAUI.Color.Parse(it.css) }))
        element.HighlightSpans = list
    } else {
        val list = ClrList<TextHighlightSpan>()
        for (span in spans) list.Add(TextHighlightSpan(span.start, span.end,
            AwAUI.Color.Parse(span.background.css), span.foreground?.let { AwAUI.Color.Parse(it.css) }))
        when (element) {
            is Text -> element.HighlightSpans = list
            is TextBlock -> element.HighlightSpans = list
            else -> error("highlights needs text or an input as the root of the view")
        }
    }
}

/** Editable fields own their selection. Read-only text shares its window's selection. */
fun Ref<Element>.select(start: Int, end: Int): Boolean {
    val element = Current ?: return false
    if (!element.IsAttached) return false
    if (element is InputElement) {
        if (!element.IsFocused && !element.Focus()) return false
        element.SetSelectionRange(start, end)
        return true
    }
    return element.Root?.Selection?.Select(element, start, end) == true
}

fun Ref<Element>.select(start: Int, through: Ref<Element>, end: Int): Boolean {
    val first = Current ?: return false
    val last = through.Current ?: return false
    if (first === last) return select(start, end)
    return first.Root?.Selection?.Select(first, start, last, end) == true
}

/** Resolve the live caret only while this input owns the platform's text client. */
fun Ref<Element>.caretRect(): Rect? {
    val element = Current as? InputElement ?: return null
    val input = element.Root?.Input ?: return null
    if (!element.IsFocused || input.TextInputTarget !== element) return null
    return input.TextInputMethod?.Client?.GetCaretRect()
}

package awaui.kotlin

import AwAUI.Platform.KeyModifiers
import AwAUI.UI.Element
import AwAUI.UI.Node
import AwAUI.UI.OverlayZOrder
import AwAUI.UI.Portal as NativePortal
import AwAUI.UI.Role
import kotlin.reflect.KMutableProperty0

fun UiScope.Portal(zOrder: Int = OverlayZOrder.Default, content: UiScope.() -> Unit): NativePortal {
    val portal = NativePortal()
    portal.ZOrder = zOrder
    portal.Children.populate(content)
    return node(portal)
}

private enum class Kind { Dialog, Alert, Sheet, Popover, Tooltip }

private typealias Anchor = () -> Element?

private data class PanelProps(
    val kind: Kind,
    val title: String,
    val dismiss: () -> Unit,
    val anchor: Anchor?,
    val content: UiScope.() -> Unit
)

private const val cover = "position:absolute;left:0;top:0;right:0;bottom:0;"
private const val card = "background-color:var(--aw-surface,#fff);color:var(--aw-text,#173c38);font-size:15px;" +
    "position:relative;z-index:1;padding:20px;border-radius:var(--kawa-dialog-radius,18px);" +
    "box-shadow:0 10px 36px var(--kawa-dialog-shadow,#102d3526);"

private class Panel(initial: PanelProps) : KComponent<PanelProps>(initial) {
    private val surface = ref()
    private val layer = ref()
    private var position by state("left:0;top:0;")

    private fun place() {
        val anchor = props.anchor?.invoke()?.BoundingRect ?: return
        val box = surface.Current?.BoundingRect ?: return
        val viewport = Root!!.ViewportSize
        val x = anchor.Left.coerceIn(0f, maxOf(0f, viewport.Width - box.Width))
        val below = anchor.Bottom + 6f
        val y = if (below + box.Height <= viewport.Height) below else maxOf(0f, anchor.Top - box.Height - 6f)
        position = "left:${x.toInt()}px;top:${y.toInt()}px;"
    }

    private fun interceptKeys() {
        val panel = surface.Current ?: return
        val manager = Root!!.FocusManager
        val order = manager.GetTabOrder(panel)
        if (order.Count > 0) order[0].Focus() else panel.Focus()
    }

    private fun handleKey(event: AwAUI.UI.KeyEvent) {
        when (event.Key) {
            "Escape" -> props.dismiss()
            "Tab" -> {
                val manager = Root!!.FocusManager
                val order = manager.GetTabOrder(surface.Current ?: return)
                if (order.Count > 0) {
                    val index = (0 until order.Count).firstOrNull { order[it] === manager.FocusedElement } ?: 0
                    val step = if ((event.Modifiers and KeyModifiers.Shift) != KeyModifiers.None) -1 else 1
                    order[(index + step + order.Count) % order.Count].Focus()
                }
            }
            else -> return
        }
        event.PreventDefault()
        event.StopPropagation()
    }

    override fun body() = ui {
        val kind = props.kind
        val anchored = props.anchor != null
        val passive = kind == Kind.Tooltip
        if (anchored) {
            effect(props.anchor) {
                val subscription = Root!!.LayoutCompleted.subscribe { _ -> place() }
                onDispose { subscription.close() }
            }
        }
        if (!passive) {
            effect {
                val root = Root!!
                val before = root.FocusManager.FocusedElement
                val scope = checkNotNull(layer.Current)
                val lock = root.LockScroll(scope)
                val block = root.DisableOutsidePointerEvents(scope)
                interceptKeys()
                onDispose {
                    block.Dispose()
                    lock.Dispose()
                    if (before?.IsAttached == true) before.Focus()
                }
            }
        }

        VStack {
            if (!passive) {
                VStack {}.css(cover)
                    .background(Color(if (anchored) "transparent" else "var(--kawa-scrim,rgba(10,29,33,0.36))"))
                    .onTapGesture { props.dismiss() }
            }
            val panel = VStack(spacing = 14) {
                if (props.title.isNotEmpty()) Text(props.title).fontSize(19).bold()
                props.content(this)
            }.ref(surface)

            panel.Role = when (kind) {
                Kind.Alert -> Role.AlertDialog
                Kind.Tooltip -> Role.Tooltip
                else -> Role.Dialog
            }
            if (props.title.isNotEmpty()) panel.AriaLabel = props.title
            if (!passive) panel.TabIndex = -1
            when (kind) {
                Kind.Tooltip -> panel.css("position:absolute;background-color:#153f3c;color:white;" +
                    "font-size:13px;padding:8px 12px;border-radius:8px;max-width:260px;pointer-events:none")
                Kind.Popover -> panel.css(card + "position:absolute;width:268px;max-width:96%")
                Kind.Sheet -> panel.css(card + "width:100%;max-height:90%;overflow-y:auto;border-radius:18px 18px 0 0")
                else -> panel.css(card + "width:360px;max-width:92%;max-height:92%;overflow-y:auto")
            }
            if (anchored) panel.css { position }
            if (kind == Kind.Alert) {
                panel.OnClick = { event ->
                    var target = event.Target
                    while (target != null && target !== event.CurrentTarget && target.Tag != "button") {
                        target = target.Parent
                    }
                    if (target?.Tag == "button") props.dismiss()
                }
            }
        }.ref(layer).css(cover + "align-items:center;justify-content:" +
            (if (kind == Kind.Sheet) "flex-end" else "center"))
            .css(if (passive) "pointer-events:none" else "pointer-events:auto")
            .onKeyDown { handleKey(it) }
    }
}

private fun UiScope.present(kind: Kind, title: String, open: KMutableProperty0<Boolean>,
                            anchor: Anchor?, content: UiScope.() -> Unit) {
    if (open.get()) Portal { Panel(PanelProps(kind, title, { open.set(false) }, anchor, content)) }
}

fun UiScope.Dialog(title: String, isPresented: KMutableProperty0<Boolean>, content: UiScope.() -> Unit) =
    present(Kind.Dialog, title, isPresented, null, content)

fun UiScope.Sheet(isPresented: KMutableProperty0<Boolean>, content: UiScope.() -> Unit) =
    present(Kind.Sheet, "", isPresented, null, content)

// Keep the presentation with its trigger. A ForEach row still emits exactly one
// keyed root, and removing the trigger unmounts its portal and releases its locks.
fun <N : Node> N.alert(title: String, isPresented: KMutableProperty0<Boolean>, content: UiScope.() -> Unit): N =
    configureElement { element ->
        element.Children.populate { present(Kind.Alert, title, isPresented, null, content) }
    }

fun <N : Node> N.sheet(isPresented: KMutableProperty0<Boolean>, content: UiScope.() -> Unit): N =
    configureElement { element -> element.Children.populate { Sheet(isPresented, content) } }

fun <N : Node> N.popover(isPresented: KMutableProperty0<Boolean>, content: UiScope.() -> Unit): N =
    configureElement { element ->
        if (element.Ref == null) element.Ref = ref()
        element.Children.populate {
            present(Kind.Popover, "", isPresented, { element.Ref?.Current }, content)
        }
    }

private data class TipProps(val text: String, val anchor: Anchor, val visible: () -> Boolean)

private class Tip(initial: TipProps) : KComponent<TipProps>(initial) {
    override fun body() = ui {
        if (props.visible()) Portal(OverlayZOrder.Tooltip) {
            Panel(PanelProps(Kind.Tooltip, "", {}, props.anchor) { Text(props.text) })
        }
    }
}

fun <N : Node> N.tooltip(text: String): N = configureElement { element ->
    if (element.Ref == null) element.Ref = ref()
    val visible = state(false)
    element.onHover { visible.Value = it }
    element.Children.populate { Tip(TipProps(text, { element.Ref?.Current }) { visible.Value }) }
}

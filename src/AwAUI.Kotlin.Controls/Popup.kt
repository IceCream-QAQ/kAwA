package awaui.kotlin.controls

import AwAUI.Controls.Popup as NativePopup
import AwAUI.Controls.Primitives.PopperAlign
import AwAUI.Controls.Primitives.Side
import AwAUI.Rect
import AwAUI.UI.Element
import AwAUI.UI.Ref
import awaui.kotlin.UiScope
import kotlin.reflect.KMutableProperty0

private fun UiScope.popup(isPresented: KMutableProperty0<Boolean>, side: Side, align: PopperAlign,
                          content: UiScope.() -> Unit): NativePopup {
    val popup = NativePopup()
    popup.IsOpen = isPresented.get()
    popup.IsOpenChanged = { isPresented.set(it) }
    popup.Side = side
    popup.Align = align
    // Keep the active editor and its IME client alive even for a zero-width caret.
    popup.AutoFocus = false
    if (popup.IsOpen) popup.Children = children(content)
    return node(popup)
}

fun UiScope.Popup(isPresented: KMutableProperty0<Boolean>, anchor: Ref<Element>,
                  side: Side = Side.Bottom, align: PopperAlign = PopperAlign.Center,
                  content: UiScope.() -> Unit): NativePopup =
    popup(isPresented, side, align, content).apply { Anchor = anchor }

fun UiScope.Popup(isPresented: KMutableProperty0<Boolean>, anchor: Rect,
                  side: Side = Side.Bottom, align: PopperAlign = PopperAlign.Center,
                  content: UiScope.() -> Unit): NativePopup =
    popup(isPresented, side, align, content).apply { AnchorRect = anchor }

/** Re-measured by AwAUI on layout. A missing anchor hides the popup until it is available. */
fun UiScope.Popup(isPresented: KMutableProperty0<Boolean>, anchor: () -> Rect?,
                  side: Side = Side.Bottom, align: PopperAlign = PopperAlign.Center,
                  content: UiScope.() -> Unit): NativePopup =
    popup(isPresented, side, align, content).apply {
        // A zero-sized rectangle is valid. Use a negative extent for an unavailable anchor.
        VirtualAnchor = { anchor() ?: Rect(0f, 0f, -1f, -1f) }
    }

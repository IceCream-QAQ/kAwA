package awaui.kotlin

import AwAUI.Platform.DataTransfer
import AwAUI.Platform.DragDropEffects
import AwAUI.UI.*

/** Install once on the live element, before the native gesture arena processes this press. */
private fun ElementNode.recognize(matches: (GestureRecognizer) -> Boolean, create: () -> GestureRecognizer) {
    val previous = OnPointerDownCapture
    OnPointerDownCapture = { event ->
        previous?.invoke(event)
        val element = event.CurrentTarget
        if (element != null) {
            val list = element.GestureRecognizers
            if ((0 until list.Count).none { matches(list[it]) }) {
                val next = create()
                // A pending first tap would otherwise win the arena before a hold can start.
                for (index in 0 until list.Count) {
                    val other = list[index]
                    if (next is DoubleTapGestureRecognizer && (other is LongPressGestureRecognizer || other is PanGestureRecognizer)) {
                        next.AllowSimultaneousWith(other)
                    } else if (other is DoubleTapGestureRecognizer) {
                        other.AllowSimultaneousWith(next)
                    }
                }
                element.AddGestureRecognizer(next)
            }
        }
    }
}

fun <N : Node> N.onDoubleTapGesture(action: () -> Unit): N = configureElement { element ->
    element.recognize({ it is DoubleTapGestureRecognizer }, { DoubleTapGestureRecognizer() })
    val previous = element.OnDoubleTap
    element.OnDoubleTap = { event ->
        previous?.invoke(event)
        action()
    }
}

fun <N : Node> N.onLongPressGesture(action: () -> Unit): N = configureElement { element ->
    element.recognize({ it is LongPressGestureRecognizer }, { LongPressGestureRecognizer() })
    val previous = element.OnLongPress
    element.OnLongPress = { event ->
        previous?.invoke(event)
        if (event.Phase == LongPressPhase.Started) action()
    }
}

/** Pan events report both the incremental delta and total travel. */
fun <N : Node> N.onDrag(action: (PanEvent) -> Unit): N = configureElement { element ->
    element.recognize({ it is PanGestureRecognizer }, { PanGestureRecognizer() })
    val previous = element.OnPan
    element.OnPan = { event ->
        previous?.invoke(event)
        action(event)
    }
}

/** Start a platform drag only after the native recognizer crosses the drag threshold. */
fun <N : Node> N.draggable(data: () -> DataTransfer): N {
    var started = false
    configureElement { element ->
        val previous = element.OnPointerDown
        element.OnPointerDown = { event ->
            started = false
            previous?.invoke(event)
        }
    }
    return onDrag { event ->
        val source = event.CurrentTarget
        if (source != null && !started) {
            started = true
            source.StartDragAsync(data(), DragDropEffects.Copy)
        }
    }
}

fun <N : Node> N.onDrop(accept: (DataTransfer) -> Boolean = { !it.IsEmpty }, action: (DragEvent) -> Unit): N =
    configureElement { element ->
        element.OnDragOver = { event ->
            if (accept(event.Data)) {
                event.Effect = event.AllowedEffects and DragDropEffects.Copy
                event.PreventDefault()
            }
        }
        element.OnDrop = { event ->
            if (accept(event.Data) && (event.AllowedEffects and DragDropEffects.Copy) != DragDropEffects.None) {
                event.Effect = DragDropEffects.Copy
                event.PreventDefault()
                action(event)
            }
        }
    }

fun <N : Node> N.onKeyDown(action: (KeyEvent) -> Unit): N = configureElement { element ->
    val previous = element.OnKeyDown
    element.OnKeyDown = { event ->
        previous?.invoke(event)
        if (!event.DefaultPrevented) action(event)
    }
}

fun scrollController() = ScrollController()

fun UiScope.ScrollView(controller: ScrollController, spacing: Int = 0, content: UiScope.() -> Unit): Div {
    val view = ScrollView(spacing, content)
    view.ScrollController = controller
    return view
}

fun ScrollController.scrollTo(y: Double, x: Double = OffsetX, animated: Boolean = true) =
    ScrollTo(x, y, if (animated) ScrollAnimation.Default else ScrollAnimation.Instant)

fun ScrollController.scrollIntoView(element: Element, alignment: ScrollAlignment = ScrollAlignment.Nearest) =
    ScrollIntoView(element, alignment)

fun <N : Node> N.onScroll(action: (ScrollEvent) -> Unit): N = configureElement { element ->
    val previous = element.OnScroll
    element.OnScroll = { event ->
        previous?.invoke(event)
        action(event)
    }
}

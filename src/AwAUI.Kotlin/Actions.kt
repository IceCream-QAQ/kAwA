package awaui.kotlin

import AwAUI.UI.Button
import AwAUI.UI.Element
import AwAUI.UI.Input
import AwAUI.UI.Node
import AwAUI.UI.Ref

fun <F : Input> F.onSubmit(action: () -> Unit): F {
    val previous = OnSubmit
    OnSubmit = { event ->
        previous?.invoke(event)
        action()
    }
    return this
}

fun <V : View> V.onSubmit(action: () -> Unit): V = configureElement {
    require(it is Input) { "onSubmit needs a text input as the root of the view" }
    it.onSubmit(action)
}

/** A plain pointer press/release raises Click. Keep the original button action, if any. */
fun <N : Node> N.onTapGesture(action: () -> Unit): N = configureElement { element ->
    val previous = element.OnClick
    element.OnClick = { event ->
        previous?.invoke(event)
        action()
    }
}

fun <N : Node> N.onHover(action: (Boolean) -> Unit): N = configureElement { element ->
    val enter = element.OnPointerEnter
    val leave = element.OnPointerLeave
    element.OnPointerEnter = { event ->
        enter?.invoke(event)
        action(true)
    }
    element.OnPointerLeave = { event ->
        leave?.invoke(event)
        action(false)
    }
}

fun <N : Node> N.onFocusChange(action: (Boolean) -> Unit): N = configureElement { element ->
    val focus = element.OnFocus
    val blur = element.OnBlur
    element.OnFocus = { event ->
        focus?.invoke(event)
        action(true)
    }
    element.OnBlur = { event ->
        blur?.invoke(event)
        action(false)
    }
}

fun ref(): Ref<Element> = Ref<Element>()
fun <N : Node> N.ref(target: Ref<Element>): N = configureElement { it.Ref = target }
fun <N : Node> N.accessibilityLabel(label: String): N = configureElement { it.AriaLabel = label }

/** AwAUI exposes Disabled as a property, so the enclosing view tracks this read. */
fun Button.disabled(condition: () -> Boolean): Button {
    Disabled = condition()
    return this
}

fun <F : Input> F.disabled(condition: () -> Boolean): F {
    Disabled = condition()
    return this
}

fun <V : View> V.disabled(condition: () -> Boolean): V = configureElement {
    when (it) {
        is Button -> it.disabled(condition)
        is Input -> it.disabled(condition)
        else -> error("disabled needs a button or input as the root of the view")
    }
}

package awaui.kotlin

import AwAUI.UI.Computed
import AwAUI.UI.State
import kotlin.reflect.KProperty

/** Infer the value type from the initial value, e.g. `var count by state(0)`. */
fun <T> state(initial: T): State<T> = State<T>(initial)

fun <T> computed(calculate: () -> T): Computed<T> = Computed<T>({ calculate() })

operator fun <T> Computed<T>.getValue(thisRef: Any?, property: KProperty<*>): T = Value

/** Read through AwAUI so the current Build or binding tracks the dependency. */
operator fun <T> State<T>.getValue(thisRef: Any?, property: KProperty<*>): T = Value

operator fun <T> State<T>.setValue(thisRef: Any?, property: KProperty<*>, value: T) {
    Value = value
}

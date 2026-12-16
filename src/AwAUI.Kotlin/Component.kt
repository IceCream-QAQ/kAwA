package awaui.kotlin

import AwAUI.UI.Component

/**
 * AwAUI matches the concrete CLR type and key before passing a new carrier.
 * Keep all incoming data (including callbacks) in immutable, comparable props.
 * State belongs on the live component, never on the carrier's props.
 */
abstract class KComponent<P : Any>(initial: P) : Component() {
    var props: P = initial
        private set

    final override fun CanAdoptProps(other: Component): Boolean = other is KComponent<*>

    final override fun PropsEqual(other: Component): Boolean =
        props == (other as KComponent<*>).props

    @Suppress("UNCHECKED_CAST")
    final override fun AdoptProps(other: Component) {
        props = (other as KComponent<P>).props
    }
}

package awaui.kotlin

import AwAUI.UI.Component
import AwAUI.UI.Div
import AwAUI.UI.ElementNode
import AwAUI.UI.Fragment
import AwAUI.UI.Navigator
import AwAUI.UI.Node
import System.Action

/** The constructor joins only the synchronous UI block that created this view. */
abstract class View : Component() {
    private var rootEdit: ((ElementNode) -> Unit)? = null

    init {
        currentScope.Value?.node(this)
    }

    protected abstract fun body(): Node

    protected fun <T : Any> environment(): T = Use<T>()

    protected val navigator: Navigator get() = UseNavigator()

    internal fun editRoot(edit: (ElementNode) -> Unit) {
        val previous = rootEdit
        rootEdit = if (previous == null) edit else { element ->
            previous(element)
            edit(element)
        }
    }

    final override fun Build(): Node {
        val content = body()
        val edit = rootEdit ?: return content
        // A single root keeps its original layout, element identity and event handlers.
        val root = if (content is Fragment && content.Children.Count == 1) content.Children[0] else content
        if (root is ElementNode || root is View) {
            root.configureElement(edit)
            return content
        }
        // A decorated fragment with several roots needs one box for padding, clicks, etc.
        val group = Div().css("display:flex;flex-direction:column")
        group.Children.Add(content)
        edit(group)
        return group
    }

    override fun PropsEqual(other: Component): Boolean =
        other is View && rootEdit === other.rootEdit

    override fun AdoptProps(other: Component) {
        rootEdit = (other as View).rootEdit
    }

    protected open fun onAppear() {}
    protected open fun onDisappear() {}

    override fun OnMount() {
        super.OnMount()
        onAppear()
    }

    override fun OnUnmount() {
        onDisappear()
        super.OnUnmount()
    }

    /** Invoke in stable order in body(). AwAUI disposes the effect on key changes and unmount. */
    protected fun effect(vararg keys: Any?, setup: EffectScope.() -> Unit) {
        UseEffect({
            val scope = EffectScope()
            scope.setup()
            scope.cleanup
        }, *Array<Any?>(keys.size) { keys[it] })
    }
}

class EffectScope internal constructor() {
    internal var cleanup: Action? = null
        private set

    fun onDispose(action: () -> Unit) {
        val previous = cleanup
        cleanup = Action {
            action()
            previous?.invoke()
        }
    }
}

/**
 * AwAUI matches the concrete CLR type and key before passing a new carrier.
 * Keep all incoming data (including callbacks) in immutable, comparable props.
 * State belongs on the live component, never on the carrier's props.
 */
abstract class KComponent<P : Any>(initial: P) : View() {
    var props: P = initial
        private set

    final override fun CanAdoptProps(other: Component): Boolean = other is KComponent<*>

    final override fun PropsEqual(other: Component): Boolean =
        super.PropsEqual(other) && props == (other as KComponent<*>).props

    @Suppress("UNCHECKED_CAST")
    final override fun AdoptProps(other: Component) {
        super.AdoptProps(other)
        props = (other as KComponent<P>).props
    }
}

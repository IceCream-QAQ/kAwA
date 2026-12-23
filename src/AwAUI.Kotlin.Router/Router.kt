package awaui.kotlin.router

import AwAUI.Router.Router
import AwAUI.Router.MemoryRouterHistory
import AwAUI.Router.RouterComponentExtensions
import AwAUI.Router.RouterLink as NativeLink
import AwAUI.Router.RouterOutlet as NativeOutlet
import AwAUI.Router.RouterView as NativeView
import AwAUI.UI.Component
import AwAUI.UI.Fragment
import AwAUI.UI.StyleValue
import System.Collections.Generic.Dictionary
import awaui.kotlin.UiScope
import awaui.kotlin.ui

/** The owner creates one router outside body() and disposes it when it leaves the UI. */
fun UiScope.RouterView(router: Router, configure: NativeView.() -> Unit = {}): NativeView {
    val host = NativeView()
    host.Router = router
    // Keep the viewport bounded even when a page contains a virtualized collection.
    host.Style = StyleValue("display:grid;grid-template-columns:1fr;grid-template-rows:minmax(0px,1fr);width:100%;height:100%;")
    host.configure()
    return node(host)
}

fun UiScope.RouterOutlet(configure: NativeOutlet.() -> Unit = {}): NativeOutlet {
    val outlet = NativeOutlet()
    outlet.configure()
    return node(outlet)
}

fun UiScope.RouterLink(to: String, activeClass: String = "active", exact: Boolean = false,
                       content: UiScope.() -> Unit): NativeLink {
    val link = NativeLink()
    link.To = to
    link.ActiveClass = activeClass
    link.Exact = exact
    link.Children = (ui(content) as Fragment).Children
    return node(link)
}

fun Component.useRouter(): Router = RouterComponentExtensions.UseRouter(this)
/** The active snapshot is global to the router, even when this component is in a hidden branch. */
fun Component.useRoute() = RouterComponentExtensions.UseRoute(this)

interface Route {
    val location: String
}

fun Router.go(location: String, extra: Any? = null) = GoAsync(location, extra)
fun Router.go(route: Route) = go(route.location)
fun Router.push(location: String, extra: Any? = null) = PushAsync(location, extra)
fun Router.push(route: Route) = push(route.location)
fun Router.replace(location: String, extra: Any? = null) = ReplaceAsync(location, extra)
fun Router.replace(route: Route) = replace(route.location)
// AwAUI replaces the last history URL on pop. In memory this can leave two
// adjacent copies of the same URL. Don't make the user press Back twice.
private fun MemoryRouterHistory.previousIndex(path: String): Int {
    var index = CurrentIndex - 1
    while (index >= 0 && Entries[index] == path) index--
    return index
}

val Router.canBack: Boolean
    get() {
        if (CanPop) return true
        val history = History as? MemoryRouterHistory ?: return CanGoBack
        return history.previousIndex(FullPath) >= 0
    }

fun Router.back(): System.Threading.Tasks.Task1<Boolean> {
    val history = History
    if (!CanPop && history is MemoryRouterHistory) {
        val previous = history.previousIndex(FullPath)
        if (previous < 0) return System.Threading.Tasks.Task.FromResult(false)
        if (previous < history.CurrentIndex - 1) {
            history.Go(previous + 1 - history.CurrentIndex)
        }
    }
    return GoBackAsync()
}
fun Router.pop(result: Any? = null) = Pop(result)
fun Router.popToRoot() = PopToRootAsync()
fun Router.branch(shell: String, index: Int, reset: Boolean = false) = GoBranchAsync(shell, index, reset)
fun Router.isActive(location: String, exact: Boolean = false): Boolean = IsActive(location, exact)

private fun Map<String, Any?>.asParameters(): Dictionary<String, Any?> {
    val result = Dictionary<String, Any?>()
    for ((name, value) in this) result.Add(name, value)
    return result
}

fun Router.location(name: String, params: Map<String, Any?> = emptyMap(),
                    query: Map<String, Any?> = emptyMap(), fragment: String? = null): String =
    ResolveNamedLocation(name, params.asParameters(), query.asParameters(), fragment)

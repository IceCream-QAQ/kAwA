package awaui.kotlin

import AwAUI.UI.Component
import AwAUI.UI.Context
import AwAUI.UI.NavigationHost
import AwAUI.UI.Navigator
import AwAUI.UI.Node
import AwAUI.UI.RouteTable
import AwAUI.UI.StyleValue

/** The provider encloses the entire fragment, including directly constructed views. */
fun <T : Any> UiScope.Environment(value: T, content: UiScope.() -> Unit): Node =
    node(Context.Provide<T>(value, ui(content)))

@UiDsl
class Routes internal constructor(internal val table: RouteTable) {
    fun route(name: String, page: () -> Component) {
        table.Map(name, { _ -> page() })
    }
}

// The member overload wins for routes without an argument.
fun <A : Any> Routes.route(name: String, page: (A) -> Component) {
    table.Map<Component, A>(name, { argument -> page(argument) })
}

fun UiScope.NavigationStack(initial: String, content: Routes.() -> Unit): NavigationHost {
    val table = RouteTable()
    Routes(table).content()
    require(table.Contains(initial)) { "Unknown initial route: $initial" }
    val host = NavigationHost()
    // The active page wrapper needs a definite height for nested scrolling and flex layouts.
    host.Style = StyleValue("display:grid;grid-template-columns:1fr;grid-template-rows:1fr;width:100%;height:100%")
    host.Routes = table
    host.InitialRoute = initial
    return node(host)
}

fun Navigator.push(route: String) = Push(route)
fun <A : Any> Navigator.push(route: String, argument: A) = Push<A>(route, argument)
fun Navigator.pop(result: Any? = null) = Pop(result)
fun Navigator.goBack() = GoBack()
fun Navigator.replace(route: String, argument: Any? = null) = Replace(route, argument)
fun Navigator.popToRoot() = PopToRoot()

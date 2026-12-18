package awaui.kotlin.router

import AwAUI.Router.*
import AwAUI.UI.Component
import System.Threading.CancellationToken
import System.Threading.Tasks.ValueTask1

@DslMarker
annotation class RouteDsl

fun router(history: RouterHistory? = null, configure: RouterScope.() -> Unit): Router {
    val builder = RouterBuilder()
    RouterScope(builder).configure()
    return builder.Build(history)
}

@RouteDsl
open class RouteGroup internal constructor(
    private val routes: RouteContainerBuilder,
    private val reuseByDefault: Boolean = false
) {
    /** Ordinary pages keep entry-local arguments. A stateful branch retains its live pages. */
    fun page(path: String, name: String? = null, meta: RouteMeta? = null,
             reuseOnParamChange: Boolean = reuseByDefault,
             guard: (RouteGuardContext.() -> GuardResult)? = null,
             create: RouteContext.() -> Component): PageRouteBuilder {
        val page = routes.Page(path, { ctx -> ctx.create() }, name, meta)
            .WithReuseOnParamChange(reuseOnParamChange)
        if (guard != null) page.WithGuard { ctx: RouteGuardContext -> ctx.guard() }
        return page
    }

    fun lazyPage(path: String, name: String? = null, meta: RouteMeta? = null,
                 create: RouteContext.(CancellationToken) -> ValueTask1<Component>): PageRouteBuilder =
        routes.LazyPage(path, { ctx, token -> ctx.create(token) }, name, meta)
            .WithReuseOnParamChange(reuseByDefault)

    fun shell(prefix: String? = null, layout: RouteContext.() -> Component,
              routes: RouteGroup.() -> Unit): ShellRouteBuilder =
        this.routes.Shell({ ctx -> ctx.layout() }, { child -> RouteGroup(child, reuseByDefault).routes() }, prefix)

    fun statefulShell(id: String, layout: RouteContext.() -> Component, routes: Branches.() -> Unit) =
        this.routes.StatefulShell({ ctx -> ctx.layout() }, { shell ->
            shell.Id = id
            Branches(shell).routes()
        })

    fun redirect(from: String, to: String, permanent: Boolean = false) =
        routes.Redirect(from, to, permanent)

    fun notFound(create: RouteContext.() -> Component) = routes.NotFound({ ctx -> ctx.create() })
}

@RouteDsl
class Branches internal constructor(private val shell: StatefulShellRouteBuilder) {
    fun branch(id: String, initial: String, routes: RouteGroup.() -> Unit) {
        // GoBranchAsync revisits the branch's top URL via GoAsync, so opting out of
        // reuse here would discard the very page (and local state) being restored.
        shell.Branch({ group -> RouteGroup(group, reuseByDefault = true).routes() }, id, initial)
    }
}

class RouterScope internal constructor(private val builder: RouterBuilder) : RouteGroup(builder) {
    var initial: String
        get() = builder.InitialLocation
        set(value) { builder.InitialLocation = value }

    fun guard(check: RouteGuardContext.() -> GuardResult) {
        builder.GlobalGuard { ctx: RouteGuardContext -> ctx.check() }
    }

    fun loading(create: RouteContext.() -> Component) {
        builder.Loading { ctx -> ctx.create() }
    }

    fun errorPage(create: RouteErrorContext.() -> Component) {
        builder.Error { ctx -> ctx.create() }
    }
}

fun allow(): GuardResult = GuardResult.Allow()
fun cancel(): GuardResult = GuardResult.Cancel()
fun redirect(location: String): GuardResult = GuardResult.Redirect(location)

fun RouteContext.param(name: String): String =
    requireNotNull(Params.GetString(name)) { "Missing path parameter '$name' on ${Location.Path}" }

// Kotlin Int does not satisfy the projected CLR ISpanParsable<T> bound.
fun RouteContext.int(name: String): Int =
    requireNotNull(param(name).toIntOrNull()) { "Expected an integer for '$name' on ${Location.Path}" }

fun RouteContext.query(name: String): String? = Query.GetString(name)

package checks

import AwAUI.UI.Component
import AwAUI.UI.UIRoot
import System.Threading.Tasks.ValueTask1
import awaui.kotlin.*
import awaui.kotlin.router.*

private class Shell : View() {
    override fun body() = ui {
        Text("Layout").id("layout")
        RouterOutlet()
    }
}

private class RouteLabel(private val text: String) : View() {
    override fun body() = ui { Text(text).id("label-$text") }
}

private class CurrentPage : View() {
    override fun body() = ui {
        Text(useRoute().Query.GetString("sort").orEmpty()).id("current")
    }
}

private data class UserLocation(val id: Int) : Route {
    override val location = "/users/$id"
}

fun routePipeline() {
    val routes = router {
        initial = "/"
        guard { if (FullPath == "/private") redirect("/login") else allow() }
        redirect("/old", "/users/42?tab=profile")
        shell(layout = { Shell() }) {
            page("/") { RouteLabel("home") }
            page("/login") { RouteLabel("login") }
            page("/private") { RouteLabel("blocked") }
            page("/users/new") { RouteLabel("create") }
            page("/users/{id:int}", name = "user") { RouteLabel("${int("id")}-${query("tab")}") }
            page("/edit", guard = { if (Query.GetString("blocked") == "yes") cancel() else allow() }) {
                RouteLabel("edit")
            }
            page("/current", reuseOnParamChange = true) { CurrentPage() }
            lazyPage("/lazy") { _ -> ValueTask1<Component>(RouteLabel("lazy")) }
            notFound { RouteLabel("404") }
        }
    }
    val root = UIRoot()
    try {
        root.Mount(ui { RouterView(routes) })
        root.RunFrame()
        val layout = root.element("layout")
        check(root.element("label-home").IsAttached && !routes.canBack)
        routes.go("/old")
        root.RunFrame()
        check(routes.Current.RouteName == "user" && root.element("label-42-profile").IsAttached)
        val location = routes.location("user", mapOf("id" to 19), mapOf("tab" to "inbox"))
        routes.go(location)
        root.RunFrame()
        check(root.element("label-19-inbox").IsAttached && root.element("layout") === layout)
        routes.replace(UserLocation(7))
        root.RunFrame()
        val user = root.element("label-7-null")
        val result = routes.push("/edit")
        root.RunFrame()
        check(!result.IsCompleted && user.IsAttached && root.element("label-edit").IsAttached)
        check(routes.pop("saved"))
        root.RunFrame()
        check(result.IsCompleted && result.Result == "saved" && root.element("label-7-null") === user)
        routes.back()
        root.RunFrame()
        check(routes.FullPath == "/users/42?tab=profile")
        val blocked = routes.go("/edit?blocked=yes")
        check(blocked.IsCompleted && blocked.Result.WasCancelled)
        routes.go("/private")
        root.RunFrame()
        check(routes.FullPath == "/login" && root.element("label-login").IsAttached)
        routes.go("/users/new")
        root.RunFrame()
        check(root.element("label-create").IsAttached)
        routes.go("/users/bad")
        root.RunFrame()
        check(root.element("label-404").IsAttached)
        routes.go("/current?sort=asc")
        root.RunFrame()
        val current = root.element("current")
        routes.go("/current?sort=desc")
        root.RunFrame()
        check(root.element("current") === current && current.TextContent == "desc")
        routes.go("/lazy")
        root.RunFrame()
        check(root.element("label-lazy").IsAttached)
    } finally {
        root.Unmount()
        routes.Dispose()
    }
}

fun routeBranches() {
    val routes = router {
        initial = "/feed"
        statefulShell("tabs", layout = { Shell() }) {
            branch("feed", "/feed") { page("/feed") { RouteLabel("feed") } }
            branch("inbox", "/inbox") { page("/inbox") { RouteLabel("inbox") } }
        }
    }
    val root = UIRoot()
    try {
        root.Mount(ui { RouterView(routes) })
        root.RunFrame()
        val first = root.element("label-feed")
        routes.branch("tabs", 1)
        root.RunFrame()
        check(routes.FullPath == "/inbox" && root.element("label-inbox").IsAttached)
        routes.branch("tabs", 0)
        root.RunFrame()
        check(routes.FullPath == "/feed" && root.element("label-feed") === first)
    } finally {
        root.Unmount()
        routes.Dispose()
    }
}

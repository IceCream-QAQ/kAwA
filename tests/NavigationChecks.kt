package checks

import AwAUI.UI.Navigator
import AwAUI.UI.UIRoot
import awaui.kotlin.*

private data class Account(val name: String)

private class Home : View() {
    var visits by state(0)
    lateinit var router: Navigator
    override fun body() = ui {
        router = navigator
        val account = environment<Account>()
        Button("Visit") { visits++ }.id("visit")
        Text { "${account.name}:$visits" }.id("home")
    }
}

private class Profile(private val number: Int) : View() {
    override fun body() = ui {
        val account = environment<Account>()
        Text("${account.name}:$number").id("profile")
    }
}

fun navigationAndEnvironment() {
    val root = UIRoot()
    root.Mount(ui {
        Environment(Account("outer")) {
            Environment(Account("inner")) {
                NavigationStack(initial = "home") {
                    route("home") { Home() }
                    route<Int>("profile") { Profile(it) }
                }
            }
        }
    })
    val label = root.element("home")
    val nav = (label.Owner as Home).router
    check(!nav.CanGoBack && label.TextContent == "inner:0")
    root.click("visit")
    val result = nav.push("profile", 42)
    root.RunFrame()
    check(nav.CanGoBack && nav.CurrentEntry!!.Route == "profile")
    check(root.element("profile").TextContent == "inner:42")
    nav.pop("saved")
    root.RunFrame()
    check(result.IsCompleted && result.Result == "saved")
    check(root.element("home") === label && label.TextContent == "inner:1")
    nav.push("profile", 17)
    root.RunFrame()
    nav.replace("profile", 19)
    root.RunFrame()
    check(root.element("profile").TextContent == "inner:19")
    nav.popToRoot()
    root.RunFrame()
    check(nav.Stack.Count == 1 && root.element("home") === label)
    root.Unmount()
}

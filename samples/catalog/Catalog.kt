package samples.catalog

import AwAUI.Router.Router
import AwAUI.Svg.SvgDocument
import System.Type
import awaui.kotlin.*
import awaui.kotlin.icons.*
import awaui.kotlin.localization.*
import awaui.kotlin.router.*
import awaui.kotlin.style.*
import awaui.kotlin.themes.*

internal class CatalogState {
    val strings = catalogMessages()
    var appearance by state(Theme.system)
    var compact by state(false)
    var night by state(false)
    var birds by state(true)
    var altitude by state(68.0)
    var palette by state(0)
    var trail by state(0)
    var mode by state(0)
    var people by state(3)
    var expanded by state(false)
    var sidebar by state(true)
    var location by state<String?>("mountain")
    var tab by state(0)
    var columns by state(3)
    var fullColor by state(false)
    var swatch by state(1)
    var chosen by state(0)
    var details by state(false)
    var count by state(1)
    var iconSearch by state("")
    val records by lazy { (1..10000).map { Station(it) } }

    fun t(key: String) = strings.tr(key)
    fun changeLanguage() = strings.locale(if (strings.Culture.Name == "zh-CN") "en-US" else "zh-CN")
}

private data class Destination(
    val path: String,
    val group: String,
    val icon: SvgDocument,
    val factory: (CatalogState) -> View
)

private val destinations = listOf(
    Destination("sliders", "basics", Icons.SlidersHorizontal) { LandscapePage(it) },
    Destination("text", "basics", Icons.TextCursorInput) { TextPage(it) },
    Destination("choices", "basics", Icons.SquareCheck) { ChoicesPage(it) },
    Destination("layout", "basics", Icons.PanelsTopLeft) { NavigationPage(it) },
    Destination("icons", "basics", Icons.Shapes) { IconGallery(it) },
    Destination("list", "data", Icons.List) { LazyPage(it, false) },
    Destination("grid", "data", Icons.Grid2X2) { LazyPage(it, true) },
    Destination("table", "data", Icons.Table2) { TablePage(it) },
    Destination("window", "settings", Icons.AppWindow) { WindowPage(it) },
    Destination("theme", "settings", Icons.Languages) { PreferencesPage(it) }
)

private val engineVersion = (AwAUI.UI.Component::class as Type).Assembly.GetName().Version!!.ToString(3)

private val modes = listOf(Theme.system to Icons.Monitor, Theme.light to Icons.Sun, Theme.dark to Icons.Moon)

class Catalog(start: String) : View() {
    constructor() : this("/sliders")

    private val model = CatalogState()
    val navigation = router {
        initial = start
        redirect("/", "/sliders")
        shell(layout = { Gallery(model) }) {
            for (entry in destinations) {
                page("/${entry.path}", name = entry.path) { entry.factory(model) }
            }
            page("/icons/{name}", name = "icon") { IconDetail(model, param("name")) }
            notFound { MissingPage(model) }
        }
    }

    override fun onDisappear() {
        navigation.Dispose()
        model.strings.Dispose()
    }

    override fun body() = ui {
        Localization(model.strings) {
            RouterView(navigation)
        }
    }
}

private class Gallery(initial: CatalogState) : KComponent<CatalogState>(initial) {
    private val model get() = props

    private fun UiScope.Sidebar(nav: Router) {
        VStack(spacing = 4) {
            HStack(spacing = 10) {
                Icon(Icons.Mountain).size(32).classes("logo")
                Text("kAwA").fontSize(22).bold()
            }.height(48).padding(horizontal = 10)
            var previous = ""
            for (entry in destinations) {
                if (entry.group != previous) {
                    Text(model.t(entry.group)).classes("navGroup")
                    previous = entry.group
                }
                val path = "/${entry.path}"
                Button(action = { if (!nav.isActive(path, exact = true)) nav.go(path) }) {
                    HStack(spacing = 10) {
                        Icon(entry.icon).size(16)
                        Text(model.t("page-${entry.path}")).fontSize(14)
                        Spacer()
                    }.fillWidth()
                }.id("nav-${entry.path}").classes(if (nav.isActive(path)) "nav active" else "nav")
            }
            Spacer()
            HStack(spacing = 9) {
                Circle().size(6).classes("version-dot")
                Text("AwAUI  $engineVersion").classes("tiny").id("engine-version")
            }.padding(horizontal = 12).height(34)
        }.classes("side")
    }

    private fun UiScope.Toolbar(nav: Router, group: String) {
        HStack(spacing = 10) {
            Button(action = { nav.back() }) { Icon(Icons.ArrowLeft).size(16) }
                .id("route-back").classes("plain history")
                .accessibilityLabel(model.t("back")).disabled { !nav.canBack }
            Text(model.t("library")).fontSize(16).bold().id("catalog-title")
            Icon(Icons.ChevronRight).size(14).classes("subtle")
            Text(model.t(group)).classes("subtle")
            Spacer()
            HStack(spacing = 3) {
                for ((mode, symbol) in modes) {
                    Button(action = {
                        model.appearance = mode
                        Root!!.theme(mode)
                    }) {
                        HStack(spacing = 5) {
                            Icon(symbol).size(14)
                            Text(model.t(mode.name))
                        }
                    }.id("theme-${mode.name}")
                        .classes { if (model.appearance == mode) "segment picked" else "segment" }
                }
            }.classes("segments")
            Button(action = { model.changeLanguage() }) {
                HStack(spacing = 6) {
                    Icon(Icons.Languages).size(15)
                    Text(if (model.strings.Culture.Name == "zh-CN") "English" else "简体中文")
                }
            }.classes("language").id("language")
        }.classes("toolbar")
    }

    override fun body() = ui {
        val nav = useRouter()
        val entry = destinations.firstOrNull { nav.isActive("/${it.path}") }
        val title = model.t("library")
        effect(title) { Root?.Host?.TopLevel?.Title = "kAwA · $title" }
        HStack {
            Sidebar(nav)
            VStack {
                Toolbar(nav, entry?.group ?: "library")
                VStack(spacing = 16) {
                    if (entry != null) {
                        HStack {
                            VStack(spacing = 5) {
                                Text(model.t("page-${entry.path}")).id("page-title")
                                    .style {
                                        fontSize = 26.px
                                        lineHeight = 34.px
                                        fontWeight = 700
                                    }
                                Text(model.t("desc-${entry.path}")).fontSize(14).classes("subtle")
                            }
                            Spacer()
                            if (entry.path == "sliders") {
                                Button(action = {
                                    model.night = false
                                    model.altitude = 68.0
                                    model.palette = 0
                                    model.birds = true
                                }) {
                                    HStack(spacing = 6) {
                                        Icon(Icons.RefreshCw).size(14)
                                        Text(model.t("reset"))
                                    }
                                }.classes("secondary").id("reset-scene")
                            }
                        }
                    }
                    RouterOutlet()
                }.style {
                    padding(horizontal = 28.px, vertical = 22.px)
                    flex = 1
                    minHeight = 0.px
                }
            }.expanded().fillHeight()
        }.fillWidth().fillHeight().classes("catalog")
    }
}

private class MissingPage(private val model: CatalogState) : View() {
    override fun body() = ui {
        val nav = useRouter()
        VStack(spacing = 18) {
            Text("404").font(Font.largeTitle).bold()
            Text(model.t("missing"))
            Button(model.t("home")) { nav.replace("/sliders") }.classes("solid").id("go-home")
        }.classes("panel").expanded()
    }
}

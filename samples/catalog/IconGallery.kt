package samples.catalog

import awaui.kotlin.*
import awaui.kotlin.controls.*
import awaui.kotlin.icons.*
import awaui.kotlin.router.*
import awaui.kotlin.style.*

private data class IconRoute(val name: String) : Route {
    override val location = "/icons/$name"
}

internal class IconGallery(initial: CatalogState) : KComponent<CatalogState>(initial) {
    override fun body() = ui {
        val m = props
        val nav = useRouter()
        val filter = m.iconSearch.trim().lowercase().replace(' ', '-')
        val matches = if (filter.isEmpty()) Icons.names else Icons.names
            .filter { it.contains(filter) }
            .sortedBy { !it.startsWith(filter) }
        VStack(spacing = 14) {
            HStack(spacing = 10) {
                HStack(spacing = 8) {
                    Icon(Icons.Search).size(16).classes("subtle")
                    TextField(m.t("search"), m::iconSearch)
                        .expanded().id("icon-search").accessibilityLabel(m.t("search"))
                        .onSubmit { matches.firstOrNull()?.let { nav.push(IconRoute(it)) } }
                    if (m.iconSearch.isNotEmpty()) {
                        Button(action = { m.iconSearch = "" }) { Icon(Icons.X).size(14) }
                            .classes("plain history").id("clear-search").accessibilityLabel(m.t("clear"))
                    }
                }.classes("searchField").expanded()
                Text("${matches.size} / ${Icons.names.size}").classes("pill").id("result-count")
            }
            if (matches.isEmpty()) {
                Text(m.t("noResults")).id("no-icons").classes("subtle").padding(16)
            } else {
                LazyGrid(matches, columns = 5, key = { it }, itemHeight = 90.0, spacing = 8) { name ->
                    Button(action = { nav.push(IconRoute(name)) }) {
                        VStack(spacing = 9) {
                            Icon(name).size(24)
                            Text(name).classes("iconName")
                        }.style { alignItems = Align.center; width = 100.percent }
                    }.classes("iconTile").id("glyph-$name").accessibilityLabel(name)
                }.key(filter).expanded().id("icon-grid")
            }
        }.classes("panel").expanded()
    }
}

internal class IconDetail(private val model: CatalogState, private val name: String) : View() {
    private var size by state(64.0)
    private var inverted by state(false)

    override fun body() = ui {
        val nav = useRouter()
        val doc = Icons.find(name)
        VStack(spacing = 20) {
            HStack(spacing = 12) {
                Button(action = { if (nav.CanPop) nav.back() else nav.replace("/icons") }) {
                    HStack(spacing = 6) {
                        Icon(Icons.ArrowLeft).size(16)
                        Text(model.t("back"))
                    }
                }.classes("secondary").id("icons-back")
                Text(name).bold().fontSize(18).id("icon-name")
            }
            if (doc == null) {
                Text(model.t("noResults")).classes("subtle")
            } else {
                VStack {
                    Icon(doc, name).id("preview-icon").bindStyle {
                        width = size.toInt().px
                        height = size.toInt().px
                    }
                }.classes { if (inverted) "iconPreview inverse" else "iconPreview" }.expanded()
                HStack(spacing = 14) {
                    Text(model.t("iconSize"))
                    Slider(::size, range = 16.0..144.0, step = 1.0).expanded().id("icon-size")
                    Text { "${size.toInt()} px" }.classes("pill")
                    Toggle(model.t("inverse"), ::inverted).id("inverse")
                }
                val property = name.lowercase().split('-').joinToString("") { it.replaceFirstChar { ch -> ch.uppercase() } }
                SelectableText("Icon(Icons.$property).size(${size.toInt()})").classes("mono code").id("icon-snippet")
            }
        }.classes("panel").expanded()
    }
}

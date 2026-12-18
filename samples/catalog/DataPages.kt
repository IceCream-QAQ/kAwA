package samples.catalog

import awaui.kotlin.*
import awaui.kotlin.controls.*
import awaui.kotlin.datagrid.*
import awaui.kotlin.style.*

internal class Station(val id: Int) {
    var name = "K-" + id.toString().padStart(5, '0')
    val elevation = 120 + (id * 163 % 4270)
    val rating = 50 + (id * 37 % 51)
}

internal data class LazyProps(val model: CatalogState, val grid: Boolean)

private fun swatchHex(id: Int, fullColor: Boolean): String {
    val rgb = (0x555555 + (id.toLong() * 1652131L) % 0xaaaaaaL).toInt()
    if (fullColor) return "#" + rgb.toString(16)
    val red = rgb shr 16
    val green = (rgb shr 8) and 255
    val blue = rgb and 255
    val gray = (red * 299 + green * 587 + blue * 114 + 500) / 1000
    return "#" + gray.toString(16).padStart(2, '0').repeat(3)
}

internal class LazyPage(model: CatalogState, grid: Boolean) :
    KComponent<LazyProps>(LazyProps(model, grid)) {
    private val controller = scrollController()

    override fun body() = ui {
        val m = props.model
        val grid = props.grid
        VStack(spacing = 16) {
            HStack(spacing = 10) {
                Text(m.t("rows")).bold()
                if (grid) {
                    Text(m.t("columns")).classes("tiny")
                    for (column in 2..4) {
                        Button(column.toString()) { m.columns = column }
                            .id("cols-$column")
                            .classes(if (m.columns == column) "solid" else "secondary")
                    }
                }
                Spacer()
                if (grid) Toggle(m.t("fullColor"), m::fullColor).id("full-color")
                Button(m.t("top")) { controller.scrollTo(0.0) }.classes("secondary").id("top")
                Button(m.t("bottom")) { controller.scrollTo(controller.MaxOffset.Y.toDouble()) }
                    .classes("secondary").id("bottom")
            }
            if (grid) {
                val fullColor = m.fullColor
                LazyGrid(m.records, columns = m.columns, key = Station::id, itemHeight = 104.0,
                    spacing = 12, controller = controller) { row ->
                    val color = swatchHex(row.id, fullColor)
                    Button(action = { m.swatch = row.id }) {
                        VStack(spacing = 8) {
                            VStack {}.background(Color(color)).height(54).cornerRadius(8).fillWidth()
                            HStack {
                                Text("#${row.id}").bold()
                                Spacer()
                                Text(color).classes("tiny")
                            }
                        }.fillWidth()
                    }.id("tile-${row.id}").height(104).fillWidth().classes("secondary")
                }.expanded().id("lazy-grid")
                Text { m.t("selectedColor") + "  #${m.swatch}" }.classes("subtle")
            } else {
                LazyVStack(m.records, key = Station::id, itemHeight = 52.0, controller = controller) { row ->
                    HStack(spacing = 18) {
                        Text("#${row.id}").classes("tiny").width(68)
                        Text(m.t("station") + " " + row.name).bold()
                        Spacer()
                        Text("${row.elevation} m").classes("subtle")
                        Text("${row.rating} / 100").classes("pill")
                    }.id("line-${row.id}").height(52).fillWidth().padding(horizontal = 12)
                        .style { set("border-bottom", "1px solid var(--border)") }
                }.expanded().id("lazy-list")
            }
        }.classes("panel").expanded()
    }
}

internal class TablePage(initial: CatalogState) : KComponent<CatalogState>(initial) {
    override fun body() = ui {
        val m = props
        VStack(spacing = 14) {
            HStack {
                Text(m.t("rows")).bold()
                Spacer()
                Text { m.t("selection") + "  " + if (m.chosen == 0) m.t("empty") else "#${m.chosen}" }
                    .id("chosen").classes("pill")
            }
            Table(m.records, key = Station::id, rowHeight = 46, onSelect = { m.chosen = it?.id ?: 0 }) {
                column(m.t("index"), Station::id).width(90).sortable()
                editableColumn(m.t("name"), Station::name).flex(1.4).sortable()
                column(m.t("altitude"), Station::elevation).flex().sortable()
                column(m.t("rating"), Station::rating).width(96).sortable()
                column(m.t("action")) { row ->
                    Button(m.t("open")) { m.chosen = row.id; m.details = true }
                        .classes("plain").id("view-${row.id}")
                }.width(100)
            }.expanded().id("stations")
            StationDetails(m)
        }.classes("panel").expanded()
    }
}

// Opening a detail view must preserve the live grid's sort order and scroll offset.
private class StationDetails(initial: CatalogState) : KComponent<CatalogState>(initial) {
    override fun body() = ui {
        val m = props
        if (m.details && m.chosen > 0) {
            val row = m.records[m.chosen - 1]
            Dialog(row.name, m::details) {
                Text(m.t("altitude") + "  ${row.elevation}")
                Text(m.t("rating") + "  ${row.rating} / 100")
                Button(m.t("close")) { m.details = false }.classes("solid").id("close-detail")
            }
        }
    }
}

package checks

import AwAUI.Controls.DataGrid.DataGrid
import AwAUI.Controls.DataGrid.DataGridSortDirection
import AwAUI.Headless.HeadlessWindow
import AwAUI.Platform.PhysicalKey
import AwAUI.Size
import AwAUI.UI.Element
import AwAUI.UI.ManualUIClock
import AwAUI.UI.UIRoot
import System.TimeSpan
import awaui.kotlin.*
import awaui.kotlin.datagrid.Table
import awaui.kotlin.datagrid.sortable
import awaui.kotlin.hosting.headless
import awaui.kotlin.themes.*
import samples.catalog.Catalog
import samples.catalog.catalogCss

internal fun Element.collect(matches: (Element) -> Boolean): List<Element> {
    val found = mutableListOf<Element>()
    fun visit(el: Element) {
        if (matches(el)) found.add(el)
        for (i in 0 until el.ChildCount) visit(el.Children[i])
    }
    visit(this)
    return found
}

internal fun gallery(run: (UIRoot, HeadlessWindow, () -> Unit) -> Unit) {
    headless(Catalog(), Size(1100f, 748f), catalogCss, { it.theme() }) { host, platform ->
        val clock = ManualUIClock()
        host.Root.Clock = clock
        run(host.Root, host.Window as HeadlessWindow) {
            platform.RunFrame()
            clock.Advance(TimeSpan.FromSeconds(1.0))
            platform.RunFrame()
        }
    }
}

fun catalogAppearance() = gallery { root, window, frame ->
    check(root.element("page-title").TextContent == "表单与输入")
    root.click("theme-light")
    frame()
    check(window.Framebuffer!!.GetPixel(4, 4) == AwAUI.Color.Parse("#fafafa"))
    check(root.element("scene-caption").TextContent == "雾灰  ·  白昼")
    val toggle = root.element("night")
    val before = window.Framebuffer!!.ToRgbaUnpremultiplied()
    pointerClick(window, toggle)
    frame()
    check(root.element("night") === toggle && root.element("altitude-title").TextContent == "月亮高度")
    check(!before.contentEquals(window.Framebuffer!!.ToRgbaUnpremultiplied()))
    root.click("birds")
    check(root.element("birds").GetAttribute("data-state") == "unchecked")
    check(root.element("altitude").Focus())
    window.TypeKey(PhysicalKey.ArrowRight)
    frame()
    check(root.element("percent").TextContent == "69%")
    root.click("palette")
    frame()
    val option = root.Overlay.Element.collect { it.HasClass("aw-combobox-item") }.single { it.TextContent == "蔚蓝" }
    pointerClick(window, option)
    frame()
    check(root.element("scene-caption").TextContent.contains("蔚蓝"))
    root.click("theme-dark")
    frame()
    check(root.RootElement.GetAttribute("data-theme") == "dark")
    check(window.Framebuffer!!.GetPixel(4, 4) == AwAUI.Color.Parse("#171717"))
    root.click("language")
    frame()
    check(root.element("catalog-title").TextContent == "Control gallery")
    check(root.element("page-title").TextContent == "Forms & inputs")
    check(root.element("scene-caption").TextContent == "Ocean  ·  Night")
    check(root.element("percent").TextContent == "69%")
    root.click("nav-theme")
    check(root.element("page-title").TextContent == "Theme & language")
    check(root.element("plural").TextContent.contains("1 record"))
    pointerClick(window, root.element("count-plus"))
    frame()
    check(root.element("plural").TextContent.contains("2 records"))
    root.click("compact")
    frame()
    check(root.RootElement.GetAttribute("data-aw-compact") != null)
    root.click("appearance-highContrast")
    check(root.RootElement.GetAttribute("data-theme") == "high-contrast")
    root.click("theme-system")
    check(root.RootElement.GetAttribute("data-theme") == null)
    root.click("zh")
    root.click("nav-sliders")
    check(root.element("scene-caption").TextContent.contains("夜晚"))
    root.click("reset-scene")
    check(root.element("scene-caption").TextContent == "雾灰  ·  白昼")
}

fun catalogChoices() = gallery { root, window, frame ->
    root.click("nav-choices")
    root.click("bike")
    val rows = root.element("routes").collect { it.HasClass("aw-listbox-item") }
    pointerClick(window, rows[1])
    frame()
    check(root.element("summary").TextContent == "湖畔绿道 · 骑行")
    pointerClick(window, root.element("tips").FirstChild!!)
    frame()
    check(root.element("tips").TextContent.contains("雨具"))
    pointerClick(window, root.element("shortcuts"))
    frame()
    val group = root.Overlay.Element.collect { it.HasClass("aw-menu-flyout-item") }.last()
    pointerClick(window, group)
    frame()
    check(root.element("people").TextContent == "4")
    root.click("nav-layout")
    val tabs = root.element("tabs").collect { it.GetAttribute("part") == "tab" }
    check(tabs.size == 2)
    pointerClick(window, tabs[1])
    frame()
    check(root.element("place-detail").TextContent == "山谷")
    val tree = root.element("tree").collect { it.GetAttribute("part") == "row" }
    pointerClick(window, tree.last())
    frame()
    check(root.element("place-detail").TextContent == "海滨")
    root.click("sidebar")
    frame()
    check(root.element("tabs").BoundingRect.Width > 680f)
}

fun catalogVirtualization() = gallery { root, _, frame ->
    root.click("nav-list")
    frame()
    val list = root.element("lazy-list")
    val first = root.element("line-1")
    val rows = list.collect { it.Id?.startsWith("line-") == true }.size
    check(rows in 1..50)
    root.click("bottom")
    frame()
    check(!first.IsAttached && root.element("line-10000").IsAttached)
    root.click("nav-grid")
    frame()
    val grid = root.element("lazy-grid")
    val tiles = grid.collect { it.Id?.startsWith("tile-") == true }.size
    check(tiles in 3..80 && root.element("tile-1").IsAttached)
    val initial = root.element("tile-1").TextContent
    root.click("full-color")
    frame()
    check(root.element("tile-1").TextContent.endsWith("#6e8af8"))
    root.click("full-color")
    frame()
    check(root.element("tile-1").TextContent == initial)
    val width = root.element("tile-1").BoundingRect.Width
    root.click("cols-2")
    frame()
    check(root.element("tile-1").BoundingRect.Width > width)
    root.click("bottom")
    frame()
    check(root.element("tile-10000").IsAttached)
    println("10,000 items: $rows list rows, $tiles grid tiles mounted initially")
}

fun catalogTable() = gallery { root, window, frame ->
    root.click("nav-table")
    frame()
    val table = root.element("stations")
    val grid = table.Owner as DataGrid
    check(grid.IsVirtualized && grid.RowCount == 10000)
    check(grid.ActiveColumns[0].Binding == null && grid.ActiveColumns[0].ValueGetter != null)
    check(grid.ActiveColumns[1].ValueSetter != null && grid.ActiveColumns[1].ValueType!!.FullName == "System.String")
    val rows = table.collect { it.HasClass("aw-datagrid-row") }.size
    check(rows in 1..50)
    val header = table.collect { it.HasClass("aw-datagrid-column-header") }.first()
    repeat(2) {
        pointerClick(window, header)
        frame()
    }
    check(grid.ActiveColumns[0].SortDirection == DataGridSortDirection.Descending)
    val name = table.collect { it.HasClass("aw-datagrid-cell") }[1]
    check(name.TextContent == "K-10000")
    pointerClick(window, name)
    frame()
    check(root.element("chosen").TextContent.contains("#10000"))
    check(grid.ActiveColumns[0].SortDirection == DataGridSortDirection.Descending)
    root.pressEnter()
    check(grid.IsEditing && grid.EditText == "K-10000")
    grid.SetEditText("峰顶站")
    check(grid.CommitEdit())
    frame()
    check(table.TextContent.contains("峰顶站"))
    root.click("view-10000")
    frame()
    check(root.Overlay.Element.TextContent.contains("峰顶站"))
    root.click("close-detail")
    frame()
    check(table.Owner === grid && grid.ActiveColumns[0].SortDirection == DataGridSortDirection.Descending)
    println("10,000 records: $rows table rows mounted initially")
}

private class TestRow(var number: Int, var selected: Boolean)

fun columnDelegates() {
    val row = TestRow(7, false)
    ui {
        Table(listOf(row)) {
            val number = editableColumn("Number", TestRow::number).sortable()
            val selected = checkColumn("Selected", TestRow::selected).sortable()
            check(number.Binding == null && number.ValueType!!.FullName == "System.Int32")
            check(selected.Binding == null && selected.ValueType!!.FullName == "System.Boolean")
            check(number.ValueGetter!!.invoke(row) == 7 && selected.ValueGetter!!.invoke(row) == false)
            number.ValueSetter!!.invoke(row, 42)
            selected.ValueSetter!!.invoke(row, true)
            check(row.number == 42 && row.selected)
        }
    }
}

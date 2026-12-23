package checks

import AwAUI.Headless.HeadlessWindow
import AwAUI.Platform.*
import AwAUI.Point
import AwAUI.Size
import AwAUI.UI.InputElement
import AwAUI.UI.Role
import System.TimeSpan
import awaui.kotlin.*
import awaui.kotlin.hosting.headless
import awaui.kotlin.icons.*
import awaui.kotlin.style.*
import awaui.kotlin.themes.theme
import kotlin.clr.byref
import samples.catalog.Catalog
import samples.catalog.catalogCss

fun styleRules() {
    val sheet = styleSheet {
        rule(".card, .row") {
            token("--surface", "#ffffff")
            background = colorVar("--surface")
            padding = 12.px
            hover { color = Color.blue }
            focusVisible { border(1.px, Color.red) }
        }
        media("(prefers-color-scheme: dark)") { rule(".card") { width = 75.percent } }
    }
    check(sheet.contains(".card:hover,.row:hover{color:#007aff;}"))
    check(sheet.contains(".card:focus-visible,.row:focus-visible{border:1px solid #b43e33;}"))
    check(sheet.contains("width:75%;"))
    val style = declarations {
        padding = 8.px
        set("padding-left", "10px")
        padding = 4.px
        fontWeight = 500
        fontWeight = null
    }
    check(style == "padding-left:10px;padding:4px;")
    var large by state(false)
    var entered = false
    val content = ui {
        VStack {
            Text("hover").id("dynamic").onHover { entered = it }
                .style {
                    height = 40.px
                    color = Color.green
                    hover { color = Color.red }
                }.bindStyle { width = if (large) 100.px else 80.px }
                .bold()
        }
    }
    headless(content, Size(160f, 120f), sheet) { host, platform ->
        val label = host.Root.element("dynamic")
        check(label.BoundingRect.Width == 80f)
        fun move(x: Float) {
            var event = RawPointerEvent(RawPointerEventType.Move, PointerType.Mouse, 1L, Point(x, 10f),
                PointerButtons.None, PointerButtons.None, KeyModifiers.None, TimeSpan.Zero)
            (host.Window as HeadlessWindow).SendPointer(byref(event))
            platform.RunFrame()
        }
        move(10f)
        check(entered && label.InlineStyle!!.contains("color:#b43e33;"))
        large = true
        platform.RunFrame()
        check(label === host.Root.element("dynamic") && label.BoundingRect.Width == 100f)
        move(140f)
        check(!entered && !label.InlineStyle!!.contains("color:#b43e33;"))
        check(label.InlineStyle!!.endsWith("font-weight:700;"))
    }
}

fun lucideIcons() {
    check(Icons.names.size == 1878)
    check(Icons.Search === Icons["search"] && Icons.Search === AwAUI.Icons.Lucide.LucideIcons.Search)
    check(Icons.MoreHorizontal === Icons.Ellipsis && Icons.Grid2X2 === Icons["grid-2x2"])
    check(Icons.find("not-an-icon") == null)
    for (name in Icons.names) check(!Icons[name].IsEmpty) { name }
    var dark by state(false)
    headless(ui {
        HStack {
            Icon(Icons.Search, "Search").id("search-art").size(24).foregroundColor { if (dark) Color.red else Color.green }
            Icon(Icons.SlidersHorizontal).id("decorative").size(18)
        }
    }, Size(120f, 64f), "") { host, platform ->
        val image = host.Root.element("search-art")
        check(image.Role == Role.Image && image.AriaLabel == "Search")
        check(image.BoundingRect.Width == 24f && host.Root.element("decorative").Role == Role.Presentation)
        val window = host.Window as HeadlessWindow
        val before = window.Framebuffer!!.ToRgbaUnpremultiplied()
        dark = true
        platform.RunFrame()
        check(!before.contentEquals(window.Framebuffer!!.ToRgbaUnpremultiplied()))
    }
}

fun catalogIconNavigation() {
    val catalog = Catalog()
    headless(catalog, Size(1100f, 748f), catalogCss, { it.theme() }) { host, platform ->
        val nav = catalog.navigation
        val root = host.Root
        val window = host.Window as HeadlessWindow
        val toolbar = root.element("catalog-title")
        check(nav.FullPath == "/sliders" && root.element("route-back").IsDisabled)
        root.click("nav-icons")
        check(nav.FullPath == "/icons" && root.element("nav-icons").HasClass("active"))
        check(root.element("page-title").TextContent == "图标")
        val input = root.element("icon-search") as InputElement
        platform.RunFrame()
        val visible = root.element("icon-grid").collect { it.Id?.startsWith("glyph-") == true }.size
        check(visible in 5..100) { "Unbounded icon grid: $visible mounted icons" }
        check(input.Focus())
        window.SendText("search")
        platform.RunFrame()
        val grid = root.element("icon-grid")
        pointerClick(window, root.element("glyph-search"))
        platform.RunFrame()
        check(nav.FullPath == "/icons/search" && grid.IsAttached)
        check(root.element("icon-name").TextContent == "search" && root.element("nav-icons").HasClass("active"))
        root.click("inverse")
        check(root.element("icon-size").Focus())
        window.TypeKey(PhysicalKey.ArrowRight)
        platform.RunFrame()
        check(root.element("preview-icon").BoundingRect.Width == 65f)
        check(root.element("icon-snippet").TextContent == "Icon(Icons.Search).size(65)")
        root.click("icons-back")
        check(nav.FullPath == "/icons" && root.element("icon-grid") === grid && input.Value == "search")
        root.click("route-back")
        check(nav.FullPath == "/sliders" && root.element("catalog-title") === toolbar)
        check(root.element("route-back").IsDisabled)
    }
}

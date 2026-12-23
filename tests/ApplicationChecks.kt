package checks

import AwAUI.Headless.HeadlessPlatform
import AwAUI.Headless.HeadlessWindow
import AwAUI.Platform.WindowBackdrop
import AwAUI.Platform.WindowCornerPreference
import AwAUI.Platform.WindowDecorations
import AwAUI.Platform.WindowHitTestKind
import AwAUI.Platform.WindowTheme
import AwAUI.UI.Reactive
import AwAUI.UI.UIHost
import awaui.kotlin.hosting.Renderer
import awaui.kotlin.hosting.application
import awaui.kotlin.themes.theme
import awaui.kotlin.ui
import samples.catalog.Catalog
import samples.catalog.catalogCss

fun applicationHost() {
    val previous = Reactive.CurrentThreadDispatcher
    val platform = HeadlessPlatform()
    var configured = false
    var opened = false
    val status = application(platform) {
        name = "Sample"
        renderer(Renderer.Software)
        styleSheet("button { height: 32px; }")
        fonts { configured = true }
        window {
            size(320, 240)
            minSize(160, 120)
            maxSize(640, 480)
            resizable = false
            decorations = WindowDecorations.None
            topmost = true
            backdrop = WindowBackdrop.Auto
            windowTheme = WindowTheme.Dark
            cornerPreference = WindowCornerPreference.Round
            content { ui { Text("Hello") } }
        }
        onHostCreated { host ->
            val window = host.Window as HeadlessWindow
            check(window.Options.Title == "Sample" && window.ClientSize.Width == 320f)
            check(window.MinWidth == 160.0 && window.MaxHeight == 480.0 && !window.Resizable)
            check(window.Options.Decorations == WindowDecorations.None && window.Options.Topmost)
            check(window.Options.Backdrop == WindowBackdrop.Auto && window.Options.Theme == WindowTheme.Dark)
            check(window.Options.CornerPreference == WindowCornerPreference.Round)
            check(host.BackendName == "Software")
            opened = true
            platform.Dispatcher.Post { window.Close() }
        }
    }
    check(status == 0 && opened && configured && Reactive.CurrentThreadDispatcher === previous)
}

fun multipleWindows() {
    val platform = HeadlessPlatform()
    var count = 0
    platform.Dispatcher.Post {
        count = platform.Windows.Count
        for (index in count - 1 downTo 0) platform.Windows[index].Close()
        platform.Exit()
    }
    val code = application(platform) {
        window("One") { content { ui { Text("One") } } }
        window("Two") { content { ui { Text("Two") } } }
    }
    check(code == 0 && count == 2) { "Expected two windows, saw $count" }
}

fun catalogWindows() {
    val platform = HeadlessPlatform()
    var primary: UIHost? = null
    var verified = false
    platform.Dispatcher.Post {
        val host = checkNotNull(primary)
        val owner = checkNotNull(host.TopLevel)
        try {
            val root = host.Root
            root.RunFrame()
            check(root.element("page-title").TextContent == "窗口与标题栏")
            check(!root.element("open-window").IsDisabled)
            root.click("resize-window")
            root.click("topmost-window")
            root.click("backdrop-window")
            root.click("frame-style")
            val choices = root.Overlay.Element.collect { it.HasClass("aw-combobox-item") }
            root.Input.DispatchClick(choices[1])
            root.RunFrame()
            root.click("open-window")
            check(owner.OwnedWindows.Count == 1)
            val child = owner.OwnedWindows[0]
            check(child.Options.Decorations == WindowDecorations.ExtendClientArea)
            check(!child.Resizable && child.Topmost && child.Options.Backdrop == WindowBackdrop.Auto)
            val preview = checkNotNull(child.Host)
            preview.RunFrame()
            check(preview.Root.element("postcard-art").BoundingRect.Height > 0f)
            val caption = preview.Root.element("postcard-caption")
            val close = preview.Root.element("postcard-close")
            check(preview.HitTestWindowRegion(caption.BoundingRect.Center) == WindowHitTestKind.Caption)
            check(preview.HitTestWindowRegion(close.BoundingRect.Center) == WindowHitTestKind.CloseButton)
            root.click("open-window")
            check(child.IsClosed && owner.OwnedWindows.Count == 1)
            root.click("close-window")
            check(owner.OwnedWindows.Count == 0)
            verified = true
        } finally {
            owner.Close()
            platform.Exit()
        }
    }
    val result = application(platform) {
        theme()
        styleSheet(catalogCss)
        onHostCreated { if (primary == null) primary = it }
        window("Catalog") {
            size(1100, 748)
            content { Catalog("/window") }
        }
    }
    check(result == 0 && verified)
}

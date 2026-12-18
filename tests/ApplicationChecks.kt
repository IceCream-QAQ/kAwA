package checks

import AwAUI.Headless.HeadlessPlatform
import AwAUI.Headless.HeadlessWindow
import AwAUI.UI.Reactive
import awaui.kotlin.hosting.Renderer
import awaui.kotlin.hosting.application
import awaui.kotlin.ui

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
            content { ui { Text("Hello") } }
        }
        onHostCreated { host ->
            val window = host.Window as HeadlessWindow
            check(window.Options.Title == "Sample" && window.ClientSize.Width == 320f)
            check(window.MinWidth == 160.0 && window.MaxHeight == 480.0 && !window.Resizable)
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

package awaui.kotlin.hosting

import AwAUI.Desktop.AwAppBuilder
import AwAUI.Desktop.Linux.LinuxDesktopBackend
import AwAUI.Desktop.Windows.WindowsDesktopBackend
import AwAUI.Desktop.macOS.MacOSDesktopBackend
import AwAUI.Headless.HeadlessPlatform
import AwAUI.Headless.HeadlessWindow
import AwAUI.Imaging.PngCodec
import AwAUI.Platform.WindowOptions
import AwAUI.Size
import AwAUI.UI.Node
import AwAUI.UI.Reactive
import AwAUI.UI.UIHost
import System.IO.File

private fun builder(title: String, size: Size, css: String): AwAppBuilder {
    val options = WindowOptions()
    options.Title = title
    options.Size = size
    return AwAppBuilder.Create().UseWindowOptions(options)
        .UseSoftwareRenderer().UseDefaultTextEngine().UseStyleSheet(css, "app.css")
}

/** Each AwAUI backend checks the OS itself. DotKt skips the C# bootstrap sources. */
fun registerDesktopBackends() {
    LinuxDesktopBackend.Register()
    WindowsDesktopBackend.Register()
    MacOSDesktopBackend.Register()
}

fun window(root: Node, title: String, size: Size, css: String): Int = application {
    styleSheet(css)
    window(title) {
        options { Size = size }
        content { root }
    }
}

/** Use AwAUI's own headless window and software framebuffer, without a display server. */
fun headless(root: Node, size: Size, css: String, run: (UIHost, HeadlessPlatform) -> Unit) =
    headless(root, size, css, {}, run)

fun headless(root: Node, size: Size, css: String, configure: (UIHost) -> Unit,
             run: (UIHost, HeadlessPlatform) -> Unit) {
    val platform = HeadlessPlatform()
    val app = builder("Offscreen", size, css)
    val previous = Reactive.CurrentThreadDispatcher
    try {
        app.ConfigureHost { host: UIHost -> configure(host) }
        val host = app.UsePlatform(platform).CreateHost(root)
        try {
            platform.RunFrame()
            run(host, platform)
        } finally {
            host.Window.Close()
            host.Dispose()
        }
    } finally {
        // UIRoot(dispatcher) changes the dispatcher used by subsequently created State objects.
        Reactive.CurrentThreadDispatcher = previous
        app.Dispose()
    }
}

fun saveFrame(host: UIHost, path: String) {
    val bitmap = checkNotNull((host.Window as HeadlessWindow).Framebuffer)
    File.WriteAllBytes(path, PngCodec.Encode(bitmap))
}

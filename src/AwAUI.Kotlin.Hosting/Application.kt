package awaui.kotlin.hosting

import AwAUI.Desktop.AwAppBuilder
import AwAUI.Graphics.RenderBackend
import AwAUI.Platform.PlatformBackend
import AwAUI.Platform.SingleInstanceActivation
import AwAUI.Platform.WindowBackdrop
import AwAUI.Platform.WindowCornerPreference
import AwAUI.Platform.WindowDecorations
import AwAUI.Platform.WindowOptions
import AwAUI.Platform.WindowTheme
import AwAUI.Size
import AwAUI.Text.FontCollection
import AwAUI.UI.Application
import AwAUI.UI.DesktopApplicationLifetime
import AwAUI.UI.Node
import AwAUI.UI.Reactive
import AwAUI.UI.ShutdownMode
import AwAUI.UI.UIDevToolsOptions
import AwAUI.UI.UIHost
import AwAUI.UI.Window

@DslMarker
annotation class AppDsl

enum class Renderer { Software, GPU }

@AppDsl
class WindowScope internal constructor(title: String) {
    internal val options = WindowOptions()
    private var factory: (() -> Node)? = null

    init { options.Title = title }

    var resizable: Boolean
        get() = options.Resizable
        set(value) { options.Resizable = value }

    var topmost: Boolean
        get() = options.Topmost
        set(value) { options.Topmost = value }

    var decorations: WindowDecorations
        get() = options.Decorations
        set(value) { options.Decorations = value }

    var backdrop: WindowBackdrop
        get() = options.Backdrop
        set(value) { options.Backdrop = value }

    var windowTheme: WindowTheme
        get() = options.Theme
        set(value) { options.Theme = value }

    var cornerPreference: WindowCornerPreference
        get() = options.CornerPreference
        set(value) { options.CornerPreference = value }

    fun size(width: Int, height: Int) {
        require(width > 0 && height > 0)
        options.Size = Size(width.toFloat(), height.toFloat())
    }

    fun minSize(width: Int, height: Int) {
        require(width > 0 && height > 0)
        options.MinWidth = width.toDouble()
        options.MinHeight = height.toDouble()
    }

    fun maxSize(width: Int, height: Int) {
        require(width > 0 && height > 0)
        options.MaxWidth = width.toDouble()
        options.MaxHeight = height.toDouble()
    }

    fun options(configure: WindowOptions.() -> Unit) = options.configure()

    fun content(root: () -> Node) {
        check(factory == null) { "Only one content block is allowed per window" }
        factory = root
    }

    internal fun create(wrappers: List<(Node) -> Node> = emptyList()): Window {
        val content = checkNotNull(factory) { "Missing content for ${options.Title}" }
        val window = Window(options)
        window.Content = wrappers.fold(content()) { root, provider -> provider(root) }
        return window
    }
}

/** Create a separately configured, owned window on the current desktop UI thread. */
fun Window.openWindow(title: String, configure: WindowScope.() -> Unit): Window {
    val child = WindowScope(title).apply(configure).create()
    child.Show(this)
    return child
}

@AppDsl
class ApplicationScope internal constructor(private val builder: AwAppBuilder) {
    var name = "kAwA"
    private val windows = mutableListOf<WindowScope>()
    private val wrappers = mutableListOf<(Node) -> Node>()
    private var single: ((SingleInstanceActivation) -> Unit)? = null
    private var singleId: String? = null
    private var renderer = Renderer.Software
    private var customBackend: RenderBackend? = null

    fun renderer(renderer: Renderer) {
        this.renderer = renderer
        customBackend = null
    }

    fun renderer(backend: RenderBackend) { customBackend = backend }
    fun styleSheet(css: String, source: String = "app.css") { builder.UseStyleSheet(css, source) }
    fun fonts(configure: FontCollection.() -> Unit) { builder.ConfigureFonts { it.configure() } }
    fun devTools(configure: UIDevToolsOptions.() -> Unit = {}) { builder.UseDevTools { it.configure() } }
    fun onHostCreated(action: (UIHost) -> Unit) { builder.ConfigureHost { host: UIHost -> action(host) } }
    fun wrapContent(provider: (Node) -> Node) { wrappers.add(provider) }

    fun singleInstance(id: String, onActivate: (SingleInstanceActivation) -> Unit = {}) {
        require(id.isNotBlank())
        singleId = id
        single = onActivate
    }

    fun window(title: String = name, configure: WindowScope.() -> Unit) {
        val window = WindowScope(title)
        window.configure()
        windows.add(window)
    }

    internal fun run(platform: PlatformBackend?): Int {
        require(windows.isNotEmpty()) { "An application needs a window" }
        val id = singleId
        if (id != null) builder.UseAppId(id).UseSingleInstance(id, { single?.invoke(it) }, true)
        if (platform == null) {
            registerDesktopBackends()
        } else {
            builder.UsePlatform(platform)
        }
        // UseGpuRenderer resolves the registered platform immediately (Metal on macOS).
        val backend = customBackend
        when {
            backend != null -> builder.UseRenderer(backend)
            renderer == Renderer.GPU -> builder.UseGpuRenderer()
            else -> builder.UseSoftwareRenderer()
        }
        // Each declared window has its own configuration, content and lifetime.
        return builder.UseShutdownMode(ShutdownMode.OnLastWindowClose)
            .RunApplication(WindowApplication(windows, wrappers))
    }
}

private class WindowApplication(private val windows: List<WindowScope>,
                                private val wrappers: List<(Node) -> Node>) : Application() {
    override fun OnFrameworkInitializationCompleted() {
        val lifetime = Lifetime as DesktopApplicationLifetime
        for ((index, definition) in windows.withIndex()) {
            val window = definition.create(wrappers)
            if (index == 0) lifetime.MainWindow = window else window.Show()
        }
        super.OnFrameworkInitializationCompleted()
    }
}

/** The builder owns the renderer and platform for the duration of this run. */
fun application(platform: PlatformBackend? = null, configure: ApplicationScope.() -> Unit): Int {
    val previous = Reactive.CurrentThreadDispatcher
    val builder = AwAppBuilder.Create()
    try {
        val app = ApplicationScope(builder)
        app.configure()
        return app.run(platform)
    } finally {
        Reactive.CurrentThreadDispatcher = previous
        builder.Dispose()
    }
}

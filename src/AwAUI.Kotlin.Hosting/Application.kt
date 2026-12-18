package awaui.kotlin.hosting

import AwAUI.Desktop.AwAppBuilder
import AwAUI.Graphics.RenderBackend
import AwAUI.Platform.PlatformBackend
import AwAUI.Platform.SingleInstanceActivation
import AwAUI.Platform.WindowOptions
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

    internal fun root(): Node = checkNotNull(factory) { "Missing content for ${options.Title}" }.invoke()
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
            builder.UsePlatformDetect()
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
        // Run(Node) copies only part of WindowOptions in AwAUI 0.2.19. Construct
        // every window with its own options so min/max sizes reach the platform.
        return builder.UseShutdownMode(ShutdownMode.OnLastWindowClose)
            .RunApplication(WindowApplication(windows, wrappers))
    }
}

private class WindowApplication(private val windows: List<WindowScope>,
                                private val wrappers: List<(Node) -> Node>) : Application() {
    override fun OnFrameworkInitializationCompleted() {
        val lifetime = Lifetime as DesktopApplicationLifetime
        for ((index, definition) in windows.withIndex()) {
            val window = Window(definition.options)
            window.Content = wrappers.fold(definition.root()) { root, provider -> provider(root) }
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
        builder.UseDefaultTextEngine()
        val app = ApplicationScope(builder)
        app.configure()
        return app.run(platform)
    } finally {
        Reactive.CurrentThreadDispatcher = previous
        builder.Dispose()
    }
}

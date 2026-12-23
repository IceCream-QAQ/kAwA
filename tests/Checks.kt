package checks

import AwAUI.Desktop.DesktopPlatform
import AwAUI.Headless.HeadlessWindow
import AwAUI.Platform.*
import AwAUI.Size
import AwAUI.UI.Element
import AwAUI.UI.Reactive
import AwAUI.UI.State
import AwAUI.UI.TextElement
import AwAUI.UI.UIRoot
import System.OperatingSystem
import System.PlatformNotSupportedException
import System.TimeSpan
import awaui.kotlin.getValue
import awaui.kotlin.hosting.headless
import awaui.kotlin.hosting.registerDesktopBackends
import awaui.kotlin.setValue
import awaui.kotlin.state
import kotlin.clr.byref
import samples.Counter
import samples.css

private fun find(element: Element, id: String): Element? {
    if (element.Id == id) return element
    var child = element.FirstChild
    while (child != null) {
        val match = find(child, id)
        if (match != null) return match
        child = child.NextSibling
    }
    return null
}

fun UIRoot.element(id: String): Element = find(RootElement, id) ?: error("Missing element #$id")

fun UIRoot.click(id: String) {
    Input.DispatchClick(element(id))
    RunFrame()
}

private fun stateDelegate() {
    val cell = state(3)
    var count by cell
    val readOnly by cell
    count++
    check(cell.Value == 4 && readOnly == 4)
    cell.Value = 9
    check(count == 9 && readOnly == 9)

    val label = state("before")
    var title by label
    title = title.uppercase()
    check(label.Value == "BEFORE")

    var direct by State<Int>(1)
    direct += count
    check(direct == 10)
}

private fun counterBinding() {
    val root = UIRoot()
    val counter = Counter()
    root.Mount(counter)
    val label = root.element("value") as TextElement
    check(label.Content == "0")
    var requests = 0
    val subscription = root.FrameRequested.subscribe { _ -> requests++ }
    counter.count = 4
    check(root.NeedsFrame && requests == 1)
    root.RunFrame()
    val current: Int = counter.count
    check(label.Content == "4" && current == 4)
    counter.count = 4
    check(!root.NeedsFrame && requests == 1)
    subscription.close()
    root.click("plus")
    check(requests == 1 && label.Content == "5")
    root.click("minus")
    check(label.Content == "4")
    root.click("reset")
    check(label.Content == "0" && label === root.element("value"))
    root.click("minus")
    check(label.Content == "-1" && label.InlineStyle!!.contains("color:#b43e33;"))
    root.click("reset")
    check(label.Content == "0" && label.InlineStyle!!.contains("color:#163f37;"))
    check(counter.builds == 1)
    root.Unmount()
    counter.count = 10
    check(!root.NeedsFrame && !label.IsAttached && label.Content == "0")
}

fun pointerClick(window: HeadlessWindow, target: Element) {
    val center = target.BoundingRect.Center
    var down = RawPointerEvent(RawPointerEventType.Down, PointerType.Mouse, 1L, center,
        PointerButtons.Left, PointerButtons.Left, KeyModifiers.None, TimeSpan.Zero)
    var up = RawPointerEvent(RawPointerEventType.Up, PointerType.Mouse, 1L, center,
        PointerButtons.Left, PointerButtons.None, KeyModifiers.None, TimeSpan.Zero)
    window.SendPointer(byref(down))
    window.SendPointer(byref(up))
}

private fun softwareCounter() {
    val counter = Counter()
    val previous = Reactive.CurrentThreadDispatcher
    headless(counter, Size(380f, 320f), css) { host, platform ->
        val window = host.Window as HeadlessWindow
        check(host.BackendName == "Software" && host.LastFrame.Rendered)
        val frame = checkNotNull(window.Framebuffer)
        check(frame.Width == 380 && frame.Height == 320)
        val before = frame.ToRgbaUnpremultiplied()
        val plus = host.Root.element("plus")
        check(plus.BoundingRect.Width > 0f)
        pointerClick(window, plus)
        platform.RunFrame()
        check(host.Root.element("value").TextContent == "1" && counter.builds == 1)
        check(!before.contentEquals(checkNotNull(window.Framebuffer).ToRgbaUnpremultiplied()))
    }
    check(Reactive.CurrentThreadDispatcher === previous)
}

// Run last in a fresh DotKt process. DesktopPlatform registration is process-wide.
private fun registration() {
    println("Before Register: ${DesktopPlatform.TargetOS} / ${DesktopPlatform.BackendAssembly}")
    check(DesktopPlatform.TargetOS == "unsupported")
    try {
        DesktopPlatform.Create()
        error("Expected a missing desktop backend")
    } catch (e: PlatformNotSupportedException) {
        println("Expected PlatformNotSupportedException: ${e.Message}")
    }
    registerDesktopBackends()
    println("After Register: ${DesktopPlatform.TargetOS} / ${DesktopPlatform.BackendAssembly}")
    val expected = when {
        OperatingSystem.IsLinux() -> "Linux"
        OperatingSystem.IsWindows() -> "Windows"
        OperatingSystem.IsMacOS() -> "macOS"
        else -> error("Only Linux, Windows and macOS have desktop sample backends")
    }
    check(DesktopPlatform.TargetOS == expected)
}

fun test(name: String, run: () -> Unit) {
    run()
    println("PASS $name")
}

fun main() {
    test("DSL fields, native base type and assembly references") { thinAdapter() }
    test("native Fragment/NodeList/ElementNode and BindClass/BindStyle") { nativeNodes() }
    test("typed chains, inline styles and keyed DSL children") { chainedNodes() }
    test("two-way field binding and secure input") { fieldBindings() }
    test("custom view insertion, scopes and single-root styling") { viewScopes() }
    test("custom view adoption, local state and handler replacement") { styledAdoption() }
    test("computed state and interleaved dynamic styles") { dynamicStyles() }
    test("grid, overlap, editor, focus and button content") { composedLayout() }
    test("custom control actions, inline SVG and styled text") { wrappedControls() }
    test("equal props, callback-only change, effects, unmount and unsubscribe") { carriersAndEffects() }
    test("Text.Bind, Action, CLR event, same element, unsubscribe") { counterBinding() }
    test("Todo structure, keys, instance, local state, props and callbacks") { todoReorder() }
    test("12-key reverse and middle deletion") { longReorder() }
    test("Todo headless keyboard and pointer input") { softwareTodo() }
    test("Todo disabled state, property reference and Enter submission") { submitTodo() }
    test("software framebuffer and pointer hit testing") { softwareCounter() }
    test("state type inference and native State delegates") { stateDelegate() }
    test("nested environment, typed routes, pop result and history") { navigationAndEnvironment() }
    test("native double tap, hold, pan, drag and drop") { gesturesAndDrop() }
    test("scroll controller, notification and circle clipping") { scrollingAndShapes() }
    test("manual clock, linear and spring transforms, interruption and unmount") { animationTimeline() }
    test("canvas pixels, viewport and native view lifetimes") { drawAndInterop() }
    test("overlay position, focus trap, dismissal, tooltip and lock release") { studioOverlays() }
    test("Orbit Studio selection, navigation, animation and scroll") { studioNavigation() }
    test("application window, renderer, fonts and cleanup") { applicationHost() }
    test("multiple application windows") { multipleWindows() }
    test("JSON, XML, PO, locale fallback, arguments and plural rules") { localizationFormats() }
    test("live gallery controls, theme and language changes") { catalogAppearance() }
    test("choices, menu, disclosure, tabs, tree and split pane") { catalogChoices() }
    test("10,000-item virtualized list and grid") { catalogVirtualization() }
    test("sortable, editable virtualized table and action templates") { catalogTable() }
    test("Lucide catalog, aliases, currentColor, caching and semantics") { lucideIcons() }
    test("typed inline CSS, reactive values, states, selectors and media rules") { styleRules() }
    test("router guards, parameters, history, lazy page and pop result") { routePipeline() }
    test("independent stateful shell branches") { routeBranches() }
    test("gallery shell, searchable icons and nested route return") { catalogIconNavigation() }
    test("delegate-backed numeric and checkbox columns") { columnDelegates() }
    test("input selection, clipboard cancellation, IME composition and Enter") { textEditingEvents() }
    test("cross-paragraph selection, highlights and point-anchored popup") { selectionAndPopup() }
    test("gallery editor, caret and selection popups, search and locale") { catalogEditor() }
    test("gallery owned windows, custom caption and native close regions") { catalogWindows() }
    test("explicit desktop registration") { registration() }
}

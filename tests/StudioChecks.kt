package checks

import AwAUI.Headless.HeadlessWindow
import AwAUI.Platform.*
import AwAUI.Point
import AwAUI.Size
import AwAUI.UI.ManualUIClock
import AwAUI.UI.UIRoot
import System.TimeSpan
import awaui.kotlin.hosting.headless
import kotlin.clr.byref
import samples.Studio
import samples.css

private fun UIRoot.keyDown(key: PhysicalKey, name: String) {
    var event = RawKeyEvent(RawKeyEventType.Down, key, KeyModifiers.None, false, 0, TimeSpan.Zero)
    Input.DispatchKey(byref(event), name)
    RunFrame()
}

fun studioOverlays() {
    headless(Studio(), Size(860f, 560f), css) { host, platform ->
        val root = host.Root
        val window = host.Window as HeadlessWindow
        val help = root.element("help")
        check(help.Focus())
        root.click("help")
        check(root.Overlay.Layers.Count == 1 && root.IsScrollLockActive && root.IsPointerBlockingActive)
        check(root.element("close-help").IsFocused && root.IsPointerBlocked(help))
        root.keyDown(PhysicalKey.Escape, "Escape")
        check(!root.IsScrollLockActive && !root.IsPointerBlockingActive && help.IsFocused)
        root.click("about")
        platform.RunFrame()
        check(root.element("close-about").BoundingRect.Top > root.element("about").BoundingRect.Bottom)
        pointerClick(window, root.element("animate"))
        platform.RunFrame()
        check(!root.Overlay.IsAttached && root.element("animate").TextContent == "播放动画")
        root.click("motion")
        check(root.element("spring").IsFocused)
        root.keyDown(PhysicalKey.Tab, "Tab")
        check(root.element("smooth").IsFocused)
        root.click("smooth")
        check(!root.Overlay.IsAttached && root.element("motion").TextContent.contains("平滑"))
        root.click("swatch-1")
        root.click("reset-studio")
        root.click("confirm")
        check(!root.Overlay.IsAttached && root.element("palette-name").TextContent == "杏子橙")

        fun move(point: Point) {
            var e = RawPointerEvent(RawPointerEventType.Move, PointerType.Mouse, 1L, point,
                PointerButtons.None, PointerButtons.None, KeyModifiers.None, TimeSpan.Zero)
            window.SendPointer(byref(e))
            platform.RunFrame()
        }
        move(root.element("details").BoundingRect.Center)
        check(root.Overlay.IsAttached && !root.IsPointerBlockingActive)
        move(Point(1f, 1f))
        check(!root.Overlay.IsAttached)
    }
}

fun studioNavigation() {
    headless(Studio(), Size(860f, 560f), css) { host, platform ->
        val root = host.Root
        val window = host.Window as HeadlessWindow
        val clock = ManualUIClock()
        root.Clock = clock
        val stage = root.element("planet")
        val before = checkNotNull(window.Framebuffer).ToRgbaUnpremultiplied()
        pointerClick(window, root.element("swatch-2"))
        platform.RunFrame()
        check(root.element("palette-name").TextContent == "鸢尾紫")
        check(!before.contentEquals(window.Framebuffer!!.ToRgbaUnpremultiplied()))
        root.click("animate")
        clock.Advance(TimeSpan.FromSeconds(2.0))
        platform.RunFrame()
        check(stage.VisualOverride.ScaleX > 1f)
        root.click("details")
        check(root.element("palette-title").TextContent == "鸢尾紫")
        val scroll = root.element("palette-scroll")
        check(scroll.BoundingRect.Height > 300f)
        root.click("last-color")
        clock.Advance(TimeSpan.FromSeconds(1.0))
        platform.RunFrame()
        check(scroll.ScrollController.OffsetY > 0.0)
        root.click("back")
        check(root.element("planet") === stage && root.element("palette-name").TextContent == "鸢尾紫")
    }
}

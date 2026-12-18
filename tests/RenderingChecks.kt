package checks

import AwAUI.Graphics.Bitmap
import AwAUI.Graphics.Interop.GpuSurface
import AwAUI.Headless.HeadlessWindow
import AwAUI.Headless.HeadlessNativeViewSlot
import AwAUI.PixelSize
import AwAUI.Platform.NativeViewHandle
import AwAUI.Size
import AwAUI.UI.ManualUIClock
import AwAUI.UI.GpuViewportElement
import AwAUI.UI.UIRoot
import System.IntPtr
import System.TimeSpan
import awaui.kotlin.*
import awaui.kotlin.hosting.headless
import kotlin.math.abs

fun animationTimeline() {
    val clock = ManualUIClock()
    val root = UIRoot()
    root.Clock = clock
    var zoom by state(false)
    root.Mount(ui {
        Text("linear").id("linear")
            .scaleEffect { if (zoom) 2.0 else 1.0 }
            .rotationEffect { if (zoom) 180.0 else 0.0 }
            .opacityEffect { if (zoom) .5 else 1.0 }
            .offset({ if (zoom) 60.0 else 0.0 }, { 0.0 })
            .animation(Animation.linear(.4))
        Text("spring").id("spring")
            .scaleEffect { if (zoom) 2.0 else 1.0 }
            .animation(Animation.spring())
    })
    val linear = root.element("linear")
    val spring = root.element("spring")
    zoom = true
    root.RunFrame()
    check(linear.VisualOverride.ScaleX == 1f)
    clock.Advance(TimeSpan.FromMilliseconds(200.0))
    root.RunFrame()
    val mid = linear.VisualOverride
    check(abs(mid.Opacity - .75f) < .01f)
    check(abs(mid.ScaleX - 1.5f) < .01f && abs(mid.RotationRad - 1.5708f) < .01f)
    check(abs(mid.TranslateX - 30f) < .01f && spring.VisualOverride.ScaleX > 1f)
    zoom = false
    root.RunFrame()
    check(linear.VisualOverride.ScaleX == mid.ScaleX)
    clock.Advance(TimeSpan.FromSeconds(3.0))
    root.RunFrame()
    check(linear.VisualOverride.ScaleX == 1f && spring.VisualOverride.ScaleX == 1f)
    zoom = true
    root.RunFrame()
    root.Unmount()
    clock.Advance(TimeSpan.FromSeconds(1.0))
    check(clock.PendingCount == 0 && !root.NeedsFrame)
}

fun drawAndInterop() {
    val surface = GpuSurface()
    val bitmap = Bitmap(PixelSize(12, 12))
    var slot: HeadlessNativeViewSlot? = null
    try {
        bitmap.Clear(AwAUI.Color.Parse("#0ad278"))
        surface.PresentSoftwareFallback(bitmap)
        val content = ui {
            HStack {
                Canvas {
                    rect(0f, 0f, width, height, Color.red)
                    circle(20f, 20f, 8f, Color.green)
                    line(0f, 0f, 40f, 40f, Color.blue)
                }.size(40).id("canvas")
                GpuViewport(surface).size(40).id("gpu")
                NativeViewHost(NativeViewHandle(IntPtr(42), "test")).size(40).id("native")
            }
        }
        headless(content, Size(160f, 80f), "") { host, _ ->
            val window = host.Window as HeadlessWindow
            val pixels = checkNotNull(window.Framebuffer)
            check(pixels.GetPixel(20, 5) == AwAUI.Color.Parse("#b43e33"))
            check(pixels.GetPixel(50, 10) == AwAUI.Color.Parse("#0ad278"))
            check((host.Root.element("gpu") as GpuViewportElement).PixelSize.Width == 40)
            val slots = window.NativeViewHostManager.ActiveSlots
            check(slots.Count == 1 && slots[0].UpdateCount > 0 && slots[0].Handle.Tag == "test")
            slot = slots[0]
        }
        check(!surface.IsDisposed && slot?.IsDisposed == true)
    } finally {
        surface.Dispose()
        bitmap.Dispose()
    }
}

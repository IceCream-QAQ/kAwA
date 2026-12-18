package awaui.kotlin

import AwAUI.Color as NativeColor
import AwAUI.Graphics.DrawingContext
import AwAUI.Graphics.Interop.GpuSurface
import AwAUI.Graphics.Paint
import AwAUI.Graphics.PathBuilder
import AwAUI.Graphics.Stroke
import AwAUI.Platform.NativeViewHandle
import AwAUI.Point
import AwAUI.Rect
import AwAUI.UI.DrawingSurface
import AwAUI.UI.DrawingSurfacePaintContext
import AwAUI.UI.GpuViewport as NativeViewport
import AwAUI.UI.NativeViewHost as NativeHost

@UiDsl
class CanvasScope internal constructor(val paint: DrawingSurfacePaintContext) {
    val context: DrawingContext get() = paint.DrawingContext
    val width: Float get() = paint.ContentBox.Width
    val height: Float get() = paint.ContentBox.Height

    fun rect(x: Float, y: Float, width: Float, height: Float, color: Color) {
        context.FillRect(Rect(x, y, width, height), NativeColor.Parse(color.css))
    }

    fun circle(x: Float, y: Float, radius: Float, color: Color) {
        context.FillCircle(Point(x, y), radius, Paint(NativeColor.Parse(color.css)))
    }

    fun line(x1: Float, y1: Float, x2: Float, y2: Float, color: Color, width: Float = 1f) {
        context.DrawLine(Point(x1, y1), Point(x2, y2), NativeColor.Parse(color.css), Stroke(width))
    }

    fun stroke(color: Color, width: Float = 1f, path: PathBuilder.() -> Unit) {
        val builder = PathBuilder()
        builder.path()
        context.StrokePath(builder.ToPath(), Paint(NativeColor.Parse(color.css)), Stroke(width))
    }

    fun fill(color: Color, path: PathBuilder.() -> Unit) {
        val builder = PathBuilder()
        builder.path()
        context.FillPath(builder.ToPath(), Paint(NativeColor.Parse(color.css)))
    }

    fun clipCircle(x: Float, y: Float, radius: Float, draw: CanvasScope.() -> Unit) {
        context.Save()
        try {
            context.ClipPath(PathBuilder().AddCircle(Point(x, y), radius).ToPath())
            draw()
        } finally {
            context.Restore()
        }
    }
}

/** Coordinates start at the top left of the content box. Change version when draw data changes. */
fun UiScope.Canvas(version: Int = 0, draw: CanvasScope.() -> Unit): DrawingSurface {
    val surface = DrawingSurface()
    surface.PaintVersion = version
    surface.ClipToBounds = true
    surface.Draw = { paint ->
        val context = paint.DrawingContext
        context.Save()
        try {
            context.Translate(paint.ContentBox.X, paint.ContentBox.Y)
            CanvasScope(paint).draw()
        } finally {
            context.Restore()
        }
    }
    return node(surface)
}

/** Surface and native handle ownership stay with the caller. */
fun UiScope.GpuViewport(surface: GpuSurface, continuous: Boolean = false,
                        configure: NativeViewport.() -> Unit = {}): NativeViewport {
    val viewport = NativeViewport()
    viewport.Surface = surface
    viewport.ContinuousRendering = continuous
    viewport.configure()
    return node(viewport)
}

fun UiScope.NativeViewHost(handle: NativeViewHandle, configure: NativeHost.() -> Unit = {}): NativeHost {
    val host = NativeHost(handle)
    host.configure()
    return node(host)
}

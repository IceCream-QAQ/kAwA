package checks

import AwAUI.Headless.HeadlessWindow
import AwAUI.Platform.*
import AwAUI.Point
import AwAUI.Size
import AwAUI.UI.ManualUIClock
import System.TimeSpan
import awaui.kotlin.*
import awaui.kotlin.hosting.headless
import kotlin.clr.byref

private fun HeadlessWindow.pointer(type: RawPointerEventType, at: Point, ms: Int, pressed: Boolean) {
    val change = if (type == RawPointerEventType.Move) PointerButtons.None else PointerButtons.Left
    val held = if (pressed) PointerButtons.Left else PointerButtons.None
    var event = RawPointerEvent(type, PointerType.Mouse, 1L, at, change, held, KeyModifiers.None,
        TimeSpan.FromMilliseconds(ms.toDouble()))
    SendPointer(byref(event))
}

fun gesturesAndDrop() {
    var doubles = 0
    var clicks = 0
    var holds = 0
    var distance = 0f
    var payload = ""
    val content = ui {
        VStack {
            Text("double").id("d").height(40).onDoubleTapGesture { doubles++ }
                .onDoubleClick { clicks = it.ClickCount }
            Text("hold").id("h").height(40)
                .onDoubleTapGesture { doubles++ }
                .onLongPressGesture { holds++ }
                .onDrag { distance += it.Delta.X }
            Text("drag").id("p").height(40).onDrag { distance += it.Delta.X }
            Text("payload").id("source").height(40).draggable { DataTransfer().apply { Text = "hello" } }
            Text("drop").id("dest").height(40)
                .onDrop({ it.Text == "hello" }) { payload = it.Data.Text!! }
        }
    }
    headless(content, Size(260f, 220f), "") { host, platform ->
        val root = host.Root
        val window = host.Window as HeadlessWindow
        val clock = ManualUIClock()
        root.Clock = clock
        val d = root.element("d")
        val point = d.BoundingRect.Center
        for (ms in listOf(0, 100)) {
            window.pointer(RawPointerEventType.Down, point, ms, true)
            window.pointer(RawPointerEventType.Up, point, ms + 10, false)
        }
        check(doubles == 1 && d.GestureRecognizers.Count == 1)
        check(clicks == 2)
        val h = root.element("h").BoundingRect.Center
        window.pointer(RawPointerEventType.Down, h, 300, true)
        clock.Advance(TimeSpan.FromSeconds(1.0))
        window.pointer(RawPointerEventType.Up, h, 1300, false)
        check(holds == 1)
        for (id in listOf("p", "source")) {
            val from = root.element(id).BoundingRect.Center
            window.pointer(RawPointerEventType.Down, from, 1400, true)
            for (step in 1..4) {
                window.pointer(RawPointerEventType.Move, Point(from.X + 10f * step, from.Y), 1400 + step * 10, true)
            }
            window.pointer(RawPointerEventType.Up, Point(from.X + 40, from.Y), 1500, false)
        }
        check(distance > 0f && window.DragSource.StartCount == 1)
        val target = root.element("dest").BoundingRect.Center
        val data = DataTransfer()
        data.Text = "unknown"
        window.SendDragEnter(data, target, DragDropEffects.Copy, KeyModifiers.None)
        window.SendDrop(data, target, DragDropEffects.Copy, KeyModifiers.None)
        check(payload == "")
        data.Text = "hello"
        window.SendDragEnter(data, target, DragDropEffects.Copy, KeyModifiers.None)
        window.SendDragOver(data, target, DragDropEffects.Copy, KeyModifiers.None)
        window.SendDrop(data, target, DragDropEffects.Copy, KeyModifiers.None)
        platform.RunFrame()
        check(payload == "hello")
    }
}

fun scrollingAndShapes() {
    var scrolls = 0
    val controller = scrollController()
    val content = ui {
        ScrollView(controller, spacing = 10) {
            Circle().size(32).fill(Color.red).border(Color.white, 2).id("circle")
            for (i in 1..10) Text("Line $i").height(40).css("flex-shrink:0").id("line-$i")
        }.height(120).onScroll { scrolls++ }
    }
    headless(content, Size(260f, 180f), "") { host, platform ->
        val clock = ManualUIClock()
        host.Root.Clock = clock
        check(host.Root.element("circle").InlineStyle!!.contains("border-radius:50%"))
        check(controller.MaxOffset.Y > 0)
        controller.scrollTo(80.0, animated = false)
        platform.RunFrame()
        check(controller.OffsetY > 0.0 && scrolls > 0)
        controller.scrollIntoView(host.Root.element("line-10"))
        platform.RunFrame()
        clock.Advance(TimeSpan.FromSeconds(1.0))
        platform.RunFrame()
        check(controller.OffsetY > 80.0 && !controller.IsScrolling)
    }
}

package checks

import AwAUI.Headless.HeadlessWindow
import AwAUI.Platform.KeyModifiers
import AwAUI.Platform.PhysicalKey
import AwAUI.Platform.RawKeyEvent
import AwAUI.Platform.RawKeyEventType
import AwAUI.Size
import AwAUI.UI.InputElement
import AwAUI.UI.UIRoot
import System.TimeSpan
import awaui.kotlin.hosting.headless
import kotlin.clr.byref
import samples.TaskRow
import samples.Todo
import samples.css

fun todoReorder() {
    val root = UIRoot()
    root.Mount(Todo())
    val tasks = root.element("tasks")
    val first = root.element("task-1")
    val last = root.element("task-3")
    val owner = first.Owner as TaskRow
    check(tasks.Children[0] === first && tasks.Children[2] === last)
    check(root.element("summary").TextContent == "已完成 1 / 3")

    root.click("remove-1")
    val confirmation = root.element("delete-1")
    root.click("reverse")
    check(tasks.Children[0] === last && tasks.Children[2] === first)
    check(first.Owner === owner && root.element("delete-1") === confirmation)
    check(root.element("remove-3").IsAttached)
    root.click("keep-1")
    check(!confirmation.IsAttached)

    root.click("toggle-1")
    check(first.Owner === owner && root.element("title-1").HasClass("done"))
    check(root.element("summary").TextContent == "已完成 2 / 3")
    // The old lambda captured done=false. Reusing it would set true a second time.
    root.click("toggle-1")
    check(!root.element("title-1").HasClass("done"))
    check(root.element("summary").TextContent == "已完成 1 / 3")

    for (id in 1..3) {
        root.click("remove-$id")
        root.click("delete-$id")
    }
    check(!first.IsAttached && !last.IsAttached)
    val empty = root.element("empty")
    check(tasks.Children.Count == 1 && tasks.FirstChild === empty)
    root.click("add")
    check(tasks.FirstChild === empty)
    val draft = root.element("draft") as InputElement
    check(draft.Focus())
    root.Input.DispatchTextInput("  整理笔记  ")
    root.RunFrame()
    root.click("add")
    check(!empty.IsAttached && tasks.Children.Count == 1)
    check(root.element("title-4").TextContent == "整理笔记" && draft.Value == "")
    check(draft.IsFocused && root.element("composer").ChildCount == 2)
    check(root.element("summary").TextContent == "已完成 0 / 1")
    root.Unmount()
}

fun softwareTodo() {
    headless(Todo(), Size(620f, 420f), css) { host, platform ->
        val window = host.Window as HeadlessWindow
        val root = host.Root
        pointerClick(window, root.element("draft"))
        window.SendText("读一本书")
        platform.RunFrame()
        pointerClick(window, root.element("add"))
        platform.RunFrame()
        check(root.element("title-4").TextContent == "读一本书")
        check(root.element("summary").TextContent == "已完成 1 / 4")
        check(host.LastFrame.Rendered && checkNotNull(window.Framebuffer).Width == 620)
    }
}

fun UIRoot.pressEnter() {
    var enter = RawKeyEvent(RawKeyEventType.Down, PhysicalKey.Enter, KeyModifiers.None, false, 0, TimeSpan.Zero)
    Input.DispatchKey(byref(enter), "Enter")
    RunFrame()
}

fun submitTodo() {
    val root = UIRoot()
    root.Mount(Todo())
    val draft = root.element("draft") as InputElement
    val add = root.element("add")
    check(add.IsDisabled && draft.Focus())
    root.Input.DispatchTextInput("  ")
    root.RunFrame()
    check(add.IsDisabled)
    root.Input.DispatchTextInput("键盘输入")
    root.RunFrame()
    check(!add.IsDisabled && draft.Value == "  键盘输入")
    root.pressEnter()
    check(root.element("title-4").TextContent == "键盘输入")
    check(root.element("draft") === draft && draft.Value == "")
    check(root.element("add") === add && add.IsDisabled)
    root.Unmount()
}

// Exercise AwAUI 0.2.19's hashed match path (> 8 siblings) as well as small lists.
fun longReorder() {
    val root = UIRoot()
    root.Mount(Todo())
    check(root.element("draft").Focus())
    for (id in 4..12) {
        root.Input.DispatchTextInput("任务 $id")
        root.RunFrame()
        root.click("add")
    }
    val list = root.element("tasks")
    check(list.Children.Count == 12)
    val before = (1..12).map { root.element("task-$it") }
    root.click("remove-9")
    val delete = root.element("delete-9")
    root.click("reverse")
    for (index in 0..11) {
        check(list.Children[index] === before[11 - index])
    }
    check(root.element("delete-9") === delete)
    root.click("delete-9")
    check(!before[8].IsAttached && list.Children[3] === before[7])
    root.Unmount()
}

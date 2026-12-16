package checks

import AwAUI.Headless.HeadlessWindow
import AwAUI.Size
import AwAUI.UI.InputElement
import AwAUI.UI.UIRoot
import samples.TaskRow
import samples.Todo
import samples.css
import awaui.kotlin.hosting.headless

fun todoReorder() {
    val root = UIRoot()
    root.Mount(Todo())
    val tasks = root.element("tasks")
    val first = root.element("task-1")
    val last = root.element("task-3")
    val owner = first.Owner as TaskRow
    check(tasks.Children[0] === first && tasks.Children[2] === last)
    check(root.element("summary").TextContent == "1 of 3 done")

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
    check(root.element("summary").TextContent == "2 of 3 done")
    // The old lambda captured done=false. Reusing it would set true a second time.
    root.click("toggle-1")
    check(!root.element("title-1").HasClass("done"))
    check(root.element("summary").TextContent == "1 of 3 done")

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
    root.Input.DispatchTextInput("  Publish notes  ")
    root.RunFrame()
    root.click("add")
    check(!empty.IsAttached && tasks.Children.Count == 1)
    check(root.element("title-4").TextContent == "Publish notes" && draft.Value == "")
    check(root.element("summary").TextContent == "0 of 1 done")
    root.Unmount()
}

fun softwareTodo() {
    headless(Todo(), Size(620f, 420f), css) { host, platform ->
        val window = host.Window as HeadlessWindow
        val root = host.Root
        pointerClick(window, root.element("draft"))
        window.SendText("Read a book")
        platform.RunFrame()
        pointerClick(window, root.element("add"))
        platform.RunFrame()
        check(root.element("title-4").TextContent == "Read a book")
        check(root.element("summary").TextContent == "1 of 4 done")
        check(host.LastFrame.Rendered && checkNotNull(window.Framebuffer).Width == 620)
    }
}

// Exercise AwAUI 0.2.19's hashed match path (> 8 siblings) as well as small lists.
fun longReorder() {
    val root = UIRoot()
    root.Mount(Todo())
    check(root.element("draft").Focus())
    for (id in 4..12) {
        root.Input.DispatchTextInput("Extra $id")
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

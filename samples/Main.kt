package samples

import AwAUI.Size
import AwAUI.UI.Node
import awaui.kotlin.hosting.headless
import awaui.kotlin.hosting.saveFrame
import awaui.kotlin.hosting.window

fun main(args: Array<String>) {
    require(args.size in 1..2 && (args[0] == "counter" || args[0] == "todo")) {
        "Usage: Samples (counter|todo) [output.png|--window]"
    }
    val todo = args[0] == "todo"
    val title = if (todo) "My tasks" else "Counter"
    val size = if (todo) Size(620f, 420f) else Size(380f, 320f)
    val root: Node = if (todo) Todo() else Counter()
    val output = if (args.size == 2) args[1] else "${args[0]}.png"
    if (output == "--window") {
        check(window(root, title, size, css) == 0)
    } else {
        require(output.endsWith(".png")) { "Expected an output.png path or --window" }
        headless(root, size, css) { host, _ ->
            saveFrame(host, output)
            println("$title / ${host.BackendName} / rendered=${host.LastFrame.Rendered} / $output")
        }
    }
}

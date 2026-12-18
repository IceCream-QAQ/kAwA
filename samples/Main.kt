package samples

import AwAUI.Size
import AwAUI.UI.Node
import awaui.kotlin.hosting.*
import awaui.kotlin.themes.theme
import samples.catalog.Catalog
import samples.catalog.catalogCss

private data class Sample(val title: String, val size: Size, val root: () -> Node)

fun main(args: Array<String>) {
    val usage = "用法：Samples (counter|todo|studio|catalog) [output.png|--window [--gpu]] [--route=/icons]"
    val options = args.filterNot { it.startsWith("--route=") }
    require(options.size in 1..3 && args.size - options.size <= 1) { usage }
    val demo = options[0]
    val path = args.firstOrNull { it.startsWith("--route=") }?.substringAfter('=')
    require(path == null || (demo == "catalog" && path.startsWith('/'))) { usage }
    val (title, size, root) = when (demo) {
        "counter" -> Sample("计数器", Size(380f, 320f)) { Counter() }
        "todo" -> Sample("我的任务", Size(620f, 420f)) { Todo() }
        "studio" -> Sample("星轨动效工作室", Size(860f, 560f)) { Studio() }
        "catalog" -> Sample("kAwA · 控件图鉴", Size(1100f, 748f)) {
            if (path == null) Catalog() else Catalog(path)
        }
        else -> error(usage)
    }
    val output = options.getOrNull(1) ?: "$demo.png"
    val styles = if (demo == "catalog") catalogCss else css
    require(options.size < 3 || (output == "--window" && options[2] == "--gpu")) { usage }
    if (output == "--window") {
        check(application {
            name = title
            renderer(if (options.size == 3) Renderer.GPU else Renderer.Software)
            styleSheet(styles)
            if (demo == "catalog") theme()
            onHostCreated { println("$title / ${it.BackendName}") }
            window {
                size(size.Width.toInt(), size.Height.toInt())
                if (demo == "studio") minSize(752, 520)
                if (demo == "catalog") minSize(1000, 740)
                content(root)
            }
        } == 0)
    } else {
        require(output.endsWith(".png")) { usage }
        headless(root(), size, styles, { if (demo == "catalog") it.theme() }) { host, _ ->
            saveFrame(host, output)
            println("$title / ${host.BackendName} / rendered=${host.LastFrame.Rendered} / $output")
        }
    }
}

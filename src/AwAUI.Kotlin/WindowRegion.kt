package awaui.kotlin

import AwAUI.UI.Node

enum class WindowRegion { caption, client, minimize, maximize, close }

/** Assign native hit-test semantics to a custom title bar or one of its interactive children. */
fun <N : Node> N.windowRegion(region: WindowRegion): N = configureElement {
    it.Attributes["data-window-region"] = region.name
}

package awaui.kotlin.icons

import AwAUI.Svg.SvgDocument
import AwAUI.UI.Role
import AwAUI.UI.Svg
import System.Collections.Concurrent.ConcurrentDictionary
import awaui.kotlin.UiScope
import awaui.kotlin.css

private val drawings by lazy {
    val entries = mutableMapOf<String, String>()
    for (line in iconData.split('\n')) {
        val space = line.indexOf(' ')
        if (space > 0) entries[line.substring(0, space)] = line.substring(space + 1)
    }
    entries
}

internal val iconNames by lazy { drawings.filterValues { !it.startsWith("=") }.keys.toList() }
private val cache = ConcurrentDictionary<String, SvgDocument>()
private const val start = """<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">"""

internal fun lookup(name: String): SvgDocument? {
    val key = name.trim().lowercase()
    val entry = drawings[key] ?: return null
    val canonical = if (entry.startsWith("=")) entry.substring(1) else key
    return cache.GetOrAdd(canonical) { id ->
        nativeIcon(id) ?: SvgDocument.Parse(start + drawings.getValue(id) + "</svg>")
    }
}

/** Svg honors currentColor. Only immutable artwork is shared between uses. */
fun UiScope.Icon(document: SvgDocument, label: String? = null): Svg {
    val icon = Svg(document)
    icon.Role = if (label == null) Role.Presentation else Role.Image
    icon.AriaLabel = label
    return node(icon).css("width:1em;height:1em;flex-shrink:0")
}

fun UiScope.Icon(name: String, label: String? = null): Svg = Icon(Icons[name], label)

package samples.catalog

import awaui.kotlin.Color
import awaui.kotlin.style.*

// Root variables also reach portals and platform controls.
private fun Declarations.light() {
    token("--background", "#ffffff")
    token("--foreground", "#0a0a0a")
    token("--card", "#ffffff")
    token("--sidebar", "#fafafa")
    token("--primary", "#171717")
    token("--primary-foreground", "#fafafa")
    token("--primary-hover", "#333333")
    token("--primary-pressed", "#404040")
    token("--muted", "#f5f5f5")
    token("--muted-foreground", "#737373")
    token("--accent", "#f5f5f5")
    token("--selection", "#e5e5e5")
    token("--border", "#e5e5e5")
    token("--input", "#dedede")
    token("--ring", "#a3a3a3")
    token("--thumb", "#ffffff")
    token("--track", "#e5e5e5")
    token("--code", "#fafafa")
    token("--code-foreground", "#525252")
    token("--code-muted", "#737373")
}

private fun Declarations.dark() {
    token("--background", "#0a0a0a")
    token("--foreground", "#fafafa")
    token("--card", "#171717")
    token("--sidebar", "#171717")
    token("--primary", "#e5e5e5")
    token("--primary-foreground", "#171717")
    token("--primary-hover", "#d4d4d4")
    token("--primary-pressed", "#bdbdbd")
    token("--muted", "#262626")
    token("--muted-foreground", "#a3a3a3")
    token("--accent", "#262626")
    token("--selection", "#353535")
    token("--border", "#2e2e2e")
    token("--input", "#404040")
    token("--ring", "#737373")
    token("--thumb", "#fafafa")
    token("--track", "#404040")
    token("--code", "#101010")
    token("--code-foreground", "#e5e5e5")
    token("--code-muted", "#a3a3a3")
}

private fun Declarations.highContrast() {
    token("--background", "#000000")
    token("--foreground", "#ffffff")
    token("--card", "#000000")
    token("--sidebar", "#000000")
    token("--primary", "#ffff00")
    token("--primary-foreground", "#000000")
    token("--primary-hover", "#ffff9e")
    token("--primary-pressed", "#d8d800")
    token("--muted", "#292929")
    token("--muted-foreground", "#ffffff")
    token("--accent", "#292929")
    token("--selection", "#444444")
    token("--border", "#ffffff")
    token("--input", "#ffffff")
    token("--ring", "#00ffff")
    token("--thumb", "#000000")
    token("--track", "#ffffff")
    token("--code", "#000000")
    token("--code-foreground", "#ffffff")
    token("--code-muted", "#ffffff")
}

private fun Declarations.fluentTokens() {
    token("--aw-font-family", "\"PingFang SC\", \"Hiragino Sans GB\", \"Microsoft YaHei\", \"Noto Sans CJK SC\", sans-serif")
    token("--aw-font-size", "14px")
    token("--aw-radius", "7px")
    token("--aw-control-padding-x", "10px")
    token("--aw-bg", "var(--background)")
    token("--aw-text", "var(--foreground)")
    token("--aw-text-muted", "var(--muted-foreground)")
    token("--aw-surface", "var(--card)")
    token("--aw-border", "var(--border)")
    token("--aw-accent", "var(--primary)")
    token("--aw-accent-text", "var(--primary-foreground)")
    token("--aw-accent-hover", "var(--primary-hover)")
    token("--aw-accent-pressed", "var(--primary-pressed)")
    token("--aw-focus", "var(--ring)")
    token("--aw-control", "var(--card)")
    token("--aw-control-hover", "var(--accent)")
    token("--aw-control-pressed", "var(--selection)")
    token("--aw-control-edge", "var(--border)")
    token("--aw-input-edge", "var(--input)")
    token("--aw-disabled-text", "var(--muted-foreground)")
    token("--aw-disabled-surface", "var(--muted)")
    token("--aw-disabled-border", "var(--border)")
    token("--kawa-scrim", "rgba(0,0,0,0.5)")
    token("--kawa-dialog-radius", "12px")
    token("--kawa-dialog-shadow", "#00000024")
}

private val foreground = colorVar("--foreground")
private val muted = colorVar("--muted-foreground")
private val card = colorVar("--card")
private val edge = colorVar("--border")
private val accent = colorVar("--accent")

val catalogCss = styleSheet {
    rule(":root[data-aw-fluent]") {
        light()
        fluentTokens()
    }
    rule(":root[data-aw-fluent][data-theme=dark]") { dark() }
    media("(prefers-color-scheme: dark)") {
        rule(":root[data-aw-fluent]:not([data-theme])") { dark() }
    }
    rule(":root[data-aw-fluent][data-theme=high-contrast]") { highContrast() }
    media("(forced-colors: active), (prefers-contrast: more)") {
        rule(":root[data-aw-fluent]:not([data-theme])") { highContrast() }
    }

    rule(".catalog") {
        color = foreground
        background = colorVar("--background")
        fontFamily = variable("--aw-font-family")
        fontSize = 14.px
    }
    // Each native entry owns its child's available height. Hidden entries retain display:none.
    rule("[part=route-entry][data-current]") {
        display = Display.flex
        direction = Direction.column
        flex = 1
        minHeight = 0.px
    }
    rule(".side") {
        width = 216.px
        height = 100.percent
        padding(horizontal = 12.px, vertical = 10.px)
        background = colorVar("--sidebar")
        set("border-right", "1px solid var(--border)")
    }
    rule(".logo") {
        color = colorVar("--primary-foreground")
        background = colorVar("--primary")
        padding = 5.px
        borderRadius = 8.px
    }
    rule(".navGroup") {
        set("margin", "20px 0 4px 10px")
        fontSize = 12.px
        color = muted
    }
    rule(".version-dot") { background = muted }
    rule(".nav, .segment, .language, .secondary, .plain, .solid, .iconTile") {
        set("border", "none")
        borderRadius = 7.px
        cursor = Cursor.pointer
        fontSize = 14.px
        display = Display.flex
        alignItems = Align.center
        justifyContent = Align.center
        padding(horizontal = 12.px, vertical = 0.px)
        background = Color("transparent")
        height = 32.px
        color = foreground
    }
    rule(".nav") {
        height = 36.px
        padding(horizontal = 10.px, vertical = 0.px)
        hover { background = accent }
        selector(".active") {
            background = colorVar("--selection")
            fontWeight = 600
        }
    }
    rule(".toolbar") {
        height = 62.px
        padding(horizontal = 28.px, vertical = 0.px)
        set("border-bottom", "1px solid var(--border)")
    }
    rule(".history") {
        width = 30.px
        height = 30.px
        padding = 0.px
        disabled { opacity = .35; cursor = Cursor.default }
    }
    rule(".subtle, .tiny") { color = muted }
    rule(".tiny") { fontSize = 13.px }
    rule(".segments") {
        borderRadius = 8.px
        padding = 3.px
        background = colorVar("--muted")
    }
    rule(".segment") {
        height = 26.px
        padding(horizontal = 10.px, vertical = 0.px)
        borderRadius = 6.px
        color = muted
        fontSize = 13.px
    }
    rule(".segment, .secondary, .language, .plain, .iconTile") {
        hover {
            background = accent
            color = foreground
        }
    }
    rule(".segment.picked") {
        background = card
        color = foreground
        fontWeight = 600
        shadow = "0 1px 3px #0000001a"
    }
    rule(".language, .secondary") {
        border(1.px, edge)
        background = card
    }
    rule(".solid") {
        background = colorVar("--primary")
        color = colorVar("--primary-foreground")
        hover { background = colorVar("--primary-hover") }
        active { background = colorVar("--primary-pressed") }
    }
    rule("button") {
        focusVisible {
            set("outline", "2px solid var(--ring)")
            set("outline-offset", "2px")
        }
    }
    rule(".panel") {
        minHeight = 0.px
        border(1.px, edge)
        borderRadius = 12.px
        background = card
        padding = 18.px
        shadow = "0 1px 2px #0000000a"
    }
    rule(".divider") {
        background = edge
        height = 1.px
        set("flex-shrink", "0")
    }
    rule(".pill") {
        padding(horizontal = 8.px, vertical = 2.px)
        borderRadius = 6.px
        fontSize = 12.px
        background = colorVar("--muted")
        color = foreground
    }
    rule(".mono") {
        fontFamily = "\"SF Mono\", Menlo, Consolas, monospace"
        fontSize = 13.px
    }
    rule(".code") {
        background = colorVar("--code")
        border(1.px, edge)
        padding(horizontal = 18.px, vertical = 16.px)
        borderRadius = 12.px
        color = colorVar("--code-foreground")
    }
    rule(".code-title") { fontSize = 13.px; color = colorVar("--code-muted") }
    rule(".code-name") { color = foreground; fontWeight = 600 }

    rule(".aw-toggle-switch > [part=indicator]") {
        width = 34.px
        height = 19.px
        padding = 2.px
    }
    rule(".aw-toggle-switch[data-state=unchecked] > [part=indicator]") {
        color = colorVar("--thumb")
        borderColor = colorVar("--track")
        background = colorVar("--track")
    }
    rule(".aw-toggle-switch > [part=indicator] > [part=thumb]") { width = 13.px; height = 13.px }
    rule(".aw-slider [part=track]") { background = colorVar("--track") }
    rule(".aw-slider [part=thumb]") { width = 16.px; height = 16.px; set("border-width", "1px") }
    rule(".aw-listbox-item[data-state=selected], .aw-combobox-item[data-state=selected], " +
            ".aw-tree-view [part=row][data-selected=true]") {
        color = foreground
        background = colorVar("--muted")
        borderColor = edge
    }
    rule(".aw-datagrid-header") { background = colorVar("--muted") }
    rule(".aw-datagrid-row:nth-child(even)") { background = card }
    rule(".aw-datagrid-row:hover") { background = accent }
    rule(".aw-datagrid-row[data-selected=true]") { background = colorVar("--selection") }

    rule(".searchField") {
        border(1.px, edge)
        borderRadius = 8.px
        padding(horizontal = 10.px, vertical = 0.px)
        height = 38.px
        selector(":focus-within") { borderColor = colorVar("--ring") }
    }
    rule("#icon-search, .bareInput") {
        background = Color("transparent")
        set("border", "none")
        set("outline", "none")
        color = foreground
        fontSize = 14.px
        minWidth = 0.px
    }
    rule(".writing, .reader") {
        background = colorVar("--code")
        border(1.px, edge)
        borderRadius = 8.px
        padding = 14.px
        minHeight = 0.px
        color = foreground
        fontSize = 15.px
        lineHeight = 26.px
    }
    rule(".writing:focus") { borderColor = colorVar("--ring") }
    rule(".reading") {
        fontSize = 16.px
        lineHeight = 28.px
        set("white-space", "pre-wrap")
        cursor = Cursor.text
    }
    rule(".metricValue") {
        maxWidth = 136.px
        overflow = Overflow.hidden
        set("white-space", "nowrap")
        set("text-overflow", "ellipsis")
        fontWeight = 600
    }
    rule(".selectionPopup") {
        color = colorVar("--primary-foreground")
        background = colorVar("--primary")
        padding(horizontal = 12.px, vertical = 8.px)
        borderRadius = 7.px
        fontSize = 13.px
        maxWidth = 280.px
    }
    rule(".postcard") { color = foreground; fontFamily = variable("--aw-font-family") }
    rule(".trafficLight") { background = colorVar("--ring") }
    rule(".systemBar") { background = colorVar("--muted") }
    rule(".customBar") { background = card }
    rule(".miniWindow") {
        borderRadius = 10.px
        overflow = Overflow.hidden
        border(1.px, edge)
        shadow = "0 3px 8px #0000000f"
    }
    rule(".solid:disabled") { opacity = .5; cursor = Cursor.default }
    rule(".iconTile") {
        width = 100.percent
        height = 88.px
        padding = 3.px
    }
    rule(".iconName") {
        fontSize = 12.px
        textAlign = TextAlign.center
        color = muted
        maxWidth = 100.percent
        overflow = Overflow.hidden
        set("white-space", "nowrap")
        set("text-overflow", "ellipsis")
    }
    rule(".iconPreview") {
        borderRadius = 10.px
        alignItems = Align.center
        justifyContent = Align.center
        background = colorVar("--muted")
        color = foreground
        selector(".inverse") {
            color = colorVar("--primary-foreground")
            background = colorVar("--primary")
        }
    }
}

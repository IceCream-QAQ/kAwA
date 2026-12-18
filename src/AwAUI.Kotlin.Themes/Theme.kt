package awaui.kotlin.themes

import AwAUI.Themes.Fluent.FluentTheme
import AwAUI.Themes.Fluent.FluentThemeHostExtensions
import AwAUI.Themes.Fluent.FluentThemeVariant
import AwAUI.UI.UIHost
import AwAUI.UI.UIRoot
import awaui.kotlin.Color
import awaui.kotlin.hosting.ApplicationScope

enum class Theme(internal val variant: FluentThemeVariant) {
    system(FluentThemeVariant.System),
    light(FluentThemeVariant.Light),
    dark(FluentThemeVariant.Dark),
    highContrast(FluentThemeVariant.HighContrast)
}

/** Native Fluent variables also work on ordinary kAwA elements. */
val Color.Companion.primary get() = Color("var(--aw-text)")
val Color.Companion.background get() = Color("var(--aw-bg)")
val Color.Companion.surface get() = Color("var(--aw-surface)")
val Color.Companion.accent get() = Color("var(--aw-accent)")
val Color.Companion.muted get() = Color("var(--aw-text-muted)")

data class ThemeColors(
    val accent: Color,
    val hover: Color,
    val pressed: Color,
    val onAccent: Color = Color.white,
    val background: Color? = null,
    val surface: Color? = null,
    val text: Color? = null
) {
    internal fun css() = """:root[data-aw-fluent]:not([data-theme="high-contrast"]) {
        --aw-accent: ${accent.css}; --aw-focus: ${accent.css}; --aw-accent-hover: ${hover.css};
        --aw-accent-pressed: ${pressed.css}; --aw-accent-text: ${onAccent.css};
        ${background?.let { "--aw-bg: ${it.css};" }.orEmpty()}
        ${surface?.let { "--aw-surface: ${it.css};" }.orEmpty()}
        ${text?.let { "--aw-text: ${it.css};" }.orEmpty()}
    }"""
}

fun UIRoot.theme(value: Theme) = FluentTheme.SetVariant(this, value.variant)
fun UIRoot.compact(enabled: Boolean) = FluentTheme.SetCompact(this, enabled)

/** Register once at host creation. Subsequent mode switches use root.theme(...). */
fun UIHost.theme(value: Theme = Theme.system, colors: ThemeColors? = null, compact: Boolean = false) {
    FluentThemeHostExtensions.UseFluentTheme(this)
    if (colors != null) AddStyleSheet(colors.css(), "kawa-colors.css")
    Root.theme(value)
    Root.compact(compact)
}

fun ApplicationScope.theme(value: Theme = Theme.system, colors: ThemeColors? = null, compact: Boolean = false) {
    onHostCreated { it.theme(value, colors, compact) }
}

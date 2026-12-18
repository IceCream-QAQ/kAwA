package awaui.kotlin.localization

import AwAUI.Localization.*
import AwAUI.Localization.Json.JsonLocalizationSource
import AwAUI.Localization.Po.PoLocalizationSource
import AwAUI.Localization.Xml.XmlLocalizationSource
import AwAUI.UI.Node
import System.Globalization.CultureInfo
import awaui.kotlin.UiDsl
import awaui.kotlin.UiScope
import awaui.kotlin.View
import awaui.kotlin.hosting.ApplicationScope
import awaui.kotlin.ui

@UiDsl
class TranslationScope internal constructor(private val manager: LocalizationManager) {
    fun source(source: LocalizationSource) { manager.AddSource(source) }

    fun strings(locale: String, entries: Map<String, String>) {
        val dictionary = DictionaryLocalizationSource()
        for ((key, value) in entries) dictionary.Add(locale, key, value)
        source(dictionary)
    }

    fun json(locale: String, text: String) = source(JsonLocalizationSource.FromString(locale, text))
    fun xml(locale: String, text: String) = source(XmlLocalizationSource.FromString(locale, text))
    fun po(locale: String, text: String) = source(PoLocalizationSource.FromString(locale, text))

    fun jsonDirectory(path: String, watch: Boolean = false) =
        source(JsonLocalizationSource.FromDirectory(path, "{culture}.json", watch))
    fun xmlDirectory(path: String, watch: Boolean = false) =
        source(XmlLocalizationSource.FromDirectory(path, "strings.{culture}.xml", watch))
    fun poDirectory(path: String, watch: Boolean = false) =
        source(PoLocalizationSource.FromDirectory(path, "{culture}.po", watch))
}

/** The caller owns the manager and may share it across windows. */
fun translations(locale: String, fallback: String = locale, content: TranslationScope.() -> Unit): LocalizationManager {
    val manager = LocalizationManager(CultureInfo(locale), CultureInfo(fallback))
    try {
        TranslationScope(manager).content()
        return manager
    } catch (e: Throwable) {
        manager.Dispose()
        throw e
    }
}

fun LocalizationManager.locale(name: String) = SetCulture(name)
fun LocalizationManager.tr(key: String): String = T(key)
fun LocalizationManager.tr(key: String, vararg args: Any?): String = T(key, *Array<Any?>(args.size) { args[it] })
fun LocalizationManager.plural(key: String, count: Int): String = Plural(key, count.toLong())

private fun localized(manager: LocalizationManager, child: Node): LocalizationProvider {
    val provider = LocalizationProvider()
    provider.Manager = manager
    provider.Child = child
    return provider
}

fun ApplicationScope.locale(manager: LocalizationManager) = wrapContent { localized(manager, it) }

fun UiScope.Localization(manager: LocalizationManager, content: UiScope.() -> Unit) =
    node(localized(manager, ui(content)))

fun View.messages(): LocalizationManager = LocalizationComponentExtensions.UseLocalization(this)
fun View.tr(key: String): String = messages().T(key)
fun View.tr(key: String, vararg args: Any?): String = messages().T(key, *Array<Any?>(args.size) { args[it] })
fun View.plural(key: String, count: Int): String = messages().plural(key, count)

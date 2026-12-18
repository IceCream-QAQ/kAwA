package checks

import AwAUI.UI.UIRoot
import awaui.kotlin.*
import awaui.kotlin.localization.*

private class Greeting : View() {
    override fun body() = ui {
        val translations = messages()
        Text { translations.tr("hello", "kAwA") }.id("hello")
        Text(tr("other")).id("other")
    }
}

fun localizationFormats() {
    val translations = translations("zh-CN", fallback = "en-US") {
        json("zh-CN", """{"hello":"你好，{0}"}""")
        xml("en-US", """<resources><string name="hello">Hello, {0}</string></resources>""")
        po("en-US", """
            msgid "other"
            msgstr "Fallback"
        """.trimIndent())
        strings("en-US", mapOf("count" to "{count, plural, one {# item} other {# items}}"))
    }
    val root = UIRoot()
    try {
        root.Mount(ui { Localization(translations) { Greeting() } })
        val label = root.element("hello")
        check(label.TextContent == "你好，kAwA" && root.element("other").TextContent == "Fallback")
        translations.locale("en-US")
        root.RunFrame()
        check(root.element("hello") === label && label.TextContent == "Hello, kAwA")
        check(translations.plural("count", 1) == "1 item" && translations.plural("count", 8) == "8 items")
    } finally {
        root.Unmount()
        translations.Dispose()
    }
}

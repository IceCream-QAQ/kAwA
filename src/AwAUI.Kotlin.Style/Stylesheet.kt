package awaui.kotlin.style

import AwAUI.UI.ElementNode
import awaui.kotlin.View
import awaui.kotlin.configureElement
import awaui.kotlin.css
import awaui.kotlin.onFocusChange
import awaui.kotlin.onHover
import awaui.kotlin.state

@CssDsl
class Stylesheet internal constructor() {
    private val output = StringBuilder()

    fun rule(selector: String, content: Rule.() -> Unit) {
        require(selector.isNotBlank())
        val rule = Rule().apply(content)
        output.append(selector).append('{').append(rule.render()).append("}\n")
        for ((suffix, block) in rule.states) {
            val nested = selector.split(',').joinToString(",") { it.trim() + suffix }
            output.append(nested).append('{').append(block).append("}\n")
        }
    }

    fun media(condition: String, content: Stylesheet.() -> Unit) {
        output.append("@media ").append(condition).append("{\n")
        content()
        output.append("}\n")
    }

    override fun toString(): String = output.toString()
}

class Rule internal constructor() : Declarations() {
    internal val states = mutableListOf<Pair<String, String>>()
    fun selector(suffix: String, content: Declarations.() -> Unit) {
        states.add(suffix to declarations(content))
    }
    fun hover(content: Declarations.() -> Unit) = selector(":hover", content)
    fun active(content: Declarations.() -> Unit) = selector(":active", content)
    fun focus(content: Declarations.() -> Unit) = selector(":focus", content)
    fun focusVisible(content: Declarations.() -> Unit) = selector(":focus-visible", content)
    fun disabled(content: Declarations.() -> Unit) = selector(":disabled", content)
}

fun styleSheet(content: Stylesheet.() -> Unit): String = Stylesheet().apply(content).toString()

class InlineStyle internal constructor() : Declarations() {
    private var hoverCss: String? = null
    private var focusCss: String? = null

    fun hover(content: Declarations.() -> Unit) { hoverCss = declarations(content) }
    fun focus(content: Declarations.() -> Unit) { focusCss = declarations(content) }

    internal fun attach(element: ElementNode) {
        val base = render()
        if (base.isNotEmpty()) element.css(base)
        hoverCss?.let { css ->
            val over = state(false)
            element.onHover { over.Value = it }.css { if (over.Value) css else "" }
        }
        focusCss?.let { css ->
            val focused = state(false)
            element.onFocusChange { focused.Value = it }.css { if (focused.Value) css else "" }
        }
    }
}

fun <N : ElementNode> N.style(content: InlineStyle.() -> Unit): N {
    InlineStyle().apply(content).attach(this)
    return this
}

fun <V : View> V.style(content: InlineStyle.() -> Unit): V {
    val spec = InlineStyle().apply(content)
    return configureElement { spec.attach(it) }
}

fun <N : ElementNode> N.bindStyle(content: Declarations.() -> Unit): N = css { declarations(content) }
fun <V : View> V.bindStyle(content: Declarations.() -> Unit): V = css { declarations(content) }

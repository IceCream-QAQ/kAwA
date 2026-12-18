package awaui.kotlin.style

import awaui.kotlin.Color
import kotlin.reflect.KProperty

@DslMarker
annotation class CssDsl

data class Length(val css: String) {
    override fun toString(): String = css
}

val Int.px get() = Length("${this}px")
val Double.px get() = Length("${this}px")
val Int.percent get() = Length("$this%")
val Double.percent get() = Length("$this%")
val Int.em get() = Length("${this}em")
val Double.em get() = Length("${this}em")
val Int.rem get() = Length("${this}rem")
val Double.rem get() = Length("${this}rem")
val auto = Length("auto")

enum class Display { block, flex, grid, none }
enum class Align(val css: String) {
    start("flex-start"), end("flex-end"), center("center"), stretch("stretch"),
    baseline("baseline"), spaceBetween("space-between"), spaceAround("space-around")
}
enum class Overflow { visible, hidden, auto, scroll }
enum class Cursor { pointer, default, text, move, grab, grabbing }
enum class TextAlign { left, center, right }
enum class Direction { column, row }

fun variable(name: String, fallback: String? = null): String {
    require(name.startsWith("--")) { "CSS variables start with --" }
    return if (fallback == null) "var($name)" else "var($name,$fallback)"
}

fun colorVar(name: String): Color = Color(variable(name))

private class Property<T : Any>(val key: String, val format: (T) -> String) {
    private var current: T? = null
    operator fun getValue(owner: Declarations, property: KProperty<*>): T? = current
    operator fun setValue(owner: Declarations, property: KProperty<*>, value: T?) {
        current = value
        owner.set(key, if (value != null) format(value) else null)
    }
}

@CssDsl
open class Declarations internal constructor() {
    private val fields = linkedMapOf<String, String>()

    /** Escape hatch for custom properties and CSS features specific to AwAUI. */
    fun set(property: String, value: String?) {
        // Move a repeated shorthand after any intervening longhand declarations.
        fields.remove(property)
        if (value != null) fields[property] = value
    }

    fun token(name: String, value: String) {
        require(name.startsWith("--"))
        set(name, value)
    }

    var width by Property<Length>("width") { it.css }
    var height by Property<Length>("height") { it.css }
    var minWidth by Property<Length>("min-width") { it.css }
    var minHeight by Property<Length>("min-height") { it.css }
    var maxWidth by Property<Length>("max-width") { it.css }
    var maxHeight by Property<Length>("max-height") { it.css }
    var padding by Property<Length>("padding") { it.css }
    var margin by Property<Length>("margin") { it.css }
    var gap by Property<Length>("gap") { it.css }
    var borderRadius by Property<Length>("border-radius") { it.css }
    var borderColor by Property<Color>("border-color") { it.css }
    var color by Property<Color>("color") { it.css }
    var background by Property<Color>("background-color") { it.css }
    var fontSize by Property<Length>("font-size") { it.css }
    var lineHeight by Property<Length>("line-height") { it.css }
    var fontWeight by Property<Int>("font-weight") { it.toString() }
    var fontFamily by Property<String>("font-family") { it }
    var textAlign by Property<TextAlign>("text-align") { it.name }
    var display by Property<Display>("display") { it.name }
    var direction by Property<Direction>("flex-direction") { it.name }
    var flex by Property<Int>("flex") { it.toString() }
    var alignItems by Property<Align>("align-items") { it.css }
    var justifyContent by Property<Align>("justify-content") { it.css }
    var overflow by Property<Overflow>("overflow") { it.name }
    var cursor by Property<Cursor>("cursor") { it.name }
    var opacity by Property<Double>("opacity") { it.toString() }
    var shadow by Property<String>("box-shadow") { it }

    fun padding(horizontal: Length, vertical: Length) = set("padding", "$vertical $horizontal")
    fun margin(horizontal: Length, vertical: Length) = set("margin", "$vertical $horizontal")
    fun border(width: Length, color: Color) = set("border", "$width solid ${color.css}")

    internal fun render(): String = buildString {
        for ((name, value) in fields) append(name).append(':').append(value).append(';')
    }
}

fun declarations(content: Declarations.() -> Unit): String = Declarations().apply(content).render()

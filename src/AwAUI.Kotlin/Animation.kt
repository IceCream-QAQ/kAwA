package awaui.kotlin

import AwAUI.UI.Element
import AwAUI.UI.Node
import AwAUI.UI.SpringDescription
import AwAUI.UI.SpringSimulation
import AwAUI.UI.VisualProps
import System.TimeSpan

/** Timing for the visual bindings preceding animation() in a chain. */
class Animation private constructor(
    internal val duration: Double,
    internal val spring: SpringSimulation?,
    internal val smooth: Boolean
) {
    companion object {
        fun linear(seconds: Double = 0.25): Animation {
            require(seconds > 0 && seconds.isFinite())
            return Animation(seconds, null, false)
        }

        fun easeInOut(seconds: Double = 0.25): Animation {
            require(seconds > 0 && seconds.isFinite())
            return Animation(seconds, null, true)
        }

        fun spring(stiffness: Float = 185f, damping: Float = 18f): Animation {
            require(stiffness > 0f && damping > 0f)
            val curve = SpringSimulation(SpringDescription(1f, stiffness, damping), 0.0, 1.0, 0.0)
            return Animation(0.0, curve, false)
        }
    }
}

private fun <N : Node> N.visual(edit: (VisualProps) -> VisualProps): N = configureElement { element ->
    val previous = element.BindVisual
    element.BindVisual = { slot ->
        previous?.invoke(slot)
        slot.value = edit(slot.value)
    }
}

fun <N : Node> N.scaleEffect(scale: () -> Double): N = visual { value ->
    var result = value
    val s = scale().toFloat()
    result.ScaleX = s
    result.ScaleY = s
    result
}

fun <N : Node> N.scaleEffect(scale: Double): N = scaleEffect { scale }

fun <N : Node> N.rotationEffect(degrees: () -> Double): N = visual { value ->
    var result = value
    result.RotationRad = (degrees() * kotlin.math.PI / 180.0).toFloat()
    result
}

fun <N : Node> N.rotationEffect(degrees: Double): N = rotationEffect { degrees }

fun <N : Node> N.opacityEffect(opacity: () -> Double): N = visual { value ->
    var result = value
    result.Opacity = opacity().toFloat().coerceIn(0f, 1f)
    result
}

fun <N : Node> N.opacityEffect(opacity: Double): N = opacityEffect { opacity }

fun <N : Node> N.offset(x: () -> Double, y: () -> Double): N = visual { value ->
    var result = value
    result.TranslateX = x().toFloat()
    result.TranslateY = y().toFloat()
    result
}

fun <N : Node> N.offset(x: Double = 0.0, y: Double = 0.0): N = offset({ x }, { y })

fun <N : Node> N.animation(animation: Animation): N = configureElement { element ->
    val previous = requireNotNull(element.BindVisual) { "Apply a visual effect before animation()" }
    if (element.Ref == null) element.Ref = ref()
    val transition = Transition(animation)
    element.BindVisual = { slot ->
        previous.invoke(slot)
        slot.value = transition.sample(slot.value, element.Ref?.Current)
    }
}

// Each binding owns one timeline. A new target starts at the last presented value.
private class Transition(private val animation: Animation) {
    private val pulse = state(0)
    private var pending = false
    private var initialized = false
    private var moving = false
    private var start = 0.0
    private var from = VisualProps.Identity
    private var target = VisualProps.Identity
    private var current = VisualProps.Identity

    fun sample(next: VisualProps, element: Element?): VisualProps {
        val frame = pulse.Value
        val clock = element?.Root?.Clock
        if (!initialized || clock == null) {
            initialized = true
            current = next
            target = next
            moving = false
            return next
        }
        val now = clock.Now.TotalSeconds
        if (!target.Equals(next)) {
            from = current
            target = next
            start = now
            moving = true
        }
        if (!moving) return current
        val elapsed = now - start
        val spring = animation.spring
        if (spring?.IsDone(elapsed) ?: (elapsed >= animation.duration)) {
            current = target
            moving = false
            return current
        }
        val t = spring?.Position(elapsed) ?: (elapsed / animation.duration)
        val amount = if (animation.smooth) t * t * (3.0 - 2.0 * t) else t
        current = interpolate(amount.toFloat())
        if (!pending) {
            pending = true
            clock.Schedule(TimeSpan.FromMilliseconds(16.0)) {
                pending = false
                if (element.IsAttached) pulse.Value = frame + 1
            }
        }
        return current
    }

    private fun interpolate(t: Float): VisualProps {
        var p = target
        p.TranslateX = from.TranslateX + (target.TranslateX - from.TranslateX) * t
        p.TranslateY = from.TranslateY + (target.TranslateY - from.TranslateY) * t
        p.ScaleX = from.ScaleX + (target.ScaleX - from.ScaleX) * t
        p.ScaleY = from.ScaleY + (target.ScaleY - from.ScaleY) * t
        p.RotationRad = from.RotationRad + (target.RotationRad - from.RotationRad) * t
        p.Opacity = (from.Opacity + (target.Opacity - from.Opacity) * t).coerceIn(0f, 1f)
        return p
    }
}

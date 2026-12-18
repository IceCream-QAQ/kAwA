package awaui.kotlin.controls

import AwAUI.Controls.CheckBox as NativeCheckBox
import AwAUI.Controls.Expander
import AwAUI.Controls.Form as NativeForm
import AwAUI.Controls.MenuFlyout
import AwAUI.Controls.MenuFlyoutItem
import AwAUI.Controls.ProgressBar
import AwAUI.Controls.RadioButton as NativeRadio
import AwAUI.Controls.RepeatButton as NativeRepeat
import AwAUI.Controls.Slider as NativeSlider
import AwAUI.Controls.ToggleSwitch
import AwAUI.UI.Fragment
import AwAUI.UI.NodeList
import awaui.kotlin.UiDsl
import awaui.kotlin.UiScope
import awaui.kotlin.ui
import awaui.kotlin.bold
import kotlin.reflect.KMutableProperty0

internal fun children(content: UiScope.() -> Unit): NodeList = (ui(content) as Fragment).Children

fun UiScope.Toggle(label: String, checked: KMutableProperty0<Boolean>, enabled: Boolean = true): ToggleSwitch {
    val toggle = ToggleSwitch()
    toggle.Children = NodeList().apply { Add(label) }
    toggle.IsChecked = checked.get()
    toggle.IsCheckedChanged = { checked.set(it) }
    toggle.IsEnabled = enabled
    return node(toggle)
}

fun UiScope.CheckBox(label: String, checked: KMutableProperty0<Boolean>, enabled: Boolean = true): NativeCheckBox {
    val box = NativeCheckBox()
    box.Children = NodeList().apply { Add(label) }
    box.IsChecked = checked.get()
    box.IsCheckedChanged = { checked.set(it == true) }
    box.IsEnabled = enabled
    return node(box)
}

fun <T> UiScope.RadioButton(label: String, selection: KMutableProperty0<T>, value: T,
                            group: String = selection.name): NativeRadio {
    val radio = NativeRadio()
    radio.Children = NodeList().apply { Add(label) }
    radio.GroupName = group
    radio.IsChecked = selection.get() == value
    radio.IsCheckedChanged = { if (it) selection.set(value) }
    return node(radio)
}

fun UiScope.Slider(value: KMutableProperty0<Double>, range: ClosedFloatingPointRange<Double> = 0.0..1.0,
                   step: Double = (range.endInclusive - range.start) / 100.0): NativeSlider {
    require(range.start.isFinite() && range.endInclusive.isFinite() && range.start < range.endInclusive)
    require(step.isFinite() && step > 0)
    val slider = NativeSlider()
    slider.Minimum = range.start
    slider.Maximum = range.endInclusive
    slider.SmallChange = step
    slider.Value = value.get().coerceIn(range)
    slider.ValueChanged = { value.set(it.coerceIn(range)) }
    return node(slider)
}

fun UiScope.ProgressView(value: Double? = null, total: Double = 1.0): ProgressBar {
    require(total > 0 && total.isFinite())
    val bar = ProgressBar()
    bar.Maximum = total
    bar.IsIndeterminate = value == null
    if (value != null) bar.Value = value.coerceIn(0.0, total)
    return node(bar)
}

fun UiScope.RepeatButton(label: String, delay: Int = 400, interval: Int = 80, action: () -> Unit): NativeRepeat {
    require(delay >= 0 && interval > 0)
    val button = NativeRepeat()
    button.Children = NodeList().apply { Add(label) }
    button.Delay = delay
    button.Interval = interval
    button.OnClick = { _ -> action() }
    return node(button)
}

fun UiScope.Form(content: UiScope.() -> Unit): NativeForm {
    val form = NativeForm()
    form.Children = children(content)
    return node(form)
}

fun UiScope.Section(title: String, spacing: Int = 12, content: UiScope.() -> Unit) =
    VStack(spacing) {
        Text(title).bold()
        content()
    }

fun UiScope.DisclosureGroup(title: String, expanded: KMutableProperty0<Boolean>? = null,
                             content: UiScope.() -> Unit): Expander {
    val view = Expander()
    view.Header = title
    if (expanded != null) {
        view.IsExpanded = expanded.get()
        view.IsExpandedChanged = { expanded.set(it) }
    }
    view.Children = children(content)
    return node(view)
}

@UiDsl
class MenuScope internal constructor(internal val items: NodeList) {
    fun item(label: String, enabled: Boolean = true, action: () -> Unit) {
        val item = MenuFlyoutItem()
        item.Content = label
        item.TextValue = label
        item.IsEnabled = enabled
        item.OnClick = { _ -> action() }
        items.Add(item)
    }
}

fun UiScope.Menu(title: String, content: MenuScope.() -> Unit): MenuFlyout {
    val menu = MenuFlyout()
    val items = NodeList()
    MenuScope(items).content()
    menu.Trigger = title
    menu.Children = items
    return node(menu)
}

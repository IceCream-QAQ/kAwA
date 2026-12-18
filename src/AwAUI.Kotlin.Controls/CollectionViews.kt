package awaui.kotlin.controls

import AwAUI.Controls.ComboBox
import AwAUI.Controls.ItemsRepeater
import AwAUI.Controls.ListBox
import AwAUI.Controls.SplitView
import AwAUI.Controls.SplitViewDisplayMode
import AwAUI.Controls.TabControl
import AwAUI.Controls.TabItem
import AwAUI.Controls.TreeView as NativeTree
import AwAUI.Controls.TreeViewItem
import AwAUI.UI.ScrollController
import System.Collections.ArrayList
import System.Collections.Generic.List as ClrList
import awaui.kotlin.UiDsl
import awaui.kotlin.UiScope
import awaui.kotlin.ui
import kotlin.reflect.KMutableProperty0

// Native collections have a different ABI from DotKt's Kotlin collections.
internal fun <T> List<T>.itemsSource(): ArrayList {
    val source = ArrayList(size)
    for (item in this) source.Add(item)
    return source
}

@UiDsl
class PickerScope<T> internal constructor() {
    internal val values = mutableListOf<T>()
    internal val labels = mutableListOf<String>()

    fun option(value: T, label: String = value.toString()) {
        values.add(value)
        labels.add(label)
    }
}

fun <T> UiScope.Picker(label: String, selection: KMutableProperty0<T>, content: PickerScope<T>.() -> Unit): ComboBox {
    val options = PickerScope<T>().apply(content)
    val picker = ComboBox()
    picker.AriaLabel = label
    picker.Placeholder = label
    picker.ItemsSource = options.labels.itemsSource()
    picker.SelectedIndex = options.values.indexOf(selection.get())
    picker.SelectedIndexChanged = { index ->
        if (index in options.values.indices) selection.set(options.values[index])
    }
    return node(picker)
}

@Suppress("UNCHECKED_CAST")
fun <T : Any> UiScope.List(items: List<T>, selection: KMutableProperty0<Int>? = null,
                           row: UiScope.(T) -> Unit): ListBox {
    val list = ListBox()
    list.ItemsSource = items.itemsSource()
    list.ItemTemplate = { item -> ui { row(item as T) } }
    if (selection != null) {
        list.SelectedIndex = selection.get()
        list.SelectedIndexChanged = { selection.set(it) }
    }
    return node(list)
}

@UiDsl
class TabScope internal constructor() {
    internal val tabs = ClrList<TabItem>()

    fun tab(title: String, key: Any = title, enabled: Boolean = true, content: UiScope.() -> Unit) {
        tabs.Add(TabItem(title, ui(content), enabled, key))
    }
}

fun UiScope.TabView(selection: KMutableProperty0<Int>? = null, content: TabScope.() -> Unit): TabControl {
    val view = TabControl()
    view.Items = TabScope().apply(content).tabs
    if (selection != null) {
        view.SelectedIndex = selection.get()
        view.SelectedIndexChanged = { selection.set(it) }
    }
    return node(view)
}

@UiDsl
class TreeScope internal constructor() {
    internal val items = ClrList<TreeViewItem>()

    fun item(key: String, title: String, content: (TreeScope.() -> Unit)? = null) {
        val children = if (content == null) null else TreeScope().apply(content).items
        items.Add(TreeViewItem(key, title, children))
    }
}

fun UiScope.TreeView(selection: KMutableProperty0<String?>? = null, content: TreeScope.() -> Unit): NativeTree {
    val tree = NativeTree()
    tree.Items = TreeScope().apply(content).items
    if (selection != null) {
        tree.IsSelectionControlled = true
        tree.SelectedKey = selection.get()
        tree.SelectedKeyChanged = { selection.set(it as String?) }
    }
    return node(tree)
}

fun UiScope.NavigationSplitView(open: KMutableProperty0<Boolean>, width: Int = 220,
                                sidebar: UiScope.() -> Unit, content: UiScope.() -> Unit): SplitView {
    require(width > 0)
    val split = SplitView()
    split.DisplayMode = SplitViewDisplayMode.Inline
    split.OpenPaneLength = width.toDouble()
    split.Pane = children(sidebar)
    split.Children = children(content)
    split.IsPaneOpen = open.get()
    split.IsPaneOpenChanged = { open.set(it) }
    return node(split)
}

fun <T : Any> UiScope.LazyVStack(items: List<T>, key: (T) -> Any, itemHeight: Double? = 40.0,
                                 spacing: Int = 0, controller: ScrollController? = null,
                                 content: UiScope.(T) -> Unit): ItemsRepeater =
    LazyGrid(items, 1, key, itemHeight, spacing, controller, content)

@Suppress("UNCHECKED_CAST")
fun <T : Any> UiScope.LazyGrid(items: List<T>, columns: Int, key: (T) -> Any, itemHeight: Double? = 40.0,
                              spacing: Int = 0, controller: ScrollController? = null,
                              content: UiScope.(T) -> Unit): ItemsRepeater {
    require(columns > 0 && spacing >= 0)
    require(itemHeight == null || (itemHeight.isFinite() && itemHeight > 0))
    val view = ItemsRepeater()
    view.ItemsSource = items.itemsSource()
    view.Lanes = columns
    view.RowGap = spacing.toDouble()
    view.ColumnGap = spacing.toDouble()
    view.ItemHeight = itemHeight
    view.ScrollController = controller
    view.ItemKey = { key(it as T) }
    view.ItemTemplate = { item -> ui { content(item as T) } }
    return node(view)
}

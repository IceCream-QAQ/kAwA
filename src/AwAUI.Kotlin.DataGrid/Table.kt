package awaui.kotlin.datagrid

import AwAUI.Controls.DataGrid.DataGrid
import AwAUI.Controls.DataGrid.DataGridCheckBoxColumn
import AwAUI.Controls.DataGrid.DataGridColumn
import AwAUI.Controls.DataGrid.DataGridGridLines
import AwAUI.Controls.DataGrid.DataGridHeadersVisibility
import AwAUI.Controls.DataGrid.DataGridLength
import AwAUI.Controls.DataGrid.DataGridTemplateColumn
import AwAUI.Controls.DataGrid.DataGridTextColumn
import System.Collections.ArrayList
import System.Collections.Generic.List as ClrList
import awaui.kotlin.UiDsl
import awaui.kotlin.UiScope
import awaui.kotlin.ui
import kotlin.reflect.KMutableProperty1
import kotlin.reflect.KProperty1

fun <C : DataGridColumn> C.width(px: Int): C {
    require(px > 0)
    Width = DataGridLength.Pixel(px.toDouble())
    return this
}

fun <C : DataGridColumn> C.flex(weight: Double = 1.0): C {
    require(weight.isFinite() && weight > 0.0)
    Width = DataGridLength.Star(weight)
    return this
}

fun <C : DataGridColumn> C.sortable(): C {
    require(ValueGetter != null || SortValueGetter != null || !Binding.isNullOrEmpty() || !SortMemberPath.isNullOrEmpty()) {
        "Sorting requires a value or sort key"
    }
    CanUserSort = true
    return this
}

@UiDsl
class Columns<T : Any> internal constructor() {
    internal val columns = ClrList<DataGridColumn>()

    private fun <C : DataGridColumn> add(column: C): C {
        column.CanUserSort = false
        columns.Add(column)
        return column
    }

    // Keep TValue in the CLR signature so the native editor parses numbers as numbers.
    fun <V> column(title: String, property: KProperty1<T, V>): DataGridTextColumn =
        add(DataGridTextColumn.Create<T, V>(title, { property.get(it) }, null, null, null, null))

    fun <V> editableColumn(title: String, property: KMutableProperty1<T, V>): DataGridTextColumn =
        add(DataGridTextColumn.Create<T, V>(title, { property.get(it) },
            { row, value -> property.set(row, value) }, null, null, null))

    fun checkColumn(title: String, property: KMutableProperty1<T, Boolean>): DataGridCheckBoxColumn =
        add(DataGridCheckBoxColumn.Create<T>(title, { property.get(it) }, { row, value -> property.set(row, value) }))

    @Suppress("UNCHECKED_CAST")
    fun column(title: String, content: UiScope.(T) -> Unit): DataGridTemplateColumn {
        val column = DataGridTemplateColumn()
        column.Header = title
        column.IsReadOnly = true
        column.CellTemplate = { row -> ui { content(row as T) } }
        return add(column)
    }
}

@Suppress("UNCHECKED_CAST")
fun <T : Any> UiScope.Table(items: List<T>, key: ((T) -> Any)? = null, rowHeight: Int = 42,
                           onSelect: ((T?) -> Unit)? = null, content: Columns<T>.() -> Unit): DataGrid {
    require(rowHeight > 0)
    val columns = Columns<T>().apply(content).columns
    require(columns.Count > 0) { "Table needs at least one column" }
    val source = ArrayList(items.size)
    for (row in items) source.Add(row)
    val grid = DataGrid()
    grid.Columns = columns
    grid.ItemsSource = source
    grid.RowHeight = rowHeight.toDouble()
    grid.IsVirtualized = true
    grid.HeadersVisibility = DataGridHeadersVisibility.Column
    grid.GridLines = DataGridGridLines.Horizontal
    if (key != null) grid.RowKey = { key(it as T) }
    if (onSelect != null) grid.SelectionChanged = { event ->
        onSelect(if (event.SelectedItems.Count == 0) null else event.SelectedItems[0] as T)
    }
    return node(grid)
}

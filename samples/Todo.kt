package samples

import AwAUI.UI.Component
import AwAUI.UI.Computed
import AwAUI.UI.Node
import awaui.kotlin.KComponent
import awaui.kotlin.Modifier
import awaui.kotlin.getValue
import awaui.kotlin.setValue
import awaui.kotlin.state
import awaui.kotlin.ui

data class Task(val id: Int, val title: String, val done: Boolean = false)

data class TaskProps(val task: Task, val toggle: () -> Unit, val remove: () -> Unit)

class TaskRow(initial: TaskProps) : KComponent<TaskProps>(initial) {
    // Confirmation belongs to the mounted row and follows the task when sorted.
    private var confirming by state(false)

    override fun Build(): Node = ui {
        val task = props.task
        val id = task.id
        row(Modifier(id = "task-$id", classes = "task")) {
            val style = if (task.done) "status finished" else "status"
            button(if (task.done) "Undo" else "Done", Modifier("toggle-$id", classes = style), props.toggle)
            text(task.title, Modifier("title-$id", classes = if (task.done) "taskName done" else "taskName"))
            if (confirming) {
                button("Keep", Modifier("keep-$id", classes = "quiet")) { confirming = false }
                button("Delete", Modifier("delete-$id", classes = "danger"), props.remove)
            } else {
                button("Remove", Modifier("remove-$id", classes = "quiet")) { confirming = true }
            }
        }
    }
}

class Composer(initial: (String) -> Unit) : KComponent<(String) -> Unit>(initial) {
    private var draft by state("")

    override fun Build(): Node = ui {
        row(Modifier(classes = "composer")) {
            input(draft, "What needs doing?", Modifier(id = "draft")) { draft = it }
            button("Add task", Modifier(id = "add", classes = "primary")) {
                val title = draft.trim()
                if (title.isNotEmpty()) {
                    props(title)
                    draft = ""
                }
            }
        }
    }
}

class Todo : Component() {
    private var nextId = 4
    private var tasks by state(listOf(
        Task(1, "Pick up fresh coffee"),
        Task(2, "Water the herbs", true),
        Task(3, "Plan a weekend walk")
    ))
    private val completed = Computed<Int>({ tasks.count { it.done } })

    private fun add(title: String) {
        tasks = tasks + Task(nextId++, title)
    }

    private fun setDone(id: Int, done: Boolean) {
        tasks = tasks.map { if (it.id == id) it.copy(done = done) else it }
    }

    private fun remove(id: Int) {
        tasks = tasks.filterNot { it.id == id }
    }

    override fun Build(): Node = ui {
        column(Modifier(classes = "page todo")) {
            row(Modifier(classes = "header")) {
                text("My tasks", Modifier(classes = "title"))
                text(Modifier("summary", classes = "summary")) {
                    "${completed.Value} of ${tasks.size} done"
                }
                spacer()
                button("Reverse order", Modifier("reverse", classes = "quiet")) {
                    tasks = tasks.reversed()
                }
            }
            node(Composer { add(it) })
            column(Modifier("tasks", classes = "list")) {
                if (tasks.isEmpty()) {
                    text("All clear. Add a task above.", Modifier("empty", classes = "empty"))
                }
                keyed(tasks, { it.id }) { task ->
                    TaskRow(TaskProps(task,
                        toggle = { setDone(task.id, !task.done) },
                        remove = { remove(task.id) }
                    ))
                }
            }
        }
    }
}

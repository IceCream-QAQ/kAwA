package samples

import awaui.kotlin.*

data class Task(val id: Int, val title: String, val done: Boolean = false)

data class TaskProps(val task: Task, val toggle: () -> Unit, val remove: () -> Unit)

class TaskRow(task: Task, onToggle: () -> Unit, onDelete: () -> Unit) :
    KComponent<TaskProps>(TaskProps(task, onToggle, onDelete)) {
    // Confirmation belongs to the mounted row and follows the task when sorted.
    private var confirming by state(false)

    override fun body() = ui {
        val task = props.task
        val id = task.id
        HStack(spacing = 10) {
            Button(if (task.done) "撤销" else "完成", props.toggle)
                .id("toggle-$id")
                .width(72)
                .buttonStyle(if (task.done) ButtonStyle.finished else ButtonStyle.standard)

            Text(task.title)
                .id("title-$id")
                .expanded()
                .classes(if (task.done) "taskName done" else "taskName")

            if (confirming) {
                Button("取消") { confirming = false }
                    .id("keep-$id")
                    .buttonStyle(ButtonStyle.quiet)
                Button("确认删除", props.remove)
                    .id("delete-$id")
                    .buttonStyle(ButtonStyle.danger)
            } else {
                Button("删除") { confirming = true }
                    .id("remove-$id")
                    .buttonStyle(ButtonStyle.quiet)
            }
        }
    }
}

class Composer(initial: (String) -> Unit) : KComponent<(String) -> Unit>(initial) {
    private var draft by state("")
    private val field = ref()

    private fun submit() {
        val title = draft.trim()
        if (title.isNotEmpty()) {
            props(title)
            draft = ""
            field.Current?.Focus()
        }
    }

    override fun body() = ui {
        HStack(spacing = 10) {
            TextField("接下来要做什么？", ::draft)
                .id("draft")
                .ref(field)
                .accessibilityLabel("新任务")
                .expanded()
                .onSubmit { submit() }

            Button("添加任务") { submit() }
                .id("add")
                .height(42)
                .padding(horizontal = 22)
                .buttonStyle(ButtonStyle.primary)
                .disabled { draft.isBlank() }
        }
    }
}

class Todo : View() {
    private var nextId = 4
    private var tasks by state(listOf(
        Task(1, "买一袋新鲜咖啡豆"),
        Task(2, "给阳台的花浇水", true),
        Task(3, "规划周末徒步路线")
    ))
    private val completed by computed { tasks.count { it.done } }

    private fun add(title: String) {
        tasks = tasks + Task(nextId++, title)
    }

    private fun setDone(id: Int, done: Boolean) {
        tasks = tasks.map { if (it.id == id) it.copy(done = done) else it }
    }

    private fun remove(id: Int) {
        tasks = tasks.filterNot { it.id == id }
    }

    override fun body() = ui {
        VStack(spacing = 22) {
            HStack(spacing = 12) {
                Text("我的任务").font(Font.title).bold()
                Text { "已完成 $completed / ${tasks.size}" }
                    .id("summary")
                    .font(Font.caption)
                    .foregroundColor { if (completed > 0 && completed == tasks.size) Color.green else Color.secondary }
                Spacer()
                Button("反转顺序") { tasks = tasks.reversed() }
                    .id("reverse")
                    .buttonStyle(ButtonStyle.quiet)
            }

            Composer { add(it) }
                .id("composer")
                .fillWidth()

            ScrollView(spacing = 10) {
                if (tasks.isEmpty()) {
                    Text("暂无任务，在上方添加一条吧。")
                        .id("empty")
                        .padding(40)
                        .foregroundColor(Color.secondary)
                        .centered()
                }
                ForEach(tasks, key = Task::id) { task ->
                    TaskRow(
                        task,
                        onToggle = { setDone(task.id, !task.done) },
                        onDelete = { remove(task.id) }
                    )
                    .id("task-${task.id}")
                    .card()
                }
            }
            .id("tasks")
            .expanded()
        }
        .page()
    }
}

import java.io.File
import java.time.LocalDate

class TaskManager {
    private val tasks = mutableListOf<Task>()
    private val file = File("tasks.txt")
    private var nextId = 1

    init {
        loadTasks()
    }

    fun addTask(title: String, description: String, category: String, priority: Priority, dueDate: String) {
        tasks.add(Task(nextId++, title, description, category, priority, dueDate, false, LocalDate.now().toString()))
        saveTasks()
    }

    fun deleteTask(id: Int) = tasks.removeIf { it.id == id }.also { if (it) saveTasks() }

    fun markCompleted(id: Int) {
        tasks.find { it.id == id }?.let { task ->
            tasks[tasks.indexOf(task)] = task.copy(isCompleted = true)
            saveTasks()
        }
    }

    fun searchTasks(query: String? = null, category: String? = null, priority: Priority? = null) = tasks.filter { task ->
        (query == null || task.title.contains(query, ignoreCase = true)) &&
                (category == null || task.category.equals(category, ignoreCase = true)) &&
                (priority == null || task.priority == priority)
    }

    fun filterByCompleted(isCompleted: Boolean) = tasks.filter { it.isCompleted == isCompleted }

    fun sortByDate() = tasks.sortedBy { it.createdAt }
    fun sortByDueDate() = tasks.sortedBy { it.dueDate }
    fun sortByPriority() = tasks.sortedBy { it.priority.ordinal }

    fun getStats() = mapOf(
        "total" to tasks.size,
        "completed" to tasks.count { it.isCompleted },
        "high" to tasks.count { it.priority == Priority.HIGH },
        "medium" to tasks.count { it.priority == Priority.MEDIUM },
        "low" to tasks.count { it.priority == Priority.LOW }
    )

    private fun saveTasks() {
        file.writeText(tasks.joinToString("\n") { task ->
            "${task.id}|${task.title}|${task.description}|${task.category}|${task.priority}|${task.dueDate}|${task.isCompleted}|${task.createdAt}"
        })
    }

    private fun loadTasks() {
        if (file.exists()) {
            file.readLines().forEach { line ->
                line.split("||").let { parts ->
                    if (parts.size == 7) {
                        tasks.add(Task(
                            parts[0].toInt(),
                            parts[1],
                            parts[2],
                            parts[3],
                            Priority.valueOf(parts[4]),
                            parts[5],
                            parts[6].toBoolean(),
                            parts[7]
                        ))
                        nextId = maxOf(nextId, parts[0].toInt() + 1)
                    }
                }
            }
        }
    }

    fun getAllTasks() = tasks.toList()
}
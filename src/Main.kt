fun main() {
    val manager = TaskManager()
    val scanner = java.util.Scanner(System.`in`)

    while (true) {
        printMenu()
        when (scanner.nextLine()) {
            "1" -> showTasks(manager.getAllTasks())
            "2" -> addTask(scanner, manager)
            "3" -> searchTasks(scanner, manager)
            "4" -> markCompleted(scanner, manager)
            "5" -> deleteTask(scanner, manager)
            "6" -> showStats(manager)
            "0" -> return
        }
    }
}

fun printMenu() {
    println(
        """
        === TO-DO LIST ===
        1. Показать все задачи
        2. Добавить задачу
        3. Найти задачу
        4. Отметить как выполненную
        5. Удалить задачу
        6. Статистика
        0. Выход
        Выберите действие: 
    """.trimIndent()
    )
}

fun addTask(scanner: java.util.Scanner, manager: TaskManager) {
    print("Заголовок: "); val title = scanner.nextLine()
    print("Описание: "); val description = scanner.nextLine()
    print("Категория: "); val category = scanner.nextLine()
    print("Приоритет (HIGH/MEDIUM/LOW): "); val priority = Priority.valueOf(scanner.nextLine().uppercase())
    print("Срок (гггг-мм-дд): "); val dueDate = scanner.nextLine()

    manager.addTask(title, description, category, priority, dueDate)
    println("Задача добавлена!")
}

fun searchTasks(scanner: java.util.Scanner, manager: TaskManager) {
    print("Поиск (название/категория/приоритет): ")
    val input = scanner.nextLine()
    val results = when {
        input.uppercase() in Priority.values().map { it.name } -> manager.searchTasks(priority = Priority.valueOf(input.uppercase()))
        else -> manager.searchTasks(query = input) + manager.searchTasks(category = input)
    }.distinct()
    showTasks(results)
}

fun markCompleted(scanner: java.util.Scanner, manager: TaskManager) {
    print("ID задачи: ")
    manager.markCompleted(scanner.nextLine().toInt())
    println("Задача выполнена!")
}

fun deleteTask(scanner: java.util.Scanner, manager: TaskManager) {
    print("ID задачи: ")
    manager.deleteTask(scanner.nextLine().toInt())
    println("Задача удалена!")
}

fun showStats(manager: TaskManager) {
    manager.getStats().let {
        println("Всего: ${it["total"]}, Выполнено: ${it["completed"]}")
        println("HIGH: ${it["high"]}, MEDIUM: ${it["medium"]}, LOW: ${it["low"]}")
    }
}

fun showTasks(tasks: List<Task>) {
    if (tasks.isEmpty()) println("Задачи не найдены")
    tasks.forEach { task ->
        println("${task.id}. [${if (task.isCompleted) "+" else "-"}] ${task.title} (${task.category}, ${task.priority}, до ${task.dueDate})")
    }
}
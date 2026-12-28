package com.tnt.studyflow.model

enum class StudyTab(val title: String) {
    FOCUS("Tập trung"),
    TASKS("Nhiệm vụ"),
    STATS("Thống kê")
}

enum class PomodoroMode(val title: String, val subtitle: String) {
    FOCUS("Tập trung", "Giữ nhịp học tập sâu"),
    SHORT_BREAK("Nghỉ ngắn", "Thư giãn mắt và hít thở"),
    LONG_BREAK("Nghỉ dài", "Nạp lại năng lượng")
}

enum class TaskPriority(val label: String) {
    HIGH("Cao"),
    MEDIUM("Trung bình"),
    LOW("Thấp")
}

enum class TaskFilter(val label: String) {
    ALL("Tất cả"),
    ACTIVE("Đang làm"),
    COMPLETED("Đã xong")
}

data class StudyTask(
    val id: String,
    val title: String,
    val subject: String,
    val priority: TaskPriority,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class PomodoroSettings(
    val focusMinutes: Int = 25,
    val shortBreakMinutes: Int = 5,
    val longBreakMinutes: Int = 15
) {
    fun durationMinutes(mode: PomodoroMode): Int {
        return when (mode) {
            PomodoroMode.FOCUS -> focusMinutes
            PomodoroMode.SHORT_BREAK -> shortBreakMinutes
            PomodoroMode.LONG_BREAK -> longBreakMinutes
        }
    }
}

data class FocusSessionRecord(
    val id: String,
    val taskTitle: String,
    val minutes: Int,
    val timeLabel: String
)

data class StudyFlowUiState(
    val currentTab: StudyTab = StudyTab.FOCUS,
    val isDarkMode: Boolean = false,
    val mode: PomodoroMode = PomodoroMode.FOCUS,
    val settings: PomodoroSettings = PomodoroSettings(),
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val selectedTaskId: String? = null,
    val tasks: List<StudyTask> = emptyList(),
    val taskFilter: TaskFilter = TaskFilter.ALL,
    val weeklyMinutes: List<Int> = List(7) { 0 },
    val todayIndex: Int = 0,
    val todayPomodoroCount: Int = 0,
    val dailyGoalMinutes: Int = 120,
    val recentSessions: List<FocusSessionRecord> = emptyList()
) {
    val totalSecondsForCurrentMode: Int
        get() = (settings.durationMinutes(mode) * 60).coerceAtLeast(60)

    val selectedTask: StudyTask?
        get() = tasks.firstOrNull { it.id == selectedTaskId && !it.isCompleted }

    val activeTasks: List<StudyTask>
        get() = tasks.filter { !it.isCompleted }

    val filteredTasks: List<StudyTask>
        get() = when (taskFilter) {
            TaskFilter.ALL -> tasks
            TaskFilter.ACTIVE -> tasks.filter { !it.isCompleted }
            TaskFilter.COMPLETED -> tasks.filter { it.isCompleted }
        }

    val todayMinutes: Int
        get() = weeklyMinutes.getOrElse(todayIndex) { 0 }

    val completedTasksCount: Int
        get() = tasks.count { it.isCompleted }
}

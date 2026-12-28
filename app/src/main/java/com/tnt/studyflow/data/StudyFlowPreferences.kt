package com.tnt.studyflow.data

import android.content.Context
import com.tnt.studyflow.model.FocusSessionRecord
import com.tnt.studyflow.model.PomodoroSettings
import com.tnt.studyflow.model.StudyTask
import com.tnt.studyflow.model.TaskPriority
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class PersistedStudyData(
    val isDarkMode: Boolean,
    val settings: PomodoroSettings,
    val tasks: List<StudyTask>,
    val selectedTaskId: String?,
    val weeklyMinutes: List<Int>,
    val todayPomodoroCount: Int,
    val dailyGoalMinutes: Int,
    val recentSessions: List<FocusSessionRecord>
)

class StudyFlowPreferences(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadOrSeed(): PersistedStudyData {
        val todayKey = currentDateKey()
        val weekKey = currentWeekKey()
        val todayIndex = getTodayIndexInWeek()

        if (!prefs.getBoolean(KEY_INITIALIZED, false)) {
            val seeded = createInitialSeedData(todayIndex)
            saveAll(seeded, todayKey, weekKey)
            prefs.edit().putBoolean(KEY_INITIALIZED, true).apply()
            return seeded
        }

        val isDarkMode = prefs.getBoolean(KEY_DARK_MODE, false)
        val settings = PomodoroSettings(
            focusMinutes = prefs.getInt(KEY_FOCUS_MIN, 25).coerceIn(1, 60),
            shortBreakMinutes = prefs.getInt(KEY_SHORT_BREAK_MIN, 5).coerceIn(1, 60),
            longBreakMinutes = prefs.getInt(KEY_LONG_BREAK_MIN, 15).coerceIn(1, 60)
        )
        val tasks = parseTasks(prefs.getString(KEY_TASKS_JSON, null))
        val selectedTaskId = prefs.getString(KEY_SELECTED_TASK_ID, null)
        val dailyGoalMinutes = prefs.getInt(KEY_DAILY_GOAL_MIN, 120).coerceIn(30, 480)
        val recentSessions = parseSessions(prefs.getString(KEY_SESSIONS_JSON, null))

        val savedDateKey = prefs.getString(KEY_LAST_DATE, todayKey) ?: todayKey
        val savedWeekKey = prefs.getString(KEY_LAST_WEEK, weekKey) ?: weekKey

        var weeklyMinutes = parseWeeklyMinutes(prefs.getString(KEY_WEEKLY_MINUTES_JSON, null))
        var todayPomodoroCount = prefs.getInt(KEY_TODAY_POMODORO_COUNT, 0)

        if (savedWeekKey != weekKey) {
            weeklyMinutes = List(7) { 0 }
            todayPomodoroCount = 0
        } else if (savedDateKey != todayKey) {
            todayPomodoroCount = 0
        }

        val loaded = PersistedStudyData(
            isDarkMode = isDarkMode,
            settings = settings,
            tasks = tasks,
            selectedTaskId = selectedTaskId,
            weeklyMinutes = weeklyMinutes,
            todayPomodoroCount = todayPomodoroCount,
            dailyGoalMinutes = dailyGoalMinutes,
            recentSessions = recentSessions
        )

        if (savedWeekKey != weekKey || savedDateKey != todayKey) {
            saveAll(loaded, todayKey, weekKey)
        }

        return loaded
    }

    fun saveAll(
        data: PersistedStudyData,
        dateKey: String = currentDateKey(),
        weekKey: String = currentWeekKey()
    ) {
        prefs.edit()
            .putBoolean(KEY_INITIALIZED, true)
            .putBoolean(KEY_DARK_MODE, data.isDarkMode)
            .putInt(KEY_FOCUS_MIN, data.settings.focusMinutes)
            .putInt(KEY_SHORT_BREAK_MIN, data.settings.shortBreakMinutes)
            .putInt(KEY_LONG_BREAK_MIN, data.settings.longBreakMinutes)
            .putString(KEY_TASKS_JSON, encodeTasks(data.tasks))
            .putString(KEY_SELECTED_TASK_ID, data.selectedTaskId)
            .putString(KEY_WEEKLY_MINUTES_JSON, encodeWeeklyMinutes(data.weeklyMinutes))
            .putInt(KEY_TODAY_POMODORO_COUNT, data.todayPomodoroCount)
            .putInt(KEY_DAILY_GOAL_MIN, data.dailyGoalMinutes)
            .putString(KEY_SESSIONS_JSON, encodeSessions(data.recentSessions))
            .putString(KEY_LAST_DATE, dateKey)
            .putString(KEY_LAST_WEEK, weekKey)
            .apply()
    }

    fun getTodayIndexInWeek(): Int {
        return when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
    }

    fun currentTimeLabel(): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        return sdf.format(Calendar.getInstance().time)
    }

    private fun currentDateKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Calendar.getInstance().time)
    }

    private fun currentWeekKey(): String {
        val cal = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
        }
        val year = cal.get(Calendar.YEAR)
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        return "$year-W$week"
    }

    private fun createInitialSeedData(todayIndex: Int): PersistedStudyData {
        val now = System.currentTimeMillis()
        val seedTasks = listOf(
            StudyTask(
                id = "task_1",
                title = "Hoàn thành Bài tập số 2 Android",
                subject = "Lập trình di động",
                priority = TaskPriority.HIGH,
                isCompleted = false,
                createdAt = now - 5000L
            ),
            StudyTask(
                id = "task_2",
                title = "Ôn tập Jetpack Compose",
                subject = "Lập trình di động",
                priority = TaskPriority.HIGH,
                isCompleted = false,
                createdAt = now - 4000L
            ),
            StudyTask(
                id = "task_3",
                title = "Làm slide báo cáo nhóm",
                subject = "Kỹ năng mềm",
                priority = TaskPriority.MEDIUM,
                isCompleted = false,
                createdAt = now - 3000L
            ),
            StudyTask(
                id = "task_4",
                title = "Đọc chương 4 Kỹ thuật đo",
                subject = "Kỹ thuật đo lường",
                priority = TaskPriority.LOW,
                isCompleted = true,
                createdAt = now - 2000L
            ),
            StudyTask(
                id = "task_5",
                title = "Luyện 30 từ vựng Tiếng Anh",
                subject = "Tiếng Anh chuyên ngành",
                priority = TaskPriority.MEDIUM,
                isCompleted = true,
                createdAt = now - 1000L
            )
        )

        val seedWeeklyMinutes = listOf(65, 95, 50, 115, 135, 80, 45)
        val todayMin = seedWeeklyMinutes.getOrElse(todayIndex) { 75 }
        val todaySessions = (todayMin / 25).coerceAtLeast(1)

        val seedSessions = listOf(
            FocusSessionRecord(
                id = "ses_1",
                taskTitle = "Hoàn thành Bài tập số 2 Android",
                minutes = 25,
                timeLabel = "09:30"
            ),
            FocusSessionRecord(
                id = "ses_2",
                taskTitle = "Đọc chương 4 Kỹ thuật đo",
                minutes = 25,
                timeLabel = "14:15"
            ),
            FocusSessionRecord(
                id = "ses_3",
                taskTitle = "Luyện 30 từ vựng Tiếng Anh",
                minutes = 25,
                timeLabel = "20:05"
            )
        )

        return PersistedStudyData(
            isDarkMode = false,
            settings = PomodoroSettings(focusMinutes = 25, shortBreakMinutes = 5, longBreakMinutes = 15),
            tasks = seedTasks,
            selectedTaskId = "task_1",
            weeklyMinutes = seedWeeklyMinutes,
            todayPomodoroCount = todaySessions,
            dailyGoalMinutes = 120,
            recentSessions = seedSessions
        )
    }

    private fun encodeTasks(tasks: List<StudyTask>): String {
        val array = JSONArray()
        tasks.forEach { task ->
            val obj = JSONObject().apply {
                put("id", task.id)
                put("title", task.title)
                put("subject", task.subject)
                put("priority", task.priority.name)
                put("isCompleted", task.isCompleted)
                put("createdAt", task.createdAt)
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun parseTasks(json: String?): List<StudyTask> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            List(array.length()) { index ->
                val obj = array.getJSONObject(index)
                val priorityName = obj.optString("priority", TaskPriority.MEDIUM.name)
                val priority = TaskPriority.entries.firstOrNull { it.name == priorityName }
                    ?: TaskPriority.MEDIUM
                StudyTask(
                    id = obj.optString("id", "task_$index"),
                    title = obj.optString("title", ""),
                    subject = obj.optString("subject", "Chung"),
                    priority = priority,
                    isCompleted = obj.optBoolean("isCompleted", false),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeWeeklyMinutes(minutes: List<Int>): String {
        val array = JSONArray()
        for (i in 0 until 7) {
            array.put(minutes.getOrElse(i) { 0 })
        }
        return array.toString()
    }

    private fun parseWeeklyMinutes(json: String?): List<Int> {
        if (json.isNullOrBlank()) return List(7) { 0 }
        return try {
            val array = JSONArray(json)
            List(7) { index ->
                if (index < array.length()) array.optInt(index, 0).coerceAtLeast(0) else 0
            }
        } catch (_: Exception) {
            List(7) { 0 }
        }
    }

    private fun encodeSessions(sessions: List<FocusSessionRecord>): String {
        val array = JSONArray()
        sessions.take(20).forEach { record ->
            val obj = JSONObject().apply {
                put("id", record.id)
                put("taskTitle", record.taskTitle)
                put("minutes", record.minutes)
                put("timeLabel", record.timeLabel)
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun parseSessions(json: String?): List<FocusSessionRecord> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            List(array.length()) { index ->
                val obj = array.getJSONObject(index)
                FocusSessionRecord(
                    id = obj.optString("id", "ses_$index"),
                    taskTitle = obj.optString("taskTitle", "Tập trung tự do"),
                    minutes = obj.optInt("minutes", 25),
                    timeLabel = obj.optString("timeLabel", "00:00")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    companion object {
        private const val PREFS_NAME = "studyflow_prefs"
        private const val KEY_INITIALIZED = "is_initialized"
        private const val KEY_DARK_MODE = "is_dark_mode"
        private const val KEY_FOCUS_MIN = "focus_minutes"
        private const val KEY_SHORT_BREAK_MIN = "short_break_minutes"
        private const val KEY_LONG_BREAK_MIN = "long_break_minutes"
        private const val KEY_TASKS_JSON = "tasks_json"
        private const val KEY_SELECTED_TASK_ID = "selected_task_id"
        private const val KEY_WEEKLY_MINUTES_JSON = "weekly_minutes_json"
        private const val KEY_TODAY_POMODORO_COUNT = "today_pomodoro_count"
        private const val KEY_DAILY_GOAL_MIN = "daily_goal_minutes"
        private const val KEY_SESSIONS_JSON = "sessions_json"
        private const val KEY_LAST_DATE = "last_active_date"
        private const val KEY_LAST_WEEK = "last_active_week"
    }
}

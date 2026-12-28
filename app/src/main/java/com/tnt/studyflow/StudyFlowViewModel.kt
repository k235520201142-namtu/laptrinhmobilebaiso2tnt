package com.tnt.studyflow

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tnt.studyflow.data.PersistedStudyData
import com.tnt.studyflow.data.StudyFlowPreferences
import com.tnt.studyflow.model.FocusSessionRecord
import com.tnt.studyflow.model.PomodoroMode
import com.tnt.studyflow.model.PomodoroSettings
import com.tnt.studyflow.model.StudyFlowUiState
import com.tnt.studyflow.model.StudyTab
import com.tnt.studyflow.model.StudyTask
import com.tnt.studyflow.model.TaskFilter
import com.tnt.studyflow.model.TaskPriority
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class StudyFlowViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = StudyFlowPreferences(application.applicationContext)

    private val _uiState = MutableStateFlow(StudyFlowUiState())
    val uiState: StateFlow<StudyFlowUiState> = _uiState.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    private var timerJob: Job? = null

    init {
        val loaded = preferences.loadOrSeed()
        val todayIndex = preferences.getTodayIndexInWeek()
        _uiState.value = StudyFlowUiState(
            currentTab = StudyTab.FOCUS,
            isDarkMode = loaded.isDarkMode,
            mode = PomodoroMode.FOCUS,
            settings = loaded.settings,
            remainingSeconds = loaded.settings.focusMinutes * 60,
            isRunning = false,
            selectedTaskId = loaded.selectedTaskId,
            tasks = loaded.tasks,
            taskFilter = TaskFilter.ALL,
            weeklyMinutes = loaded.weeklyMinutes,
            todayIndex = todayIndex,
            todayPomodoroCount = loaded.todayPomodoroCount,
            dailyGoalMinutes = loaded.dailyGoalMinutes,
            recentSessions = loaded.recentSessions
        )
    }

    fun selectTab(tab: StudyTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun toggleDarkMode() {
        _uiState.update { it.copy(isDarkMode = !it.isDarkMode) }
        persistState()
    }

    fun selectPomodoroMode(mode: PomodoroMode) {
        timerJob?.cancel()
        _uiState.update { state ->
            state.copy(
                mode = mode,
                isRunning = false,
                remainingSeconds = state.settings.durationMinutes(mode) * 60
            )
        }
    }

    fun toggleTimer() {
        if (_uiState.value.isRunning) {
            pauseTimer()
        } else {
            startTimer()
        }
    }

    private fun startTimer() {
        if (_uiState.value.remainingSeconds <= 0) {
            resetTimer()
        }
        timerJob?.cancel()
        _uiState.update { it.copy(isRunning = true) }
        timerJob = viewModelScope.launch {
            while (_uiState.value.isRunning && _uiState.value.remainingSeconds > 0) {
                delay(1000L)
                if (!_uiState.value.isRunning) break
                val nextSeconds = _uiState.value.remainingSeconds - 1
                if (nextSeconds <= 0) {
                    handleSessionCompleted()
                    break
                } else {
                    _uiState.update { it.copy(remainingSeconds = nextSeconds) }
                }
            }
        }
    }

    private fun pauseTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(isRunning = false) }
    }

    fun resetTimer() {
        timerJob?.cancel()
        _uiState.update { state ->
            state.copy(
                isRunning = false,
                remainingSeconds = state.settings.durationMinutes(state.mode) * 60
            )
        }
    }

    fun skipToNextSession() {
        timerJob?.cancel()
        _uiState.update { state ->
            val nextMode = when (state.mode) {
                PomodoroMode.FOCUS -> {
                    if (state.todayPomodoroCount > 0 && state.todayPomodoroCount % 4 == 0) {
                        PomodoroMode.LONG_BREAK
                    } else {
                        PomodoroMode.SHORT_BREAK
                    }
                }
                PomodoroMode.SHORT_BREAK, PomodoroMode.LONG_BREAK -> PomodoroMode.FOCUS
            }
            state.copy(
                mode = nextMode,
                isRunning = false,
                remainingSeconds = state.settings.durationMinutes(nextMode) * 60
            )
        }
    }

    fun updateTimerSettings(focusMinutes: Int, shortBreakMinutes: Int, longBreakMinutes: Int) {
        val newSettings = PomodoroSettings(
            focusMinutes = focusMinutes.coerceIn(1, 60),
            shortBreakMinutes = shortBreakMinutes.coerceIn(1, 60),
            longBreakMinutes = longBreakMinutes.coerceIn(1, 60)
        )
        timerJob?.cancel()
        _uiState.update { state ->
            state.copy(
                settings = newSettings,
                isRunning = false,
                remainingSeconds = newSettings.durationMinutes(state.mode) * 60
            )
        }
        persistState()
        _snackbarMessages.tryEmit("Đã cập nhật thời lượng Pomodoro")
    }

    fun selectTaskForFocus(taskId: String?, switchToFocusTab: Boolean = false) {
        _uiState.update { state ->
            state.copy(
                selectedTaskId = taskId,
                currentTab = if (switchToFocusTab) StudyTab.FOCUS else state.currentTab
            )
        }
        persistState()
        if (switchToFocusTab && taskId != null) {
            val title = _uiState.value.tasks.firstOrNull { it.id == taskId }?.title
            if (!title.isNullOrBlank()) {
                _snackbarMessages.tryEmit("Đã chọn học: $title")
            }
        }
    }

    fun setTaskFilter(filter: TaskFilter) {
        _uiState.update { it.copy(taskFilter = filter) }
    }

    fun addTask(title: String, subject: String, priority: TaskPriority) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val cleanSubject = subject.trim().ifEmpty { "Chung" }

        val newTask = StudyTask(
            id = UUID.randomUUID().toString(),
            title = cleanTitle,
            subject = cleanSubject,
            priority = priority,
            isCompleted = false,
            createdAt = System.currentTimeMillis()
        )
        _uiState.update { state ->
            state.copy(tasks = listOf(newTask) + state.tasks)
        }
        persistState()
        _snackbarMessages.tryEmit("Đã thêm nhiệm vụ mới")
    }

    fun updateTask(taskId: String, title: String, subject: String, priority: TaskPriority) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val cleanSubject = subject.trim().ifEmpty { "Chung" }

        _uiState.update { state ->
            val updated = state.tasks.map { task ->
                if (task.id == taskId) {
                    task.copy(title = cleanTitle, subject = cleanSubject, priority = priority)
                } else {
                    task
                }
            }
            state.copy(tasks = updated)
        }
        persistState()
        _snackbarMessages.tryEmit("Đã cập nhật nhiệm vụ")
    }

    fun toggleTaskCompleted(taskId: String) {
        _uiState.update { state ->
            val updated = state.tasks.map { task ->
                if (task.id == taskId) task.copy(isCompleted = !task.isCompleted) else task
            }
            val toggledTask = updated.firstOrNull { it.id == taskId }
            val nextSelectedId = if (state.selectedTaskId == taskId && toggledTask?.isCompleted == true) {
                null
            } else {
                state.selectedTaskId
            }
            state.copy(tasks = updated, selectedTaskId = nextSelectedId)
        }
        persistState()
    }

    fun deleteTask(taskId: String) {
        _uiState.update { state ->
            val updated = state.tasks.filterNot { it.id == taskId }
            val nextSelectedId = if (state.selectedTaskId == taskId) null else state.selectedTaskId
            state.copy(tasks = updated, selectedTaskId = nextSelectedId)
        }
        persistState()
        _snackbarMessages.tryEmit("Đã xóa nhiệm vụ")
    }

    private fun handleSessionCompleted() {
        timerJob?.cancel()
        val currentState = _uiState.value
        val todayIndex = preferences.getTodayIndexInWeek()

        if (currentState.mode == PomodoroMode.FOCUS) {
            val earnedMinutes = currentState.settings.focusMinutes
            val newPomodoroCount = currentState.todayPomodoroCount + 1
            val updatedWeekly = currentState.weeklyMinutes.toMutableList().apply {
                while (size < 7) add(0)
                this[todayIndex] = this[todayIndex] + earnedMinutes
            }

            val focusTaskName = currentState.selectedTask?.title ?: "Tập trung tự do"
            val newRecord = FocusSessionRecord(
                id = UUID.randomUUID().toString(),
                taskTitle = focusTaskName,
                minutes = earnedMinutes,
                timeLabel = preferences.currentTimeLabel()
            )
            val updatedSessions = (listOf(newRecord) + currentState.recentSessions).take(20)
            val nextMode = if (newPomodoroCount % 4 == 0) {
                PomodoroMode.LONG_BREAK
            } else {
                PomodoroMode.SHORT_BREAK
            }

            _uiState.update { state ->
                state.copy(
                    isRunning = false,
                    mode = nextMode,
                    remainingSeconds = state.settings.durationMinutes(nextMode) * 60,
                    weeklyMinutes = updatedWeekly,
                    todayIndex = todayIndex,
                    todayPomodoroCount = newPomodoroCount,
                    recentSessions = updatedSessions
                )
            }
            persistState()
            _snackbarMessages.tryEmit(
                "Chúc mừng! Bạn đã hoàn thành $earnedMinutes phút tập trung."
            )
        } else {
            _uiState.update { state ->
                state.copy(
                    isRunning = false,
                    mode = PomodoroMode.FOCUS,
                    remainingSeconds = state.settings.focusMinutes * 60,
                    todayIndex = todayIndex
                )
            }
            _snackbarMessages.tryEmit("Hết giờ nghỉ! Sẵn sàng cho phiên tập trung tiếp theo nhé.")
        }
    }

    private fun persistState() {
        val state = _uiState.value
        preferences.saveAll(
            PersistedStudyData(
                isDarkMode = state.isDarkMode,
                settings = state.settings,
                tasks = state.tasks,
                selectedTaskId = state.selectedTaskId,
                weeklyMinutes = state.weeklyMinutes,
                todayPomodoroCount = state.todayPomodoroCount,
                dailyGoalMinutes = state.dailyGoalMinutes,
                recentSessions = state.recentSessions
            )
        )
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}

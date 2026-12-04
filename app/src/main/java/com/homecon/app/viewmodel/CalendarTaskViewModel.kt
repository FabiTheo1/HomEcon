package com.homecon.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.homecon.app.data.CalendarTaskRepository
import com.homecon.app.model.HouseholdTask
import com.homecon.app.model.TaskPriority
import com.homecon.app.ui.SyncBadgeStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class CalendarDaySummary(
    val dayEpochStartMillis: Long,
    val dayNumber: Int,
    val taskCount: Int,
    val hasHighPriority: Boolean,
)

data class CalendarTaskUiState(
    val monthLabel: String = "",
    val firstDayOffset: Int = 0,
    val daysInMonth: List<CalendarDaySummary> = emptyList(),
    val selectedDayStartMillis: Long? = null,
    val selectedDayLabel: String = "",
    val selectedDayTasks: List<HouseholdTask> = emptyList(),
    val syncBadgeStatus: SyncBadgeStatus = SyncBadgeStatus.LOCAL_ONLY,
    val errorMessage: String? = null,
)

class CalendarTaskViewModel(
    private val repository: CalendarTaskRepository,
) : ViewModel() {

    private val zoneId = ZoneId.systemDefault()
    private val currentMonth = MutableStateFlow(YearMonth.now())
    private val selectedDayStartMillis = MutableStateFlow<Long?>(null)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<CalendarTaskUiState> = combine(
        repository.observeTasks(),
        currentMonth,
        selectedDayStartMillis,
        errorMessage,
    ) { tasks, month, selectedDay, error ->
        val monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale("es", "ES"))
        val dayFormatter = DateTimeFormatter.ofPattern("EEEE d MMM", Locale("es", "ES"))
        val selectedTasks = if (selectedDay != null) {
            val endOfDay = selectedDay + MILLIS_PER_DAY - 1L
            tasks.filter { it.dueEpochMillis in selectedDay..endOfDay }
        } else {
            emptyList()
        }
        val selectedLabel = selectedDay?.let {
            Instant.ofEpochMilli(it).atZone(zoneId).toLocalDate().format(dayFormatter)
        }.orEmpty()

        CalendarTaskUiState(
            monthLabel = month.format(monthFormatter).replaceFirstChar { it.uppercase() },
            firstDayOffset = month.atDay(1).dayOfWeek.value - 1,
            daysInMonth = buildMonthDays(month, tasks),
            selectedDayStartMillis = selectedDay,
            selectedDayLabel = selectedLabel,
            selectedDayTasks = selectedTasks,
            syncBadgeStatus = aggregateBadgeStatus(tasks.map { it.syncStatus }),
            errorMessage = error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = CalendarTaskUiState(),
    )

    fun selectDay(dayStartMillis: Long?) {
        selectedDayStartMillis.value = dayStartMillis
    }

    fun previousMonth() {
        currentMonth.value = currentMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        currentMonth.value = currentMonth.value.plusMonths(1)
    }

    fun addTask(
        title: String,
        description: String,
        priority: TaskPriority,
        hour: Int,
        minute: Int,
        enableReminder: Boolean,
        syncWithGoogleCalendar: Boolean = false,
    ) {
        if (title.isBlank()) {
            errorMessage.value = "Introduce un título para la tarea"
            return
        }
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)
        val dayStart = selectedDayStartMillis.value
            ?: LocalDate.now().atStartOfDay(zoneId).toInstant().toEpochMilli()
        val selectedDate = Instant.ofEpochMilli(dayStart).atZone(zoneId).toLocalDate()
        // Combina la fecha del dia con la hora y minuto elegidos por el usuario.
        val dueMillis = selectedDate
            .atTime(safeHour, safeMinute)
            .atZone(zoneId)
            .toInstant()
            .toEpochMilli()
        val reminderMillis = if (enableReminder) dueMillis else null
        errorMessage.value = null

        viewModelScope.launch {
            repository.addTask(
                title = title,
                description = description,
                dueEpochMillis = dueMillis,
                reminderEpochMillis = reminderMillis,
                priority = priority,
                syncWithGoogleCalendar = syncWithGoogleCalendar,
            )
        }
    }

    fun toggleTaskCompleted(id: String, completed: Boolean) {
        viewModelScope.launch { repository.toggleCompleted(id, completed) }
    }

    fun deleteTask(id: String) {
        viewModelScope.launch { repository.deleteTask(id) }
    }

    fun clearError() {
        errorMessage.value = null
    }

    private fun buildMonthDays(
        month: YearMonth,
        tasks: List<HouseholdTask>,
    ): List<CalendarDaySummary> = (1..month.lengthOfMonth()).map { day ->
        val start = month.atDay(day).atStartOfDay(zoneId).toInstant().toEpochMilli()
        val end = start + MILLIS_PER_DAY - 1L
        val dayTasks = tasks.filter { it.dueEpochMillis in start..end && !it.isCompleted }
        CalendarDaySummary(
            dayEpochStartMillis = start,
            dayNumber = day,
            taskCount = dayTasks.size,
            hasHighPriority = dayTasks.any { it.priority == TaskPriority.HIGH },
        )
    }

    companion object {
        private const val MILLIS_PER_DAY = 86_400_000L
        private const val DEFAULT_TASK_HOUR_OFFSET_MILLIS = 9L * 3_600_000L

        fun provideFactory(repository: CalendarTaskRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    CalendarTaskViewModel(repository) as T
            }
    }
}

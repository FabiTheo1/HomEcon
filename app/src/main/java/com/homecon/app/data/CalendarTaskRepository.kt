package com.homecon.app.data

import com.homecon.app.data.local.CalendarLocalDataSource
import com.homecon.app.data.remote.CalendarRemoteDataSource
import com.homecon.app.data.remote.CloudResult
import com.homecon.app.data.remote.GoogleCalendarSyncAdapter
import com.homecon.app.data.remote.NoOpGoogleCalendarSyncAdapter
import com.homecon.app.model.HouseholdTask
import com.homecon.app.model.SyncStatus
import com.homecon.app.model.TaskPriority
import com.homecon.app.worker.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class CalendarTaskRepository(
    private val localDataSource: CalendarLocalDataSource,
    private val remoteDataSource: CalendarRemoteDataSource,
    private val reminderScheduler: ReminderScheduler,
    private val googleCalendarSyncAdapter: GoogleCalendarSyncAdapter = NoOpGoogleCalendarSyncAdapter(),
) {
    fun observeTasks(): Flow<List<HouseholdTask>> = localDataSource.observeTasks()

    suspend fun addTask(
        title: String,
        description: String,
        dueEpochMillis: Long,
        reminderEpochMillis: Long?,
        priority: TaskPriority,
        syncWithGoogleCalendar: Boolean = false,
    ) {
        val now = System.currentTimeMillis()
        val task = HouseholdTask(
            id = UUID.randomUUID().toString(),
            title = title.trim(),
            description = description.trim(),
            dueEpochMillis = dueEpochMillis,
            reminderEpochMillis = reminderEpochMillis,
            priority = priority,
            isCompleted = false,
            updatedAtEpochMillis = now,
            syncStatus = SyncStatus.PENDING_SYNC,
        )
        localDataSource.upsertTask(task)
        if (reminderEpochMillis != null) {
            reminderScheduler.scheduleTaskReminder(
                taskId = task.id,
                title = task.title,
                description = task.description,
                triggerAtEpochMillis = reminderEpochMillis,
            )
        }
        // Solo sincroniza con Google Calendar si el usuario opto explicitamente.
        if (syncWithGoogleCalendar) {
            googleCalendarSyncAdapter.upsertEvent(task)
        }
        pushTaskHook(task)
    }

    suspend fun toggleCompleted(id: String, completed: Boolean) {
        localDataSource.setTaskCompleted(
            id,
            completed,
            System.currentTimeMillis(),
            SyncStatus.PENDING_SYNC,
        )
        if (completed) reminderScheduler.cancelTaskReminder(id)
        val updated = localDataSource.getTaskById(id) ?: return
        pushTaskHook(updated)
    }

    suspend fun deleteTask(id: String) {
        localDataSource.softDeleteTask(id, System.currentTimeMillis(), SyncStatus.PENDING_SYNC)
        reminderScheduler.cancelTaskReminder(id)
        val deleted = localDataSource.getTaskById(id) ?: return
        pushTaskHook(deleted)
    }

    private suspend fun pushTaskHook(task: HouseholdTask) {
        val result = remoteDataSource.pushTasks(listOf(task))
        if (result is CloudResult.Success && task.id in result.data) {
            localDataSource.updateTaskSyncStatus(task.id, SyncStatus.SYNCED)
        } else if (result is CloudResult.Error && result.isConflict) {
            localDataSource.updateTaskSyncStatus(task.id, SyncStatus.CONFLICT)
        }
    }
}
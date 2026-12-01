package com.homecon.core.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.homecon.core.database.HomEconDatabase
import com.homecon.core.database.datasource.CalendarLocalDataSource

class TaskReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        if (!NotificationHelper.hasNotificationPermission(applicationContext)) {
            return Result.success()
        }

        val taskId = inputData.getString(KEY_TASK_ID)
        val taskTitle = inputData.getString(KEY_TASK_TITLE)
        val taskDescription = inputData.getString(KEY_TASK_DESCRIPTION).orEmpty()

        if (!taskId.isNullOrBlank() && !taskTitle.isNullOrBlank()) {
            NotificationHelper.showTaskReminder(
                context = applicationContext,
                taskId = taskId,
                title = taskTitle,
                description = taskDescription,
            )
            return Result.success()
        }

        val dao = HomEconDatabase.getInstance(applicationContext).householdTaskDao()
        val calendarLocal = CalendarLocalDataSource(dao)
        val dueReminders = calendarLocal.getPendingReminders(System.currentTimeMillis())
        dueReminders.take(MAX_BATCH_REMINDERS).forEach { task ->
            NotificationHelper.showTaskReminder(
                context = applicationContext,
                taskId = task.id,
                title = task.title,
                description = task.description,
            )
        }
        return Result.success()
    }

    companion object {
        const val KEY_TASK_ID = "task_id"
        const val KEY_TASK_TITLE = "task_title"
        const val KEY_TASK_DESCRIPTION = "task_description"
        private const val MAX_BATCH_REMINDERS = 5
    }
}

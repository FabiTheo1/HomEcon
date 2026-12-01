package com.homecon.app.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

class ReminderScheduler(context: Context) {

    private val workManager = WorkManager.getInstance(context.applicationContext)

    fun scheduleTaskReminder(
        taskId: String,
        title: String,
        description: String,
        triggerAtEpochMillis: Long,
    ) {
        val delayMillis = (triggerAtEpochMillis - System.currentTimeMillis()).coerceAtLeast(0L)
        val data = workDataOf(
            TaskReminderWorker.KEY_TASK_ID to taskId,
            TaskReminderWorker.KEY_TASK_TITLE to title,
            TaskReminderWorker.KEY_TASK_DESCRIPTION to description,
        )

        val request = OneTimeWorkRequestBuilder<TaskReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .build()

        workManager.enqueueUniqueWork(
            uniqueReminderName(taskId),
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    fun cancelTaskReminder(taskId: String) {
        workManager.cancelUniqueWork(uniqueReminderName(taskId))
    }

    fun schedulePeriodicCloudSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<CloudSyncWorker>(
            SYNC_INTERVAL_HOURS,
            TimeUnit.HOURS,
        )
            .setConstraints(constraints)
            .build()

        workManager.enqueueUniquePeriodicWork(
            UNIQUE_CLOUD_SYNC_WORK,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    private fun uniqueReminderName(taskId: String): String = "task_reminder_$taskId"

    private companion object {
        const val UNIQUE_CLOUD_SYNC_WORK = "homecon_periodic_cloud_sync"
        const val SYNC_INTERVAL_HOURS = 6L
    }
}

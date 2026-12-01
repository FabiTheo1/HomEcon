package com.homecon.app.worker

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.homecon.app.data.local.CalendarLocalDataSource
import com.homecon.app.data.local.HomEconDatabase

object NotificationHelper {

    private const val CHANNEL_TASK_REMINDERS = "homecon_task_reminders"

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    fun showTaskReminder(
        context: Context,
        taskId: String,
        title: String,
        description: String,
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureTaskChannel(context)

        val notification = NotificationCompat.Builder(context, CHANNEL_TASK_REMINDERS)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText(description.ifBlank { "Tarea pendiente en HomEcon" })
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(taskId.hashCode(), notification)
        return true
    }

    private fun ensureTaskChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_TASK_REMINDERS) != null) return

        val channel = NotificationChannel(
            CHANNEL_TASK_REMINDERS,
            "Recordatorios del hogar",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Avisos de tareas domésticas programadas"
        }
        manager.createNotificationChannel(channel)
    }
}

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
                applicationContext,
                taskId,
                taskTitle,
                taskDescription,
            )
            return Result.success()
        }

        val dao = HomEconDatabase.getInstance(applicationContext).householdTaskDao()
        CalendarLocalDataSource(dao)
            .getPendingReminders(System.currentTimeMillis())
            .take(MAX_BATCH_REMINDERS)
            .forEach { task ->
                NotificationHelper.showTaskReminder(
                    applicationContext,
                    task.id,
                    task.title,
                    task.description,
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

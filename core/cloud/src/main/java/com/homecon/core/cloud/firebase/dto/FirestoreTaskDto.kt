package com.homecon.core.cloud.firebase.dto

import com.homecon.core.model.HouseholdTask
import com.homecon.core.model.SyncStatus
import com.homecon.core.model.TaskPriority

data class FirestoreTaskDto(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val dueEpochMillis: Long = 0L,
    val reminderEpochMillis: Long? = null,
    val priority: String = TaskPriority.MEDIUM.name,
    val isCompleted: Boolean = false,
    val updatedAtEpochMillis: Long = 0L,
    val isDeleted: Boolean = false,
)

fun FirestoreTaskDto.toDomain(): HouseholdTask = HouseholdTask(
    id = id,
    title = title,
    description = description,
    dueEpochMillis = dueEpochMillis,
    reminderEpochMillis = reminderEpochMillis,
    priority = TaskPriority.valueOf(priority),
    isCompleted = isCompleted,
    updatedAtEpochMillis = updatedAtEpochMillis,
    syncStatus = SyncStatus.SYNCED,
    isDeleted = isDeleted,
)

fun HouseholdTask.toFirestoreDto(): FirestoreTaskDto = FirestoreTaskDto(
    id = id,
    title = title,
    description = description,
    dueEpochMillis = dueEpochMillis,
    reminderEpochMillis = reminderEpochMillis,
    priority = priority.name,
    isCompleted = isCompleted,
    updatedAtEpochMillis = updatedAtEpochMillis,
    isDeleted = isDeleted,
)

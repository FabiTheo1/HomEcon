package com.homecon.core.model

enum class TaskPriority {
    LOW,
    MEDIUM,
    HIGH,
}

data class HouseholdTask(
    val id: String,
    val title: String,
    val description: String = "",
    val dueEpochMillis: Long,
    val reminderEpochMillis: Long? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val isCompleted: Boolean = false,
    val updatedAtEpochMillis: Long,
    val syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    val isDeleted: Boolean = false,
)

package com.homecon.core.cloud.firebase.dto

import com.homecon.core.model.SavingsGoal
import com.homecon.core.model.SyncStatus

data class FirestoreSavingsGoalDto(
    val id: String = "",
    val name: String = "",
    val targetAmount: Double = 0.0,
    val currentAmount: Double = 0.0,
    val targetDateEpochMillis: Long? = null,
    val updatedAtEpochMillis: Long = 0L,
    val isDeleted: Boolean = false,
)

fun FirestoreSavingsGoalDto.toDomain(): SavingsGoal = SavingsGoal(
    id = id,
    name = name,
    targetAmount = targetAmount,
    currentAmount = currentAmount,
    targetDateEpochMillis = targetDateEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
    syncStatus = SyncStatus.SYNCED,
    isDeleted = isDeleted,
)

fun SavingsGoal.toFirestoreDto(): FirestoreSavingsGoalDto = FirestoreSavingsGoalDto(
    id = id,
    name = name,
    targetAmount = targetAmount,
    currentAmount = currentAmount,
    targetDateEpochMillis = targetDateEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
    isDeleted = isDeleted,
)

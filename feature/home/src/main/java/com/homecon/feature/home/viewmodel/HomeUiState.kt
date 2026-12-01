package com.homecon.feature.home.viewmodel

import com.homecon.core.model.HouseholdTask
import com.homecon.core.ui.state.SyncBadgeStatus

data class HomeUiState(
    val isLoading: Boolean = true,
    val netBalance: Double = 0.0,
    val totalIncome: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val savingsProgressPercent: Int = 0,
    val portfolioCostBasis: Double = 0.0,
    val pendingTasksCount: Int = 0,
    val upcomingTasks: List<HouseholdTask> = emptyList(),
    val syncBadgeStatus: SyncBadgeStatus = SyncBadgeStatus.LOCAL_ONLY,
)

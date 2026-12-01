package com.homecon.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.homecon.app.data.DashboardRepository
import com.homecon.app.model.HouseholdTask
import com.homecon.app.model.SyncStatus
import com.homecon.app.ui.SyncBadgeStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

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

internal fun SyncStatus.toBadgeStatus(): SyncBadgeStatus = when (this) {
    SyncStatus.LOCAL_ONLY -> SyncBadgeStatus.LOCAL_ONLY
    SyncStatus.PENDING_SYNC -> SyncBadgeStatus.PENDING_SYNC
    SyncStatus.SYNCED -> SyncBadgeStatus.SYNCED
    SyncStatus.CONFLICT -> SyncBadgeStatus.CONFLICT
}

internal fun aggregateBadgeStatus(statuses: List<SyncStatus>): SyncBadgeStatus = when {
    statuses.any { it == SyncStatus.CONFLICT } -> SyncBadgeStatus.CONFLICT
    statuses.any { it == SyncStatus.PENDING_SYNC } -> SyncBadgeStatus.PENDING_SYNC
    statuses.isNotEmpty() && statuses.all { it == SyncStatus.SYNCED } -> SyncBadgeStatus.SYNCED
    else -> SyncBadgeStatus.LOCAL_ONLY
}

class HomeViewModel(
    repository: DashboardRepository,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = repository.observeDashboard()
        .map { snapshot ->
            HomeUiState(
                isLoading = false,
                netBalance = snapshot.netBalance,
                totalIncome = snapshot.totalIncome,
                totalExpenses = snapshot.totalExpenses,
                savingsProgressPercent = snapshot.savingsProgressPercent,
                portfolioCostBasis = snapshot.portfolioCostBasis,
                pendingTasksCount = snapshot.pendingTasksCount,
                upcomingTasks = snapshot.upcomingTasks,
                syncBadgeStatus = snapshot.syncStatus.toBadgeStatus(),
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = HomeUiState(),
        )

    companion object {
        fun provideFactory(repository: DashboardRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    HomeViewModel(repository) as T
            }
    }
}

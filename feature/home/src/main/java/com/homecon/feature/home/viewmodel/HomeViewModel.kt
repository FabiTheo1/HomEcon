package com.homecon.feature.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.homecon.core.model.SyncStatus
import com.homecon.core.ui.state.SyncBadgeStatus
import com.homecon.feature.home.data.DashboardRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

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

    private fun SyncStatus.toBadgeStatus(): SyncBadgeStatus = when (this) {
        SyncStatus.LOCAL_ONLY -> SyncBadgeStatus.LOCAL_ONLY
        SyncStatus.PENDING_SYNC -> SyncBadgeStatus.PENDING_SYNC
        SyncStatus.SYNCED -> SyncBadgeStatus.SYNCED
        SyncStatus.CONFLICT -> SyncBadgeStatus.CONFLICT
    }

    companion object {
        fun provideFactory(repository: DashboardRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HomeViewModel(repository) as T
                }
            }
    }
}

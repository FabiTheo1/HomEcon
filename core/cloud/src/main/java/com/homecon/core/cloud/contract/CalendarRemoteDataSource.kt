package com.homecon.core.cloud.contract

import com.homecon.core.model.HouseholdTask

interface CalendarRemoteDataSource {
    suspend fun pushTasks(items: List<HouseholdTask>): CloudResult<List<String>>
    suspend fun pullTasks(sinceEpochMillis: Long): CloudResult<List<HouseholdTask>>
}
